package com.huy.expensetrackerappadmin.util

import android.content.Context
import android.view.View
import android.widget.EditText
import android.widget.Toast
import java.text.NumberFormat
import java.util.Locale

fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

fun EditText.textValue(): String = text?.toString()?.trim().orEmpty()

fun View.visible() {
    visibility = View.VISIBLE
}

fun View.gone() {
    visibility = View.GONE
}

fun Double.toCurrencyString(currency: String = "USD"): String {
    val locale = when (currency.uppercase(Locale.getDefault())) {
        "USD" -> Locale.US
        "EUR" -> Locale.GERMANY
        "VND" -> Locale.forLanguageTag("vi-VN")
        else -> Locale.US
    }
    return NumberFormat.getCurrencyInstance(locale).format(this)
}

fun String.formatProjectBudget(currency: String = "GBP"): String {
    return toDoubleOrNull()?.toCurrencyString(currency) ?: this
}
