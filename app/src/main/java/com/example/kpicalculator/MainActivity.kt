package com.example.kpicalculator
private fun btn(t: String, c: String, fn: () -> Unit) = Button(this).apply {
        text = t; setTextColor(Color.WHITE); setBackgroundColor(Color.parseColor(c)); textSize = 13f
        layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(6, 10, 6, 0) }; setOnClickListener { fn() }
    }
    private fun inc(e: EditText) = e.setText("${(e.text.toString().toIntOrNull() ?: 0) + 1}")

    private fun calc() {
        val fv = f.text.toString().toIntOrNull() ?: 0; val sv = s.text.toString().toIntOrNull() ?: 0
        val gv = g.text.toString().toIntOrNull() ?: 0; val nv = n.text.toString().toIntOrNull() ?: 0; val bv = b.text.toString().toIntOrNull() ?: 0
        getSharedPreferences("kpi", Context.MODE_PRIVATE).edit().putString("st", store.text.toString()).putInt("f", fv).putInt("s", sv).putInt("g", gv).putInt("n", nv).putInt("b", bv).apply()

        val st = fv + sv; val se = if (st > 0) fv * 100.0 / st else 100.0; val sr = se.roundToInt()
        slRes.text = "SL: $sr% (${"%.2f".format(se)}%) • Коэф: ${if (sr >= 92) "1,5" else "0,25"}"
        if (sr >= 92) {
            var m = 0; while ((fv * 100.0 / (st + m + 1)).roundToInt() >= 92 && m < 500) m++
            slHnt.setTextColor(Color.parseColor("#22C55E")); slHnt.text = "✓ Цель 92% выполнена! Запас: $m 🐌"
        } else {
            var nr = 0; var ns = 0
            while (st + nr > 0 && ((fv + nr) * 100.0 / (st + nr)).roundToInt() < 92 && nr < 5000) nr++
            while (st + ns > 0 && (fv + ns) * 100.0 / (st + ns) < 92.0 && ns < 5000) ns++
            slHnt.setTextColor(Color.parseColor("#EF4444")); slHnt.text = "До коэф. 1,5 (92%): +$nr 🚀 (окр.) или +$ns 🚀 (строго)"
        }

        val tt = gv + nv + bv; val te = if (tt > 0) (gv - bv) * 100.0 / tt else 0.0; val tr = te.roundToInt()
        tnRes.text = "tNPS: $tr% (${"%.2f".format(te)}%) • Коэф: ${if (tr >= 82) "1,5" else if (tr >= 77) "1" else "0"}"
        if (tr >= 82) {
            var bm = 0; var nm = 0
            while (((gv - bv - bm - 1) * 100.0 / (tt + bm + 1)).roundToInt() >= 82 && bm < 500) bm++
            while (((gv - bv) * 100.0 / (tt + nm + 1)).roundToInt() >= 82 && nm < 500) nm++
            tnHnt.setTextColor(Color.parseColor("#22C55E")); tnHnt.text = "✓ Коэф. 1,5! Запас: $bm 😡 или $nm 😐"
        } else if (tr >= 77) {
            var n8 = 0; while (tt + n8 > 0 && ((gv + n8 - bv) * 100.0 / (tt + n8)).roundToInt() < 82 && n8 < 5000) n8++
            tnHnt.setTextColor(Color.parseColor("#F59E0B")); tnHnt.text = "Коэф. 1. До 1,5 (82%): +$n8 😊"
        } else {
            var n7 = 0; var n8 = 0
            while (tt + n7 > 0 && ((gv + n7 - bv) * 100.0 / (tt + n7)).roundToInt() < 77 && n7 < 5000) n7++
            while (tt + n8 > 0 && ((gv + n8 - bv) * 100.0 / (tt + n8)).roundToInt() < 82 && n8 < 5000) n8++
            tnHnt.setTextColor(Color.parseColor("#EF4444")); tnHnt.text = "Коэф. 0. До 1 (77%): +$n7 😊 • До 1,5 (82%): +$n8 😊"
        }
    }
}
