package com.example.teleprompter

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment

class ScriptFragment : Fragment() {

    private val PREFS_NAME = "teleprompter_prefs"
    private lateinit var etScript: EditText

    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                readTextFromUri(uri)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_script, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etScript = view.findViewById(R.id.etScript)
        val tvCharCount = view.findViewById<TextView>(R.id.tvCharCount)
        val tvWordCount = view.findViewById<TextView>(R.id.tvWordCount)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnStart = view.findViewById<Button>(R.id.btnStart)
        val btnLoadFile = view.findViewById<Button>(R.id.btnLoadFile)

        val prefs = requireContext().getSharedPreferences(PREFS_NAME, 0)

        val savedScript = prefs.getString("script", "") ?: ""
        etScript.setText(savedScript)

        etScript.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val text = s?.toString() ?: ""
                tvCharCount.text = "${text.length} karakter"
                val words = if (text.isBlank()) 0 else text.trim().split("\\s+".toRegex()).size
                tvWordCount.text = "$words kata"
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Update counter manual setelah TextWatcher terpasang
        val words = if (savedScript.isBlank()) 0 else savedScript.trim().split("\\s+".toRegex()).size
        tvWordCount.text = "$words kata"
        tvCharCount.text = "${savedScript.length} karakter"

        btnSave.setOnClickListener {
            val script = etScript.text.toString()
            if (script.isBlank()) {
                Toast.makeText(context, "Script tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Simpan ke current script (untuk load saat buka app)
            saveScript(script)

            // Simpan ke koleksi tersimpan
            val prefs = requireContext().getSharedPreferences(PREFS_NAME, 0)
            val timestamp = System.currentTimeMillis()
            val key = "saved_$timestamp"
            val title = "Script ${java.text.SimpleDateFormat("dd MMM HH:mm", java.util.Locale.getDefault()).format(java.util.Date(timestamp))}"
            prefs.edit()
                .putString(key, script)
                .putString("${key}_title", title)
                .apply()

            Toast.makeText(context, "Script tersimpan ke koleksi!", Toast.LENGTH_SHORT).show()
        }

        btnLoadFile.setOnClickListener {
            openFilePicker()
        }

        btnStart.setOnClickListener {
            val script = etScript.text.toString()
            if (script.isBlank()) {
                Toast.makeText(context, "Script tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            saveScript(script)
            val speed = prefs.getInt("speed", 3)
            val font = prefs.getInt("font", 20) + 10
            val alpha = prefs.getInt("alpha", 180)
            val countdown = prefs.getInt("countdown", 3)
            val highlight = prefs.getBoolean("highlight", true)
            val textColor = prefs.getString("text_color", "#FFFFFF") ?: "#FFFFFF"
            (activity as MainActivity).checkOverlayAndStart(script, speed, font, alpha, textColor, countdown, highlight)

        }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "text/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        filePickerLauncher.launch(Intent.createChooser(intent, "Pilih file .txt"))
    }

    private fun readTextFromUri(uri: Uri) {
        try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val content = inputStream?.bufferedReader()?.use { it.readText() } ?: ""
            inputStream?.close()

            if (content.isBlank()) {
                Toast.makeText(context, "File kosong!", Toast.LENGTH_SHORT).show()
                return
            }

            etScript.setText(content)
            saveScript(content)
            Toast.makeText(context, "File berhasil dimuat! (${content.length} karakter)", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            Toast.makeText(context, "Gagal membaca file: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun saveScript(script: String) {
        requireContext().getSharedPreferences(PREFS_NAME, 0).edit()
            .putString("script", script)
            .apply()
    }
}