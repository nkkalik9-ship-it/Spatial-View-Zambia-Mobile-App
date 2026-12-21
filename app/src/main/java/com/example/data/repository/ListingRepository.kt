package com.example.data.repository

import com.example.BuildConfig
import com.example.data.SampleListingsData
import com.example.data.remote.EnquiryInsertDto
import com.example.data.remote.IncrementViewsRpcDto
import com.example.data.remote.PropertyRowDto
import com.example.data.remote.SupabaseApiService
import com.example.domain.model.CategoryAttributes
import com.example.domain.model.ContactInfo
import com.example.domain.model.CurrencyCode
import com.example.domain.model.EnquiryPayload
import com.example.domain.model.Listing
import com.example.domain.model.ListingCategory
import com.example.domain.model.TourLink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ListingRepository(
    private val api: SupabaseApiService?,
    private val supabaseUrl: String = BuildConfig.SUPABASE_URL,
    private val supabaseAnonKey: String = BuildConfig.SUPABASE_ANON_KEY,
    private val r2PublicUrl: String = BuildConfig.R2_PUBLIC_URL,
) {
    private val isRemoteConfigured: Boolean
        get() = api != null &&
            supabaseUrl.startsWith("https://") &&
            !supabaseUrl.contains("your-project-id") &&
            supabaseAnonKey.isNotBlank() &&
            !supabaseAnonKey.contains("your-supabase-anon-key")

    suspend fun fetchPublishedListings(): Result<List<Listing>> = withContext(Dispatchers.IO) {
        if (!isRemoteConfigured) {
            return@withContext Result.success(SampleListingsData.listings)
        }
        try {
            val rows = api!!.getPublishedProperties(
                apiKey = supabaseAnonKey,
                authorization = "Bearer $supabaseAnonKey",
            )
            if (rows.isEmpty()) {
                Result.success(SampleListingsData.listings)
            } else {
                Result.success(rows.map { mapDtoToListing(it) })
            }
        } catch (e: Exception) {
            // Fall back to bundled sample listings if offline or unconfigured
            Result.success(SampleListingsData.listings)
        }
    }

    suspend fun submitEnquiry(payload: EnquiryPayload): Result<Unit> = withContext(Dispatchers.IO) {
        if (payload.name.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Please enter your name."))
        }
        if (payload.email.isNullOrBlank() && payload.phone.isNullOrBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Please enter an email or phone number."))
        }
        if (payload.message.trim().length < 5) {
            return@withContext Result.failure(IllegalArgumentException("Please include a brief message."))
        }
        if (!isRemoteConfigured) {
            return@withContext Result.success(Unit)
        }
        return@withContext try {
            val response = api!!.submitEnquiry(
                apiKey = supabaseAnonKey,
                authorization = "Bearer $supabaseAnonKey",
                payload = EnquiryInsertDto(
                    propertyId = payload.propertyId,
                    name = payload.name.trim(),
                    email = payload.email?.trim()?.takeIf { it.isNotEmpty() },
                    phone = payload.phone?.trim()?.takeIf { it.isNotEmpty() },
                    message = payload.message.trim(),
                ),
            )
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("Unable to send enquiry (${response.code()})."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun incrementViews(propertyId: String) = withContext(Dispatchers.IO) {
        if (!isRemoteConfigured || propertyId.isBlank()) return@withContext
        runCatching {
            api!!.incrementPropertyViews(
                apiKey = supabaseAnonKey,
                authorization = "Bearer $supabaseAnonKey",
                payload = IncrementViewsRpcDto(propertyId),
            )
        }
    }

    internal fun mapDtoToListing(row: PropertyRowDto): Listing {
        val attr = row.categoryAttributes.orEmpty()
        val contact = row.contactInfo.orEmpty()
        val primaryTour = row.tours?.firstOrNull()

        val roomPrices = (attr["roomCategories"] as? List<*>)
            ?.mapNotNull { (it as? Map<*, *>)?.get("price") as? Number }
            ?.map { it.toInt() }
            ?.filter { it > 0 }
            .orEmpty()

        val resolvedTour = primaryTour?.let {
            val r2 = it.r2BaseUrl ?: row.r2BaseUrl ?: r2PublicUrl.takeIf { url -> !url.contains("your-r2") }?.let { base -> "$base/tours/${it.id}" }
            TourLink(
                id = it.id,
                name = it.name ?: "${row.name} Tour",
                r2BaseUrl = r2,
                kuulaUrl = it.kuulaUrl ?: row.tourUrl?.takeIf { u -> u.contains("kuula.co") },
                tourSource = it.tourSource ?: row.tourSource ?: "r2",
                sceneCount = it.scenes?.size ?: 0,
            )
        } ?: row.tourUrl?.takeIf { it.contains("kuula.co") }?.let { kuula ->
            TourLink(
                id = "tour-${row.id}",
                name = "${row.name} Tour",
                kuulaUrl = kuula,
                tourSource = "kuula",
            )
        }

        return Listing(
            id = row.id,
            name = row.name,
            category = ListingCategory.fromDbValue(row.category),
            location = row.location,
            province = row.province,
            description = row.description.orEmpty(),
            imageUrl = row.image.orEmpty(),
            gallery = row.gallery.orEmpty(),
            featured = row.featured ?: false,
            rating = row.rating ?: 4.5,
            views = row.views ?: 0,
            isProject = row.isProject ?: false,
            status = row.status ?: "published",
            amenities = row.amenities.orEmpty(),
            attributes = CategoryAttributes(
                currency = CurrencyCode.fromRaw(attr["currency"] as? String),
                subcategory = attr["subcategory"] as? String,
                accommodationType = attr["accommodationType"] as? String,
                boardBasis = attr["boardBasis"] as? String,
                totalRooms = (attr["totalRooms"] as? Number)?.toInt(),
                minNightlyRate = roomPrices.minOrNull(),
                saleOrRent = attr["saleOrRent"] as? String,
                price = (attr["price"] as? Number)?.toLong(),
                pricePeriod = attr["pricePeriod"] as? String,
                propertyType = attr["propertyType"] as? String,
                furnishing = attr["furnishing"] as? String,
                titleType = attr["titleType"] as? String,
                floorArea = (attr["floorArea"] as? Number)?.toInt(),
                bedrooms = (attr["bedrooms"] as? Number)?.toInt(),
                bathrooms = (attr["bathrooms"] as? Number)?.toInt(),
                venueType = attr["venueType"] as? String,
                maxTotalCapacity = (attr["maxTotalCapacity"] as? Number)?.toInt(),
                parkingCapacity = (attr["parkingCapacity"] as? Number)?.toInt(),
                cateringPolicy = attr["cateringPolicy"] as? String,
                farmSize = attr["farmSize"] as? String,
                askingPrice = (attr["askingPrice"] as? Number)?.toLong(),
                tenureType = attr["tenureType"] as? String,
                waterRights = attr["waterRights"] as? String,
                institutionType = attr["institutionType"] as? String,
                curriculum = attr["curriculum"] as? String,
                accreditation = attr["accreditation"] as? String,
                boardingAvailable = attr["boardingAvailable"] as? String,
                numStudents = (attr["numStudents"] as? Number)?.toInt(),
                commercialPropertyType = attr["commercialPropertyType"] as? String,
                transactionType = attr["transactionType"] as? String,
                zoning = attr["zoning"] as? String,
                totalLeasableArea = attr["totalLeasableArea"] as? String,
            ),
            contactInfo = ContactInfo(
                person = contact["person"] as? String ?: "",
                phone = contact["phone"] as? String ?: "",
                email = contact["email"] as? String ?: "",
                website = contact["website"] as? String,
                address = contact["address"] as? String,
                hours = contact["hours"] as? String,
            ),
            tour = resolvedTour,
        )
    }
}
