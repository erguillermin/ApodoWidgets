package com.blackbearblan.widgets

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.graphics.ColorUtils

class MainActivity : AppCompatActivity() {

    private enum class ThemeMode { SYSTEM, LIGHT, DARK, BLACK }

    private var currentTheme = ThemeMode.DARK
    private var currentAccent = Color.parseColor("#F59E0B")
    private var radiusDp = 24
    private var dockAlphaPercent = 82
    private var activeTab = 0

    private lateinit var rootContainer: FrameLayout
    private lateinit var sectionHome: LinearLayout
    private lateinit var sectionModules: LinearLayout
    private lateinit var sectionSettings: LinearLayout

    private lateinit var cardInfoLicense: LinearLayout
    private lateinit var cardInfoCraft: LinearLayout
    private lateinit var cardThemeCapsules: LinearLayout
    private lateinit var boxSwitches: LinearLayout
    private lateinit var boxSliders: LinearLayout
    private lateinit var widgetGmailCard: LinearLayout
    private lateinit var widgetGlassCard: LinearLayout
    private lateinit var widgetNoticiasCard: LinearLayout
    private lateinit var dockBar: LinearLayout

    private lateinit var tvTitle: TextView
    private lateinit var tvRole: TextView
    private lateinit var tvThemeSectionTitle: TextView
    private lateinit var tvLocation: TextView
    private lateinit var tvRadiusLabel: TextView
    private lateinit var tvAlphaLabel: TextView
    private lateinit var tvAccentTitle: TextView

    private lateinit var btnThemeSystem: Button
    private lateinit var btnThemeLight: Button
    private lateinit var btnThemeDark: Button
    private lateinit var btnThemeBlack: Button
    private lateinit var btnDockReset: Button
    private lateinit var btnDockSave: Button

    private lateinit var chipAmber: Button
    private lateinit var chipViolet: Button
    private lateinit var chipSage: Button
    private lateinit var chipIce: Button

    private lateinit var sliderRadius: SeekBar
    private lateinit var sliderAlpha: SeekBar
    private lateinit var switchShowLocation: SwitchCompat
    private lateinit var switchGlassBorder: SwitchCompat

    private lateinit var navHome: ImageButton
    private lateinit var navModules: ImageButton
    private lateinit var navSettings: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("apodowidgets_prefs", Context.MODE_PRIVATE)
        currentTheme = ThemeMode.valueOf(prefs.getString("theme", ThemeMode.DARK.name) ?: ThemeMode.DARK.name)
        currentAccent = prefs.getInt("accent", Color.parseColor("#F59E0B"))
        radiusDp = prefs.getInt("radius", 24).coerceIn(8, 28)
        dockAlphaPercent = prefs.getInt("dock_alpha", 82).coerceIn(20, 100)

        rootContainer = findViewById(R.id.rootContainer)
        sectionHome = findViewById(R.id.sectionHome)
        sectionModules = findViewById(R.id.sectionModules)
        sectionSettings = findViewById(R.id.sectionSettings)

        cardInfoLicense = findViewById(R.id.cardInfoLicense)
        cardInfoCraft = findViewById(R.id.cardInfoCraft)
        cardThemeCapsules = findViewById(R.id.cardThemeCapsules)
        boxSwitches = findViewById(R.id.boxSwitches)
        boxSliders = findViewById(R.id.boxSliders)
        widgetGmailCard = findViewById(R.id.widgetGmailCard)
        widgetGlassCard = findViewById(R.id.widgetGlassCard)
        widgetNoticiasCard = findViewById(R.id.widgetNoticiasCard)
        dockBar = findViewById(R.id.dockBar)

        tvTitle = findViewById(R.id.tvTitle)
        tvRole = findViewById(R.id.tvRole)
        tvThemeSectionTitle = findViewById(R.id.tvThemeSectionTitle)
        tvLocation = findViewById(R.id.tvLocation)
        tvRadiusLabel = findViewById(R.id.tvRadiusLabel)
        tvAlphaLabel = findViewById(R.id.tvAlphaLabel)
        tvAccentTitle = findViewById(R.id.tvAccentTitle)

        btnThemeSystem = findViewById(R.id.btnThemeSystem)
        btnThemeLight = findViewById(R.id.btnThemeLight)
        btnThemeDark = findViewById(R.id.btnThemeDark)
        btnThemeBlack = findViewById(R.id.btnThemeBlack)
        btnDockReset = findViewById(R.id.btnDockReset)
        btnDockSave = findViewById(R.id.btnDockSave)

        chipAmber = findViewById(R.id.chipAmber)
        chipViolet = findViewById(R.id.chipViolet)
        chipSage = findViewById(R.id.chipSage)
        chipIce = findViewById(R.id.chipIce)

        sliderRadius = findViewById(R.id.sliderRadius)
        sliderAlpha = findViewById(R.id.sliderAlpha)
        switchShowLocation = findViewById(R.id.switchShowLocation)
        switchGlassBorder = findViewById(R.id.switchGlassBorder)

        navHome = findViewById(R.id.navHome)
        navModules = findViewById(R.id.navModules)
        navSettings = findViewById(R.id.navSettings)

        sliderRadius.progress = radiusDp
        sliderAlpha.progress = dockAlphaPercent

        setupNavigation()
        setupThemeButtons()
        setupAccentButtons()
        setupSlidersAndSwitches()
        setupWidgetCards()

        showSection(0)
        applyAllStyles()
    }

    private fun setupNavigation() {
        navHome.setOnClickListener { showSection(0) }
        navModules.setOnClickListener { showSection(1) }
        navSettings.setOnClickListener { showSection(2) }
    }

    private fun showSection(index: Int) {
        activeTab = index
        sectionHome.visibility = if (index == 0) View.VISIBLE else View.GONE
        sectionModules.visibility = if (index == 1) View.VISIBLE else View.GONE
        sectionSettings.visibility = if (index == 2) View.VISIBLE else View.GONE
        styleDockTabs()
    }

    private fun setupThemeButtons() {
        btnThemeSystem.setOnClickListener { currentTheme = ThemeMode.SYSTEM; applyAllStyles() }
        btnThemeLight.setOnClickListener { currentTheme = ThemeMode.LIGHT; applyAllStyles() }
        btnThemeDark.setOnClickListener { currentTheme = ThemeMode.DARK; applyAllStyles() }
        btnThemeBlack.setOnClickListener { currentTheme = ThemeMode.BLACK; applyAllStyles() }
    }

    private fun setupAccentButtons() {
        chipAmber.setOnClickListener { currentAccent = Color.parseColor("#F59E0B"); applyAllStyles() }
        chipViolet.setOnClickListener { currentAccent = Color.parseColor("#A78BFA"); applyAllStyles() }
        chipSage.setOnClickListener { currentAccent = Color.parseColor("#6EE7B7"); applyAllStyles() }
        chipIce.setOnClickListener { currentAccent = Color.parseColor("#7DD3FC"); applyAllStyles() }
    }

    private fun setupSlidersAndSwitches() {
        sliderRadius.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                radiusDp = progress.coerceIn(8, 28)
                applyAllStyles()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        sliderAlpha.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                dockAlphaPercent = progress.coerceIn(20, 100)
                applyAllStyles()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        switchShowLocation.setOnCheckedChangeListener { _, checked ->
            tvLocation.visibility = if (checked) View.VISIBLE else View.GONE
        }

        switchGlassBorder.setOnCheckedChangeListener { _, _ ->
            applyAllStyles()
        }

        btnDockReset.setOnClickListener {
            currentTheme = ThemeMode.DARK
            currentAccent = Color.parseColor("#F59E0B")
            radiusDp = 24
            dockAlphaPercent = 82
            sliderRadius.progress = radiusDp
            sliderAlpha.progress = dockAlphaPercent
            applyAllStyles()
            Toast.makeText(this, "Ajustes restablecidos", Toast.LENGTH_SHORT).show()
        }

        btnDockSave.setOnClickListener {
            getSharedPreferences("apodowidgets_prefs", Context.MODE_PRIVATE).edit()
                .putString("theme", currentTheme.name)
                .putInt("accent", currentAccent)
                .putInt("radius", radiusDp)
                .putInt("dock_alpha", dockAlphaPercent)
                .apply()
            Toast.makeText(this, "Ajustes guardados", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupWidgetCards() {
        val copyAction = { label: String ->
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("ApodoWidgets", "Apodo Widgets"))
            Toast.makeText(this, "$label seleccionado", Toast.LENGTH_SHORT).show()
        }
        widgetGmailCard.setOnClickListener { copyAction("Gmail Clean Widget") }
        widgetGlassCard.setOnClickListener { copyAction("Glass Widget Pack") }
        widgetNoticiasCard.setOnClickListener { copyAction("Noticias Spinoff") }
    }

    private fun resolveIsLight(): Boolean {
        return when (currentTheme) {
            ThemeMode.LIGHT -> true
            ThemeMode.DARK, ThemeMode.BLACK -> false
            ThemeMode.SYSTEM -> {
                val night = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                night != Configuration.UI_MODE_NIGHT_YES
            }
        }
    }

    private fun applyAllStyles() {
        val isLight = resolveIsLight()
        val isPureBlack = currentTheme == ThemeMode.BLACK

        val bgColor = when {
            isLight -> Color.parseColor("#F4F5F7")
            isPureBlack -> Color.parseColor("#000000")
            else -> Color.parseColor("#0B0914")
        }
        val cardColor = when {
            isLight -> Color.parseColor("#FFFFFF")
            isPureBlack -> Color.parseColor("#111115")
            else -> Color.parseColor("#1A152B")
        }
        val textPrimary = if (isLight) Color.parseColor("#0F172A") else Color.parseColor("#F8FAFC")
        val textSecondary = if (isLight) Color.parseColor("#475569") else Color.parseColor("#CBD5E1")
        val strokeColor = if (switchGlassBorder.isChecked) {
            ColorUtils.setAlphaComponent(currentAccent, 140)
        } else {
            Color.TRANSPARENT
        }

        rootContainer.setBackgroundColor(bgColor)
        window.statusBarColor = bgColor
        window.navigationBarColor = bgColor

        val radiusPx = dp(radiusDp)
        val strokePx = if (switchGlassBorder.isChecked) dp(1) else 0

        listOf(
            cardInfoLicense, cardInfoCraft, cardThemeCapsules, boxSwitches, boxSliders,
            widgetGmailCard, widgetGlassCard, widgetNoticiasCard
        ).forEach { card ->
            card.background = makeCapsuleDrawable(cardColor, radiusPx, strokePx, strokeColor)
        }

        val dockBase = if (isLight) Color.parseColor("#E2E8F0") else Color.parseColor("#231D38")
        val dockColor = ColorUtils.setAlphaComponent(dockBase, (dockAlphaPercent * 255) / 100)
        dockBar.background = makeCapsuleDrawable(dockColor, dp(28), dp(1), strokeColor)

        listOf(
            tvTitle, tvThemeSectionTitle, tvAccentTitle,
            tvLicenseTitle, tvCraftTitle, tvGmailTitle, tvGlassTitle, tvNoticiasTitle
        ).forEach { it.setTextColor(textPrimary) }

        listOf(tvRole, tvLicenseBody, tvCraftBody, tvGmailSub, tvGlassSub, tvNoticiasSub)
            .forEach { it.setTextColor(textSecondary) }

        tvRadiusLabel.text = "Redondeo de cápsula: ${radiusDp}dp"
        tvAlphaLabel.text = "Opacidad del dock: ${dockAlphaPercent}%"
        tvRadiusLabel.setTextColor(textPrimary)
        tvAlphaLabel.setTextColor(textPrimary)

        switchShowLocation.setTextColor(textPrimary)
        switchGlassBorder.setTextColor(textPrimary)

        styleThemeCapsule(btnThemeSystem, currentTheme == ThemeMode.SYSTEM, isLight, cardColor)
        styleThemeCapsule(btnThemeLight, currentTheme == ThemeMode.LIGHT, isLight, cardColor)
        styleThemeCapsule(btnThemeDark, currentTheme == ThemeMode.DARK, isLight, cardColor)
        styleThemeCapsule(btnThemeBlack, currentTheme == ThemeMode.BLACK, isLight, cardColor)

        styleAccentShape(chipAmber, Color.parseColor("#F59E0B"), isLight)
        styleAccentShape(chipViolet, Color.parseColor("#A78BFA"), isLight)
        styleAccentShape(chipSage, Color.parseColor("#6EE7B7"), isLight)
        styleAccentShape(chipIce, Color.parseColor("#7DD3FC"), isLight)

        btnDockReset.background = makeCapsuleDrawable(Color.TRANSPARENT, dp(20), dp(1), currentAccent)
        btnDockReset.setTextColor(currentAccent)
        btnDockSave.background = makeCapsuleDrawable(currentAccent, dp(20), 0, Color.TRANSPARENT)
        btnDockSave.setTextColor(Color.parseColor("#0B0914"))

        applyThickSliderTrack(sliderRadius, isLight, currentAccent)
        applyThickSliderTrack(sliderAlpha, isLight, currentAccent)

        styleDockTabs()
    }

    private fun styleDockTabs() {
        val isLight = resolveIsLight()
        val pillColor = if (isLight) Color.parseColor("#0F172A") else ColorUtils.setAlphaComponent(currentAccent, 56)
        val activeIcon = if (isLight) Color.parseColor("#FFFFFF") else currentAccent
        val inactiveIcon = if (isLight) Color.parseColor("#475569") else Color.parseColor("#94A3B8")

        val tabs = listOf(navHome, navModules, navSettings)
        tabs.forEachIndexed { i, btn ->
            val selected = i == activeTab
            btn.background = if (selected) {
                makeCapsuleDrawable(pillColor, dp(22), dp(1), currentAccent)
            } else {
                null
            }
            btn.setColorFilter(if (selected) activeIcon else inactiveIcon)
        }
    }

    private fun styleAccentShape(btn: Button, color: Int, isLight: Boolean) {
        val selected = currentAccent == color
        val fill = if (selected) color else ColorUtils.setAlphaComponent(color, if (isLight) 55 else 38)
        val border = if (selected) (if (isLight) Color.parseColor("#0F172A") else Color.WHITE) else color
        btn.background = makeCapsuleDrawable(fill, dp(16), if (selected) dp(2) else dp(1), border)
        btn.setTextColor(if (selected) Color.parseColor("#0B0914") else color)
    }

    private fun styleThemeCapsule(btn: Button, selected: Boolean, isLight: Boolean, baseCard: Int) {
        val fill = if (selected) currentAccent else if (isLight) Color.parseColor("#E2E8F0") else baseCard
        val border = if (selected) currentAccent else if (isLight) Color.parseColor("#CBD5E1") else Color.parseColor("#334155")
        btn.background = makeCapsuleDrawable(fill, dp(18), dp(1), border)
        btn.setTextColor(
            if (selected) Color.parseColor("#0B0914")
            else if (isLight) Color.parseColor("#0F172A")
            else Color.parseColor("#E2E8F0")
        )
    }

    private fun applyThickSliderTrack(seekBar: SeekBar, isLight: Boolean, accent: Int) {
        val trackHeight = dp(16)
        val trackBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(999).toFloat()
            setColor(if (isLight) Color.parseColor("#CBD5E1") else Color.parseColor("#2A2440"))
            setSize(-1, trackHeight)
        }
        val progressShape = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(999).toFloat()
            setColor(accent)
            setSize(-1, trackHeight)
        }
        val clipProgress = ClipDrawable(progressShape, Gravity.START, ClipDrawable.HORIZONTAL)
        val layer = LayerDrawable(arrayOf(trackBg, clipProgress)).apply {
            setId(0, android.R.id.background)
            setId(1, android.R.id.progress)
        }
        seekBar.progressDrawable = layer
        seekBar.thumbTintList = ColorStateList.valueOf(accent)
    }

    private fun makeCapsuleDrawable(fill: Int, radiusPx: Int, strokePx: Int, strokeColor: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx.toFloat()
            setColor(fill)
            if (strokePx > 0) {
                setStroke(strokePx, strokeColor)
            }
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
emeMode.DARK, ThemeMode.BLACK -> false
            ThemeMode.SYSTEM -> {
                val night = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                night != Configuration.UI_MODE_NIGHT_YES
            }
        }
    }

    private fun applyAllStyles() {
        val isLight = resolveIsLight()
        val isPureBlack = currentTheme == ThemeMode.BLACK

        val bgColor = when {
            isLight -> Color.parseColor("#F4F5F7")
            isPureBlack -> Color.parseColor("#000000")
            else -> Color.parseColor("#0B0914")
        }
        val cardColor = when {
            isLight -> Color.parseColor("#FFFFFF")
            isPureBlack -> Color.parseColor("#09090B")
            else -> Color.parseColor("#181426")
        }
        val textPrimary = if (isLight) Color.parseColor("#0F172A") else Color.parseColor("#F8FAFC")
        val textSecondary = if (isLight) Color.parseColor("#475569") else Color.parseColor("#CBD5E1")
        val strokeColor = if (switchGlassBorder.isChecked) {
            if (isLight) ColorUtils.setAlphaComponent(currentAccent, 140)
            else ColorUtils.setAlphaComponent(currentAccent, 110)
        } else {
            Color.TRANSPARENT
        }

        rootContainer.setBackgroundColor(bgColor)
        window.statusBarColor = bgColor
        window.navigationBarColor = bgColor

        val radiusPx = dp(radiusDp)
        val strokePx = if (switchGlassBorder.isChecked) dp(1) else 0

        val cards = listOf(
            cardThemeCapsules, boxSwitches, boxSliders,
            widgetGmailCard, widgetGlassCard, widgetNoticiasCard
        )
        cards.forEach { card ->
            card.background = makeCapsuleDrawable(cardColor, radiusPx, strokePx, strokeColor)
        }

        val dockColor = ColorUtils.setAlphaComponent(cardColor, (dockAlphaPercent * 255) / 100)
        dockBar.background = makeCapsuleDrawable(dockColor, dp(28), dp(1), strokeColor)

        listOf(tvTitle, tvThemeSectionTitle, tvAccentTitle).forEach { it.setTextColor(textPrimary) }
        tvRole.setTextColor(textSecondary)
        tvRadiusLabel.text = "Redondeo de cápsula: ${radiusDp}dp"
        tvAlphaLabel.text = "Opacidad del dock: ${dockAlphaPercent}%"
        tvRadiusLabel.setTextColor(textPrimary)
        tvAlphaLabel.setTextColor(textPrimary)

        val textIds = listOf(
            R.id.tvGmailTitle, R.id.tvGlassTitle, R.id.tvNoticiasTitle
        )
        textIds.forEach { id -> findViewById<TextView>(id).setTextColor(textPrimary) }
        listOf(R.id.tvGmailSub, R.id.tvGlassSub, R.id.tvNoticiasSub).forEach { id ->
            findViewById<TextView>(id).setTextColor(textSecondary)
        }

        switchShowLocation.setTextColor(textPrimary)
        switchGlassBorder.setTextColor(textPrimary)
        listOf(R.id.chipAmber, R.id.chipViolet, R.id.chipSage, R.id.chipIce).forEach { id ->
            findViewById<RadioButton>(id).setTextColor(textPrimary)
        }

        styleThemeCapsule(btnThemeSystem, currentTheme == ThemeMode.SYSTEM, isLight, cardColor)
        styleThemeCapsule(btnThemeLight, currentTheme == ThemeMode.LIGHT, isLight, cardColor)
        styleThemeCapsule(btnThemeDark, currentTheme == ThemeMode.DARK, isLight, cardColor)
        styleThemeCapsule(btnThemeBlack, currentTheme == ThemeMode.BLACK, isLight, cardColor)

        btnDockReset.background = makeCapsuleDrawable(Color.TRANSPARENT, dp(20), dp(1), currentAccent)
        btnDockReset.setTextColor(currentAccent)
        btnDockSave.background = makeCapsuleDrawable(currentAccent, dp(20), 0, Color.TRANSPARENT)
        btnDockSave.setTextColor(Color.parseColor("#0B0914"))

        applyThickSliderTrack(sliderRadius, isLight, currentAccent)
        applyThickSliderTrack(sliderAlpha, isLight, currentAccent)

        val visibleIndex = when {
            sectionModules.visibility == View.VISIBLE -> 1
            sectionSettings.visibility == View.VISIBLE -> 2
            else -> 0
        }
        showSection(visibleIndex)
    }

    private fun styleThemeCapsule(btn: Button, selected: Boolean, isLight: Boolean, baseCard: Int) {
        val fill = if (selected) currentAccent else if (isLight) Color.parseColor("#E2E8F0") else ColorUtils.setAlphaComponent(baseCard, 255)
        val border = if (selected) currentAccent else if (isLight) Color.parseColor("#CBD5E1") else Color.parseColor("#334155")
        btn.background = makeCapsuleDrawable(fill, dp(18), dp(1), border)
        btn.setTextColor(
            if (selected) Color.parseColor("#0B0914")
            else if (isLight) Color.parseColor("#0F172A")
            else Color.parseColor("#E2E8F0")
        )
    }

    private fun applyThickSliderTrack(seekBar: SeekBar, isLight: Boolean, accent: Int) {
        val trackHeight = dp(16)
        val trackBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(999).toFloat()
            setColor(if (isLight) Color.parseColor("#CBD5E1") else Color.parseColor("#2A2440"))
            setSize(-1, trackHeight)
        }
        val progressShape = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(999).toFloat()
            setColor(accent)
            setSize(-1, trackHeight)
        }
        val clipProgress = android.graphics.drawable.ClipDrawable(
            progressShape, Gravity.START, android.graphics.drawable.ClipDrawable.HORIZONTAL
        )
        val layer = LayerDrawable(arrayOf(trackBg, clipProgress)).apply {
            setId(0, android.R.id.background)
            setId(1, android.R.id.progress)
        }
        seekBar.progressDrawable = layer
        seekBar.thumbTintList = android.content.res.ColorStateList.valueOf(accent)
    }

    private fun makeCapsuleDrawable(fill: Int, radiusPx: Int, strokePx: Int, strokeColor: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx.toFloat()
            setColor(fill)
            if (strokePx > 0) {
                setStroke(strokePx, strokeColor)
            }
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
