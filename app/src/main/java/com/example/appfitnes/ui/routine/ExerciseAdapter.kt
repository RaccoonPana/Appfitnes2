package com.example.appfitnes.ui.routine

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.appfitnes.R
import com.example.appfitnes.data.database.entity.ExerciseEntity

/**
 * Adaptador para el RecyclerView que muestra la lista de ejercicios.
 * Ahora trabaja con ExerciseEntity, el objeto de nuestra base de datos.
 */
class ExerciseAdapter(
    private var exercises: List<ExerciseEntity>,
    private val onItemClick: (ExerciseEntity) -> Unit
) : RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_exercise, parent, false)
        return ExerciseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        val exercise = exercises[position]

        // La lógica ahora es mucho más simple, ya que los datos vienen limpios de la BD.
        holder.nameTextView.text = exercise.name
        holder.categoryTextView.text = exercise.category

        // Hacemos que todo el item sea clicable.
        holder.itemView.setOnClickListener {
            onItemClick(exercise)
        }
    }

    override fun getItemCount(): Int = exercises.size

    fun updateData(newExercises: List<ExerciseEntity>) {
        this.exercises = newExercises
        notifyDataSetChanged()
    }

    class ExerciseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.exercise_name_text_view)
        val categoryTextView: TextView = itemView.findViewById(R.id.exercise_category_text_view)
    }
}
