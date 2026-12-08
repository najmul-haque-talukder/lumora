package com.example.lumora.data.repository

import com.example.lumora.data.model.FilterCategory
import com.example.lumora.data.model.FilterPreset
import com.example.lumora.data.model.FilterCatalog
import javax.inject.Inject
import javax.inject.Singleton

interface FilterRepository {
    fun getFilters(): List<FilterPreset>
    fun getFilterById(id: Int): FilterPreset?
    fun getFiltersByCategory(category: FilterCategory): List<FilterPreset>
}

@Singleton
class FilterRepositoryImpl @Inject constructor() : FilterRepository {
    override fun getFilters(): List<FilterPreset> = FilterCatalog.filters

    override fun getFilterById(id: Int): FilterPreset? = FilterCatalog.getFilterById(id)

    override fun getFiltersByCategory(category: FilterCategory): List<FilterPreset> =
        FilterCatalog.getFiltersByCategory(category)
}
