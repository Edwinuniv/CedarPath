package com.cedarpath.data

// Items that fit a trip of each difficulty. Harder trips need more gear.
private val itemsByDifficulty = mapOf(
    "Easy" to listOf("Sunglasses", "Small backpack"),
    "Medium" to listOf("Sunglasses", "Extra water", "Map of the trail", "Hat"),
    "Hard" to listOf("Trekking poles", "Extra water", "Map of the trail", "Headlamp", "Power bank", "Warm layer")
)

// The items to suggest for a trip: the ones that fit its difficulty,
// without the items already in its checklist (the case of the letters does not matter).
fun suggestedItems(difficulty: String, checklist: List<ChecklistItem>): List<String> {
    val alreadyThere = checklist.map { it.label.lowercase() }
    val suggestions = itemsByDifficulty[difficulty] ?: emptyList()
    return suggestions.filter { it.lowercase() !in alreadyThere }
}
