package dev.rahul.viewer

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.recyclerview.widget.LinearLayoutManager
import dev.rahul.viewer.adapter.ModelAdapter
import dev.rahul.viewer.databinding.ActivityMainBinding
import dev.rahul.viewer.databinding.DialogModelSelectionBinding
import dev.rahul.viewer.model.ModelItem
import dev.rahul.viewer.renderer.FilamentHost
import dev.rahul.viewer.view.ModelContainerView

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding

    private lateinit var host: FilamentHost

    private val cards = mutableListOf<ModelContainerView>()

    private var picker: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        host = FilamentHost(assets)

        setupClickListener()

        setupBoardListener()
    }

    private fun setupClickListener() {

        binding.addModel.setOnClickListener { view ->

            view.animate().scaleX(0.94f).scaleY(0.94f).setDuration(100).withEndAction {

                view.animate().scaleX(1f).scaleY(1f).setDuration(120).start()

                if (!isFinishing && !isDestroyed) {
                    showModelPicker()
                }
            }.start()
        }
    }

    private fun setupBoardListener() {

        binding.modelBoard.addOnLayoutChangeListener { board, _, _, _, _, left, top, right, bottom ->

            val previousWidth = right - left
            val previousHeight = bottom - top

            if (board.width != previousWidth || board.height != previousHeight) {
                cards.forEach { card ->
                    card.fitInsideBoard()
                }
            }
        }
    }

    private fun showModelPicker() {

        if (picker?.isShowing == true) return

        val dialogBinding = DialogModelSelectionBinding.inflate(
            layoutInflater
        )

        val dialog = AlertDialog.Builder(this).setView(dialogBinding.root).create()

        picker = dialog

        dialogBinding.tvModelCount.text = "AVAILABLE MODELS (${ModelItem.entries.size})"

        val modelAdapter = ModelAdapter { model ->

            dialog.dismiss()

            addModel(model)
        }

        dialogBinding.modelList.apply {

            layoutManager = LinearLayoutManager(
                this@MainActivity
            )

            adapter = modelAdapter

            itemAnimator = null
        }

        dialogBinding.btnClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setOnDismissListener {
            picker = null
        }

        dialog.setCanceledOnTouchOutside(true)

        dialog.show()

        dialog.window?.apply {

            setBackgroundDrawable(
                ColorDrawable(Color.TRANSPARENT)
            )

            val screenWidth = resources.displayMetrics.widthPixels

            val dialogWidth = (screenWidth * 0.92f).toInt()

            setLayout(
                dialogWidth, WindowManager.LayoutParams.WRAP_CONTENT
            )

            setDimAmount(0.7f)
        }

        animateDialog(dialogBinding.root)
    }

    private fun animateDialog(view: View) {

        view.alpha = 0f
        view.scaleX = 0.95f
        view.scaleY = 0.95f

        view.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(200).start()
    }

    private fun addModel(model: ModelItem) {

        val card = ModelContainerView(
            this, host, model, ::removeModel
        )

        binding.emptyMessage.visibility = View.GONE

        binding.modelBoard.addView(card)

        card.placeAt(cards.size)

        cards.add(card)

        animateModelEntry(card)
    }

    private fun animateModelEntry(card: ModelContainerView) {

        card.alpha = 0f
        card.scaleX = 0.90f
        card.scaleY = 0.90f

        card.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(250).start()
    }

    private fun removeModel(card: ModelContainerView) {

        card.release()

        binding.modelBoard.removeView(card)

        cards.remove(card)

        if (cards.isEmpty()) {
            binding.emptyMessage.visibility = View.VISIBLE
        }
    }

    override fun onDestroy() {

        binding.addModel.animate().cancel()

        picker?.dismiss()

        picker = null

        cards.forEach { card ->

            card.animate().cancel()

            card.release()
        }

        cards.clear()

        binding.modelBoard.removeAllViews()

        host.close()

        super.onDestroy()
    }
}