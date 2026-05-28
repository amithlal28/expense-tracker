package com.expensetracker.app.data.repository

enum class CountryCurrency(val displayName: String, val symbol: String) {
    INDIA("India (₹)", "₹"),
    USA("United States ($)", "$"),
    UK("United Kingdom (£)", "£"),
    EUROPE("Europe (€)", "€"),
    JAPAN("Japan (¥)", "¥"),
    AUSTRALIA("Australia (A$)", "A$"),
    CANADA("Canada (C$)", "C$"),
    OTHER("Other (¤)", "¤")
}
