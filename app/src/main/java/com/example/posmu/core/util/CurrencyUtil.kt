package com.example.posmu.core.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtil {
    fun formatRupiah(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return format.format(amount).replace("Rp", "Rp ")
    }
}
