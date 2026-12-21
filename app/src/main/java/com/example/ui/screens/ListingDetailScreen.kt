package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.model.EnquiryPayload
import com.example.domain.model.Listing

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ListingDetailScreen(
    listing: Listing,
    isBookmarked: Boolean,
    enquiryStatus: String?,
    onBack: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onStartTour: (String) -> Unit,
    onSubmitEnquiry: (EnquiryPayload) -> Unit,
    onClearEnquiryStatus: () -> Unit,
    onViewRecorded: () -> Unit,
) {
    var showEnquirySheet by remember { mutableStateOf(false) }

    LaunchedEffect(listing.id) {
        onViewRecorded()
    }

    val tourUrl = listing.effectiveTourWebUrl()
    val (primaryHighlight, secondaryHighlight) = listing.keyHighlight()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = listing.category.shortLabel, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onBookmarkToggle, modifier = Modifier.testTag("detail_bookmark_btn")) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Toggle bookmark",
                            tint = if (isBookmarked) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            AsyncImage(
                model = listing.imageUrl,
                contentDescription = listing.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
            )

            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = listing.category.dbValue.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = listing.name, style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${listing.location}, ${listing.province} Province",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (!primaryHighlight.isNullOrBlank() || !secondaryHighlight.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (!primaryHighlight.isNullOrBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = primaryHighlight,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                        if (!secondaryHighlight.isNullOrBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = secondaryHighlight,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    if (tourUrl != null) {
                        Button(
                            onClick = { onStartTour(tourUrl) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("detail_start_tour_btn"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.start_360_tour))
                        }
                    } else {
                        OutlinedButton(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Text(stringResource(R.string.tour_unavailable))
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            onClearEnquiryStatus()
                            showEnquirySheet = true
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("detail_enquire_btn"),
                    ) {
                        Text(stringResource(R.string.enquire_now))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text(text = listing.description, style = MaterialTheme.typography.bodyMedium)

                if (listing.amenities.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Amenities & Features", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listing.amenities.forEach { amenity ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = amenity,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                if (listing.contactInfo.person.isNotBlank() || listing.contactInfo.phone.isNotBlank()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Contact", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    if (listing.contactInfo.person.isNotBlank()) {
                        Text(text = listing.contactInfo.person, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (listing.contactInfo.phone.isNotBlank()) {
                        Text(
                            text = listing.contactInfo.phone,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (listing.contactInfo.email.isNotBlank()) {
                        Text(
                            text = listing.contactInfo.email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    if (showEnquirySheet) {
        ModalBottomSheet(onDismissRequest = { showEnquirySheet = false }) {
            EnquirySheetContent(
                listingName = listing.name,
                enquiryStatus = enquiryStatus,
                onSubmit = { name, email, phone, msg ->
                    onSubmitEnquiry(
                        EnquiryPayload(
                            propertyId = listing.id,
                            name = name,
                            email = email,
                            phone = phone,
                            message = msg,
                        )
                    )
                },
                onClose = { showEnquirySheet = false },
            )
        }
    }
}

@Composable
private fun EnquirySheetContent(
    listingName: String,
    enquiryStatus: String?,
    onSubmit: (String, String, String, String) -> Unit,
    onClose: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(text = "Enquire about $listingName", style = MaterialTheme.typography.titleMedium)

        if (enquiryStatus == "SENT") {
            Text(
                text = "Your enquiry has been sent. Our Zambia team will respond shortly.",
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Done")
            }
        } else {
            if (!enquiryStatus.isNullOrBlank()) {
                Text(
                    text = enquiryStatus,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Your Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("enquiry_name_input"),
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone / WhatsApp") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Message *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("enquiry_message_input"),
            )
            Button(
                onClick = { onSubmit(name, email, phone, message) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("enquiry_submit_btn"),
            ) {
                Text("Send Enquiry")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
