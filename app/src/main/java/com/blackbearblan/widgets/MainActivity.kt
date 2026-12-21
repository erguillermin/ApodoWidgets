package com.blackbearblan.widgets

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class MainActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("apodo_widgets_prefs", Context.MODE_PRIVATE) }

    private fun makeBoxDrawable(
        fillColor: Int,
        radiusPx: Float,
        strokeColor: Int,
        strokePx: Int
    ): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        setColor(fillColor)
        cornerRadius = radiusPx
        setStroke(strokePx, strokeColor)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val cardPreview = findViewById<LinearLayout>(R.id.cardPreview)
        val boxSliders = findViewById<LinearLayout>(R.id.boxSliders)
        val boxSwitches = findViewById<LinearLayout>(R.id.boxSwitches)
        val dockBar = findViewById<LinearLayout>(R.id.dockBar)
        val tvRole = findViewById<TextView>(R.id.tvRole)
        val tvHandle = findViewById<TextView>(R.id.tvHandle)
        val tvLocation = findViewById<TextView>(R.id.tvLocation)
        val tvRadiusLabel = findViewById<TextView>(R.id.tvRadiusLabel)
        val tvAlphaLabel = findViewById<TextView>(R.id.tvAlphaLabel)
        val radioGroup = findViewById<RadioGroup>(R.id.radioGroupAccent)
        val sliderRadius = findViewById<SeekBar>(R.id.sliderRadius)
        val sliderAlpha = findViewById<SeekBar>(R.id.sliderAlpha)
        val switchLocation = findViewById<SwitchCompat>(R.id.switchShowLocation)
        val switchGlass = findViewById<SwitchCompat>(R.id.switchGlassBorder)
        val btnCopy = findViewById<Button>(R.id.btnActionQuick)
        val btnReset = findViewById<Button>(R.id.btnDockReset)
        val btnSave = findViewById<Button>(R.id.btnDockSave)

        var currentAccent = prefs.getString("accent", "amber") ?: "amber"
        val savedRadius = prefs.getInt("radius", 28)
        val savedAlpha = prefs.getInt("alpha", 82)
        val showLoc = prefs.getBoolean("show_loc", true)
        val glassBorder = prefs.getBoolean("glass_border", true)

        sliderRadius.progress = (savedRadius - 12).coerceIn(0, 28)
        sliderAlpha.progress = (savedAlpha - 40).coerceIn(0, 60)
        switchLocation.isChecked = showLoc
        switchGlass.isChecked = glassBorder

        when (currentAccent) {
            "violet" -> radioGroup.check(R.id.chipViolet)
            "sage" -> radioGroup.check(R.id.chipSage)
            "ice" -> radioGroup.check(R.id.chipIce)
            else -> radioGroup.check(R.id.chipAmber)
        }

        fun applyVisuals() {
            val accentColor = when (currentAccent) {
                "violet" -> Color.parseColor("#A78BFA")
                "sage" -> Color.parseColor("#6EE7B7")
                "ice" -> Color.parseColor("#7DD3FC")
                else -> Color.parseColor("#F59E0B")
            }

            val density = resources.displayMetrics.density
            val radiusDp = sliderRadius.progress + 12
            val radiusPx = radiusDp * density
            val alphaPercent = sliderAlpha.progress + 40
            val alphaInt = ((alphaPercent / 100f) * 255).toInt().coerceIn(80, 255)
            val strokePx = if (switchGlass.isChecked) (1.5f * density).toInt().coerceAtLeast(1) else 0
            val strokeColor = if (switchGlass.isChecked) Color.argb(110, 255, 255, 255) else Color.TRANSPARENT

            tvRole.setTextColor(accentColor)
            cardPreview.background = makeBoxDrawable(Color.parseColor("#141821"), radiusPx, strokeColor, strokePx)
            boxSliders.background = makeBoxDrawable(Color.parseColor("#111620"), 24f * density, strokeColor, strokePx)
            boxSwitches.background = makeBoxDrawable(Color.parseColor("#111620"), 24f * density, strokeColor, strokePx)
            dockBar.background = makeBoxDrawable(Color.argb(alphaInt, 22, 27, 38), 34f * density, strokeColor, strokePx)

            tvRadiusLabel.text = "Redondeo de cápsula: ${radiusDp}dp"
            tvAlphaLabel.text = "Opacidad del dock: ${alphaPercent}%"

            val locVisibility = if (switchLocation.isChecked) TextView.VISIBLE else TextView.GONE
            tvLocation.visibility = locVisibility
            tvHandle.visibility = locVisibility

            btnSave.setBackgroundColor(accentColor)
            btnSave.setTextColor(Color.parseColor("#06070A"))
        }

        applyVisuals()

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            currentAccent = when (checkedId) {
                R.id.chipViolet -> "violet"
                R.id.chipSage -> "sage"
                R.id.chipIce -> "ice"
                else -> "amber"
            }
            applyVisuals()
        }

        val seekListener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                applyVisuals()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }

        sliderRadius.setOnSeekBarChangeListener(seekListener)
        sliderAlpha.setOnSeekBarChangeListener(seekListener)
        switchLocation.setOnCheckedChangeListener { _, _ -> applyVisuals() }
        switchGlass.setOnCheckedChangeListener { _, _ -> applyVisuals() }

        btnCopy.setOnClickListener {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("X", "https://x.com/Blackbearblan"))
            Toast.makeText(this, "Enlace copiado", Toast.LENGTH_SHORT).show()
        }

        btnReset.setOnClickListener {
            currentAccent = "amber"
            radioGroup.check(R.id.chipAmber)
            sliderRadius.progress = 16
            sliderAlpha.progress = 42
            switchLocation.isChecked = true
            switchGlass.isChecked = true
            applyVisuals()
        }

        btnSave.setOnClickListener {
            prefs.edit()
                .putString("accent", currentAccent)
                .putInt("radius", sliderRadius.progress + 12)
                .putInt("alpha", sliderAlpha.progress + 40)
                .putBoolean("show_loc", switchLocation.isChecked)
                .putBoolean("glass_border", switchGlass.isChecked)
                .apply()
            Toast.makeText(this, "Guardado y aplicado", Toast.LENGTH_SHORT).show()
        }
    }
}
