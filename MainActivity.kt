package com.blackbearblan.widgets

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#000000"))
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Guillermo (Apodo)"
            setTextColor(Color.WHITE)
            textSize = 22f
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Widget Developer & Mobile Content Creator"
            setTextColor(Color.parseColor("#B3B3B3"))
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 32)
        }

        val openXButton = Button(this).apply {
            text = "Abrir X (@Blackbearblan)"
            setOnClickListener {
                startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://x.com/Blackbearblan"))
                )
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(openXButton)
        setContentView(layout)
    }
}
