package com.example.appfitnes.ui.routine

import android.os.Bundle
import android.text.Html
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.appfitnes.R

class GeneratedRoutineActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ROUTINE_TEXT = "EXTRA_ROUTINE_TEXT"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_generated_routine)

        val routineTextView = findViewById<TextView>(R.id.generated_routine_text_view)
        val routineTextWithHtml = intent.getStringExtra(EXTRA_ROUTINE_TEXT) ?: "No se pudo generar la rutina."

        // ¡NUEVO! Interpretamos el HTML para mostrar las negritas
        routineTextView.text = Html.fromHtml(routineTextWithHtml, Html.FROM_HTML_MODE_COMPACT)
    }
}
