package com.forestfriends

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.*

class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("forest", MODE_PRIVATE)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 36, 28, 24) }
        root.addView(TextView(this).apply { text = "Forest Friends"; textSize = 28f })
        root.addView(TextView(this).apply { text = "세 친구가 살아 움직이는 숲속 라이브 배경화면"; textSize = 15f; setPadding(0,8,0,24) })
        root.addView(TextView(this).apply { text = "캐릭터 크기"; textSize = 16f })
        val scale = SeekBar(this).apply { max = 100; progress = prefs.getInt("scale", 50) }
        root.addView(scale)
        scale.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) { prefs.edit().putInt("scale", p).apply() }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        fun choice(title: String, key: String, options: Array<String>) {
            root.addView(TextView(this).apply { text = title; textSize = 16f; setPadding(0,18,0,4) })
            val sp = Spinner(this)
            sp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, options)
            sp.setSelection(prefs.getInt(key, 0).coerceIn(options.indices))
            sp.onItemSelectedListener = object: android.widget.AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
                override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) { prefs.edit().putInt(key, position).apply() }
            }
            root.addView(sp)
        }
        choice("계절", "season", arrayOf("자동", "봄", "여름", "가을", "겨울"))
        choice("날씨", "weather", arrayOf("자동", "맑음", "비", "눈"))
        choice("시간대", "time", arrayOf("자동", "아침", "낮", "저녁", "밤"))
        val nature = Switch(this).apply { text = "숲 자연 소리 (사운드 리소스 준비 중)"; isChecked = prefs.getBoolean("nature", true); setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean("nature", v).apply() } }
        root.addView(nature)
        val effects = Switch(this).apply { text = "캐릭터 효과음 (사운드 리소스 준비 중)"; isChecked = prefs.getBoolean("effects", true); setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean("effects", v).apply() } }
        root.addView(effects)
        root.addView(Button(this).apply {
            text = "라이브 배경화면 적용"
            setOnClickListener {
                val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, ComponentName(this@SettingsActivity, ForestWallpaperService::class.java))
                startActivity(intent)
            }
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
