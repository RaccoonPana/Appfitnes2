package com.example.appfitnes.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.example.appfitnes.BuildConfig
import com.example.appfitnes.MainActivity
import com.example.appfitnes.R
import com.example.appfitnes.data.database.AppDatabase
import com.example.appfitnes.data.database.entity.User
import com.example.appfitnes.data.network.RetrofitClient
import com.example.appfitnes.data.repository.ExerciseRepository
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OnboardingActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var backButton: Button
    private lateinit var nextButton: Button
    private lateinit var adapter: OnboardingAdapter
    private lateinit var repository: ExerciseRepository

    // ... (variables para guardar datos)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)
        
        val db = AppDatabase.getDatabase(this)
        repository = ExerciseRepository(db.exerciseDao(), RetrofitClient.instance, "bc056eedaa331efb141095c1704480e35d71d6e4")

        // ... (resto del onCreate)
    }

    // ... (resto de funciones de setup)

    private fun saveOnboardingData() {
        // Mostramos un Toast para que el usuario sepa que estamos trabajando
        Toast.makeText(this, "Creando tu perfil y primera rutina...", Toast.LENGTH_LONG).show()

        lifecycleScope.launch {
            try {
                // 1. Crear el objeto de usuario (sin la rutina todavía)
                val newUser = User(
                    name = userName!!,
                    age = userAge!!,
                    weight = userWeight!!,
                    limitations = userLimitations,
                    email = null,
                    generatedRoutine = null
                )

                // 2. Guardar el usuario inicial en la BD
                withContext(Dispatchers.IO) { AppDatabase.getDatabase(this@OnboardingActivity).userDao().insertUser(newUser) }

                // 3. Obtener la lista de ejercicios (el repositorio se encarga de descargarla si es necesario)
                val allExercises = withContext(Dispatchers.IO) { repository.getExercises() }

                // 4. Generar la primera rutina con Gemini
                val exercisesString = allExercises.joinToString("\n") { "- ${it.name} (Categoría: ${it.category})" }
                val generativeModel = GenerativeModel("gemini-2.5-flash", BuildConfig.GEMINI_API_KEY)
                val prompt = """Eres un entrenador personal experto. Crea una rutina de entrenamiento de 3 días para un nuevo usuario con estas características: '${newUser.limitations ?: "ninguna"}'.

Puedes usar los siguientes ejercicios:
$exercisesString

IMPORTANTE: La respuesta debe ser texto simple. NO uses Markdown. Usa etiquetas <b>Día X</b> para los títulos. Para cada ejercicio, empieza la línea con un guion (-)."""
                
                val response = generativeModel.generateContent(prompt)
                val generatedText = response.text ?: ""

                // 5. Actualizar el usuario en la BD con la rutina generada
                val updatedUser = newUser.copy(generatedRoutine = generatedText)
                withContext(Dispatchers.IO) { AppDatabase.getDatabase(this@OnboardingActivity).userDao().insertUser(updatedUser) }

                // 6. Navegar a la pantalla principal
                val intent = Intent(this@OnboardingActivity, MainActivity::class.java)
                startActivity(intent)
                finish()

            } catch (e: Exception) {
                Log.e("OnboardingActivity", "Error al guardar datos y generar rutina", e)
                Toast.makeText(this@OnboardingActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    // ... (resto de funciones sin cambios)
}
