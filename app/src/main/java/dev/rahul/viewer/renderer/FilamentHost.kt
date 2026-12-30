package dev.rahul.viewer.renderer

import android.content.res.AssetManager
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import com.google.android.filament.Camera
import com.google.android.filament.Engine
import com.google.android.filament.EntityManager
import com.google.android.filament.IndirectLight
import com.google.android.filament.LightManager
import com.google.android.filament.Renderer
import com.google.android.filament.gltfio.AssetLoader
import com.google.android.filament.gltfio.FilamentAsset
import com.google.android.filament.gltfio.Gltfio
import com.google.android.filament.gltfio.ResourceLoader
import com.google.android.filament.gltfio.UbershaderProvider
import java.io.FileInputStream
import java.nio.channels.FileChannel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.android.asCoroutineDispatcher
import kotlinx.coroutines.cancel

// Each Activity owns one Filament engine. All native operations run on the same thread.
class FilamentHost(private val assets: AssetManager) {
    private val thread = HandlerThread("Model rendering").apply { start() }
    val worker = Handler(thread.looper)
    val main = Handler(Looper.getMainLooper())
    val scope = CoroutineScope(SupervisorJob() + worker.asCoroutineDispatcher())

    private val shared = lazy {
        Gltfio.init()
        SharedResources()
    }

    val resources
        get() = shared.value

    fun load(fileName: String): FilamentAsset {
        // GLBs are uncompressed in the APK, so they can be mapped without a heap copy.
        val data = assets.openFd("models/$fileName").use { descriptor ->
            FileInputStream(descriptor.fileDescriptor).use { stream ->
                stream.channel.map(
                    FileChannel.MapMode.READ_ONLY,
                    descriptor.startOffset,
                    descriptor.length,
                )
            }
        }
        val asset = requireNotNull(resources.assetLoader.createAsset(data))
        try {
            resources.resourceLoader.loadResources(asset)
            return asset
        } catch (failure: Exception) {
            resources.assetLoader.destroyAsset(asset)
            throw failure
        }
    }

    fun close() {
        scope.cancel()
        worker.post {
            if (shared.isInitialized()) resources.destroy()
            thread.quitSafely()
        }
    }

    class SharedResources {
        val engine = Engine.create()
        private val entities = EntityManager.get()
        private val materials = UbershaderProvider(engine)
        val assetLoader = AssetLoader(engine, materials, entities)
        val resourceLoader = ResourceLoader(engine)
        val renderer = engine.createRenderer().apply {
            clearOptions = Renderer.ClearOptions().apply {
                clear = true
                clearColor = floatArrayOf(0.009f, 0.017f, 0.034f, 1f)
            }
        }
        private val cameraEntity = entities.create()
        val camera: Camera = engine.createCamera(cameraEntity).apply {
            lookAt(0.0, 0.0, 4.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0)
            setExposure(16f, 1f / 125f, 100f)
        }
        val view = engine.createView().apply {
            setCamera(this@SharedResources.camera)
            setShadowingEnabled(false)
        }
        val sunlight = entities.create()
        val ambient =
            IndirectLight.Builder().irradiance(1, floatArrayOf(1f, 1f, 1f)).intensity(25000f)
                .build(engine)

        init {
            LightManager.Builder(LightManager.Type.DIRECTIONAL).direction(0.4f, -0.6f, -1f)
                .intensity(85000f).castShadows(false).build(engine, sunlight)
        }

        fun destroy() {
            engine.destroyView(view)
            engine.destroyRenderer(renderer)
            engine.destroyCameraComponent(cameraEntity)
            entities.destroy(cameraEntity)
            engine.destroyEntity(sunlight)
            entities.destroy(sunlight)
            engine.destroyIndirectLight(ambient)
            resourceLoader.destroy()
            assetLoader.destroy()
            materials.destroyMaterials()
            materials.destroy()
            engine.destroy()
        }
    }
}
