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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


private val PetronasBlack    = Color(0xFF0A0A0A)
private val PetronasDarkTeal = Color(0xFF00403A)
private val PetronasTeal     = Color(0xFF00534C)
private val PetronasMint     = Color(0xFF00D2BE)
private val PetronasWhite    = Color(0xFFF5F5F5)
private val PetronasCard     = Color(0xFF162120)
private val PetronasSubtext  = Color(0xFF7AA8A4)


data class ServiceItem(val iconRes: Int, val title: String, val subtitle: String, val tint: Boolean = false)
data class NavItem(val iconRes: Int, val label: String, val tint: Boolean = false)


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RailAppTheme {
                RailHomeScreen()
            }
        }
    }
}


@Composable
fun RailAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background   = PetronasBlack,
            surface      = Color(0xFF111B1A),
            primary      = PetronasMint,
            onPrimary    = PetronasBlack,
            onBackground = PetronasWhite,
            onSurface    = PetronasWhite
        ),
        content = content
    )
}


@Composable
fun RailHomeScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PetronasBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                HeaderSection()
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


@Composable
fun HeaderSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PetronasDarkTeal, PetronasTeal, PetronasBlack),
                    startY = 0f,
                    endY = 600f
                )
            )
            .padding(horizontal = 24.dp)
            .padding(top = 56.dp, bottom = 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Good morning,",
                    color = PetronasSubtext,
                    fontSize = 13.sp,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Amirul Hakimi",
                    color = PetronasWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(PetronasMint),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AH",
                    color = PetronasBlack,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}


@Composable
fun ServicesSection() {
    // tint=true  → icon is black, apply white tint so it shows on dark background
    // tint=false → icon is colourful, show as-is
    val services = listOf(
        ServiceItem(R.drawable.ic_train,  "ETS / Intercity", "Long-distance rail", tint = false),
        ServiceItem(R.drawable.ic_train,  "KTM Komuter",     "City commuter",      tint = false),
        ServiceItem(R.drawable.ic_clock,  "My Railtime",     "Live departures",    tint = false),
        ServiceItem(R.drawable.ic_plane,  "Flight",          "Air travel",         tint = false)
    )

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Services",
                color = PetronasWhite,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.3.sp
            )
            Text(
                text = "See all →",
                color = PetronasMint,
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
            .clip(RoundedCornerShape(16.dp))
            .background(PetronasCard)
            .border(
                width = 1.dp,
                color = PetronasMint.copy(alpha = 0.12f),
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
                    .background(PetronasMint.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = item.iconRes),
                    contentDescription = item.title,
                    modifier = Modifier.size(32.dp),
                    colorFilter = if (item.tint) ColorFilter.tint(PetronasMint) else null
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = item.title,
                color = PetronasWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 17.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.subtitle,
                color = PetronasSubtext,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

// ── Promo Section ──────────────────────────────────────────────────────────
@Composable
fun PromoSection() {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = "Promotions",
            color = PetronasWhite,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.3.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(PetronasTeal, PetronasDarkTeal)
                    )
                )
                .border(
                    width = 1.dp,
                    color = PetronasMint.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(16.dp)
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
                        color = PetronasMint,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ETS tickets this weekend",
                        color = PetronasWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Valid until 6 Apr 2026",
                        color = PetronasSubtext,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(PetronasMint.copy(alpha = 0.15f))
                        .border(
                            width = 1.dp,
                            color = PetronasMint.copy(alpha = 0.4f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // ic_offer is black → apply white tint so it shows
                    Image(
                        painter = painterResource(id = R.drawable.ic_offer),
                        contentDescription = "Promo",
                        modifier = Modifier.size(30.dp),
                        colorFilter = ColorFilter.tint(PetronasMint)
                    )
                }
            }
        }
    }
}


@Composable
fun BottomNavBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    // ic_home, ic_bookings, ic_pay, ic_profile are black icons → tint=true
    // ic_pay is colourful → tint=false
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
            .clip(RoundedCornerShape(24.dp))
            .background(PetronasCard)
            .border(
                width = 1.dp,
                color = PetronasMint.copy(alpha = 0.15f),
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
                        .clickable { onTabSelected(index) }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Image(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.label,
                        modifier = Modifier.size(24.dp),
                        colorFilter = if (item.tint) {
                            // black icons: tint mint when selected, tint subtext when not
                            ColorFilter.tint(if (isSelected) PetronasMint else PetronasSubtext)
                        } else {
                            // colourful icons: no tint, just dim slightly when not selected
                            if (isSelected) null else ColorFilter.tint(PetronasSubtext)
                        }
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.label,
                        color = if (isSelected) PetronasMint else PetronasSubtext,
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
@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
fun RailHomeScreenPreview() {
    RailAppTheme {
        RailHomeScreen()
    }
}