package dev.rahul.viewer.gesture

import android.content.Context
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View

class ModelGestureListener(
    context: Context,
    private val onDrag: (Float, Float) -> Unit,
    private val onPinch: (Float) -> Unit,
) : View.OnTouchListener {

    private var previousX = 0f
    private var previousY = 0f
    private var hadMultipleFingers = false

    private val detector =
        ScaleGestureDetector(
                context,
                object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    override fun onScale(detector: ScaleGestureDetector): Boolean {
                        if (detector.scaleFactor.isFinite() && detector.scaleFactor > 0f) {
                            onPinch(detector.scaleFactor)
                        }
                        return true
                    }
                },
            )
            .apply {
                isQuickScaleEnabled = false
                isStylusScaleEnabled = false
            }

    override fun onTouch(view: View, event: MotionEvent): Boolean {
        detector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                previousX = event.rawX
                previousY = event.rawY
                hadMultipleFingers = false
            }
            MotionEvent.ACTION_POINTER_DOWN -> hadMultipleFingers = true
            MotionEvent.ACTION_MOVE -> {
                // After a pinch, wait for a fresh DOWN to avoid an accidental drag.
                if (!hadMultipleFingers && event.pointerCount == 1) {
                    onDrag(event.rawX - previousX, event.rawY - previousY)
                    previousX = event.rawX
                    previousY = event.rawY
                }
            }
        }
        return true
    }
}
