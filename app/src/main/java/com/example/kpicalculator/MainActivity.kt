package com.example.kpicalculator

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.round

class MainActivity : AppCompatActivity() {

    private lateinit var etTnpsPos: EditText
    private lateinit var etTnpsNeu: EditText
    private lateinit var etTnpsNeg: EditText
    private lateinit var tvTnpsResult: TextView

    private lateinit var etSlFast: EditText
    private lateinit var etSlSlow: EditText
    private lateinit var tvSlResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etTnpsPos = findViewById(R.id.etTnpsPos)
        etTnpsNeu = findViewById(R.id.etTnpsNeu)
        etTnpsNeg = findViewById(R.id.etTnpsNeg)
        tvTnpsResult = findViewById(R.id.tvTnpsResult)

        etSlFast = findViewById(R.id.etSlFast)
        etSlSlow = findViewById(R.id.etSlSlow)
        tvSlResult = findViewById(R.id.tvSlResult)

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                recalculate()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        listOf(etTnpsPos, etTnpsNeu, etTnpsNeg, etSlFast, etSlSlow).forEach {
            it.addTextChangedListener(watcher)
        }

        recalculate()
    }

    private fun recalculate() {
        val pos = etTnpsPos.text.toString().toIntOrNull() ?: 0
        val neu = etTnpsNeu.text.toString().toIntOrNull() ?: 0
        val neg = etTnpsNeg.text.toString().toIntOrNull() ?: 0
        val totalTnps = pos + neu + neg

        if (totalTnps == 0) {
            tvTnpsResult.text = "Введите оценки для расчета"
        } else {
            val tnps = ((pos - neg).toDouble() / totalTnps) * 100.0
            val roundedTnps = round(tnps).toInt()
            val coeff = when {
                tnps < 77.0 -> "0"
                tnps < 82.0 -> "1"
                else -> "1,5"
            }

            val info = if (tnps >= 82.0) {
                // Запас негативных оценок до падения ниже 82%: (pos - (neg + x)) / (total + x) >= 0.82
                val maxNeg = floor((pos - neg - 0.82 * totalTnps) / 1.82).toInt().coerceAtLeast(0)
                "Запас прочности до порога 82%: $maxNeg негат. оценок"
            } else {
                // Сколько нужно положительных до 82%: (pos + x - neg) / (total + x) >= 0.82
                val needPos = ceil((0.82 * totalTnps - pos + neg) / 0.18).toInt().coerceAtLeast(0)
                "До коэффициента 1,5 (82%) нужно: +$needPos положит. оценок"
            }

            tvTnpsResult.setTextColor(if (tnps >= 82.0) Color.parseColor("#2E7D32") else Color.parseColor("#E65100"))
            tvTnpsResult.text = "Результат: $roundedTnps% (${String.format("%.2f", tnps)}%)\nКоэффициент: $coeff\n$info"
        }

        val fast = etSlFast.text.toString().toIntOrNull() ?: 0
        val slow = etSlSlow.text.toString().toIntOrNull() ?: 0
        val totalSl = fast + slow

        if (totalSl == 0) {
            tvSlResult.text = "Введите оценки для расчета"
        } else {
            val sl = (fast.toDouble() / totalSl) * 100.0
            val roundedSl = round(sl).toInt()
            val coeff = if (sl >= 92.0) "1,5" else "0,25"

            val info = if (sl >= 92.0) {
                val maxSlow = floor((fast - 0.92 * totalSl) / 0.92).toInt().coerceAtLeast(0)
                "Цель выполнена! Запас: $maxSlow медленных оценок"
            } else {
                // (fast + x) / (totalSl + x) >= 0.92 => x >= (0.92 * totalSl - fast) / 0.08
                val needFast = ceil((0.92 * totalSl - fast) / 0.08).toInt().coerceAtLeast(0)
                "До коэффициента 1,5 (92%) нужно: +$needFast быстрых подряд"
            }

            tvSlResult.setTextColor(if (sl >= 92.0) Color.parseColor("#2E7D32") else Color.parseColor("#C62828"))
            tvSlResult.text = "Результат: $roundedSl% (${String.format("%.2f", sl)}%)\nКоэффициент: $coeff\n$info"
        }
    }
}
