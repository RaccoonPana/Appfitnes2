package com.example.appfitnes.ui.onboarding

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

/**
 * Adaptador que proporciona los fragmentos (pasos) al ViewPager2 del onboarding.
 */
class OnboardingAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    // El número total de pasos en nuestro onboarding.
    override fun getItemCount(): Int = 3

    // Devuelve el fragmento correspondiente para cada posición (paso).
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> OnboardingNameFragment()
            1 -> OnboardingDetailsFragment()
            2 -> OnboardingLimitationsFragment()
            else -> throw IllegalStateException("Posición no válida")
        }
    }
}
