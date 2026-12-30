package dev.rahul.viewer.renderer

import android.graphics.SurfaceTexture
import android.opengl.Matrix
import android.os.Trace
import android.util.Log
import android.view.Surface
import android.view.TextureView
import com.google.android.filament.Camera
import com.google.android.filament.Scene
import com.google.android.filament.SwapChain
import com.google.android.filament.Viewport
import com.google.android.filament.gltfio.FilamentAsset
import dev.rahul.viewer.model.ModelItem
import dev.rahul.viewer.model.ModelLabel
import dev.rahul.viewer.model.ModelPose
import kotlinx.coroutines.launch

class ModelRenderer(
    private val host: FilamentHost,
    private val model: ModelItem,
    private val renderSize: Int,
    private val onFrame: (List<ModelLabel>) -> Unit,
    private val onError: () -> Unit,
) : TextureView.SurfaceTextureListener {

    private val shared
        get() = host.resources

    private val engine
        get() = shared.engine

    private var scene: Scene? = null
    private var asset: FilamentAsset? = null
    private var surface: Surface? = null
    private var swapChain: SwapChain? = null
    private lateinit var projector: LabelProjector
    private lateinit var center: FloatArray
    private var scale = 1f
    private val transform = FloatArray(16)

    @Volatile private var closed = false
    @Volatile private var pose = ModelPose()

    override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
        host.scope.launch {
            if (closed) return@launch
            try {
                surface = Surface(texture)
                swapChain = engine.createSwapChain(requireNotNull(surface))
                if (asset == null) loadScene()
                scheduleFrame()
            } catch (failure: Exception) {
                reportError(failure)
            }
        }
    }

    private fun loadScene() {
        Trace.beginSection("Load " + model.title)
        try {
            val loaded = host.load(model.fileName)
            asset = loaded
            projector = LabelProjector(loaded, engine.transformManager)
            val bounds = loaded.boundingBox
            center = bounds.center
            scale = 0.82f / bounds.halfExtent.max().coerceAtLeast(0.0001f)
            loaded.releaseSourceData()
            val newScene = engine.createScene()
            scene = newScene
            newScene.addEntities(loaded.entities)
            newScene.addEntity(shared.sunlight)
            newScene.indirectLight = shared.ambient
        } finally {
            Trace.endSection()
        }
    }

    fun requestFrame(nextPose: ModelPose) {
        pose = nextPose
        scheduleFrame()
    }

    private fun scheduleFrame(delay: Long = 0) {
        host.worker.removeCallbacks(renderFrame)
        if (!closed) host.worker.postDelayed(renderFrame, delay)
    }

    private val renderFrame = Runnable {
        if (!closed) {
            try {
                draw()
            } catch (failure: Exception) {
                reportError(failure)
            }
        }
    }

    private fun draw() {
        val target = swapChain ?: return
        val currentScene = scene ?: return
        val currentAsset = asset ?: return
        val currentPose = pose
        Trace.beginSection("Draw " + model.title)
        try {
            updateTransform(currentAsset, currentPose)
            val extent = 1.0 / currentPose.zoom
            shared.camera.setProjection(
                Camera.Projection.ORTHO,
                -extent,
                extent,
                -extent,
                extent,
                0.1,
                12.0,
            )
            shared.view.scene = currentScene
            shared.view.viewport = Viewport(0, 0, renderSize, renderSize)
            val renderer = shared.renderer
            if (!renderer.beginFrame(target, System.nanoTime())) {
                if (currentPose === pose) scheduleFrame(16)
                return
            }
            try {
                renderer.render(shared.view)
            } finally {
                renderer.endFrame()
            }
            val labels =
                if (currentPose.showLabels) projector.project(shared.camera) else emptyList()
            host.main.post { if (!closed) onFrame(labels) }
        } finally {
            Trace.endSection()
        }
    }

    private fun updateTransform(asset: FilamentAsset, pose: ModelPose) {
        Matrix.setIdentityM(transform, 0)
        Matrix.rotateM(transform, 0, pose.pitch, 1f, 0f, 0f)
        Matrix.rotateM(transform, 0, pose.yaw, 0f, 1f, 0f)
        Matrix.scaleM(transform, 0, scale, scale, scale)
        Matrix.translateM(transform, 0, -center[0], -center[1], -center[2])
        val transforms = engine.transformManager
        transforms.setTransform(transforms.getInstance(asset.root), transform)
    }

    private fun reportError(error: Exception) {
        Log.e("ModelRenderer", "Failed to render " + model.fileName, error)
        host.main.post { if (!closed) onError() }
    }

    override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
        // Keep the SurfaceTexture alive until Filament has finished with its native window.
        if (
            !host.worker.post {
                detachSurface()
                texture.release()
            }
        )
            texture.release()
        return false
    }

    private fun detachSurface() {
        swapChain?.let {
            engine.destroySwapChain(it)
            engine.flushAndWait()
        }
        swapChain = null
        surface?.release()
        surface = null
    }

    fun close() {
        if (closed) return
        closed = true
        host.worker.removeCallbacks(renderFrame)
        host.worker.post {
            detachSurface()
            scene?.let {
                if (shared.view.scene === it) shared.view.scene = null
                engine.destroyScene(it)
            }
            asset?.let { shared.assetLoader.destroyAsset(it) }
            scene = null
            asset = null
        }
    }

    override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) {
        scheduleFrame()
    }

    override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
}
