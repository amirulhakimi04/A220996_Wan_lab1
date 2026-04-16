package com.example.a220996_wan_lab1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import com.example.a220996_wan_lab1.ui.theme.NextStopTheme
import com.example.a220996_wan_lab1.ui.theme.md_primary
import com.example.a220996_wan_lab1.ui.theme.md_primaryContainer
import com.example.a220996_wan_lab1.ui.theme.md_onPrimaryContainer
import com.example.a220996_wan_lab1.ui.theme.md_background
import com.example.a220996_wan_lab1.ui.theme.md_surface
import com.example.a220996_wan_lab1.ui.theme.md_onSurfaceVariant
import com.example.a220996_wan_lab1.ui.theme.md_outline
import com.example.a220996_wan_lab1.ui.theme.md_onBackground

//  Data Classes
data class ServiceItem(val iconRes: Int, val title: String, val subtitle: String, val description: String, val tint: Boolean = false)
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

//  Root Screen
@Composable
fun RailHomeScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(md_background)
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

// ── Header ─────────────────────────────────────────────────────────────────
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
                    color = md_primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}


@Composable
fun JourneySearchBar() {
    var destination by remember { mutableStateOf("") }
    var searched    by remember { mutableStateOf("") }


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = md_surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Where to?",
                color = md_onSurfaceVariant,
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
                        color = md_onSurfaceVariant,
                        fontSize = 14.sp
                    )
                },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor   = md_primaryContainer,
                    unfocusedContainerColor = md_background,
                    focusedTextColor        = md_onBackground,
                    unfocusedTextColor      = md_onBackground,
                    focusedIndicatorColor   = md_primary,
                    unfocusedIndicatorColor = md_outline,
                    cursorColor             = md_primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    searched    = destination
                    destination = ""
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = md_primary,
                    contentColor   = Color.White
                )
            ) {
                Text(
                    text = "Search Journey",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            // ── State result display ───────────────────────────────────
            if (searched.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "🔍 Searching routes to: $searched",
                    color = md_primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// ── Wallet Card (wrapped in Card) ──────────────────────────────────────────
@Composable
fun WalletCard() {
    // ── Task 2: Card composable wrapping the wallet ────────────────────────
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(md_primary, Color(0xFF0D47A1))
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
                            fontWeight = FontWeight.Bold
                        )
                    }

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
                            color = md_primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
                Spacer(modifier = Modifier.height(16.dp))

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
            fontSize = 11.sp
        )
    }
}

// ── Services Grid ──────────────────────────────────────────────────────────
@Composable
fun ServicesSection() {
    val services = listOf(
        ServiceItem(R.drawable.ic_train, "ETS / Intercity", "Long-distance rail", "Book intercity ETS trains across Malaysia with real-time seat availability.", tint = false),
        ServiceItem(R.drawable.ic_train, "KTM Komuter",     "City commuter",      "Commute within Klang Valley using KTM Komuter with live schedule updates.",  tint = false),
        ServiceItem(R.drawable.ic_clock, "My Railtime",     "Live departures",    "Check live departure and arrival times for all rail services near you.",     tint = false),
        ServiceItem(R.drawable.ic_plane, "Flight",          "Air travel",         "Search and book domestic and international flights at the best prices.",     tint = false)
    )

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Services",
                color = md_onBackground,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "See all →",
                color = md_primary,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            services.chunked(2).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowItems.forEach { item ->
                        // ── Task 3: Expandable Card Animation ─────────────
                        ExpandableServiceCard(
                            item = item,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size < 2) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

// ── Task 3: Expandable Service Card with Animation ─────────────────────────
@Composable
fun ExpandableServiceCard(item: ServiceItem, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }

    // ── Task 2: Card composable for service items ──────────────────────────
    Card(
        modifier = modifier
            .animateContentSize(animationSpec = tween(durationMillis = 300))
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = md_surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(md_primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = item.iconRes),
                    contentDescription = item.title,
                    modifier = Modifier.size(32.dp),
                    colorFilter = if (item.tint) ColorFilter.tint(md_primary) else null
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = item.title,
                color = md_onBackground,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = item.subtitle,
                color = md_onSurfaceVariant,
                fontSize = 11.sp
            )

            // ── Animated expand/collapse ───────────────────────────────
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(300)) + expandVertically(tween(300)),
                exit  = fadeOut(tween(200)) + shrinkVertically(tween(200))
            ) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = md_outline)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = item.description,
                        color = md_onSurfaceVariant,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = md_primary,
                            contentColor   = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Text(
                            text = "Book Now",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Tap hint
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (expanded) "▲ tap to close" else "▼ tap to expand",
                color = md_primary.copy(alpha = 0.6f),
                fontSize = 9.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ── Promo Section (wrapped in Card) ───────────────────────────────────────
@Composable
fun PromoSection() {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = "Promotions",
            color = md_onBackground,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(14.dp))

        // ── Task 2: Card composable for promo ─────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(md_primary, Color(0xFF0D47A1))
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
                            fontWeight = FontWeight.ExtraBold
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
                            .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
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

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = md_surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEachIndexed { index, item ->
                val isSelected = index == selectedTab
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) md_primaryContainer else Color.Transparent)
                        .clickable { onTabSelected(index) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Image(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.label,
                        modifier = Modifier.size(24.dp),
                        colorFilter = if (item.tint) {
                            ColorFilter.tint(if (isSelected) md_primary else md_onSurfaceVariant)
                        } else {
                            if (isSelected) null else ColorFilter.tint(md_onSurfaceVariant)
                        }
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.label,
                        color = if (isSelected) md_primary else md_onSurfaceVariant,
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