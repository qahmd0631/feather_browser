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
                        "AGEN Browser is designed for local-first browsing. Core browser data stored on your device may include:"
                    )
                    PolicyBullet("Browsing history, open tabs and their session state, bookmarks, download records, and quick shortcuts.")
                    PolicyBullet("Browser settings, theme preferences, and isolated user profiles.")
                    PolicyBullet("Website cookies, site data, and cache managed through Android WebView / AndroidX WebKit according to your privacy settings and profile isolation.")
                    PolicyBullet("The latest BTC/USD price and 24-hour change cached by the Bitcoin Price Card.")
                    PolicyParagraph(
                        "Downloaded files are handled through Android's download facilities. AGEN Browser does not sell this local browsing data, use it to build behavioral advertising profiles, upload it to developer-owned servers, or share it for behavioral ad tracking. Websites you choose to visit still receive the network requests needed to load their pages, as described below."
                    )
                    PolicyParagraph(
                        "You can clear browsing data and cache or remove profile data at any time through the browser's settings or menu."
                    )
                    PolicyParagraph(
                        "Privacy & Security settings also include controls for tracking-parameter stripping, GPC/DNT signals, third-party cookies, and cookie banners."
                    )
                    PolicyParagraph(
                        "AGEN Browser does not silently alter websites or inject affiliate or referral codes into visited URLs."
                    )
                }

                PolicySection("2. Anonymous Usage Statistics (DAU / MAU)") {
                    PolicyParagraph(
                        "When enabled, AGEN Browser uses the Aptabase project key A-EU-4628308736 to send an app_active event no more than once every 24 hours. The app sends only the event name; it does not attach browsing history, visited URLs, search queries, page contents, profile data, or direct identifiers such as a name, email address, or advertising ID."
                    )
                    PolicyBullet(
                        "This signal is used for anonymous daily active usage measurement, not behavioral advertising or browsing-history tracking."
                    )
                    PolicyBullet(
                        "Aptabase and network providers may process standard technical request metadata, such as an IP address or app/device metadata, to deliver the analytics service."
                    )
                    PolicyBullet(
                        "You can turn anonymous usage statistics on or off in Settings under Privacy & Security."
                    )
                }

                PolicySection("3. Network Requests, Search, and Bitcoin Price Data") {
                    PolicyParagraph(
                        "Because AGEN Browser is a web browser, network connections occur when you visit websites, search, or use enabled online features."
                    )
                    PolicyParagraph(
                        "Websites & Search Engines: When you search (including using search suggestions) or open a webpage, your device sends the necessary query or page request to the selected search engine or website. Their own privacy policies govern how they handle those requests."
                    )
                    PolicyParagraph(
                        "Bitcoin Price Card: When enabled, the Home screen card requests the current BTC/USD price and 24-hour change from CoinGecko. It refreshes when shown, every 10 minutes while visible and the app is in the foreground, or when you tap refresh. The request contains only the Bitcoin/USD market-data parameters required for the quote, plus standard connection metadata such as an IP address and the app's User-Agent; it does not include browsing history, visited URLs, search queries, or profile information. A configured profile proxy is used when available. The returned quote is cached locally for offline display. You can turn off the card in Settings under Appearance & Theme."
                    )
                    PolicyParagraph(
                        "Optional AI or news services are not part of the current app features described here. If introduced, requests will be made only when the feature is enabled and used, and only the information needed to fulfill that request will be sent to the selected provider; its privacy terms will apply."
                    )
                }

                PolicySection("4. Permissions") {
                    PolicyParagraph(
                        "AGEN Browser requests permissions needed for internet access and network state, and for media playback and its notifications. Downloads use Android's download facilities. The app does not request location or contacts permissions, and does not perform background surveillance or unauthorized personal data harvesting."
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

                PolicySection("8. Open-Source Licenses") {
                    PolicyParagraph(
                        "AGEN Browser builds upon open-source software, including the Feather Browser project licensed under the MIT License. The upstream copyright attribution (Copyright (c) 2026 Neion) and complete license notice are documented in the repository's NOTICE and LICENSE files."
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
