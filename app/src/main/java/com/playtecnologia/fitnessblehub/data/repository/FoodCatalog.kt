package com.playtecnologia.fitnessblehub.data.repository

import com.playtecnologia.fitnessblehub.domain.model.FoodCatalogItem

object FoodCatalog {
    val all = listOf(
        FoodCatalogItem("rice", "Arroz cozido", 130.0, 2.0, 28.0, 0.3, quickPick = true),
        FoodCatalogItem("chicken", "Frango grelhado", 165.0, 31.0, 0.0, 3.6, quickPick = true),
        FoodCatalogItem("egg", "Ovo", 155.0, 13.0, 1.1, 11.0, quickPick = true),
        FoodCatalogItem("beans", "Feijão carioca", 76.0, 4.8, 13.6, 0.5, quickPick = true),
        FoodCatalogItem("banana", "Banana", 89.0, 1.1, 23.0, 0.3, quickPick = true),
        FoodCatalogItem("oats", "Aveia", 389.0, 16.9, 66.0, 6.9),
        FoodCatalogItem("beef", "Carne bovina magra", 250.0, 26.0, 0.0, 15.0),
        FoodCatalogItem("sweet-potato", "Batata-doce", 86.0, 1.6, 20.0, 0.1),
        FoodCatalogItem("salad", "Salada verde", 20.0, 1.2, 3.0, 0.2),
        FoodCatalogItem("yogurt", "Iogurte natural", 61.0, 3.5, 4.7, 3.3),
    )

    fun search(query: String): List<FoodCatalogItem> {
        if (query.isBlank()) return all
        val normalized = query.trim().lowercase()
        return all.filter { it.name.lowercase().contains(normalized) }
    }

    fun quickPicks(): List<FoodCatalogItem> = all.filter { it.quickPick }
}

