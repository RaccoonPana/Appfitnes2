package com.example.appfitnes.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.fragment.app.Fragment
import com.example.appfitnes.R

class OnboardingDetailsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_onboarding_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ageSpinner: Spinner = view.findViewById(R.id.age_spinner)
        
        // Creamos una lista de edades de 1 a 99.
        val ages = (1..99).map { it.toString() }
        
        // Creamos un adaptador simple para el Spinner.
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, ages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        
        // Asignamos el adaptador al Spinner.
        ageSpinner.adapter = adapter
    }
}
