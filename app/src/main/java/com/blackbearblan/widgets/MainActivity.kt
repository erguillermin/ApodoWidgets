package com.blackbearblan.widgets

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat

class MainActivity : AppCompatActivity() {

    private var themeMode = 0 // 0 = Negro, 1 = Blanco, 2 = Sistema

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val root = findViewById<FrameLayout>(R.id.rootContainer)
        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        val tvRole = findViewById<TextView>(R.id.tvRole)
        val tvLocation = findViewById<TextView>(R.id.tvLocation)
        val tvRadiusLabel = findViewById<TextView>(R.id.tvRadiusLabel)
        val tvAlphaLabel = findViewById<TextView>(R.id.tvAlphaLabel)

        fun applyTheme() {
            when (themeMode) {
                0 -> {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                    root?.setBackgroundColor(Color.parseColor("#06070A"))
                    tvTitle?.setTextColor(Color.WHITE)
                    tvRole?.setTextColor(Color.parseColor("#B8C2D4"))
                }
                1 -> {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                    root?.setBackgroundColor(Color.parseColor("#F8FAFC"))
                    tvTitle?.setTextColor(Color.parseColor("#0F172A"))
                    tvRole?.setTextColor(Color.parseColor("#334155"))
                }
                else -> {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                    root?.setBackgroundColor(Color.parseColor("#06070A"))
                    tvTitle?.setTextColor(Color.WHITE)
                    tvRole?.setTextColor(Color.parseColor("#B8C2D4"))
                }
            }
        }

        findViewById<Button>(R.id.btnThemeFloat)?.setOnClickListener {
            themeMode = (themeMode + 1) % 3
            applyTheme()
            val label = when (themeMode) {
                0 -> "Fondo: Negro"
                1 -> "Fondo: Blanco"
                else -> "Fondo: Sistema"
            }
            Toast.makeText(this, label, Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnActionQuick)?.setOnClickListener {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("X", "https://x.com/Blackbearblan"))
            Toast.makeText(this, "Enlace de X copiado", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.widgetGmailCard)?.setOnClickListener {
            Toast.makeText(this, "Gmail Clean Widget seleccionado", Toast.LENGTH_SHORT).show()
        }
        findViewById<View>(R.id.widgetGlassCard)?.setOnClickListener {
            Toast.makeText(this, "Glass Widget Pack seleccionado", Toast.LENGTH_SHORT).show()
        }
        findViewById<View>(R.id.widgetNoticiasCard)?.setOnClickListener {
            Toast.makeText(this, "Noticias Spinoff seleccionado", Toast.LENGTH_SHORT).show()
        }

        findViewById<SeekBar>(R.id.sliderRadius)?.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    tvRadiusLabel?.text = "Redondeo de cápsula: ${progress + 12}dp"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            }
        )

        findViewById<SeekBar>(R.id.sliderAlpha)?.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    tvAlphaLabel?.text = "Opacidad del dock: ${40 + progress}%"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            }
        )

        findViewById<SwitchCompat>(R.id.switchShowLocation)?.setOnCheckedChangeListener { _, checked ->
            tvLocation?.visibility = if (checked) View.VISIBLE else View.GONE
        }

        findViewById<Button>(R.id.btnDockReset)?.setOnClickListener {
            themeMode = 0
            applyTheme()
            findViewById<RadioGroup>(R.id.radioGroupAccent)?.check(R.id.chipAmber)
            Toast.makeText(this, "Ajustes restablecidos", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnDockSave)?.setOnClickListener {
            Toast.makeText(this, "Configuración aplicada", Toast.LENGTH_SHORT).show()
        }
    }
}
