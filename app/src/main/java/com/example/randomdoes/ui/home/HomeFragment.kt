package com.example.randomdoes.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.fragment.app.Fragment
import com.example.randomdoes.data.GameDatabaseHelper
import com.example.randomdoes.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private var dbHelper: GameDatabaseHelper? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        dbHelper = GameDatabaseHelper(requireContext())

        setupUi()
        // Первое «бросание» при открытии экрана
        rollDice(withAnimation = false)

        return binding.root
    }

    private fun setupUi() {
        binding.buttonRoll.setOnClickListener {
            rollDice(withAnimation = true)
        }
    }

    private fun rollDice(withAnimation: Boolean) {
        val pair = dbHelper?.getRandomZoneAndAction()

        if (pair == null) {
            binding.textZoneValue.text = "—"
            binding.textActionValue.text = "—"
            return
        }

        val (zone, action) = pair

        if (withAnimation) {
            animateCardAndSetTexts(zone, action)
        } else {
            binding.textZoneValue.text = zone
            binding.textActionValue.text = action
        }
    }

    private fun animateCardAndSetTexts(zone: String, action: String) {
        val card = binding.cardResult

        card.animate()
            .scaleX(0.9f)
            .scaleY(0.9f)
            .alpha(0.6f)
            .setDuration(120)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                // Меняем текст в «миг» сжатия
                binding.textZoneValue.text = zone
                binding.textActionValue.text = action

                card.animate()
                    .scaleX(1.02f)
                    .scaleY(1.02f)
                    .alpha(1f)
                    .setDuration(180)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .withEndAction {
                        // лёгкий отскок
                        card.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(80)
                            .start()
                    }
                    .start()
            }
            .start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dbHelper?.close()
        _binding = null
    }
}
