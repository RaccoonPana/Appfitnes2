package com.example.appfitnes.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.appfitnes.R
import com.example.appfitnes.data.database.AppDatabase
import com.example.appfitnes.data.database.entity.User
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private lateinit var nameEditText: EditText
    private lateinit var ageEditText: EditText
    private lateinit var weightEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var limitationsEditText: EditText
    private lateinit var saveButton: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        nameEditText = view.findViewById(R.id.name_edit_text)
        ageEditText = view.findViewById(R.id.age_edit_text)
        weightEditText = view.findViewById(R.id.weight_edit_text)
        emailEditText = view.findViewById(R.id.email_edit_text)
        limitationsEditText = view.findViewById(R.id.limitations_edit_text)
        saveButton = view.findViewById(R.id.save_button)

        val userDao = AppDatabase.getDatabase(requireContext()).userDao()

        // Cargar los datos del usuario existente
        viewLifecycleOwner.lifecycleScope.launch {
            val user = userDao.getUser()
            if (user != null) {
                nameEditText.setText(user.name)
                ageEditText.setText(user.age.toString())
                weightEditText.setText(user.weight.toString())
                emailEditText.setText(user.email)
                limitationsEditText.setText(user.limitations)
            }
        }

        saveButton.setOnClickListener {
            // Leer los valores de todos los campos
            val name = nameEditText.text.toString()
            val age = ageEditText.text.toString().toIntOrNull()
            val weight = weightEditText.text.toString().toDoubleOrNull()
            val email = emailEditText.text.toString()
            val limitations = limitationsEditText.text.toString()

            // Validar campos obligatorios
            if (name.isBlank() || age == null || weight == null) {
                Toast.makeText(requireContext(), "Por favor, completa nombre, edad y peso", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                val existingUser = userDao.getUser()
                val userToSave = existingUser?.copy(
                    name = name,
                    age = age,
                    weight = weight,
                    email = email,
                    limitations = limitations
                ) ?: User(
                    name = name,
                    age = age,
                    weight = weight,
                    email = email,
                    limitations = limitations
                )
                
                userDao.insertUser(userToSave)
                Toast.makeText(requireContext(), "Perfil guardado", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
