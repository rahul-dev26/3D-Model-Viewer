package dev.rahul.viewer.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dev.rahul.viewer.databinding.ItemModelBinding
import dev.rahul.viewer.model.ModelItem

class ModelAdapter(
    private val onSelected: (ModelItem) -> Unit
) : RecyclerView.Adapter<ModelAdapter.ModelHolder>() {

    private val models = ModelItem.entries

    inner class ModelHolder(
        private val binding: ItemModelBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(model: ModelItem) {

            binding.tvModelName.text = model.title

            binding.tvModelDetails.text = model.category

            binding.ivModel.setColorFilter(
                Color.parseColor(model.iconColor)
            )

            binding.root.setOnClickListener {
                onSelected(model)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): ModelHolder {

        val binding = ItemModelBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )

        return ModelHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ModelHolder, position: Int
    ) {
        holder.bind(models[position])
    }

    override fun getItemCount(): Int {
        return models.size
    }
}