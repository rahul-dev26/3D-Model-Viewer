package dev.rahul.viewer.model

enum class ModelItem(
    val title: String, val fileName: String, val category: String, val iconColor: String
) {

    BULB(
        "Bulb", "Bulb.glb", "Physics • GLB", "#FBBF24"
    ),

    LUNGS(
        "Lungs", "Lungs.glb", "Human Anatomy • GLB", "#FB7185"
    ),

    MICROSCOPE(
        "Microscope", "Microscope.glb", "Scientific Instrument • GLB", "#60A5FA"
    ),

    SOLAR_SYSTEM(
        "Solar System", "solarsystem.glb", "Astronomy • GLB", "#A78BFA"
    ),

    FIAGENA(
        "Fiagena", "Fiagena.glb", "Microbiology • GLB", "#34D399"
    )
}

data class ModelPose(
    val yaw: Float = 0f,
    val pitch: Float = 0f,
    val zoom: Float = 1f,
    val showLabels: Boolean = false
) {

    fun rotate(
        deltaX: Float, deltaY: Float, side: Int
    ): ModelPose {

        if (side <= 0) return this

        val degreesPerPixel = 180f / side

        return copy(
            yaw = (yaw + deltaX * degreesPerPixel) % 360f,
            pitch = (pitch + deltaY * degreesPerPixel) % 360f
        )
    }

    fun zoomBy(factor: Float): ModelPose {

        val newZoom = (zoom * factor).coerceIn(
            0.35f, 5f
        )

        return copy(zoom = newZoom)
    }
}

data class ModelLabel(
    val text: String, val x: Float, val y: Float
)