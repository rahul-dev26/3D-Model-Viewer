package dev.rahul.viewer.view

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import dev.rahul.viewer.R
import dev.rahul.viewer.databinding.LayoutModelContainerBinding
import dev.rahul.viewer.gesture.ModelGestureListener
import dev.rahul.viewer.model.ModelItem
import dev.rahul.viewer.model.ModelPose
import dev.rahul.viewer.renderer.FilamentHost
import dev.rahul.viewer.renderer.ModelRenderer
import kotlin.math.roundToInt

class ModelContainerView(
    context: Context,
    host: FilamentHost,
    model: ModelItem,
    onClose: (ModelContainerView) -> Unit,
) : FrameLayout(context) {
    private val binding =
        LayoutModelContainerBinding.inflate(LayoutInflater.from(context), this, true)
    private val toolbarHeight = resources.getDimensionPixelSize(R.dimen.toolbar_height)
    private val minimumSide = resources.getDimensionPixelSize(R.dimen.min_card_size)
    private val renderSize = resources.getDimensionPixelSize(R.dimen.render_size)
    private val board
        get() = parent as ViewGroup

    private val maxSide
        get() = minOf(board.width, board.height - toolbarHeight).coerceAtLeast(1)

    private var side = minimumSide
    private var interactionEnabled = false
    private var pose = ModelPose()

    private val renderer = ModelRenderer(
        host, model, renderSize,

        onFrame = { labels ->

            if (binding.loadingContainer.visibility == View.VISIBLE) {
                binding.loadingContainer.visibility = View.GONE
            }

            binding.labelOverlay.update(
                if (pose.showLabels) labels else emptyList()
            )
        },

        onError = {

            binding.loadingContainer.visibility = View.VISIBLE
            binding.progressBar.visibility = View.GONE

            binding.status.setText(R.string.load_error)
            binding.status.setTextColor(Color.parseColor("#FB7185"))
        })

    init {

        isMotionEventSplittingEnabled = false

        binding.root.clipToOutline = true

        elevation = 4f * resources.displayMetrics.density

        binding.modelSurface.apply {

            pivotX = 0f
            pivotY = 0f

            surfaceTextureListener = renderer
        }

        binding.viewport.setOnTouchListener(
            ModelGestureListener(
                context, ::handleDrag, ::handlePinch
            )
        )

        binding.modeButton.setOnClickListener {

            interactionEnabled = !interactionEnabled

            binding.modeButton.isSelected = interactionEnabled

            binding.modeButton.setText(
                if (interactionEnabled) {
                    R.string.orbit
                } else {
                    R.string.move
                }
            )

            animateButton(it)
        }

        binding.labelsButton.setOnClickListener {

            pose = pose.copy(
                showLabels = !pose.showLabels
            )

            binding.labelsButton.isSelected = pose.showLabels

            if (!pose.showLabels) {
                binding.labelOverlay.update(emptyList())
            }

            renderer.requestFrame(pose)

            animateButton(it)
        }

        binding.closeButton.setOnClickListener {

            binding.closeButton.isEnabled = false

            animate().alpha(0f).scaleX(0.90f).scaleY(0.90f).setDuration(150).withEndAction {
                onClose(this@ModelContainerView)
            }.start()
        }
    }

    private fun animateButton(view: View) {

        view.animate().scaleX(0.90f).scaleY(0.90f).setDuration(80).withEndAction {

            view.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
        }.start()
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) bringToFront()
        return super.dispatchTouchEvent(event)
    }

    private fun handleDrag(deltaX: Float, deltaY: Float) {
        if (interactionEnabled) {
            pose = pose.rotate(deltaX, deltaY, side)
            renderer.requestFrame(pose)
        } else {
            moveTo(x + deltaX, y + deltaY)
        }
    }

    private fun handlePinch(scale: Float) {
        if (interactionEnabled) {
            pose = pose.zoomBy(scale)
            renderer.requestFrame(pose)
        } else {
            val oldSide = side
            resize((side * scale).roundToInt())
            val shift = (oldSide - side) / 2f
            moveTo(x + shift, y + shift)
        }
    }

    private fun resize(requested: Int) {
        side = requested.coerceIn(minOf(minimumSide, maxSide), maxSide)
        layoutParams = layoutParams.apply {
            width = side
            height = side + toolbarHeight
        }
        // Keep the same native buffer during a pinch.
        val scale = side.toFloat() / renderSize
        binding.modelSurface.scaleX = scale
        binding.modelSurface.scaleY = scale
    }

    private fun moveTo(left: Float, top: Float) {
        x = left.coerceIn(0f, (board.width - side).coerceAtLeast(0).toFloat())
        y = top.coerceIn(0f, (board.height - side - toolbarHeight).coerceAtLeast(0).toFloat())
    }

    fun placeAt(index: Int) {
        val columns = if (board.width > board.height) 3 else 2
        val rows = if (columns == 3) 2 else 3
        val cellWidth = board.width / columns
        val cellHeight = board.height / rows
        resize(minOf(cellWidth, cellHeight - toolbarHeight) - 4)
        val column = index % columns
        val row = index / columns % rows
        val horizontalStep = (board.width - side).toFloat() / (columns - 1)
        val verticalStep = (board.height - side - toolbarHeight).toFloat() / (rows - 1)
        moveTo(column * horizontalStep, row * verticalStep)
    }

    fun fitInsideBoard() {
        resize(side)
        moveTo(x, y)
    }

    fun release() = renderer.close()
}
