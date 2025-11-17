package com.example.appfitnes.ui.routine

import android.os.Build
import android.os.Bundle
import android.text.Html
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.appfitnes.R
import com.example.appfitnes.data.database.entity.ExerciseEntity

class ExerciseDetailActivity : AppCompatActivity() {

    companion object {
        // La clave para pasar el objeto de ejercicio.
        const val EXTRA_EXERCISE = "EXTRA_EXERCISE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercise_detail)

        // Recibimos el objeto ExerciseEntity que nos envió el fragmento.
        val exercise = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_EXERCISE, ExerciseEntity::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_EXERCISE)
        }

        if (exercise != null) {
            populateUI(exercise)
        }
    }

    /**
     * Rellena la interfaz de usuario con los datos del ExerciseEntity.
     */
    private fun populateUI(exercise: ExerciseEntity) {
        val nameTextView = findViewById<TextView>(R.id.detail_exercise_name)
        val categoryTextView = findViewById<TextView>(R.id.detail_exercise_category)
        val descriptionTextView = findViewById<TextView>(R.id.detail_exercise_description)
        val musclesPrimaryTextView = findViewById<TextView>(R.id.detail_muscles_primary)
        val equipmentTextView = findViewById<TextView>(R.id.detail_equipment)

        // La lógica es mucho más simple ahora. Simplemente mostramos los datos.
        nameTextView.text = exercise.name
        categoryTextView.text = exercise.category
        
        // La descripción puede contener HTML, así que la procesamos.
        descriptionTextView.text = Html.fromHtml(exercise.description, Html.FROM_HTML_MODE_COMPACT)

        // Reemplazamos las comas por saltos de línea para mostrar como una lista.
        musclesPrimaryTextView.text = exercise.muscles.replace(", ", "\n- ")
        equipmentTextView.text = exercise.equipment.replace(", ", "\n- ")
    }
}
