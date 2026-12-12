package com.moneycontrol.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey val name: String,
    val isExpense: Boolean = true,
    val colorHex: String = "#6C63FF",
    val isDefault: Boolean = false
)

object DefaultCategories {
    val expense = listOf(
        "Food", "Groceries", "Transport", "Rent", "Bills", "Shopping",
        "Entertainment", "Health", "Education", "Other"
    )
    val income = listOf(
        "Salary", "Freelance", "Gift", "Investment Return", "Other Income"
    )
}
