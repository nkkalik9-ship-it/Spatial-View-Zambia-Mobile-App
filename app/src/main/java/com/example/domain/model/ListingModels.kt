package com.example.domain.model

import java.text.NumberFormat
import java.util.Locale

enum class ListingCategory(
    val dbValue: String,
    val shortLabel: String,
    val projectTerm: String,
) {
    RESIDENTIAL("Residential Property", "Residential", "Development"),
    ACCOMMODATION("Accommodation", "Accommodation", "Property"),
    VENUE("Conference & Event Venue", "Events", "Venue"),
    FARM("Farm / Agricultural Land", "Agricultural", "Farm"),
    EDUCATION("Educational Institution", "Education", "Campus"),
    COMMERCIAL("Commercial Property", "Commercial", "Business Park");

    companion object {
        fun fromDbValue(raw: String?): ListingCategory {
            return entries.firstOrNull { it.dbValue.equals(raw?.trim(), ignoreCase = true) }
                ?: ACCOMMODATION
        }
    }
}

enum class CurrencyCode(val symbol: String) {
    USD("$"),
    ZMW("K");

    companion object {
        fun fromRaw(raw: String?): CurrencyCode {
            return if (raw.equals("ZMW", ignoreCase = true)) ZMW else USD
        }
    }
}

data class CategoryAttributes(
    val currency: CurrencyCode = CurrencyCode.USD,
    val subcategory: String? = null,
    // Accommodation
    val accommodationType: String? = null,
    val boardBasis: String? = null,
    val totalRooms: Int? = null,
    val minNightlyRate: Int? = null,
    // Residential
    val saleOrRent: String? = null,
    val price: Long? = null,
    val pricePeriod: String? = null,
    val propertyType: String? = null,
    val furnishing: String? = null,
    val titleType: String? = null,
    val floorArea: Int? = null,
    val bedrooms: Int? = null,
    val bathrooms: Int? = null,
    // Venue
    val venueType: String? = null,
    val maxTotalCapacity: Int? = null,
    val parkingCapacity: Int? = null,
    val cateringPolicy: String? = null,
    // Farm
    val farmSize: String? = null,
    val askingPrice: Long? = null,
    val tenureType: String? = null,
    val waterRights: String? = null,
    // Education
    val institutionType: String? = null,
    val curriculum: String? = null,
    val accreditation: String? = null,
    val boardingAvailable: String? = null,
    val numStudents: Int? = null,
    // Commercial
    val commercialPropertyType: String? = null,
    val transactionType: String? = null,
    val zoning: String? = null,
    val totalLeasableArea: String? = null,
)

data class ContactInfo(
    val person: String = "",
    val phone: String = "",
    val email: String = "",
    val website: String? = null,
    val address: String? = null,
    val hours: String? = null,
)

data class TourLink(
    val id: String,
    val name: String,
    val r2BaseUrl: String? = null,
    val kuulaUrl: String? = null,
    val tourSource: String = "r2",
    val sceneCount: Int = 0,
)

data class Listing(
    val id: String,
    val name: String,
    val category: ListingCategory,
    val location: String,
    val province: String,
    val description: String,
    val imageUrl: String,
    val gallery: List<String> = emptyList(),
    val featured: Boolean = false,
    val rating: Double = 4.5,
    val views: Int = 0,
    val isProject: Boolean = false,
    val status: String = "published",
    val amenities: List<String> = emptyList(),
    val attributes: CategoryAttributes = CategoryAttributes(),
    val contactInfo: ContactInfo = ContactInfo(),
    val tour: TourLink? = null,
    val noTourReason: String? = null,
) {
    val hasTour: Boolean
        get() = tour != null && (!tour.kuulaUrl.isNullOrBlank() || tour.sceneCount > 0 || !tour.r2BaseUrl.isNullOrBlank())

    fun effectiveTourWebUrl(): String? {
        val currentTour = tour ?: return null
        val kuula = currentTour.kuulaUrl?.trim()
        if (!kuula.isNullOrEmpty() && (currentTour.tourSource == "kuula" || currentTour.sceneCount == 0)) {
            return normalizeKuulaEmbedUrl(kuula)
        }
        val r2 = currentTour.r2BaseUrl?.trim()?.trimEnd('/')
        if (!r2.isNullOrEmpty()) {
            return "$r2/index.html"
        }
        return null
    }

    fun keyHighlight(): Pair<String?, String?> {
        val cur = attributes.currency
        return when (category) {
            ListingCategory.ACCOMMODATION -> {
                val primary = attributes.minNightlyRate?.let { "From ${formatCurrency(it.toLong(), cur)}/night" }
                    ?: attributes.accommodationType
                val secondary = attributes.totalRooms?.let { "$it Rooms" } ?: attributes.boardBasis
                primary to secondary
            }
            ListingCategory.RESIDENTIAL -> {
                val priceStr = attributes.price?.let {
                    val suffix = if (attributes.saleOrRent.equals("Rent", true)) (attributes.pricePeriod ?: "/mo") else ""
                    "${formatCurrency(it, cur)}$suffix"
                } ?: attributes.saleOrRent?.let { "For $it" }
                val specs = listOfNotNull(
                    attributes.bedrooms?.let { "$it Bed" },
                    attributes.bathrooms?.let { "$it Bath" },
                    attributes.floorArea?.let { "$it sqm" },
                ).joinToString(" · ").ifEmpty { attributes.propertyType }
                priceStr to specs
            }
            ListingCategory.VENUE -> {
                val primary = attributes.maxTotalCapacity?.let { "Up to $it guests" } ?: attributes.venueType
                val secondary = attributes.parkingCapacity?.let { "$it Parking" } ?: attributes.cateringPolicy
                primary to secondary
            }
            ListingCategory.FARM -> {
                val priceStr = attributes.askingPrice?.let { formatCurrency(it, cur) }
                val primary = priceStr ?: attributes.farmSize
                val secondary = if (priceStr != null) attributes.farmSize ?: attributes.tenureType else attributes.tenureType
                primary to secondary
            }
            ListingCategory.EDUCATION -> {
                val primary = attributes.institutionType ?: attributes.curriculum
                val secondary = attributes.numStudents?.let { "${NumberFormat.getIntegerInstance(Locale.US).format(it)} Students" }
                    ?: attributes.boardingAvailable
                primary to secondary
            }
            ListingCategory.COMMERCIAL -> {
                val primary = attributes.transactionType ?: attributes.commercialPropertyType
                val secondary = attributes.totalLeasableArea ?: attributes.zoning
                primary to secondary
            }
        }
    }
}

fun formatCurrency(amount: Long?, currency: CurrencyCode = CurrencyCode.USD): String {
    if (amount == null || amount <= 0L) return ""
    val formatted = NumberFormat.getIntegerInstance(Locale.US).format(amount)
    return "${currency.symbol}$formatted"
}

fun normalizeKuulaEmbedUrl(raw: String): String? {
    val trimmed = raw.trim()
    if (!trimmed.startsWith("https://kuula.co/", ignoreCase = true) &&
        !trimmed.startsWith("https://www.kuula.co/", ignoreCase = true)
    ) {
        return null
    }
    val normalized = trimmed.replace("/post/", "/share/", ignoreCase = true)
    return if ("?" in normalized) normalized else "$normalized?logo=1&info=1&fs=1&vr=1&sd=1&thumbs=1"
}

data class EnquiryPayload(
    val propertyId: String,
    val name: String,
    val email: String?,
    val phone: String?,
    val message: String,
)
