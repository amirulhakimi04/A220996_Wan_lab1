package com.example.a220996_wan_lab1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Light Mode Color Palette ───────────────────────────────────────────────
private val AppBackground  = Color(0xFFF8F9FA)
private val AppAccent      = Color(0xFFE3F2FD)
private val AppCard        = Color(0xFFFFFFFF)
private val AppPrimary     = Color(0xFF1565C0)
private val AppPrimaryDark = Color(0xFF0D47A1)
private val AppText        = Color(0xFF1A1A1A)
private val AppSubtext     = Color(0xFF757575)
private val AppBorder      = Color(0xFFE0E0E0)

// ── Data Classes ───────────────────────────────────────────────────────────
data class ServiceItem(val iconRes: Int, val title: String, val subtitle: String, val tint: Boolean = false)
data class NavItem(val iconRes: Int, val label: String, val tint: Boolean = false)

//  Activity
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NextStopTheme {
                RailHomeScreen()
            }
        }
    }
}

//  Theme
@Composable
fun NextStopTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            background   = AppBackground,
            surface      = AppCard,
            primary      = AppPrimary,
            onPrimary    = Color.White,
            onBackground = AppText,
            onSurface    = AppText
        ),
        content = content
    )
}

// Root Screen
@Composable
fun RailHomeScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                HeaderSection()
                Spacer(modifier = Modifier.height(20.dp))
                JourneySearchBar()
                Spacer(modifier = Modifier.height(16.dp))
                WalletCard()
                Spacer(modifier = Modifier.height(24.dp))
                ServicesSection()
                Spacer(modifier = Modifier.height(24.dp))
                PromoSection()
                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            BottomNavBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    }
}

//  Header with Background Image
@Composable
fun HeaderSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {

        Image(
            painter = painterResource(id = R.drawable.header_bg),
            contentDescription = "Header Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dark overlay so text is readable on top of image
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.35f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.55f)
                        )
                    )
                )
        )

        // Text content on top
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Good morning,",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Amirul Hakimi",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AH",
                    color = AppPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

//  Journey Search Bar
@Composable
fun JourneySearchBar() {
    var destination by remember { mutableStateOf("") }
    var searched by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(AppCard)
            .padding(16.dp)
    ) {
        Text(
            text = "Where to?",
            color = AppSubtext,
            fontSize = 12.sp,
            letterSpacing = 0.5.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = destination,
            onValueChange = { destination = it },
            placeholder = {
                Text(
                    text = "Enter destination...",
                    color = AppSubtext,
                    fontSize = 14.sp
                )
            },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor   = AppAccent,
                unfocusedContainerColor = AppBackground,
                focusedTextColor        = AppText,
                unfocusedTextColor      = AppText,
                focusedIndicatorColor   = AppPrimary,
                unfocusedIndicatorColor = AppBorder,
                cursorColor             = AppPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                searched = destination
                destination = ""
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppPrimary,
                contentColor   = Color.White
            )
        ) {
            Text(
                text = "Search Journey",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        if (searched.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "🔍 Searching routes to: $searched",
                color = AppPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

//
// Wallet Card
@Composable
fun WalletCard() {
    Box(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(AppPrimary, AppPrimaryDark)
                )
            )
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MY WALLET",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 11.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "RM 0.00",
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                // Top-up button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .clickable { }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "TOP UP",
                        color = AppPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
            Spacer(modifier = Modifier.height(16.dp))

            // Quick actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                WalletAction(iconRes = R.drawable.ic_pay,      label = "Pay",     tint = false)
                WalletAction(iconRes = R.drawable.ic_bookings, label = "History", tint = true)
                WalletAction(iconRes = R.drawable.ic_offer,    label = "Rewards", tint = true)
            }
        }
    }
}

@Composable
fun WalletAction(iconRes: Int, label: String, tint: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { }
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            modifier = Modifier.size(24.dp),
            colorFilter = if (tint) ColorFilter.tint(Color.White) else null
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 11.sp,
            letterSpacing = 0.5.sp
        )
    }
}

//Services Grid
@Composable
fun ServicesSection() {
    val services = listOf(
        ServiceItem(R.drawable.ic_train, "ETS / Intercity", "Long-distance rail", tint = false),
        ServiceItem(R.drawable.ic_train, "KTM Komuter",     "City commuter",      tint = false),
        ServiceItem(R.drawable.ic_clock, "My Railtime",     "Live departures",    tint = false),
        ServiceItem(R.drawable.ic_plane, "Flight",          "Air travel",         tint = false)
    )

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Services",
                color = AppText,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.3.sp
            )
            Text(
                text = "See all →",
                color = AppPrimary,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            services.chunked(2).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowItems.forEach { item ->
                        ServiceCard(
                            item = item,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceCard(item: ServiceItem, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .shadow(3.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(AppCard)
            .border(
                width = 1.dp,
                color = AppBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { }
            .padding(16.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AppAccent),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = item.iconRes),
                    contentDescription = item.title,
                    modifier = Modifier.size(32.dp),
                    colorFilter = if (item.tint) ColorFilter.tint(AppPrimary) else null
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = item.title,
                color = AppText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 17.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.subtitle,
                color = AppSubtext,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

//Promo Section
@Composable
fun PromoSection() {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = "Promotions",
            color = AppText,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.3.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(AppPrimary, AppPrimaryDark)
                    )
                )
                .clickable { }
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "20% OFF",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ETS tickets this weekend",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Valid until 6 Apr 2026",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.4f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_offer),
                        contentDescription = "Promo",
                        modifier = Modifier.size(30.dp),
                        colorFilter = ColorFilter.tint(Color.White)
                    )
                }
            }
        }
    }
}

// ── Bottom Nav Bar ─────────────────────────────────────────────────────────
@Composable
fun BottomNavBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    val navItems = listOf(
        NavItem(R.drawable.ic_home,     "Home",     tint = true),
        NavItem(R.drawable.ic_bookings, "Bookings", tint = true),
        NavItem(R.drawable.ic_pay,      "Pay",      tint = false),
        NavItem(R.drawable.ic_profile,  "Profile",  tint = true)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(AppCard)
            .border(
                width = 1.dp,
                color = AppBorder,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(vertical = 12.dp, horizontal = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEachIndexed { index, item ->
                val isSelected = index == selectedTab
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) AppAccent else Color.Transparent)
                        .clickable { onTabSelected(index) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Image(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.label,
                        modifier = Modifier.size(24.dp),
                        colorFilter = if (item.tint) {
                            ColorFilter.tint(if (isSelected) AppPrimary else AppSubtext)
                        } else {
                            if (isSelected) null else ColorFilter.tint(AppSubtext)
                        }
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.label,
                        color = if (isSelected) AppPrimary else AppSubtext,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ── Preview ────────────────────────────────────────────────────────────────
@Preview(showBackground = true, backgroundColor = 0xFFF8F9FA)
@Composable
fun RailHomeScreenPreview() {
    NextStopTheme {
        RailHomeScreen()
    }
}