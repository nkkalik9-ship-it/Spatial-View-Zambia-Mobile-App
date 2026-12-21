package com.example

import com.example.data.SampleListingsData
import com.example.data.repository.ListingRepository
import com.example.domain.model.CurrencyCode
import com.example.domain.model.ListingCategory
import com.example.domain.model.formatCurrency
import com.example.domain.model.normalizeKuulaEmbedUrl
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ListingModelsTest {

    @Test
    fun formatCurrency_supportsUsdAndZmw() {
        assertEquals("$250,000", formatCurrency(250_000, CurrencyCode.USD))
        assertEquals("K4,200,000", formatCurrency(4_200_000, CurrencyCode.ZMW))
        assertEquals("", formatCurrency(0, CurrencyCode.USD))
    }

    @Test
    fun normalizeKuulaEmbedUrl_allowsKuulaAndRejectsUnsafeSchemes() {
        val normalized = normalizeKuulaEmbedUrl("https://kuula.co/post/5hKqX")
        assertTrue(normalized != null && normalized.startsWith("https://kuula.co/share/5hKqX?"))
        assertNull(normalizeKuulaEmbedUrl("javascript:alert(1)"))
        assertNull(normalizeKuulaEmbedUrl("https://evil.example.com/share/5hKqX"))
    }

    @Test
    fun repository_fallsBackToSampleListingsWhenUnconfigured() = runTest {
        val repo = ListingRepository(
            api = null,
            supabaseUrl = "https://your-project-id.supabase.co",
            supabaseAnonKey = "your-supabase-anon-key",
            r2PublicUrl = "https://your-r2-public-bucket.r2.dev",
        )
        val result = repo.fetchPublishedListings()
        assertTrue(result.isSuccess)
        assertEquals(SampleListingsData.listings.size, result.getOrNull()?.size)
        assertTrue(result.getOrNull()?.any { it.category == ListingCategory.ACCOMMODATION } == true)
    }
}
