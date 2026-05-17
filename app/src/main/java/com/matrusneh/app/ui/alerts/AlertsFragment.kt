package com.matrusneh.app.ui.alerts

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.matrusneh.app.R
import com.matrusneh.app.databinding.FragmentAlertsBinding

class AlertsFragment : Fragment() {

    private var _binding: FragmentAlertsBinding? = null
    private val binding get() = _binding!!

    // Complete list of danger signs with Kannada translations
    private val symptoms = listOf(
        Symptom(
            english  = "Severe headache / Blurred vision",
            kannada  = "ತೀವ್ರ ತಲೆನೋವು / ಮಬ್ಬು ದೃಷ್ಟಿ",
            level    = DangerLevel.HIGH
        ),
        Symptom(
            english  = "Heavy bleeding / Discharge",
            kannada  = "ಹೆಚ್ಚಿನ ರಕ್ತಸ್ರಾವ / ಸ್ರಾವ",
            level    = DangerLevel.HIGH
        ),
        Symptom(
            english  = "High swelling in face or hands",
            kannada  = "ಮುಖ / ಕೈಗಳಲ್ಲಿ ಊತ",
            level    = DangerLevel.HIGH
        ),
        Symptom(
            english  = "No fetal movement for 12 hours",
            kannada  = "12 ಗಂಟೆ ಮಗು ಅಲುಗಾಡಿಲ್ಲ",
            level    = DangerLevel.HIGH
        ),
        Symptom(
            english  = "Fever above 38°C",
            kannada  = "38°C ಮೇಲಿನ ಜ್ವರ",
            level    = DangerLevel.MEDIUM
        ),
        Symptom(
            english  = "Difficulty breathing / Chest pain",
            kannada  = "ಉಸಿರಾಟ ತೊಂದರೆ / ಎದೆ ನೋವು",
            level    = DangerLevel.MEDIUM
        ),
        Symptom(
            english  = "Burning during urination",
            kannada  = "ಮೂತ್ರ ವಿಸರ್ಜನೆ ಸಮಯದಲ್ಲಿ ಉರಿ",
            level    = DangerLevel.MEDIUM
        ),
        Symptom(
            english  = "Mild nausea / Morning sickness",
            kannada  = "ತಿಳಿ ವಾಕರಿಕೆ / ಬೆಳಿಗ್ಗೆ ಅನಾರೋಗ್ಯ",
            level    = DangerLevel.LOW
        ),
        Symptom(
            english  = "Back pain / Leg cramps",
            kannada  = "ಬೆನ್ನು ನೋವು / ಕಾಲು ಸೆಳೆತ",
            level    = DangerLevel.LOW
        ),
        Symptom(
            english  = "Heartburn / Indigestion",
            kannada  = "ಎದೆ ಉರಿ / ಅಜೀರ್ಣ",
            level    = DangerLevel.LOW
        )
    )

    // Phone numbers — in a real app these come from user's saved contacts
    private val ashaPhone = "9845000000"
    private val phcPhone  = "08022000000"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlertsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSymptomList()
        setupEmergencyContacts()
    }

    private fun setupSymptomList() {
        val adapter = SymptomAdapter(symptoms) { symptom ->
            handleSymptomTap(symptom)
        }

        binding.rvSymptoms.apply {
            this.adapter = adapter
            layoutManager = LinearLayoutManager(requireContext())
            isNestedScrollingEnabled = false
        }
    }

    /**
     * Called when user taps a symptom.
     * Shows the appropriate alert banner AND/OR dialog based on danger level.
     */
    private fun handleSymptomTap(symptom: Symptom) {
        when (symptom.level) {
            DangerLevel.HIGH -> showHighDangerAlert(symptom)
            DangerLevel.MEDIUM -> showMediumAlert(symptom)
            DangerLevel.LOW -> showLowAlert(symptom)
        }
    }

    private fun showHighDangerAlert(symptom: Symptom) {
        // 1. Show in-screen red banner
        binding.layoutAlertResponse.visibility = View.VISIBLE
        binding.llAlertBanner.setBackgroundColor(Color.parseColor("#C0392B"))
        binding.tvAlertTitle.text = "⚠ Seek Help Immediately!"
        binding.tvAlertMessage.text =
            "You selected: ${symptom.english}\n\n" +
            "This is a danger sign. Go to the nearest hospital NOW.\n" +
            "Call your ASHA worker immediately.\n\n" +
            "ತಕ್ಷಣ ಆಸ್ಪತ್ರೆಗೆ ಹೋಗಿ!"
        binding.btnCallAsha.visibility = View.VISIBLE
        binding.btnCallAsha.setOnClickListener { makeCall(ashaPhone) }

        // Scroll to show the banner
        binding.layoutAlertResponse.post {
            binding.layoutAlertResponse.requestFocus()
        }

        // 2. Also show a blocking AlertDialog for emphasis
        AlertDialog.Builder(requireContext())
            .setTitle("⚠ DANGER SIGN DETECTED")
            .setMessage(
                "${symptom.english}\n\n" +
                "This requires IMMEDIATE medical attention.\n\n" +
                "• Go to the nearest PHC or hospital NOW\n" +
                "• Call your ASHA worker\n" +
                "• Do NOT wait or delay\n\n" +
                "ತಕ್ಷಣ ಆಸ್ಪತ್ರೆಗೆ ಹೋಗಿ!"
            )
            .setPositiveButton("📞 Call ASHA Worker") { _, _ ->
                makeCall(ashaPhone)
            }
            .setNeutralButton("Go to Hospital") { _, _ ->
                makeCall(phcPhone)
            }
            .setNegativeButton("Close", null)
            .setCancelable(false)   // Can't accidentally dismiss
            .show()
            .apply {
                // Style the positive button to stand out
                getButton(AlertDialog.BUTTON_POSITIVE)?.apply {
                    setTextColor(Color.parseColor("#C0392B"))
                }
            }
    }

    private fun showMediumAlert(symptom: Symptom) {
        binding.layoutAlertResponse.visibility = View.VISIBLE
        binding.llAlertBanner.setBackgroundColor(Color.parseColor("#E67E22"))
        binding.tvAlertTitle.text = "⚡ See a Doctor Today"
        binding.tvAlertMessage.text =
            "You selected: ${symptom.english}\n\n" +
            "This symptom needs medical attention within 24 hours.\n" +
            "Contact your ASHA worker or visit the PHC."
        binding.btnCallAsha.visibility = View.VISIBLE
        binding.btnCallAsha.setOnClickListener { makeCall(ashaPhone) }

        AlertDialog.Builder(requireContext())
            .setTitle("Medical Attention Needed")
            .setMessage(
                "${symptom.english}\n\n" +
                "Please visit the PHC or contact your ASHA worker today.\n\n" +
                "ಇಂದು ಆಸ್ಪತ್ರೆಗೆ ಭೇಟಿ ನೀಡಿ."
            )
            .setPositiveButton("Call ASHA Worker") { _, _ -> makeCall(ashaPhone) }
            .setNegativeButton("OK", null)
            .show()
    }

    private fun showLowAlert(symptom: Symptom) {
        binding.layoutAlertResponse.visibility = View.VISIBLE
        binding.llAlertBanner.setBackgroundColor(Color.parseColor("#27AE60"))
        binding.tvAlertTitle.text = "✓ Common in Pregnancy"
        binding.tvAlertMessage.text =
            "You selected: ${symptom.english}\n\n" +
            "This is normal during pregnancy. Rest well, eat small meals, " +
            "and mention it at your next check-up if it continues."
        binding.btnCallAsha.visibility = View.GONE

        AlertDialog.Builder(requireContext())
            .setTitle("Normal Pregnancy Symptom")
            .setMessage(
                "${symptom.english} is common in pregnancy.\n\n" +
                "• Rest well and stay hydrated\n" +
                "• Eat small frequent meals\n" +
                "• Mention it at your next check-up\n\n" +
                "ಇದು ಗರ್ಭಾವಸ್ಥೆಯಲ್ಲಿ ಸಾಮಾನ್ಯ."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun setupEmergencyContacts() {
        binding.llCallAsha.setOnClickListener {
            confirmAndCall("ASHA Worker", ashaPhone)
        }

        binding.llCallPhc.setOnClickListener {
            confirmAndCall("PHC Hospital", phcPhone)
        }
    }

    /**
     * Shows a confirmation dialog before initiating a call.
     * This is good UX — accidental taps won't dial.
     */
    private fun confirmAndCall(name: String, phone: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Call $name?")
            .setMessage("This will call $phone")
            .setPositiveButton("Call") { _, _ -> makeCall(phone) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Opens the phone dialer with the given number.
     * Uses ACTION_DIAL (not ACTION_CALL) — safer, no permission needed.
     */
    private fun makeCall(phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
