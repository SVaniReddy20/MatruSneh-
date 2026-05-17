package com.matrusneh.app.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.matrusneh.app.R
import com.matrusneh.app.databinding.FragmentHomeBinding
import com.matrusneh.app.viewmodel.KickViewModel
import com.matrusneh.app.viewmodel.NutritionViewModel
import android.graphics.Color

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // Shared ViewModels — same instances as used in their own fragments
    private val kickViewModel: KickViewModel by activityViewModels()
    private val nutritionViewModel: NutritionViewModel by activityViewModels()

    // Baby growth messages by week (week number → Kannada + English)
    private val weeklyGrowthMessages = mapOf(
        20 to Pair("ಮಗು ಚಲನೆಯನ್ನು ಅನುಭವಿಸಬಹುದು", "You can feel baby movements now"),
        24 to Pair("ಮಗು ಶಬ್ದಗಳನ್ನು ಕೇಳಬಲ್ಲದು", "Baby can hear sounds outside"),
        28 to Pair("ಮಗು ತಲೆಕೆಳಗಾಗಿ ತಿರುಗಲು ಆರಂಭಿಸಿದೆ", "Baby is starting to turn head-down"),
        32 to Pair("ಮಗು ಈಗ 1.8 ಕೆಜಿ ತೂಕ ಹೊಂದಿದೆ", "Baby now weighs about 1.8 kg"),
        36 to Pair("ಮಗು ಹೆರಿಗೆಗೆ ಸಿದ್ಧವಾಗುತ್ತಿದೆ", "Baby is getting ready for birth"),
        40 to Pair("ಮಗು ಹೊರ ಬರಲು ಸಿದ್ಧ!", "Baby is ready to come out!")
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupWeekInfo()
        setupObservers()
        setupClickListeners()
        setupWeeklyChart()
    }

    private fun setupWeekInfo() {
        // In a real app, this would come from user's profile / preferences
        val currentWeek = 28
        binding.tvWeekNumber.text = currentWeek.toString()

        // Show matching growth message
        val closestWeek = weeklyGrowthMessages.keys.filter { it <= currentWeek }.maxOrNull() ?: 28
        val message = weeklyGrowthMessages[closestWeek]
        binding.tvBabyGrowthKannada.text = message?.first ?: ""
        binding.tvBabyGrowthEnglish.text = message?.second ?: ""
    }

    private fun setupObservers() {
        // Observe today's kick count → update home screen card
        kickViewModel.todayKickCount.observe(viewLifecycleOwner) { count ->
            binding.tvHomeKickCount.text = count.toString()
            // Update status pill
            if (count >= 10) {
                binding.tvKickStatusPill.text = "Normal"
                binding.tvKickStatusPill.setBackgroundResource(R.drawable.bg_pill_green)
                binding.tvKickStatusPill.setTextColor(
                    requireContext().getColor(R.color.accent_green)
                )
            } else {
                binding.tvKickStatusPill.text = "Keep counting"
                binding.tvKickStatusPill.setBackgroundResource(R.drawable.bg_pill_orange)
                binding.tvKickStatusPill.setTextColor(
                    requireContext().getColor(R.color.accent_orange)
                )
            }
        }

        // Observe nutrition checked count → update home screen card
        nutritionViewModel.checkedCount.observe(viewLifecycleOwner) { count ->
            binding.tvNutritionCount.text = "$count/7"
            if (count >= 7) {
                binding.tvNutritionStatusPill.text = "Complete ✓"
                binding.tvNutritionStatusPill.setBackgroundResource(R.drawable.bg_pill_green)
                binding.tvNutritionStatusPill.setTextColor(
                    requireContext().getColor(R.color.accent_green)
                )
            } else {
                binding.tvNutritionStatusPill.text = "Incomplete"
                binding.tvNutritionStatusPill.setBackgroundResource(R.drawable.bg_pill_orange)
                binding.tvNutritionStatusPill.setTextColor(
                    requireContext().getColor(R.color.accent_orange)
                )
            }
        }

        // Observe weekly kicks for the bar chart
        kickViewModel.weeklySummary.observe(viewLifecycleOwner) { summary ->
            updateWeeklyChart(summary.map { it.count.toFloat() })
        }
    }

    private fun setupClickListeners() {
        // Kick card → go to Kick screen
        binding.cardKicks.setOnClickListener {
            findNavController().navigate(R.id.kickFragment)
        }

        // Nutrition card → go to Nutrition screen
        binding.cardNutritionSummary.setOnClickListener {
            findNavController().navigate(R.id.nutritionFragment)
        }

        // Danger sign CTA → go to Alerts screen
        binding.cardDangerCta.setOnClickListener {
            findNavController().navigate(R.id.alertsFragment)
        }
    }

    private fun setupWeeklyChart() {
        val chart = binding.chartWeeklyKicks
        chart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setDrawGridBackground(false)
            setDrawBarShadow(false)
            setScaleEnabled(false)
            setPinchZoom(false)
            axisRight.isEnabled = false
            axisLeft.apply {
                setDrawGridLines(false)
                textColor = Color.parseColor("#888888")
                textSize = 10f
                granularity = 1f
            }
            xAxis.apply {
                setDrawGridLines(false)
                textColor = Color.parseColor("#888888")
                textSize = 10f
                valueFormatter = IndexAxisValueFormatter(
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Today")
                )
                position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
            }
            setNoDataText("No kick data yet")
        }
    }

    private fun updateWeeklyChart(counts: List<Float>) {
        val entries = counts.reversed().mapIndexed { index, count ->
            BarEntry(index.toFloat(), count)
        }

        val dataSet = BarDataSet(entries, "Kicks").apply {
            // Last bar (today) is darker red, others are light red
            colors = entries.mapIndexed { index, _ ->
                if (index == entries.size - 1) Color.parseColor("#C0392B")
                else Color.parseColor("#FDE8E8")
            }
            setDrawValues(false)
        }

        binding.chartWeeklyKicks.apply {
            data = BarData(dataSet).apply { barWidth = 0.6f }
            invalidate()  // Refresh the chart
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null   // Avoid memory leaks
    }
}
