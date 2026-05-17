package com.matrusneh.app.ui.kick

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.matrusneh.app.R
import com.matrusneh.app.databinding.FragmentKickBinding
import com.matrusneh.app.viewmodel.KickViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KickFragment : Fragment() {

    private var _binding: FragmentKickBinding? = null
    private val binding get() = _binding!!

    private val viewModel: KickViewModel by activityViewModels()
    private lateinit var kickLogAdapter: KickLogAdapter

    // Timer for elapsed session time
    private val handler = Handler(Looper.getMainLooper())
    private var sessionStartTime = 0L
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

    // Timer runnable — updates every second
    private val timerRunnable = object : Runnable {
        override fun run() {
            if (sessionStartTime > 0) {
                val elapsed = System.currentTimeMillis() - sessionStartTime
                val seconds = (elapsed / 1000) % 60
                val minutes = (elapsed / 60000) % 60
                val hours = elapsed / 3600000
                binding.tvElapsedTime.text =
                    String.format("%02d:%02d:%02d elapsed", hours, minutes, seconds)
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKickBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupKickButton()
        setupResetButton()
        setupChart()
        observeViewModel()
        startTimer()
    }

    private fun setupRecyclerView() {
        kickLogAdapter = KickLogAdapter()
        binding.rvKickLog.apply {
            adapter = kickLogAdapter
            layoutManager = LinearLayoutManager(requireContext())
            isNestedScrollingEnabled = false
        }
    }

    private fun setupKickButton() {
        binding.btnKick.setOnClickListener {
            val wasLogged = viewModel.onKickButtonPressed()

            if (wasLogged) {
                // Start session timer on first kick
                if (sessionStartTime == 0L) {
                    sessionStartTime = System.currentTimeMillis()
                    binding.tvSessionTime.text =
                        "Session started: ${timeFormat.format(Date(sessionStartTime))}"
                }

                // Update last kick time label
                binding.tvLastKickTime.text =
                    "Last kick: ${timeFormat.format(Date())}"

                // Animate the button — scale down then back up
                animateKickButton()

                // Vibrate for haptic feedback
                vibrateDevice()

            } else {
                // Debounced — show subtle feedback
                binding.btnKick.animate()
                    .scaleX(0.97f).scaleY(0.97f).setDuration(80)
                    .withEndAction {
                        binding.btnKick.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
                    }.start()
            }
        }
    }

    private fun animateKickButton() {
        binding.btnKick.animate()
            .scaleX(0.88f)
            .scaleY(0.88f)
            .setDuration(120)
            .withEndAction {
                binding.btnKick.animate()
                    .scaleX(1.05f)
                    .scaleY(1.05f)
                    .setDuration(100)
                    .withEndAction {
                        binding.btnKick.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(80)
                            .start()
                    }.start()
            }.start()
    }

    @Suppress("DEPRECATION")
    private fun vibrateDevice() {
        try {
            val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vibratorManager = requireContext()
                    .getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE)
                        as android.os.VibratorManager
                vibratorManager.defaultVibrator
            } else {
                requireContext().getSystemService(android.content.Context.VIBRATOR_SERVICE)
                        as android.os.Vibrator
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    android.os.VibrationEffect.createOneShot(
                        80, android.os.VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )
            } else {
                vibrator.vibrate(80)
            }
        } catch (e: Exception) {
            // Vibration is a nice-to-have; don't crash if it fails
        }
    }

    private fun setupResetButton() {
        binding.tvReset.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Reset Session?")
                .setMessage("This will clear all kick records for today. Are you sure?")
                .setPositiveButton("Reset") { _, _ ->
                    viewModel.resetTodayKicks()
                    sessionStartTime = 0L
                    binding.tvSessionTime.text = "Session started: --:-- --"
                    binding.tvLastKickTime.text = "Last kick: --"
                    binding.tvElapsedTime.text = "00:00:00 elapsed"
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun setupChart() {
        binding.barChart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setDrawGridBackground(false)
            setScaleEnabled(false)
            setPinchZoom(false)
            setNoDataText("Start logging kicks to see your weekly chart!")

            axisRight.isEnabled = false
            axisLeft.apply {
                setDrawGridLines(false)
                textColor = Color.parseColor("#888888")
                textSize = 10f
                granularity = 1f
                axisMinimum = 0f
            }
            xAxis.apply {
                setDrawGridLines(false)
                textColor = Color.parseColor("#888888")
                textSize = 9f
                position = XAxis.XAxisPosition.BOTTOM
                valueFormatter = IndexAxisValueFormatter(
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Today")
                )
                granularity = 1f
            }
        }
    }

    private fun observeViewModel() {
        // Observe kick count — update big number display + status pill
        viewModel.todayKickCount.observe(viewLifecycleOwner) { count ->
            binding.tvKickCount.text = count.toString()

            // Show/hide the "no kicks" empty state
            binding.tvNoKicks.visibility = if (count == 0) View.VISIBLE else View.GONE
            binding.rvKickLog.visibility = if (count == 0) View.GONE else View.VISIBLE

            // Update status pill
            when {
                count >= 10 -> {
                    binding.tvStatusPill.text = "✓ Normal range (≥10 in 2 hrs)"
                    binding.tvStatusPill.setBackgroundResource(R.drawable.bg_pill_green)
                    binding.tvStatusPill.setTextColor(
                        requireContext().getColor(R.color.accent_green)
                    )
                }
                count in 5..9 -> {
                    binding.tvStatusPill.text = "Keep counting… ($count/10)"
                    binding.tvStatusPill.setBackgroundResource(R.drawable.bg_pill_orange)
                    binding.tvStatusPill.setTextColor(
                        requireContext().getColor(R.color.accent_orange)
                    )
                }
                else -> {
                    binding.tvStatusPill.text = "Tap when baby moves"
                    binding.tvStatusPill.setBackgroundResource(R.drawable.bg_pill_blue)
                    binding.tvStatusPill.setTextColor(
                        requireContext().getColor(R.color.accent_blue)
                    )
                }
            }
        }

        // Observe kick list → feed into RecyclerView adapter
        viewModel.todayKicks.observe(viewLifecycleOwner) { kicks ->
            kickLogAdapter.submitList(kicks)
        }

        // Observe weekly summary → update bar chart
        viewModel.weeklySummary.observe(viewLifecycleOwner) { summaries ->
            updateBarChart(summaries.map { it.count })
        }
    }

    private fun updateBarChart(counts: List<Int>) {
        // Pad or trim to exactly 7 entries
        val paddedCounts = MutableList(7) { 0 }
        counts.reversed().forEachIndexed { index, count ->
            if (index < 7) paddedCounts[index] = count
        }

        val entries = paddedCounts.mapIndexed { index, count ->
            BarEntry(index.toFloat(), count.toFloat())
        }

        val dataSet = BarDataSet(entries, "Kicks per day").apply {
            // Today (last entry) is full red; others are light pink
            setColors(
                *entries.mapIndexed { index, _ ->
                    if (index == 6) Color.parseColor("#C0392B")
                    else Color.parseColor("#FDE8E8")
                }.toIntArray()
            )
            setDrawValues(true)
            valueTextColor = Color.parseColor("#888888")
            valueTextSize = 9f
        }

        binding.barChart.apply {
            data = BarData(dataSet).apply { barWidth = 0.6f }
            animateY(500)
            invalidate()
        }
    }

    private fun startTimer() {
        handler.post(timerRunnable)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(timerRunnable)  // Stop timer to avoid leaks
        _binding = null
    }
}
