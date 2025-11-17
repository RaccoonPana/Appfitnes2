package com.example.appfitnes.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.appfitnes.R

class OnboardingNameFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Infla (muestra) el layout para este fragmento.
        return inflater.inflate(R.layout.fragment_onboarding_name, container, false)
    }
}
