package com.example.teleprompter

import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment

class SavedFragment : Fragment() {

    private val PREFS_NAME = "teleprompter_prefs"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_saved, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireContext().getSharedPreferences(PREFS_NAME, 0)
        val container = view.findViewById<LinearLayout>(R.id.savedContainer)
        val btnSaveNew = view.findViewById<Button>(R.id.btnSaveNew)

        loadSavedScripts(container, prefs)

        btnSaveNew.setOnClickListener {
            val current = prefs.getString("script", "") ?: ""
            if (current.isBlank()) {
                Toast.makeText(context, "Tidak ada script untuk disimpan!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val timestamp = System.currentTimeMillis()
            val key = "saved_$timestamp"
            val title = "Script ${java.text.SimpleDateFormat("dd MMM HH:mm", java.util.Locale.getDefault()).format(java.util.Date(timestamp))}"
            prefs.edit()
                .putString(key, current)
                .putString("${key}_title", title)
                .apply()
            loadSavedScripts(container, prefs)
            Toast.makeText(context, "Script disimpan!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadSavedScripts(container: LinearLayout, prefs: android.content.SharedPreferences) {
        container.removeAllViews()
        val allKeys = prefs.all.keys.filter { it.startsWith("saved_") && !it.endsWith("_title") }

        if (allKeys.isEmpty()) {
            val emptyView = TextView(context).apply {
                text = "Belum ada script tersimpan.\nTulis script lalu tap 'Simpan Baru'."
                textSize = 14f
                setTextColor(0xFF3A4A6A.toInt())
                setPadding(0, 60, 0, 0)
                gravity = android.view.Gravity.CENTER
            }
            container.addView(emptyView)
            return
        }

        allKeys.sortedDescending().forEach { key ->
            val script = prefs.getString(key, "") ?: return@forEach
            val title = prefs.getString("${key}_title", "Script") ?: "Script"
            val preview = if (script.length > 80) script.take(80) + "..." else script

            val inflater = LayoutInflater.from(context)
            val itemView = inflater.inflate(R.layout.item_saved_script, container, false)

            itemView.findViewById<TextView>(R.id.tvScriptTitle).text = title
            itemView.findViewById<TextView>(R.id.tvScriptPreview).text = preview

            itemView.findViewById<Button>(R.id.btnLoad).setOnClickListener {
                prefs.edit().putString("script", script).apply()
                Toast.makeText(context, "Script dimuat!", Toast.LENGTH_SHORT).show()
                (activity as MainActivity).supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, ScriptFragment())
                    .commit()
                (activity as MainActivity).findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
                    .selectedItemId = R.id.nav_script
            }

            itemView.findViewById<Button>(R.id.btnDelete).setOnClickListener {
                prefs.edit().remove(key).remove("${key}_title").apply()
                loadSavedScripts(container, prefs)
                Toast.makeText(context, "Script dihapus", Toast.LENGTH_SHORT).show()
            }

            container.addView(itemView)
        }
    }
}