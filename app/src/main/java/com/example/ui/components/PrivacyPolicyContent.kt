package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PolicyText = Color(0xFFF2F2F2)
private val PolicyMutedText = Color(0xFFB8B8B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        topBar = {
            Surface(
                color = Color.Black,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Settings",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Privacy Policy",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    HorizontalDivider(color = Color(0xFF303030))
                }
            }
        },
        containerColor = Color.Black,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        PrivacyPolicyContent(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

@Composable
fun PrivacyPolicyContent(modifier: Modifier = Modifier) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF111111))
                    .border(1.dp, Color(0xFF2A2A2A), RoundedCornerShape(18.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Privacy Policy for AGEN Browser",
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolicyText
                    )
                    Text(
                        text = "Last Updated: December 13, 2026",
                        fontSize = 13.sp,
                        color = PolicyMutedText
                    )
                }

                PolicyParagraph(
                    "AGEN Browser (com.agen.browser) is developed with a strong commitment to user privacy, local data control, and transparency. This Privacy Policy explains how information is handled when you use AGEN Browser on Android."
                )

                PolicySection("1. Information Stored Locally on Your Device") {
                    PolicyParagraph(
                        "AGEN Browser is designed to keep your core browsing data local on your device rather than uploading it to developer-owned servers. Data stored locally on your device may include:"
                    )
                    PolicyBullet("Browsing history, bookmarks, downloads records, and quick shortcuts.")
                    PolicyBullet("Browser settings, theme preferences, and isolated user profiles.")
                    PolicyBullet("Website cookies, site data, and cache managed through Android WebView / AndroidX WebKit according to your privacy settings and profile isolation.")
                    PolicyParagraph(
                        "You can clear browsing data and cache or remove profile data at any time through the browser's settings or menu."
                    )
                }

                PolicySection("2. Anonymous Usage Statistics (DAU / MAU)") {
                    PolicyParagraph(
                        "To understand overall app adoption, daily/monthly active usage, and stability without tracking individual users or browsing activity, AGEN Browser may send a minimal, anonymous activity signal (such as an app_active event and app version) via a privacy-focused analytics configuration (Aptabase), subject to your settings."
                    )
                    PolicyBullet(
                        "This signal does not collect your browsing history, visited URLs, search queries, page contents, contacts, or advertising IDs."
                    )
                    PolicyBullet(
                        "You can disable or control anonymous usage statistics in the browser's settings."
                    )
                }

                PolicySection("3. Network Requests, Search, Weather, and Optional AI") {
                    PolicyParagraph(
                        "Because AGEN Browser is a web browser, network connections occur when you interact with the web or enabled features:"
                    )
                    PolicyParagraph(
                        "Websites & Search Engines: When you search or open a webpage, your device connects directly to the search engine or website you choose. Their own privacy policies govern how those external sites handle your requests."
                    )
                    PolicyParagraph(
                        "Weather & Optional Features: If weather information or optional features (such as an AI assistant when invoked) are used, requests are sent to fulfill the feature you interact with. Do not submit sensitive personal data in queries if you do not wish it processed by the selected service."
                    )
                }

                PolicySection("4. Permissions") {
                    PolicyParagraph(
                        "AGEN Browser requests only permissions needed for its browser capabilities (such as internet access to load pages and storage/download access when saving files). No background surveillance or unauthorized personal data harvesting is performed."
                    )
                }

                PolicySection("5. Children's Privacy") {
                    PolicyParagraph(
                        "AGEN Browser is not intended to knowingly collect personal information from children in violation of applicable laws. If you believe personal data was inadvertently shared through a support channel, please contact the developer so it can be addressed."
                    )
                }

                PolicySection("6. Changes to This Privacy Policy") {
                    PolicyParagraph(
                        "We may update this Privacy Policy from time to time to reflect feature updates, legal requirements, or store review standards. The \"Last Updated\" date above will be revised whenever material changes are made."
                    )
                }

                PolicySection("7. Contact") {
                    PolicyParagraph(
                        "For questions or privacy inquiries regarding AGEN Browser, please reach out through the official project repository or support channel listed on the store listing."
                    )
                }
            }
        }
    }
}

@Composable
private fun PolicySection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = PolicyText
        )
        content()
    }
}

@Composable
private fun PolicyParagraph(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        color = PolicyMutedText
    )
}

@Composable
private fun PolicyBullet(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = PolicyMutedText,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .padding(top = 8.dp)
                .size(5.dp)
        ) {}
        PolicyParagraph(text)
    }
}
