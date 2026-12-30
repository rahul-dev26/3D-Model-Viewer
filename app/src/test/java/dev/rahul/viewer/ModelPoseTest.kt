package dev.rahul.viewer

import dev.rahul.viewer.model.ModelPose
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ModelPoseTest {
    @Test
    fun eachModelStartsWithHiddenLabels() {
        val bulb = ModelPose().copy(showLabels = true).rotate(100f, 0f, 200)
        val lungs = ModelPose()
        assertFalse(lungs.showLabels)
        assertEquals(0f, lungs.yaw, 0.001f)
        assertEquals(90f, bulb.yaw, 0.001f)
    }

    @Test
    fun rotationIsRelativeToCardSize() {
        assertEquals(ModelPose().rotate(50f, -30f, 100), ModelPose().rotate(100f, -60f, 200))
    }

    @Test
    fun pinchClampsZoomAndPreservesRotation() {
        val start = ModelPose(yaw = 30f, pitch = 12f)
        assertEquals(start.copy(zoom = 5f), start.zoomBy(20f))
        assertEquals(start.copy(zoom = 0.35f), start.zoomBy(0.1f))
        assertEquals(start, start.zoomBy(2f).zoomBy(0.5f))
    }
}
