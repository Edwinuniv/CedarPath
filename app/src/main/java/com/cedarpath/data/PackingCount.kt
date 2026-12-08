package com.cedarpath.data

// How ready a trip is: "packed" of "total" checklist items are ticked, for example 5 of 8.
// Not a table: Room fills it from a query (see ChecklistItemDao.getPackingCounts).
data class PackingCount(
    val tripId: Int,
    val packed: Int,
    val total: Int
)
