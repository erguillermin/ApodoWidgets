package com.blackbearblan.widgets

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("apodo_prefs", MODE_PRIVATE)
        val accentGroup = findViewById<RadioGroup>(R.id.accentGroup)
        val tvRole = findViewById<TextView>(R.id.tvPreviewRole)
        val tvLink = findViewById<TextView>(R.id.tvPreviewLink)
        val btnSave = findViewById<Button>(R.id.btnSave)

        fun applyAccent(accentKey: String) {
            val colorRes = when (accentKey) {
                "violet" -> R.color.accent_violet
                "sage" -> R.color.accent_sage
                "ice" -> R.color.accent_ice
                else -> R.color.accent_amber
            }
            tvRole.setTextColor(ContextCompat.getColor(this, colorRes))
        }

        val savedAccent = prefs.getString("accent", "amber") ?: "amber"
        when (savedAccent) {
            "violet" -> accentGroup.check(R.id.rbViolet)
            "sage" -> accentGroup.check(R.id.rbSage)
            "ice" -> accentGroup.check(R.id.rbIce)
            else -> accentGroup.check(R.id.rbAmber)
        }
        applyAccent(savedAccent)

        accentGroup.setOnCheckedChangeListener { _, checkedId ->
            val selected = when (checkedId) {
                R.id.rbViolet -> "violet"
                R.id.rbSage -> "sage"
                R.id.rbIce -> "ice"
                else -> "amber"
            }
            applyAccent(selected)
        }

        tvLink.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://x.com/Blackbearblan")))
        }

        btnSave.setOnClickListener {
            val selected = when (accentGroup.checkedRadioButtonId) {
                R.id.rbViolet -> "violet"
                R.id.rbSage -> "sage"
                R.id.rbIce -> "ice"
                else -> "amber"
            }
            prefs.edit().putString("accent", selected).apply()
            applyAccent(selected)
            Toast.makeText(this, "Ajustes guardados", Toast.LENGTH_SHORT).show()
        }
    }
}
