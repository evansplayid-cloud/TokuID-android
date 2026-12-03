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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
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

            bottomTabs.forEach { tab ->
                composable(tab.route) {
                    MainTabs(
                        navController = navController,
                        route = tab.route,
                        darkMode = darkMode,
                        viewModel = viewModel,
                        onThemeChange = { darkMode = it }
                    )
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
    val fontSize = if (large) 42.sp else 28.sp

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "toku",
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Black,
            fontSize = fontSize
        )
        Text(
            text = "id",
            color = TokuidRed,
            fontWeight = FontWeight.Black,
            fontSize = fontSize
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
        Text("Ketuk untuk mulai", color = TokuidRed)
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
                .background(TokuidRed),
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
                if (page < 2) page++ else onFinish()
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
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                bottomTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = route == tab.route,
                        onClick = {
                            if (route != tab.route) {
                                navController.navigate(tab.route) {
                                    launchSingleTop = true
                                    popUpTo("home") { saveState = true }
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(tab.icon, contentDescription = tab.label)
                        },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (route) {
            "home" -> HomeScreen(
                viewModel = viewModel,
                modifier = Modifier.padding(innerPadding),
                onSeries = { navController.navigate("detail/${it.id}") }
            )

            "catalog" -> CatalogScreen(
                viewModel = viewModel,
                modifier = Modifier.padding(innerPadding),
                onSeries = { navController.navigate("detail/${it.id}") }
            )

            "favorites" -> FavoritesScreen(
                viewModel = viewModel,
                modifier = Modifier.padding(innerPadding),
                onSeries = { navController.navigate("detail/${it.id}") }
            )

            "downloads" -> DownloadsScreen(
                modifier = Modifier.padding(innerPadding)
            )

            "profile" -> ProfileScreen(
                modifier = Modifier.padding(innerPadding),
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
    var selectedCategory by rememberSaveable { mutableStateOf("Semua") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 14.dp),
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
                contentPadding = PaddingValues(start = 20.dp, end = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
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
                    .clickable { onSeries(hero) }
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
                        colors = ButtonDefaults.buttonColors(containerColor = TokuidRed)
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
            modifier = Modifier.padding(start = 20.dp, bottom = 12.dp),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        LazyRow(
            contentPadding = PaddingValues(start = 20.dp, end = 28.dp),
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
                val series = viewModel.series[index]
                PosterCard(
                    series = series,
                    onClick = { onSeries(series) }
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
            modifier = Modifier.padding(start = 20.dp, bottom = 14.dp),
            color = MaterialTheme.colorScheme.secondary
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
            items(viewModel.series.take(4).size) { index ->
                val series = viewModel.series[index]
                PosterCard(
                    series = series,
                    onClick = { onSeries(series) }
                )
            }
        }
    }
}

@Composable
private fun DownloadsScreen(modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Download,
            contentDescription = null,
            tint = TokuidRed,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Belum ada video yang diunduh",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Episode yang kamu unduh akan muncul di sini.",
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun ProfileScreen(
    modifier: Modifier,
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Profil",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(TokuidRed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White
                    )
                }

                Column(modifier = Modifier.padding(start = 14.dp)) {
                    Text(
                        text = "TokuID Guest",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Akun pratinjau",
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Text("Perangkat", fontWeight = FontWeight.SemiBold)
                Text(
                    "1 dari 3 perangkat",
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tema aplikasi",
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (darkMode) "Dark Mode" else "Light Mode",
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                OutlinedButton(onClick = { onThemeChange(!darkMode) }) {
                    Text(if (darkMode) "Light Mode" else "Dark Mode")
                }
            }
        }
    }
}

@Composable
private fun DetailScreen(
    series: TokuSeries,
    onBack: () -> Unit,
    onEpisode: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 30.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(Color(series.accent))
            ) {
                Text(
                    text = "‹",
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                        .clickable(onClick = onBack)
                        .padding(10.dp),
                    color = Color.White,
                    fontSize = 32.sp
                )

                Text(
                    text = "BACKDROP",
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 100.dp, height = 145.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(series.accent)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Column(modifier = Modifier.padding(start = 16.dp)) {
                    Text(
                        text = series.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${series.year} • ${series.category}",
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(" ${series.rating} / 10")
                    }
                }
            }

            Text(
                text = "Sinopsis",
                modifier = Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = series.synopsis,
                modifier = Modifier.padding(20.dp),
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = "Daftar Episode",
                modifier = Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        items(listOf("Episode 1", "Episode 2", "Episode 3", "Episode 4")) { episode ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onEpisode)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = TokuidRed
                )

                Text(
                    text = episode,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun PlayerPlaceholder(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "‹ Kembali",
            modifier = Modifier
                .align(Alignment.Start)
                .clickable(onClick = onBack),
            color = TokuidRed
        )

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(60.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Pemutar Video akan hadir di Fase 4",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}
