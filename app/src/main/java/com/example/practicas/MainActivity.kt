package com.example.practicas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.practicas.ui.theme.PracticasTheme
import kotlinx.coroutines.delay
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.scale

// Datos manuales
sealed class Screen {
    object MainMenu : Screen()
    data class TeamList(val conference: String) : Screen()
    data class TeamDetail(val team: Team) : Screen()
}

data class Match(val rival: String, val fecha: String)
data class Player(val nombre: String, val posicion: String)
data class Team(val name: String, val info: String, val matches: List<Match>, val logoRes: Int, val jugadores: List<Player>)

// Para evitar errores de recursos, usa ic_launcher_foreground temporalmente si no existe el logo
fun getTeamLogoRes(name: String): Int = when (name) {
    "Buffalo Bills" -> R.drawable.buffalo_bills
    "Kansas City Chiefs" -> R.drawable.kansas_city_chiefs
    "Baltimore Ravens" -> R.drawable.baltimore_ravens
    "Miami Dolphins" -> R.drawable.miami_dolphins
    "Dallas Cowboys" -> R.drawable.dallas_cowboys
    "Green Bay Packers" -> R.drawable.green_bay_packers
    "San Francisco 49ers" -> R.drawable.san_francisco_49ers
    "Philadelphia Eagles" -> R.drawable.philadelphia_eagles
    else -> R.drawable.ic_launcher_foreground
}

val americanTeams = listOf(
    Team(
        "Buffalo Bills",
        "Equipo de Buffalo, NY. Fundado en 1960. Colores: azul, rojo y blanco.",
        listOf(
            Match("Miami Dolphins", "2025-10-05"),
            Match("New England Patriots", "2025-10-12")
        ),
        getTeamLogoRes("Buffalo Bills"),
        listOf(
            Player("Josh Allen", "QB"),
            Player("Stefon Diggs", "WR"),
            Player("Von Miller", "LB")
        )
    ),
    Team(
        "Kansas City Chiefs",
        "Equipo de Kansas City, MO. Fundado en 1960. Colores: rojo, dorado y blanco.",
        listOf(
            Match("Denver Broncos", "2025-10-06"),
            Match("Las Vegas Raiders", "2025-10-13")
        ),
        getTeamLogoRes("Kansas City Chiefs"),
        listOf(
            Player("Patrick Mahomes", "QB"),
            Player("Travis Kelce", "TE"),
            Player("Chris Jones", "DT")
        )
    ),
    Team(
        "Baltimore Ravens",
        "Equipo de Baltimore, MD. Fundado en 1996. Colores: morado, negro y dorado.",
        listOf(
            Match("Pittsburgh Steelers", "2025-10-07"),
            Match("Cleveland Browns", "2025-10-14")
        ),
        getTeamLogoRes("Baltimore Ravens"),
        listOf(
            Player("Lamar Jackson", "QB"),
            Player("Mark Andrews", "TE"),
            Player("Roquan Smith", "LB")
        )
    ),
    Team(
        "Miami Dolphins",
        "Equipo de Miami, FL. Fundado en 1966. Colores: aqua, naranja y blanco.",
        listOf(
            Match("Buffalo Bills", "2025-10-08"),
            Match("New York Jets", "2025-10-15")
        ),
        getTeamLogoRes("Miami Dolphins"),
        listOf(
            Player("Tua Tagovailoa", "QB"),
            Player("Tyreek Hill", "WR"),
            Player("Jalen Ramsey", "CB")
        )
    )
)

val nationalTeams = listOf(
    Team(
        "Dallas Cowboys",
        "Equipo de Dallas, TX. Fundado en 1960. Colores: azul, plata y blanco.",
        listOf(
            Match("Philadelphia Eagles", "2025-10-09"),
            Match("New York Giants", "2025-10-16")
        ),
        getTeamLogoRes("Dallas Cowboys"),
        listOf(
            Player("Dak Prescott", "QB"),
            Player("CeeDee Lamb", "WR"),
            Player("Micah Parsons", "LB")
        )
    ),
    Team(
        "Green Bay Packers",
        "Equipo de Green Bay, WI. Fundado en 1919. Colores: verde, dorado y blanco.",
        listOf(
            Match("Chicago Bears", "2025-10-10"),
            Match("Minnesota Vikings", "2025-10-17")
        ),
        getTeamLogoRes("Green Bay Packers"),
        listOf(
            Player("Jordan Love", "QB"),
            Player("Aaron Jones", "RB"),
            Player("Jaire Alexander", "CB")
        )
    ),
    Team(
        "San Francisco 49ers",
        "Equipo de San Francisco, CA. Fundado en 1946. Colores: rojo, dorado y blanco.",
        listOf(
            Match("Seattle Seahawks", "2025-10-11"),
            Match("Los Angeles Rams", "2025-10-18")
        ),
        getTeamLogoRes("San Francisco 49ers"),
        listOf(
            Player("Brock Purdy", "QB"),
            Player("Christian McCaffrey", "RB"),
            Player("Nick Bosa", "DE")
        )
    ),
    Team(
        "Philadelphia Eagles",
        "Equipo de Philadelphia, PA. Fundado en 1933. Colores: verde, plata y blanco.",
        listOf(
            Match("Dallas Cowboys", "2025-10-12"),
            Match("Washington Commanders", "2025-10-19")
        ),
        getTeamLogoRes("Philadelphia Eagles"),
        listOf(
            Player("Jalen Hurts", "QB"),
            Player("A.J. Brown", "WR"),
            Player("Darius Slay", "CB")
        )
    )
)


// Colores personalizados dentro de este archivo
val RedMain = Color(0xFFD32F2F) // Rojo más suave
val BlueMain = Color(0xFF1976D2) // Azul más suave
val RedLight = Color(0xFFFFEBEE)
val BlueLight = Color(0xFFE3F2FD)
val RedDark = Color(0xFFB71C1C)
val BlueDark = Color(0xFF0D47A1)
val CardBg = Color(0xFFF5F5F5)
val CardBorder = Color(0xFFBDBDBD)

// Colores identificativos para cada equipo
val teamColors = mapOf(
    "Buffalo Bills" to Color(0xFF00338D), // Azul fuerte
    "Kansas City Chiefs" to Color(0xFFE31837), // Rojo Chiefs
    "Baltimore Ravens" to Color(0xFF241773), // Morado Ravens
    "Miami Dolphins" to Color(0xFF008E97), // Aqua Dolphins
    "Dallas Cowboys" to Color(0xFF041E42), // Azul Cowboys
    "Green Bay Packers" to Color(0xFF203731), // Verde Packers
    "San Francisco 49ers" to Color(0xFFAA0000), // Rojo 49ers
    "Philadelphia Eagles" to Color(0xFF004C54) // Verde Eagles
)

// Gradientes para equipos y conferencias
val conferenceAmericanGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFD32F2F), Color(0xFFB71C1C))
)
val conferenceNationalGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF1976D2), Color(0xFF0D47A1))
)
val teamGradients = mapOf(
    "Buffalo Bills" to Brush.verticalGradient(listOf(Color(0xFF00338D), Color(0xFF005CBF))),
    "Kansas City Chiefs" to Brush.verticalGradient(listOf(Color(0xFFE31837), Color(0xFFFF5722))),
    "Baltimore Ravens" to Brush.verticalGradient(listOf(Color(0xFF241773), Color(0xFF9E7C0C))),
    "Miami Dolphins" to Brush.verticalGradient(listOf(Color(0xFF008E97), Color(0xFFFF8200))),
    "Dallas Cowboys" to Brush.verticalGradient(listOf(Color(0xFF041E42), Color(0xFFB0B7BC))),
    "Green Bay Packers" to Brush.verticalGradient(listOf(Color(0xFF203731), Color(0xFFFFB612))),
    "San Francisco 49ers" to Brush.verticalGradient(listOf(Color(0xFFAA0000), Color(0xFFB3995D))),
    "Philadelphia Eagles" to Brush.verticalGradient(listOf(Color(0xFF004C54), Color(0xFFACC0C6)))
)

@Composable
fun CustomTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = RedMain,
            secondary = RedDark,
            tertiary = RedLight,
            background = Color.Black,
            surface = Color.Black,
            onPrimary = RedMain,
            onSecondary = RedMain,
            onTertiary = RedMain,
            onBackground = RedMain,
            onSurface = RedMain
        ),
        typography = MaterialTheme.typography,
        content = content
    )
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    // Animación de escala (zoom in-out)
    var startAnim by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (startAnim) 1.1f else 0.7f,
        animationSpec = tween(durationMillis = 1200), label = "splashScale"
    )
    LaunchedEffect(Unit) {
        startAnim = true
        delay(2000)
        onTimeout()
    }
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.imagen_nfl),
                contentDescription = "NFL Logo",
                modifier = Modifier.size(220.dp).scale(scale)
            )
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CustomTheme {
                var showSplash by remember { mutableStateOf(true) }
                var screen by remember { mutableStateOf<Screen>(Screen.MainMenu) }
                if (showSplash) {
                    SplashScreen { showSplash = false }
                } else {
                    Surface(modifier = Modifier.fillMaxSize(), color = BlueLight) {
                        AnimatedContent(
                            targetState = screen,
                            transitionSpec = {
                                slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
                            },
                            label = "screenTransition"
                        ) { s ->
                            when (s) {
                                is Screen.MainMenu -> MainMenuScreen(onConferenceSelected = {
                                    screen = Screen.TeamList(it)
                                })

                                is Screen.TeamList -> TeamListScreen(
                                    conference = s.conference,
                                    onTeamSelected = { team -> screen = Screen.TeamDetail(team) },
                                    onBack = { screen = Screen.MainMenu }
                                )

                                is Screen.TeamDetail -> TeamDetailScreen(
                                    team = s.team,
                                    onBack = {
                                        screen =
                                            Screen.TeamList(if (americanTeams.contains(s.team)) "American" else "National")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Agrega estas imágenes en res/drawable: conference_american.png y conference_national.png
    val conferenceAmericanLogo = R.drawable.conference_american
    val conferenceNationalLogo = R.drawable.conference_national

    @Composable
    fun MainMenuScreen(onConferenceSelected: (String) -> Unit) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Mitad superior: Americana (degradado rojo)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(conferenceAmericanGradient)
                    .clickable { onConferenceSelected("American") },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = conferenceAmericanLogo),
                    contentDescription = "Logo American Conference",
                    modifier = Modifier.size(260.dp)
                )
            }
            // Mitad inferior: Nacional (degradado azul)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(conferenceNationalGradient)
                    .clickable { onConferenceSelected("National") },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = conferenceNationalLogo),
                    contentDescription = "Logo National Conference",
                    modifier = Modifier.size(260.dp)
                )
            }
        }
    }

    @Composable
    fun TeamListScreen(conference: String, onTeamSelected: (Team) -> Unit, onBack: () -> Unit) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val teams = if (conference == "American") americanTeams else nationalTeams
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    teams.forEach { team ->
                        val gradient = teamGradients[team.name] ?: conferenceAmericanGradient
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(gradient)
                                .clickable { onTeamSelected(team) },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = team.logoRes),
                                    contentDescription = team.name,
                                    modifier = Modifier.size(160.dp)
                                )
                                Spacer(modifier = Modifier.width(32.dp))
                                Text(
                                    text = team.name,
                                    color = Color.White,
                                    style = MaterialTheme.typography.displaySmall,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = RedMain, contentColor = Color.Black),
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(60.dp)
                        .padding(bottom = 12.dp)
                ) { Text("Volver", color = Color.Black, style = MaterialTheme.typography.headlineLarge) }
            }
        }
    }

    @Composable
    fun TeamDetailScreen(team: Team, onBack: () -> Unit) {
        val gradient = teamGradients[team.name] ?: conferenceAmericanGradient
        // Selecciona un color base para los componentes (usado en tarjetas y botón)
        val baseColor = when (team.name) {
            "Buffalo Bills" -> Color(0xFF00338D)
            "Kansas City Chiefs" -> Color(0xFFE31837)
            "Baltimore Ravens" -> Color(0xFF241773)
            "Miami Dolphins" -> Color(0xFF008E97)
            "Dallas Cowboys" -> Color(0xFF041E42)
            "Green Bay Packers" -> Color(0xFF203731)
            "San Francisco 49ers" -> Color(0xFFAA0000)
            "Philadelphia Eagles" -> Color(0xFF004C54)
            else -> Color(0xFFD32F2F)
        }
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradient)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Imagen grande del equipo
                Image(
                    painter = painterResource(id = team.logoRes),
                    contentDescription = team.name,
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(220.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                // Info principal
                Text(
                    text = team.name,
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.Black // Cambia el color del nombre del equipo a negro
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = team.info,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(32.dp))
                // Scroll horizontal para info extendida
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .fillMaxWidth()
                ) {
                    // Tarjeta de jugadores
                    Card(
                        colors = CardDefaults.cardColors(containerColor = baseColor),
                        modifier = Modifier
                            .padding(8.dp)
                            .width(340.dp)
                            .height(320.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "Jugadores principales:",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            team.jugadores.forEach { jugador ->
                                Text(
                                    text = "${jugador.nombre} - ${jugador.posicion}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    // Tarjeta de campeonatos
                    Card(
                        colors = CardDefaults.cardColors(containerColor = baseColor),
                        modifier = Modifier
                            .padding(8.dp)
                            .width(340.dp)
                            .height(320.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "Campeonatos",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = when (team.name) {
                                    "Buffalo Bills" -> "AFC: 4\nSuper Bowl: 0"
                                    "Kansas City Chiefs" -> "AFC: 4\nSuper Bowl: 3"
                                    "Baltimore Ravens" -> "AFC: 2\nSuper Bowl: 2"
                                    "Miami Dolphins" -> "AFC: 5\nSuper Bowl: 2"
                                    "Dallas Cowboys" -> "NFC: 8\nSuper Bowl: 5"
                                    "Green Bay Packers" -> "NFC: 9\nSuper Bowl: 4"
                                    "San Francisco 49ers" -> "NFC: 7\nSuper Bowl: 5"
                                    "Philadelphia Eagles" -> "NFC: 4\nSuper Bowl: 1"
                                    else -> "-"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                    }
                    // Tarjeta de partidos próximos
                    Card(
                        colors = CardDefaults.cardColors(containerColor = baseColor),
                        modifier = Modifier
                            .padding(8.dp)
                            .width(340.dp)
                            .height(320.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "Próximos partidos:",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            team.matches.forEach { match ->
                                Text(
                                    text = "Vs. ${match.rival}\nFecha: ${match.fecha}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = baseColor,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        "Volver",
                        color = Color.Black,
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun GreetingPreview() {
        PracticasTheme {
            MainMenuScreen(onConferenceSelected = {})
        }
    }
}