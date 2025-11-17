package com.example.appfitnes.ui.routine

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appfitnes.BuildConfig
import com.example.appfitnes.R
import com.example.appfitnes.data.database.AppDatabase
import com.example.appfitnes.data.database.entity.ExerciseEntity
import com.example.appfitnes.data.network.RetrofitClient
import com.example.appfitnes.data.repository.ExerciseRepository
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RoutineFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var exerciseAdapter: ExerciseAdapter
    private lateinit var generateNewRoutineButton: Button
    private lateinit var viewSavedRoutineButton: Button
    private lateinit var repository: ExerciseRepository // ¡NUEVO! El repositorio.

    private val TAG = "RoutineFragment"
    private val WGER_API_KEY = "bc056eedaa331efb141095c1704480e35d71d6e4"

    // La lista de ejercicios ahora es de tipo ExerciseEntity.
    private var allExercises: List<ExerciseEntity> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_routine, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- Inicialización ---
        val db = AppDatabase.getDatabase(requireContext())
        // Creamos la instancia de nuestro repositorio.
        repository = ExerciseRepository(db.exerciseDao(), RetrofitClient.instance, WGER_API_KEY)

        recyclerView = view.findViewById(R.id.exercises_recycler_view)
        generateNewRoutineButton = view.findViewById(R.id.generate_new_routine_button)
        viewSavedRoutineButton = view.findViewById(R.id.view_saved_routine_button)

        setupRecyclerView()
        fetchExercisesFromRepository() // Llamamos a la nueva función.
        setupButtons()
    }

    override fun onResume() {
        super.onResume()
        updateViewSavedRoutineButtonState()
    }

    // --- Configuración de UI ---

    private fun setupRecyclerView() {
        // El adaptador ahora espera la lógica de clic para un ExerciseEntity.
        exerciseAdapter = ExerciseAdapter(emptyList()) { exercise ->
            val intent = Intent(requireContext(), ExerciseDetailActivity::class.java)
            intent.putExtra(ExerciseDetailActivity.EXTRA_EXERCISE, exercise)
            startActivity(intent)
        }
        recyclerView.adapter = exerciseAdapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun setupButtons() {
        generateNewRoutineButton.setOnClickListener { generateNewRoutine() }
        viewSavedRoutineButton.setOnClickListener { viewSavedRoutine() }
    }

    private fun updateViewSavedRoutineButtonState() {
        viewLifecycleOwner.lifecycleScope.launch {
            val user = withContext(Dispatchers.IO) { AppDatabase.getDatabase(requireContext()).userDao().getUser() }
            viewSavedRoutineButton.isEnabled = !user?.generatedRoutine.isNullOrEmpty()
        }
    }

    // --- Lógica de Datos ---

    // ¡NUEVA LÓGICA! Pedimos los ejercicios al repositorio.
    private fun fetchExercisesFromRepository() {
        viewLifecycleOwner.lifecycleScope.launch {
            Toast.makeText(requireContext(), "Cargando ejercicios...", Toast.LENGTH_SHORT).show()
            try {
                // La llamada ahora es a nuestro repositorio.
                val exercises = withContext(Dispatchers.IO) { repository.getExercises() }
                allExercises = exercises
                exerciseAdapter.updateData(exercises)
                Toast.makeText(requireContext(), "Ejercicios cargados.", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener los ejercicios desde el repositorio", e)
                Toast.makeText(requireContext(), "Error al cargar ejercicios.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun viewSavedRoutine() {
        viewLifecycleOwner.lifecycleScope.launch {
            val savedRoutine = withContext(Dispatchers.IO) { AppDatabase.getDatabase(requireContext()).userDao().getUser()?.generatedRoutine }
            if (!savedRoutine.isNullOrEmpty()) {
                val intent = Intent(requireContext(), GeneratedRoutineActivity::class.java)
                intent.putExtra(GeneratedRoutineActivity.EXTRA_ROUTINE_TEXT, savedRoutine)
                startActivity(intent)
            } else {
                Toast.makeText(requireContext(), "No hay rutina guardada.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun generateNewRoutine() {
        viewLifecycleOwner.lifecycleScope.launch {
            if (allExercises.isEmpty()) {
                Toast.makeText(requireContext(), "Ejercicios aún cargando...", Toast.LENGTH_SHORT).show()
                return@launch
            }

            Toast.makeText(requireContext(), "Generando nueva rutina...", Toast.LENGTH_SHORT).show()
            try {
                val userDao = AppDatabase.getDatabase(requireContext()).userDao()
                val user = withContext(Dispatchers.IO) { userDao.getUser() }
                if (user == null) {
                    Toast.makeText(requireContext(), "Guarda primero tu perfil.", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // Usamos los datos simples de ExerciseEntity.
                val exercisesString = allExercises.joinToString("\n") { "- ${it.name} (Categoría: ${it.category})" }

                val generativeModel = GenerativeModel("gemini-2.5-flash", BuildConfig.GEMINI_API_KEY)
                val prompt = """Eres un entrenador personal experto. Crea una rutina de 3 días para un usuario con estas características: '${user.limitations ?: "ninguna"}'.

Puedes usar los siguientes ejercicios:
$exercisesString

IMPORTANTE: La respuesta debe ser texto simple. NO uses Markdown. Usa etiquetas <b>Día X</b> para los títulos de cada día. Para cada ejercicio, empieza la línea con un guion (-). No añadas introducciones ni despedidas."""
                
                val response = generativeModel.generateContent(prompt)
                val generatedText = response.text ?: ""

                val updatedUser = user.copy(generatedRoutine = generatedText)
                withContext(Dispatchers.IO) { userDao.insertUser(updatedUser) }
                
                updateViewSavedRoutineButtonState()

                val intent = Intent(requireContext(), GeneratedRoutineActivity::class.java)
                intent.putExtra(GeneratedRoutineActivity.EXTRA_ROUTINE_TEXT, generatedText)
                startActivity(intent)

            } catch (e: Exception) {
                Log.e(TAG, "Error al generar la respuesta de Gemini", e)
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
