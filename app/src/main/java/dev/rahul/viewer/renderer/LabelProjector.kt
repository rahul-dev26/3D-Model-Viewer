package dev.rahul.viewer.renderer

import android.opengl.Matrix
import com.google.android.filament.Camera
import com.google.android.filament.TransformManager
import com.google.android.filament.gltfio.FilamentAsset
import dev.rahul.viewer.model.ModelLabel
import org.json.JSONObject

class LabelProjector(asset: FilamentAsset, private val transforms: TransformManager) {
    private data class Anchor(val entity: Int, val text: String)

    // Filament exposes each GLB node's extras. Keep entity IDs, not transform indices.
    private val anchors =
        asset.entities.asList().mapNotNull { entity ->
            val extras = asset.getExtras(entity)
            if (extras.isNullOrBlank()) return@mapNotNull null
            val text = JSONObject(extras).opt("prop") as? String
            if (text.isNullOrBlank()) null else Anchor(entity, text)
        }

    private val projection = DoubleArray(16)
    private val projectionFloat = FloatArray(16)
    private val cameraView = FloatArray(16)
    private val viewProjection = FloatArray(16)
    private val world = FloatArray(16)
    private val clip = FloatArray(4)

    fun project(camera: Camera): List<ModelLabel> {
        camera.getProjectionMatrix(projection)
        camera.getViewMatrix(cameraView)
        for (i in projection.indices) projectionFloat[i] = projection[i].toFloat()
        Matrix.multiplyMM(viewProjection, 0, projectionFloat, 0, cameraView, 0)

        return anchors.mapNotNull { anchor ->
            val instance = transforms.getInstance(anchor.entity)
            if (instance == 0) return@mapNotNull null
            transforms.getWorldTransform(instance, world)
            // The fourth column contains the node origin in world coordinates.
            Matrix.multiplyMV(clip, 0, viewProjection, 0, world, 12)
            if (clip[3] <= 0f) return@mapNotNull null
            val x = (1f + clip[0] / clip[3]) / 2
            val y = (1f - clip[1] / clip[3]) / 2
            if (x in 0f..1f && y in 0f..1f) ModelLabel(anchor.text, x, y) else null
        }
    }
}
