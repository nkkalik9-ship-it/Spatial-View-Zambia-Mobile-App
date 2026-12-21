package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PropertyRowDto(
    val id: String,
    val name: String,
    val category: String,
    val location: String,
    val province: String,
    val description: String? = null,
    val image: String? = null,
    val featured: Boolean? = false,
    val rating: Double? = 4.5,
    val views: Int? = 0,
    val gallery: List<String>? = emptyList(),
    val amenities: List<String>? = emptyList(),
    @Json(name = "is_project") val isProject: Boolean? = false,
    val status: String? = "published",
    @Json(name = "r2_base_url") val r2BaseUrl: String? = null,
    @Json(name = "tour_url") val tourUrl: String? = null,
    @Json(name = "tour_source") val tourSource: String? = null,
    @Json(name = "category_attributes") val categoryAttributes: Map<String, Any?>? = emptyMap(),
    @Json(name = "contact_info") val contactInfo: Map<String, Any?>? = emptyMap(),
    val tours: List<TourRowDto>? = emptyList(),
)

@JsonClass(generateAdapter = true)
data class TourRowDto(
    val id: String,
    @Json(name = "property_id") val propertyId: String? = null,
    val name: String? = null,
    @Json(name = "r2_base_url") val r2BaseUrl: String? = null,
    @Json(name = "kuula_url") val kuulaUrl: String? = null,
    @Json(name = "tour_source") val tourSource: String? = null,
    val scenes: List<Any?>? = emptyList(),
)

@JsonClass(generateAdapter = true)
data class EnquiryInsertDto(
    @Json(name = "property_id") val propertyId: String,
    val name: String,
    val email: String? = null,
    val phone: String? = null,
    val message: String,
    val status: String = "new",
)

@JsonClass(generateAdapter = true)
data class IncrementViewsRpcDto(
    @Json(name = "p_property_id") val propertyId: String,
)
