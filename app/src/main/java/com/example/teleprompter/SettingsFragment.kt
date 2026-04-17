package com.example.teleprompter

import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment

class SettingsFragment : Fragment() {

    private val PREFS_NAME = "teleprompter_prefs"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireContext().getSharedPreferences(PREFS_NAME, 0)

        val seekSpeed = view.findViewById<SeekBar>(R.id.seekBarSpeed)
        val seekFont = view.findViewById<SeekBar>(R.id.seekBarFontSize)
        val seekAlpha = view.findViewById<SeekBar>(R.id.seekBarAlpha)

        val seekCountdown = view.findViewById<SeekBar>(R.id.seekBarCountdown)
        val tvCountdownValue = view.findViewById<TextView>(R.id.tvCountdownValue)

        val switchHighlight = view.findViewById<com.google.android.material.switchmaterial.SwitchMaterial>(R.id.switchHighlight)
        switchHighlight.isChecked = prefs.getBoolean("highlight", true)
        switchHighlight.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("highlight", isChecked).apply()
        }

        seekCountdown.progress = prefs.getInt("countdown", 3)
        tvCountdownValue.text = "${seekCountdown.progress}s"

        seekCountdown.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, f: Boolean) {
                val v = if (p == 0) 0 else p
                tvCountdownValue.text = "${v}s"
                prefs.edit().putInt("countdown", v).apply()
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })

        val tvSpeed = view.findViewById<TextView>(R.id.tvSpeedValue)
        val tvFont = view.findViewById<TextView>(R.id.tvFontValue)
        val tvAlpha = view.findViewById<TextView>(R.id.tvAlphaValue)

        seekSpeed.progress = prefs.getInt("speed", 3)
        seekFont.progress = prefs.getInt("font", 20)
        seekAlpha.progress = prefs.getInt("alpha", 180)

        tvSpeed.text = seekSpeed.progress.toString()
        tvFont.text = "${seekFont.progress + 10}sp"
        tvAlpha.text = "${((seekAlpha.progress / 255f) * 100).toInt()}%"

        seekSpeed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, f: Boolean) {
                val v = if (p == 0) 1 else p
                tvSpeed.text = v.toString()
                prefs.edit().putInt("speed", v).apply()
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })

        seekFont.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, f: Boolean) {
                tvFont.text = "${p + 10}sp"
                prefs.edit().putInt("font", p).apply()
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })

        seekAlpha.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, f: Boolean) {
                tvAlpha.text = "${((p / 255f) * 100).toInt()}%"
                prefs.edit().putInt("alpha", p).apply()
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })

        // Text color buttons
        val colors = listOf(
            view.findViewById<Button>(R.id.btnColorWhite),
            view.findViewById<Button>(R.id.btnColorCyan),
            view.findViewById<Button>(R.id.btnColorYellow),
            view.findViewById<Button>(R.id.btnColorGreen)
        )
        val colorValues = listOf("#FFFFFF", "#00E5FF", "#FFD600", "#00E676")

// Set background & teks tiap tombol via code agar tidak di-override theme
        colorValues.forEachIndexed { index, hex ->
            val color = android.graphics.Color.parseColor(hex)
            colors[index].backgroundTintList = android.content.res.ColorStateList.valueOf(color)
            colors[index].setTextColor(android.graphics.Color.BLACK)
            colors[index].text = "Aa"
        }

// Highlight aktif
        val savedColor = prefs.getString("text_color", "#FFFFFF") ?: "#FFFFFF"
        val activeIndex = colorValues.indexOf(savedColor).takeIf { it >= 0 } ?: 0
        colors.forEachIndexed { index, button ->
            button.alpha = if (index == activeIndex) 1f else 0.45f
        }

// Click listener
        colors.forEachIndexed { index, button ->
            button.setOnClickListener {
                prefs.edit().putString("text_color", colorValues[index]).apply()
                colors.forEach { it.alpha = 0.45f }
                button.alpha = 1f
                Toast.makeText(context, "Warna teks diubah!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}