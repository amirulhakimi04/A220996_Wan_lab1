package com.example.a220996_wan_lab3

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a220996_wan_lab3.ui.theme.NextStopTheme
import com.example.a220996_wan_lab3.ui.theme.md_background
import com.example.a220996_wan_lab3.ui.theme.md_onBackground
import com.example.a220996_wan_lab3.ui.theme.md_onSurfaceVariant
import com.example.a220996_wan_lab3.ui.theme.md_outline
import com.example.a220996_wan_lab3.ui.theme.md_primary
import com.example.a220996_wan_lab3.ui.theme.md_primaryContainer
import com.example.a220996_wan_lab3.ui.theme.md_surface
import androidx.compose.runtime.collectAsState
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

// ── Data Classes ───────────────────────────────────────────────────────────
data class ServiceItem(
    val iconRes:     Int,
    val title:       String,
    val subtitle:    String,
    val description: String,
    val route:       String,
    val tint:        Boolean = false
)
data class NavItem(val iconRes: Int, val label: String, val tint: Boolean = false)


data class BookingData(
    val passengerName: String = "",
    val origin:        String = "",
    val destination:   String = "",
    val travelDate:    String = "",
    val serviceType:   String = "",
    val seatClass:     String = ""
)
// ── Screen Routes ──────────────────────────────────────────────────────────
object Routes {
    const val HOME          = "home"
    const val BOOKING_FORM  = "booking_form/{serviceType}"
    const val BOOKING_PREVIEW = "booking_preview"
    const val TRIP_DETAILS  = "trip_details"
    const val PROFILE          = "profile"
    const val BOOKING_HISTORY  = "booking_history"
    const val COMMUNITY_BOARD  = "community_board"
    const val NEARBY_STATIONS  = "nearby_stations"
}

// ── Activity ───────────────────────────────────────────────────────────────
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NextStopTheme {
                NextStopApp()
            }
        }
    }
}

// ── Task 1: Navigation Host — defines all screens and routes ───────────────
@Composable
fun NextStopApp() {
    val navController   = rememberNavController()
    val bookingViewModel: BookingViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        // Screen 1 — Home
        composable(Routes.HOME) {
            HomeScreen(navController = navController)
        }

        // Screen 2 — Booking Form
        composable(Routes.BOOKING_FORM) { backStackEntry ->
            val serviceType = backStackEntry.arguments?.getString("serviceType") ?: ""
            BookingFormScreen(
                navController   = navController,
                viewModel       = bookingViewModel,
                serviceType     = serviceType
            )
        }

        // Screen 3 — Booking Preview
        composable(Routes.BOOKING_PREVIEW) {
            BookingPreviewScreen(
                navController = navController,
                viewModel     = bookingViewModel
            )
        }

        // Screen 4 — Trip Details
        composable(Routes.TRIP_DETAILS) {
            TripDetailsScreen(
                navController = navController,
                viewModel     = bookingViewModel
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(navController = navController, viewModel = bookingViewModel)
        }

        composable(Routes.BOOKING_HISTORY) {
            BookingHistoryScreen(navController = navController, viewModel = bookingViewModel)
        }

        composable(Routes.COMMUNITY_BOARD) {
            CommunityBoardScreen(navController = navController, viewModel = bookingViewModel)
        }

        composable(Routes.NEARBY_STATIONS) {
            NearbyStationsScreen(navController = navController, viewModel = bookingViewModel)
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// SCREEN 1 — HOME
// ═══════════════════════════════════════════════════════════════════════════
@Composable
fun HomeScreen(navController: NavController) {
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
                ServicesSection(navController = navController)
                Spacer(modifier = Modifier.height(24.dp))
                PromoSection()
                Spacer(modifier = Modifier.height(16.dp))
                CommunityBoardButton(navController = navController)
                Spacer(modifier = Modifier.height(12.dp))
                NearbyStationsButton(navController = navController)
                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            BottomNavBar(
                selectedTab    = selectedTab,
                onTabSelected  = { selectedTab = it },
                navController  = navController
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
            painter            = painterResource(id = R.drawable.header_bg),
            contentDescription = "Header Background",
            contentScale       = ContentScale.Crop,
            modifier           = Modifier.fillMaxSize()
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
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Good morning,",  color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                Text(text = "Amirul Hakimi",  color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "AH", color = md_primary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

// ── Journey Search Bar ─────────────────────────────────────────────────────
@Composable
fun JourneySearchBar() {
    var destination by remember { mutableStateOf("") }
    var searched    by remember { mutableStateOf("") }

    Card(
        modifier  = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors    = CardDefaults.cardColors(containerColor = md_surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Where to?", color = md_onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value          = destination,
                onValueChange  = { destination = it },
                placeholder    = { Text(text = "Enter destination...", color = md_onSurfaceVariant, fontSize = 14.sp) },
                singleLine     = true,
                colors         = TextFieldDefaults.colors(
                    focusedContainerColor   = md_primaryContainer,
                    unfocusedContainerColor = md_background,
                    focusedTextColor        = md_onBackground,
                    unfocusedTextColor      = md_onBackground,
                    focusedIndicatorColor   = md_primary,
                    unfocusedIndicatorColor = md_outline,
                    cursorColor             = md_primary
                ),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { searched = destination; destination = "" },
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(10.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = md_primary, contentColor = Color.White)
            ) {
                Text(text = "Search Journey", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            if (searched.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "🔍 Searching routes to: $searched", color = md_primary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

// ── Wallet Card ─────────────────────────────────────────────────────
@Composable
fun WalletCard() {
    Card(
        modifier  = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape     = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.linearGradient(colors = listOf(md_primary, Color(0xFF0D47A1))))
                .padding(20.dp)
        ) {
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(text = "MY WALLET", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "RM 0.00", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).clickable { }.padding(horizontal = 18.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "TOP UP", color = md_primary, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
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
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { }) {
        Image(painter = painterResource(id = iconRes), contentDescription = label, modifier = Modifier.size(24.dp), colorFilter = if (tint) ColorFilter.tint(Color.White) else null)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
    }
}

// ── Services Section ───────────────────────────────────────────────────────
@Composable
fun ServicesSection(navController: NavController) {
    val services = listOf(
        ServiceItem(R.drawable.ic_train, "ETS / Intercity", "Long-distance rail", "Book intercity ETS trains across Malaysia with real-time seat availability.", route = "ETS"),
        ServiceItem(R.drawable.ic_train, "KTM Komuter",     "City commuter",      "Commute within Klang Valley using KTM Komuter with live schedule updates.",  route = "KTM"),
        ServiceItem(R.drawable.ic_clock, "My Railtime",     "Live departures",    "Check live departure and arrival times for all rail services near you.",     route = "Railtime"),
        ServiceItem(R.drawable.ic_plane, "Flight",          "Air travel",         "Search and book domestic and international flights at the best prices.",     route = "Flight")
    )

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Services", color = md_onBackground, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(text = "See all →", color = md_primary, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            services.chunked(2).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowItems.forEach { item ->
                        ExpandableServiceCard(item = item, modifier = Modifier.weight(1f), navController = navController)
                    }
                    if (rowItems.size < 2) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun ExpandableServiceCard(item: ServiceItem, modifier: Modifier = Modifier, navController: NavController) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier  = modifier.animateContentSize(animationSpec = tween(300)).clickable { expanded = !expanded },
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors    = CardDefaults.cardColors(containerColor = md_surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(md_primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Image(painter = painterResource(id = item.iconRes), contentDescription = item.title, modifier = Modifier.size(32.dp), colorFilter = if (item.tint) ColorFilter.tint(md_primary) else null)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = item.title,    color = md_onBackground,    fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(text = item.subtitle, color = md_onSurfaceVariant, fontSize = 11.sp)

            AnimatedVisibility(
                visible = expanded,
                enter   = fadeIn(tween(300)) + expandVertically(tween(300)),
                exit    = fadeOut(tween(200)) + shrinkVertically(tween(200))
            ) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = md_outline)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = item.description, color = md_onSurfaceVariant, fontSize = 11.sp, lineHeight = 16.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    // ── Task 1: Navigate to Booking Form Screen ────────
                    Button(
                        onClick  = { navController.navigate("booking_form/${item.route}") },
                        modifier = Modifier.fillMaxWidth(),
                        shape    = RoundedCornerShape(8.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = md_primary, contentColor = Color.White),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Text(text = "Book Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text     = if (expanded) "▲ tap to close" else "▼ tap to expand",
                color    = md_primary.copy(alpha = 0.6f),
                fontSize = 9.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ── Promo Section ──────────────────────────────────────────────────────────
@Composable
fun PromoSection() {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(text = "Promotions", color = md_onBackground, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(14.dp))
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(Brush.horizontalGradient(colors = listOf(md_primary, Color(0xFF0D47A1))))
                    .clickable { }.padding(20.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "20% OFF",                 color = Color.White,                    fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "ETS tickets this weekend", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = "Valid until 6 Apr 2026",  color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                    }
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)).border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(painter = painterResource(id = R.drawable.ic_offer), contentDescription = "Promo", modifier = Modifier.size(30.dp), colorFilter = ColorFilter.tint(Color.White))
                    }
                }
            }
        }
    }
}

// ── Bottom Nav Bar ─────────────────────────────────────────────────────────
@Composable
fun BottomNavBar(selectedTab: Int, onTabSelected: (Int) -> Unit, navController: NavController) {
    val navItems = listOf(
        NavItem(R.drawable.ic_home,     "Home",     tint = true),
        NavItem(R.drawable.ic_bookings, "Bookings", tint = true),
        NavItem(R.drawable.ic_pay,      "Pay",      tint = false),
        NavItem(R.drawable.ic_profile,  "Profile",  tint = true)
    )

    Card(
        modifier  = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        shape     = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors    = CardDefaults.cardColors(containerColor = md_surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            navItems.forEachIndexed { index, item ->
                val isSelected = index == selectedTab
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) md_primaryContainer else Color.Transparent)
                        .clickable {
                            onTabSelected(index)
                            // 👇 Navigate based on tab index
                            when (index) {
                                0 -> navController.navigate(Routes.HOME)
                                1 -> navController.navigate(Routes.BOOKING_HISTORY)
                                3 -> navController.navigate(Routes.PROFILE)
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Image(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.label,
                        modifier = Modifier.size(24.dp),
                        colorFilter = if (item.tint)
                            ColorFilter.tint(if (isSelected) md_primary else md_onSurfaceVariant)
                        else
                            if (isSelected) null else ColorFilter.tint(md_onSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text       = item.label,
                        color      = if (isSelected) md_primary else md_onSurfaceVariant,
                        fontSize   = 10.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign  = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// SCREEN 2 — BOOKING FORM
// ═══════════════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingFormScreen(
    navController: NavController,
    viewModel:     BookingViewModel,
    serviceType:   String
) {
    val booking = viewModel.bookingData

    // Pre-fill service type from navigation argument
    LaunchedEffect(serviceType) {
        viewModel.updateServiceType(serviceType)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text(text = "Book $serviceType", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = md_primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(md_background)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Matric number visible on form ──────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(12.dp),
                colors   = CardDefaults.cardColors(containerColor = md_primaryContainer)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "NextStop Booking", color = md_primary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(text = "A220996 — Amirul Hakimi", color = md_onSurfaceVariant, fontSize = 12.sp)
                    }
                    Text(text = serviceType, color = md_primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // ── Form fields ────────────────────────────────────────────
            FormField(
                label    = "Passenger Name",
                value    = booking.passengerName,
                onValueChange = { viewModel.updatePassengerName(it) },
                placeholder = "Enter your full name"
            )

            FormField(
                label    = "From (Origin)",
                value    = booking.origin,
                onValueChange = { viewModel.updateOrigin(it) },
                placeholder = "e.g. KL Sentral"
            )

            FormField(
                label    = "To (Destination)",
                value    = booking.destination,
                onValueChange = { viewModel.updateDestination(it) },
                placeholder = "e.g. Penang"
            )

            FormField(
                label    = "Travel Date",
                value    = booking.travelDate,
                onValueChange = { viewModel.updateTravelDate(it) },
                placeholder = "e.g. 25 Apr 2026"
            )

            FormField(
                label    = "Seat Class",
                value    = booking.seatClass,
                onValueChange = { viewModel.updateSeatClass(it) },
                placeholder = "e.g. Economy / Business"
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ── Navigate to Preview Screen ─────────────────────────────
            Button(
                onClick  = { navController.navigate(Routes.BOOKING_PREVIEW) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = md_primary, contentColor = Color.White),
                enabled  = booking.passengerName.isNotEmpty() && booking.destination.isNotEmpty()
            ) {
                Text(text = "Preview Booking", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun FormField(label: String, value: String, onValueChange: (String) -> Unit, placeholder: String) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors    = CardDefaults.cardColors(containerColor = md_surface)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(text = label, color = md_onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(6.dp))
            TextField(
                value         = value,
                onValueChange = onValueChange,
                placeholder   = { Text(text = placeholder, color = md_onSurfaceVariant, fontSize = 14.sp) },
                singleLine    = true,
                colors        = TextFieldDefaults.colors(
                    focusedContainerColor   = md_primaryContainer,
                    unfocusedContainerColor = md_background,
                    focusedTextColor        = md_onBackground,
                    unfocusedTextColor      = md_onBackground,
                    focusedIndicatorColor   = md_primary,
                    unfocusedIndicatorColor = md_outline,
                    cursorColor             = md_primary
                ),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// SCREEN 3 — BOOKING PREVIEW
// ═══════════════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingPreviewScreen(navController: NavController, viewModel: BookingViewModel) {
    val booking      = viewModel.bookingData
    val weather      by viewModel.weatherData.collectAsState()
    val weatherLoading by viewModel.weatherLoading.collectAsState()
    val weatherError by viewModel.weatherError.collectAsState()

    // Fetch weather when screen opens
    LaunchedEffect(booking.destination) {
        if (booking.destination.isNotEmpty()) {
            viewModel.fetchWeather(booking.destination)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Booking Preview", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor             = md_primary,
                    titleContentColor          = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(md_background)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Booking Ticket Card ────────────────────────────────────
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .background(Brush.linearGradient(colors = listOf(md_primary, Color(0xFF0D47A1))))
                        .padding(24.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "NEXTSTOP BOOKING",  color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = booking.serviceType, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(12.dp))
                        PreviewRow(label = "Passenger", value = booking.passengerName)
                        PreviewRow(label = "From",      value = booking.origin)
                        PreviewRow(label = "To",        value = booking.destination)
                        PreviewRow(label = "Date",      value = booking.travelDate)
                        PreviewRow(label = "Class",     value = booking.seatClass)
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Matric: A220996", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                    }
                }
            }

            // ── Weather Card ───────────────────────────────────────────
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors    = CardDefaults.cardColors(containerColor = md_surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text       = "🌤 Weather at Destination",
                        color      = md_onBackground,
                        fontSize   = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    when {
                        // Loading state
                        weatherLoading -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = md_primary, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Fetching weather...", color = md_onSurfaceVariant, fontSize = 13.sp)
                            }
                        }

                        // Error state
                        weatherError != null -> {
                            Text(text = "⚠️ $weatherError", color = Color(0xFFBA1A1A), fontSize = 13.sp)
                        }

                        // Success state
                        weather != null -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text       = "${weather!!.main.temp.toInt()}°C",
                                        color      = md_primary,
                                        fontSize   = 32.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text     = weather!!.weather.firstOrNull()?.description?.replaceFirstChar { it.uppercase() } ?: "",
                                        color    = md_onSurfaceVariant,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text     = "Feels like ${weather!!.main.feels_like.toInt()}°C",
                                        color    = md_onSurfaceVariant,
                                        fontSize = 12.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(text = "💧 ${weather!!.main.humidity}%",    color = md_onSurfaceVariant, fontSize = 12.sp)
                                    Text(text = "💨 ${weather!!.wind.speed} m/s",    color = md_onSurfaceVariant, fontSize = 12.sp)
                                    Text(text = "📍 ${weather!!.name}",              color = md_primary,         fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        // Default state
                        else -> {
                            Text(text = "Enter a destination to see weather info.", color = md_onSurfaceVariant, fontSize = 13.sp)
                        }
                    }
                }
            }

            // ── Buttons ────────────────────────────────────────────────
            Button(
                onClick  = {
                    viewModel.confirmBooking()
                    navController.navigate(Routes.TRIP_DETAILS)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = md_primary, contentColor = Color.White)
            ) {
                Text(text = "Confirm Booking", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            OutlinedButton(
                onClick  = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Edit Details", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = md_primary)
            }
        }
    }
}

@Composable
fun PreviewRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
        Text(text = value.ifEmpty { "-" }, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// SCREEN 4 — TRIP DETAILS (CONFIRMED)
// ═══════════════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailsScreen(navController: NavController, viewModel: BookingViewModel) {
    val booking = viewModel.bookingData

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text(text = "Trip Confirmed!", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = md_primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(md_background)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // ── Success Badge ──────────────────────────────────────────
            Box(
                modifier = Modifier.size(80.dp).clip(CircleShape).background(md_primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "✓", color = md_primary, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
            }

            Text(text = "Booking Confirmed!", color = md_primary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(text = "Your trip has been successfully booked.", color = md_onSurfaceVariant, fontSize = 13.sp, textAlign = TextAlign.Center)

            // ── Trip Summary Card ──────────────────────────────────────
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors    = CardDefaults.cardColors(containerColor = md_surface)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Trip Summary", color = md_onBackground, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    HorizontalDivider(color = md_outline)
                    TripDetailRow(label = "Service",    value = booking.serviceType)
                    TripDetailRow(label = "Passenger",  value = booking.passengerName)
                    TripDetailRow(label = "From",       value = booking.origin)
                    TripDetailRow(label = "To",         value = booking.destination)
                    TripDetailRow(label = "Date",       value = booking.travelDate)
                    TripDetailRow(label = "Class",      value = booking.seatClass)
                    HorizontalDivider(color = md_outline)
                    Text(text = "Booking ID: NS-${booking.passengerName.take(3).uppercase()}-2026", color = md_onSurfaceVariant, fontSize = 11.sp)
                    Text(text = "Matric: A220996", color = md_onSurfaceVariant, fontSize = 11.sp)
                }
            }

            // ── Back to Home Button ────────────────────────────────────
            Button(
                onClick  = {
                    viewModel.clearBooking()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = md_primary, contentColor = Color.White)
            ) {
                Text(text = "Back to Home", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// SCREEN 5 — PROFILE SCREEN
// ═══════════════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, viewModel: BookingViewModel) {
    val booking = viewModel.bookingData
    val history by viewModel.bookingHistory.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor         = md_primary,
                    titleContentColor      = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(md_background)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Avatar & Name ──────────────────────────────────────────
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(20.dp),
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
                        .padding(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text       = "AH",
                                color      = md_primary,
                                fontSize   = 28.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text       = "Amirul Hakimi",
                            color      = Color.White,
                            fontSize   = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text     = "A220996",
                            color    = Color.White.copy(alpha = 0.75f),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // ── User Info Card ─────────────────────────────────────────
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                colors    = CardDefaults.cardColors(containerColor = md_surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text       = "Personal Info",
                        color      = md_onBackground,
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider(color = md_outline)
                    ProfileInfoRow(label = "Full Name",   value = "Amirul Hakimi")
                    ProfileInfoRow(label = "Matric No",   value = "A220996")
                    ProfileInfoRow(label = "Email",       value = "amirul@student.utm.my")
                    ProfileInfoRow(label = "Phone",       value = "+60 12-345 6789")
                }
            }

            // ── Trip Stats Card ────────────────────────────────────────
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                colors    = CardDefaults.cardColors(containerColor = md_surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text       = "Trip Statistics",
                        color      = md_onBackground,
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider(color = md_outline)
                    ProfileInfoRow(
                        label = "Total Bookings",
                        value = history.size.toString()
                    )
                    ProfileInfoRow(
                        label = "Favourite Route",
                        value = if (history.isEmpty()) "None yet"
                        else history.last().destination
                    )
                }
            }

            // ── Logout Button ──────────────────────────────────────────
            Button(
                onClick  = { navController.navigate(Routes.HOME) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = md_primary,
                    contentColor   = Color.White
                )
            ) {
                Text(text = "Back to Home", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(text = label, color = md_onSurfaceVariant, fontSize = 13.sp)
        Text(text = value, color = md_onBackground,     fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// SCREEN 6 — BOOKING HISTORY SCREEN
// ═══════════════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingHistoryScreen(navController: NavController, viewModel: BookingViewModel) {
    val history by viewModel.bookingHistory.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking History", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor         = md_primary,
                    titleContentColor      = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(md_background)
                .padding(paddingValues)
                .padding(20.dp)
        ) {
            if (history.isEmpty()) {
                // ── Empty state ────────────────────────────────────────
                Box(
                    modifier         = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = "🎫", fontSize = 48.sp)
                        Text(
                            text       = "No bookings yet",
                            color      = md_onBackground,
                            fontSize   = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text      = "Your confirmed bookings will appear here",
                            color     = md_onSurfaceVariant,
                            fontSize  = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { navController.navigate(Routes.HOME) },
                            shape   = RoundedCornerShape(12.dp),
                            colors  = ButtonDefaults.buttonColors(
                                containerColor = md_primary,
                                contentColor   = Color.White
                            )
                        ) {
                            Text(text = "Book a Trip", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // ── History list ───────────────────────────────────────
                Text(
                    text       = "${history.size} booking(s) found",
                    color      = md_onSurfaceVariant,
                    fontSize   = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier            = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    history.forEachIndexed { index, booking ->
                        Card(
                            modifier  = Modifier.fillMaxWidth(),
                            shape     = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            colors    = CardDefaults.cardColors(containerColor = md_surface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                md_primaryContainer,
                                                md_surface
                                            )
                                        )
                                    )
                                    .padding(16.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier              = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment     = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text       = booking.serviceType,
                                            color      = md_primary,
                                            fontSize   = 14.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        // Status badge
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(md_primary)
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text     = "Confirmed",
                                                color    = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = md_outline)

                                    HistoryRow(label = "Passenger", value = booking.passengerName)
                                    HistoryRow(label = "From",      value = booking.origin)
                                    HistoryRow(label = "To",        value = booking.destination)
                                    HistoryRow(label = "Date",      value = booking.travelDate)
                                    HistoryRow(label = "Class",     value = booking.seatClass)

                                    HorizontalDivider(color = md_outline)

                                    Text(
                                        text     = "Booking ID: NS-${booking.passengerName.take(3).uppercase()}-${index + 1}",
                                        color    = md_onSurfaceVariant,
                                        fontSize = 11.sp
                                    )

                                    Button(
                                        onClick = { viewModel.deleteBooking(booking.id) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape  = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFBA1A1A),
                                            contentColor   = Color.White
                                        ),
                                        contentPadding = PaddingValues(vertical = 6.dp)
                                    ) {
                                        Text(text = "Delete Booking", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryRow(label: String, value: String) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label,                color = md_onSurfaceVariant, fontSize = 12.sp)
        Text(text = value.ifEmpty { "-" }, color = md_onBackground,    fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun TripDetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, color = md_onSurfaceVariant, fontSize = 13.sp)
        Text(text = value.ifEmpty { "-" }, color = md_onBackground, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun CommunityBoardButton(navController: NavController) {
    Card(
        modifier  = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.horizontalGradient(colors = listOf(Color(0xFF1565C0), Color(0xFF0D47A1))))
                .clickable { navController.navigate(Routes.COMMUNITY_BOARD) }
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Community Board", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Report & view train disruptions", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
                }
                Text(text = "→", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// SCREEN 7 — COMMUNITY BOARD (Firebase Firestore)
// ═══════════════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityBoardScreen(navController: NavController, viewModel: BookingViewModel) {

    // Load reports when screen opens
    LaunchedEffect(Unit) {
        viewModel.loadReports()
    }

    val reports by viewModel.reports.collectAsState()

    // Form state
    var title       by remember { mutableStateOf("") }
    var location    by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var showForm    by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Community Board", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor             = md_primary,
                    titleContentColor          = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(md_background)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Info Card ──────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(12.dp),
                colors   = CardDefaults.cardColors(containerColor = md_primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "🚨 Disruption Reports",       color = md_primary,         fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Help fellow commuters by reporting train delays or cancellations.", color = md_onSurfaceVariant, fontSize = 12.sp, lineHeight = 16.sp)
                }
            }

            // ── Report Button ──────────────────────────────────────────
            Button(
                onClick  = { showForm = !showForm },
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = md_primary, contentColor = Color.White)
            ) {
                Text(
                    text       = if (showForm) "Cancel Report" else "+ Report a Disruption",
                    fontWeight = FontWeight.Bold,
                    fontSize   = 14.sp
                )
            }

            // ── Report Form (animated) ─────────────────────────────────
            AnimatedVisibility(
                visible = showForm,
                enter   = fadeIn(tween(300)) + expandVertically(tween(300)),
                exit    = fadeOut(tween(200)) + shrinkVertically(tween(200))
            ) {
                Card(
                    modifier  = Modifier.fillMaxWidth(),
                    shape     = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors    = CardDefaults.cardColors(containerColor = md_surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = "New Disruption Report", color = md_onBackground, fontSize = 14.sp, fontWeight = FontWeight.Bold)

                        // Title field
                        TextField(
                            value         = title,
                            onValueChange = { title = it },
                            placeholder   = { Text("e.g. ETS Delayed", color = md_onSurfaceVariant) },
                            label         = { Text("Title") },
                            singleLine    = true,
                            colors        = TextFieldDefaults.colors(
                                focusedContainerColor   = md_primaryContainer,
                                unfocusedContainerColor = md_background,
                                focusedTextColor        = md_onBackground,
                                unfocusedTextColor      = md_onBackground,
                                focusedIndicatorColor   = md_primary,
                                unfocusedIndicatorColor = md_outline,
                                cursorColor             = md_primary
                            ),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                        )

                        // Location field
                        TextField(
                            value         = location,
                            onValueChange = { location = it },
                            placeholder   = { Text("e.g. KL Sentral", color = md_onSurfaceVariant) },
                            label         = { Text("Location") },
                            singleLine    = true,
                            colors        = TextFieldDefaults.colors(
                                focusedContainerColor   = md_primaryContainer,
                                unfocusedContainerColor = md_background,
                                focusedTextColor        = md_onBackground,
                                unfocusedTextColor      = md_onBackground,
                                focusedIndicatorColor   = md_primary,
                                unfocusedIndicatorColor = md_outline,
                                cursorColor             = md_primary
                            ),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                        )

                        // Description field
                        TextField(
                            value         = description,
                            onValueChange = { description = it },
                            placeholder   = { Text("Describe the issue...", color = md_onSurfaceVariant) },
                            label         = { Text("Description") },
                            maxLines      = 3,
                            colors        = TextFieldDefaults.colors(
                                focusedContainerColor   = md_primaryContainer,
                                unfocusedContainerColor = md_background,
                                focusedTextColor        = md_onBackground,
                                unfocusedTextColor      = md_onBackground,
                                focusedIndicatorColor   = md_primary,
                                unfocusedIndicatorColor = md_outline,
                                cursorColor             = md_primary
                            ),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                        )

                        // Submit button
                        Button(
                            onClick = {
                                if (title.isNotEmpty() && location.isNotEmpty()) {
                                    viewModel.addReport(
                                        DisruptionReport(
                                            title       = title,
                                            location    = location,
                                            description = description,
                                            reportedBy  = "A220996"
                                        )
                                    )
                                    title       = ""
                                    location    = ""
                                    description = ""
                                    showForm    = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape    = RoundedCornerShape(10.dp),
                            colors   = ButtonDefaults.buttonColors(containerColor = md_primary, contentColor = Color.White),
                            enabled  = title.isNotEmpty() && location.isNotEmpty()
                        ) {
                            Text(text = "Submit Report", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // ── Reports List ───────────────────────────────────────────
            Text(
                text       = "Live Reports (${reports.size})",
                color      = md_onBackground,
                fontSize   = 15.sp,
                fontWeight = FontWeight.SemiBold
            )

            if (reports.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = CardDefaults.cardColors(containerColor = md_surface)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(text = "No reports yet. Be the first to report!", color = md_onSurfaceVariant, fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                }
            } else {
                reports.forEach { report ->
                    Card(
                        modifier  = Modifier.fillMaxWidth(),
                        shape     = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        colors    = CardDefaults.cardColors(containerColor = md_surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(text = report.title,    color = md_primary,      fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(md_primaryContainer).padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(text = "🚨 Live", color = md_primary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Text(text = "📍 ${report.location}",      color = md_onSurfaceVariant, fontSize = 12.sp)
                            Text(text = report.description,            color = md_onBackground,    fontSize = 13.sp, lineHeight = 18.sp)
                            HorizontalDivider(color = md_outline)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "Reported by: ${report.reportedBy}", color = md_onSurfaceVariant, fontSize = 11.sp)
                                // Delete only own reports
                                if (report.reportedBy == "A220996") {
                                    Text(
                                        text     = "Delete",
                                        color    = Color(0xFFBA1A1A),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.clickable { viewModel.deleteReport(report.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NearbyStationsButton(navController: NavController) {
    Card(
        modifier  = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF00695C), Color(0xFF004D40))
                    )
                )
                .clickable { navController.navigate(Routes.NEARBY_STATIONS) }
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "📍 Nearby Stations",          color = Color.White,                    fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Find stations near your location", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
                }
                Text(text = "→", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// SCREEN 8 — NEARBY STATIONS (GPS Sensor)
// ═══════════════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyStationsScreen(navController: NavController, viewModel: BookingViewModel) {

    val context         = androidx.compose.ui.platform.LocalContext.current
    val userLocation    by viewModel.userLocation.collectAsState()
    val locationLoading by viewModel.locationLoading.collectAsState()
    val locationError   by viewModel.locationError.collectAsState()

    // Permission launcher
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.fetchLocation(context)
        }
    }

    // Nearby stations data — fixed list based on Malaysia KTM/ETS stations
    val nearbyStations = listOf(
        Triple("KL Sentral",        "KTM Komuter / ETS",  "0.0 km"),
        Triple("Bank Negara",       "KTM Komuter",        "2.1 km"),
        Triple("Putra",             "KTM Komuter",        "3.4 km"),
        Triple("Segambut",          "KTM Komuter",        "4.2 km"),
        Triple("Kepong",            "KTM Komuter",        "5.8 km"),
        Triple("Subang Jaya",       "KTM Komuter",        "7.1 km"),
        Triple("Shah Alam",         "KTM Komuter",        "12.3 km"),
        Triple("Kuala Lumpur",      "ETS / Intercity",    "1.5 km")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nearby Stations", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor             = md_primary,
                    titleContentColor          = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(md_background)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Location Card ──────────────────────────────────────────
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors    = CardDefaults.cardColors(containerColor = md_surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text       = "📍 Your Current Location",
                        color      = md_onBackground,
                        fontSize   = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    when {
                        locationLoading -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier    = Modifier.size(20.dp),
                                    color       = md_primary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Getting your location...", color = md_onSurfaceVariant, fontSize = 13.sp)
                            }
                        }

                        locationError != null -> {
                            Text(text = "⚠️ $locationError", color = Color(0xFFBA1A1A), fontSize = 13.sp)
                            Button(
                                onClick = {
                                    permissionLauncher.launch(
                                        android.Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                                },
                                shape  = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = md_primary, contentColor = Color.White)
                            ) {
                                Text(text = "Try Again", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        userLocation != null -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape    = RoundedCornerShape(10.dp),
                                colors   = CardDefaults.cardColors(containerColor = md_primaryContainer)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(text = "✅ Location Found!", color = md_primary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "Latitude:  ${String.format(java.util.Locale.getDefault(), "%.6f", userLocation!!.latitude)}")
                                    Text(text = "Longitude: ${String.format(java.util.Locale.getDefault(), "%.6f", userLocation!!.longitude)}")
                                    Text(text = "Showing stations near you 👇", color = md_primary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        else -> {
                            Button(
                                onClick = {
                                    permissionLauncher.launch(
                                        android.Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape    = RoundedCornerShape(10.dp),
                                colors   = ButtonDefaults.buttonColors(containerColor = md_primary, contentColor = Color.White)
                            ) {
                                Text(text = "📍 Get My Location", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // ── Nearby Stations List ───────────────────────────────────
            if (userLocation != null) {
                Text(
                    text       = "Nearby Stations",
                    color      = md_onBackground,
                    fontSize   = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )

                nearbyStations.forEach { (name, type, distance) ->
                    Card(
                        modifier  = Modifier.fillMaxWidth(),
                        shape     = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors    = CardDefaults.cardColors(containerColor = md_surface)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(md_primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "🚉", fontSize = 18.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = name, color = md_onBackground,    fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(text = type, color = md_onSurfaceVariant, fontSize = 11.sp)
                                }
                            }
                            Text(
                                text       = distance,
                                color      = md_primary,
                                fontSize   = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Preview ────────────────────────────────────────────────────────────────
@Preview(showBackground = true, backgroundColor = 0xFFF8F9FA)
@Composable
fun AppPreview() {
    NextStopTheme {
        NextStopApp()
    }
}