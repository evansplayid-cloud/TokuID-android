package com.evansstudio.tokuid.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.evansstudio.tokuid.data.TokuSeries
import com.evansstudio.tokuid.ui.theme.TokuTheme
import com.evansstudio.tokuid.ui.theme.TokuidRed

private data class TabItem(
    val label: String,
    val route: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    TabItem("Beranda", "home", Icons.Default.Home),
    TabItem("Katalog", "catalog", Icons.Default.GridView),
    TabItem("Favorit", "favorites", Icons.Default.Favorite),
    TabItem("Unduhan", "downloads", Icons.Default.Download),
    TabItem("Profil", "profile", Icons.Default.Person)
)

@Composable
fun TokuApp() {
    var darkMode by rememberSaveable { mutableStateOf(true) }
    val navController = rememberNavController()
    val viewModel: TokuViewModel = viewModel()

    TokuTheme(darkTheme = darkMode) {
        NavHost(
            navController = navController,
            startDestination = "splash"
        ) {
            composable("splash") {
                SplashScreen {
                    navController.navigate("onboarding") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }

            composable("onboarding") {
                OnboardingScreen {
                    navController.navigate("home") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            }

            composable("home") {
                MainTabs(navController, "home", darkMode, viewModel) {
                    darkMode = it
                }
            }

            composable("catalog") {
                MainTabs(navController, "catalog", darkMode, viewModel) {
                    darkMode = it
                }
            }

            composable("favorites") {
                MainTabs(navController, "favorites", darkMode, viewModel) {
                    darkMode = it
                }
            }

            composable("downloads") {
                MainTabs(navController, "downloads", darkMode, viewModel) {
                    darkMode = it
                }
            }

            composable("profile") {
                MainTabs(navController, "profile", darkMode, viewModel) {
                    darkMode = it
                }
            }

            composable("detail/{seriesId}") { entry ->
                val seriesId = entry.arguments?.getString("seriesId")
                val series = viewModel.series.firstOrNull { it.id == seriesId }
                    ?: viewModel.series.first()

                DetailScreen(
                    series = series,
                    onBack = { navController.popBackStack() },
                    onEpisode = { navController.navigate("player") }
                )
            }

            composable("player") {
                PlayerPlaceholder {
                    navController.popBackStack()
                }
            }
        }
    }
}

@Composable
private fun LogoText(large: Boolean = false) {
    val size = if (large) 42.sp else 28.sp

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "toku",
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Black,
            fontSize = size
        )
        Text(
            text = "id",
            color = TokuidRed,
            fontWeight = FontWeight.Black,
            fontSize = size
        )
    }
}

@Composable
private fun SplashScreen(onContinue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(onClick = onContinue),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LogoText(large = true)
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Ketuk untuk mulai",
            color = TokuidRed
        )
    }
}

@Composable
private fun OnboardingScreen(onFinish: () -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }

    val titles = listOf(
        "Selamat datang di TokuID",
        "Temukan seri favoritmu",
        "Semua aksi, satu tempat"
    )

    val descriptions = listOf(
        "Pusat hiburan tokusatsu untuk para penggemar.",
        "Jelajahi Ultraman, Kamen Rider, Super Sentai, dan lainnya.",
        "Simpan favorit dan ikuti episode terbaru."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LogoText(large = true)
        Spacer(modifier = Modifier.height(42.dp))

        Box(
            modifier = Modifier
                .size(170.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(TokuidRed, Color(0xFF411018))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(82.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = titles[page],
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = descriptions[page],
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                if (page < 2) {
                    page++
                } else {
                    onFinish()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = TokuidRed)
        ) {
            Text(if (page < 2) "Lanjut" else "Mulai")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Lewati",
            modifier = Modifier.clickable(onClick = onFinish),
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onFinish,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Masuk sebagai Tamu / Pratinjau UI")
        }
    }
}

@Composable
private fun MainTabs(
    navController: NavHostController,
    route: String,
    darkMode: Boolean,
    viewModel: TokuViewModel,
    onThemeChange: (Boolean) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                bottomTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = route == tab.route,
                        onClick = {
                            if (route != tab.route) {
                                navController.navigate(tab.route) {
                                    launchSingleTop = true
                                    popUpTo("home") {
                                        saveState = true
                                    }
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(tab.icon, contentDescription = tab.label)
                        },
                        label = {
                            Text(tab.label)
                        }
                    )
                }
            }
        }
    ) { padding ->
        when (route) {
            "home" -> HomeScreen(
                viewModel = viewModel,
                modifier = Modifier.padding(padding),
                onSeries = {
                    navController.navigate("detail/${it.id}")
                }
            )

            "catalog" -> CatalogScreen(
                viewModel = viewModel,
                modifier = Modifier.padding(padding),
                onSeries = {
                    navController.navigate("detail/${it.id}")
                }
            )

            "favorites" -> FavoritesScreen(
                viewModel = viewModel,
                modifier = Modifier.padding(padding),
                onSeries = {
                    navController.navigate("detail/${it.id}")
                }
            )

            "downloads" -> DownloadsScreen(
                modifier = Modifier.padding(padding)
            )

            "profile" -> ProfileScreen(
                modifier = Modifier.padding(padding),
                darkMode = darkMode,
                onThemeChange = onThemeChange
            )
        }
    }
}

@Composable
private fun HomeScreen(
    viewModel: TokuViewModel,
    modifier: Modifier,
    onSeries: (TokuSeries) -> Unit
) {
    var selectedCategory by rememberSaveable {
        mutableStateOf("Semua")
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        end = 12.dp,
                        top = 14.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LogoText()

                Spacer(modifier = Modifier.weight(1f))

                IconButton(onClick = {}) {
                    Icon(Icons.Default.Search, contentDescription = "Pencarian")
                }

                IconButton(onClick = {}) {
                    Icon(
                        Icons.Default.NotificationsNone,
                        contentDescription = "Notifikasi"
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 28.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = category
                        },
                        label = {
                            Text(category)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val hero = viewModel.series.first()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(230.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(hero.accent))
                    .clickable {
                        onSeries(hero)
                    }
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    Text(
                        text = "SOROTAN UTAMA",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = hero.title,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onSeries(hero) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TokuidRed
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Text("Tonton Sekarang")
                    }
                }
            }
        }

        item {
            SeriesCarousel(
                title = "Sedang Tren",
                series = viewModel.series.take(4),
                onSeries = onSeries
            )
        }

        item {
            SeriesCarousel(
                title = "Baru Dirilis",
                series = viewModel.series.reversed(),
                onSeries = onSeries
            )
        }

        item {
            SeriesCarousel(
                title = "Ongoing",
                series = viewModel.series.take(3),
                onSeries = onSeries
            )
        }
    }
}

@Composable
private fun SeriesCarousel(
    title: String,
    series: List<TokuSeries>,
    onSeries: (TokuSeries) -> Unit
) {
    Column(modifier = Modifier.padding(top = 24.dp)) {
        Text(
            text = title,
            modifier = Modifier.padding(
                start = 20.dp,
                bottom = 12.dp
            ),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        LazyRow(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 28.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(series) { item ->
                PosterCard(
                    series = item,
                    onClick = { onSeries(item) }
                )
            }
        }
    }
}

@Composable
private fun PosterCard(
    series: TokuSeries,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(136.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(204.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(series.accent)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = series.title,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = series.episode,
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun CatalogScreen(
    viewModel: TokuViewModel,
    modifier: Modifier,
    onSeries: (TokuSeries) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Katalog",
            modifier = Modifier.padding(20.dp),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                bottom = 20.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            items(viewModel.series.size) { index ->
                PosterCard(
                    series = viewModel.series[index],
                    onClick = {
                        onSeries(viewModel.series[index])
                    }
                )
            }
        }
    }
}

@Composable
private fun FavoritesScreen(
    viewModel: TokuViewModel,
    modifier: Modifier,
    onSeries: (TokuSeries) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Favorit",
            modifier = Modifier.padding(20.dp),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Seri yang mungkin kamu suka",
          
