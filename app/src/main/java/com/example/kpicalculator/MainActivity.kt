package com.example.kpicalculator

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {
    private lateinit var st: EditText
    private lateinit var f: EditText
    private lateinit var s: EditText
    private lateinit var g: EditText
    private lateinit var n: EditText
    private lateinit var b: EditText
    private lateinit var slRes: TextView
    private lateinit var slHnt: TextView
    private lateinit var tnRes: TextView
    private lateinit var tnHnt: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val p = getSharedPreferences("kpi", Context.MODE_PRIVATE)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 28, 28, 40) }

        st = EditText(this).apply { setText(p.getString("st", "1782")); hint = "Номер точки"; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); textSize = 18f }
        root.addView(card().apply { addView(lbl("📍 Номер точки:", "#38BDF8")); addView(st) })

        slRes = lbl("", "#FFFFFF", 19f); slHnt = lbl("", "#94A3B8", 14f)
        f = num(p.getInt("f", 12)); s = num(p.getInt("s", 2))
        root.addView(card().apply {
            addView(slRes); addView(slHnt)
            addView(row(col("🚀 Высокие", f), col("🐌 Низкие", s)))
            addView(row(btn("+1 🚀", "#14532D") { inc(f) }, btn("+1 🐌", "#7F1D1D") { inc(s) }))
        })

        tnRes = lbl("", "#FFFFFF", 19f); tnHnt = lbl("", "#94A3B8", 14f)
        g = num(p.getInt("g", 14)); n = num(p.getInt("n", 0)); b = num(p.getInt("b", 1))
        root.addView(card().apply {
            addView(tnRes); addView(tnHnt)
            addView(row(col("😊 9-10", g), col("😐 7-8", n), col("😡 1-6", b)))
            addView(row(btn("+1 😊", "#14532D") { inc(g) }, btn("+1 😐", "#78350F") { inc(n) }, btn("+1 😡", "#7F1D1D") { inc(b) }))
        })

        root.addView(row(
            btn("Сбросить в 0", "#7F1D1D") { listOf(f, s, g, n, b).forEach { it.setText("0") } },
            btn("Вернуть 12/2 и 14/0/1", "#334155") { f.setText("12"); s.setText("2"); g.setText("14"); n.setText("0"); b.setText("1") }
        ))

        setContentView(ScrollView(this).apply { setBackgroundColor(Color.parseColor("#0F172A")); addView(root) })

        val w = object : TextWatcher {
            override fun afterTextChanged(x: Editable?) = calc()
            override fun beforeTextChanged(x: CharSequence?, a: Int, c: Int, d: Int) {}
            override fun onTextChanged(x: CharSequence?, a: Int, c: Int, d: Int) {}
        }
        listOf(st, f, s, g, n, b).forEach { it.addTextChangedListener(w) }
        calc()
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.parseColor("#1E293B")); setPadding(24, 24, 24, 24)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, 20) }
    }
    private fun lbl(t: String, c: String, sz: Float = 15f) = TextView(this).apply { text = t; setTextColor(Color.parseColor(c)); textSize = sz; setTypeface(null, Typeface.BOLD) }
    private fun num(v: Int) = EditText(this).apply { setText("$v"); inputType = InputType.TYPE_CLASS_NUMBER; gravity = Gravity.CENTER; setTextColor(Color.WHITE); textSize = 18f }
    private fun col(t: String, e: EditText) = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f); addView(lbl(t, "#94A3B8", 12f).apply { gravity = Gravity.CENTER }); addView(e) }
