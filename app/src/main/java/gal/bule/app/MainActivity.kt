package gal.bule.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import java.time.LocalDate
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gal.bule.app.data.urban.OfficialUrbanLine
import gal.bule.app.data.urban.UrbanLineRoute
import gal.bule.app.data.urban.UrbanLineCatalog
import gal.bule.app.data.urban.UrbanRouteCatalog

private val BuleRed = Color(0xFFE5232E)
private val BuleInk = Color(0xFF171717)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val urbanLines = assets.open("ourense/urban-lines.json").bufferedReader().use {
            UrbanLineCatalog.parse(it.readText()).lines
        }
        val urbanRoutes = assets.open("ourense/urban-routes.json").bufferedReader().use {
            UrbanRouteCatalog.parse(it.readText())
        }
        setContent {
            MaterialTheme {
                BuleHome(urbanLines, urbanRoutes.lines)
            }
        }
    }
}

@Composable
private fun BuleHome(lines: List<OfficialUrbanLine>, routes: List<UrbanLineRoute>) {
    val context = LocalContext.current
    val selectedLineId = remember { mutableStateOf<String?>(null) }
    val selectedRoute = routes.firstOrNull { it.lineId == selectedLineId.value }

    BackHandler(enabled = selectedLineId.value != null) {
        selectedLineId.value = null
    }

    if (selectedRoute != null) {
        val line = lines.firstOrNull { it.id == selectedRoute.lineId }
        UrbanLineDetail(
            route = selectedRoute,
            line = line,
            onBack = { selectedLineId.value = null }
        )
    } else {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF7F7F7)) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Bule", color = BuleInk, fontSize = 32.sp, fontWeight = FontWeight.Black)
                        Text("O transporte público, máis preto.", color = Color.DarkGray, fontSize = 14.sp)
                    }
                    Text("OURENSE", color = BuleRed, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(22.dp))
                Text("Ourense urbano", color = BuleInk, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    "${lines.size} fichas visibles na web de Avanza · ${routes.count { it.directions.isNotEmpty() }} percorridos · ${routes.sumOf { it.serviceTrips.size }} saídas con horario",
                    color = Color.DarkGray,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(lines, key = { it.id }) { line ->
                        val hasRoute = routes.any { it.lineId == line.id }
                        LineCard(line, hasRoute) {
                            if (hasRoute) {
                                selectedLineId.value = line.id
                            } else {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(line.sourceUrl)))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "As liñas con percorrido importado mostran a orde oficial das paradas. O resto abre a ficha de Avanza. Horarios completos en proceso de contraste.",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun LineCard(line: OfficialUrbanLine, hasRoute: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = BuleRed)) {
                Text(
                    line.code,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
            Column {
                Text(line.name, color = BuleInk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(
                    if (hasRoute) "Consultar paradas ou expedicións" else "Abrir ficha oficial · percorrido e horarios",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun UrbanLineDetail(
    route: UrbanLineRoute,
    line: OfficialUrbanLine?,
    onBack: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF7F7F7)) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
            Text(
                "← Volver ás liñas",
                color = BuleRed,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onBack).padding(vertical = 8.dp)
            )
            Text(
                "Liña ${line?.code ?: route.lineId}",
                color = BuleInk,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black
            )
            Text(line?.name ?: "Percorrido urbano", color = Color.DarkGray, fontSize = 15.sp)
            if (route.serviceType == "night_moucho_bus") {
                Text("Servizo nocturno · Moucho Bus", color = BuleRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            val noticeExpiry = route.temporaryNoticeExpiresAt?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val noticeIsCurrent = noticeExpiry == null || !LocalDate.now().isAfter(noticeExpiry)
            if (noticeIsCurrent) {
                route.temporaryNotice?.let { notice ->
                    Text(notice, color = Color(0xFF8A4B08), fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))
                }
            }
            route.routeNotice?.let { notice ->
                Text(notice, color = Color(0xFF8A4B08), fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))
            }
            Spacer(Modifier.height(8.dp))
            if (route.directions.isNotEmpty()) {
                Text(
                    "Paradas oficiais · sen horarios de paso estimados",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            } else {
                Text(
                    "Expedicións e patróns publicados · sen tempos de paso por parada",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (route.serviceTrips.isNotEmpty()) {
                    item {
                        Text("Saídas publicadas", color = BuleRed, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 12.dp))
                        Text("As horas son saídas nas cabeceiras ou expedicións publicadas; non son tempos de paso polas paradas intermedias.", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))
                        route.serviceScheduleRetrievedAt?.let { date ->
                            Text("Fonte horaria consultada: $date", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 4.dp))
                        }
                        route.serviceScheduleNote?.let { note ->
                            Text(note, color = Color(0xFF8A4B08), fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
                        }
                    }
                    route.serviceTrips.groupBy { it.dayType }.forEach { (dayType, trips) ->
                        item(key = "${route.lineId}-$dayType-header") {
                            Text(
                                when (dayType) {
                                    "weekdays" -> "Laborables"
                                    "saturdays" -> "Sábados"
                                    "sundays_holidays" -> "Domingos e festivos"
                                    else -> dayType
                                },
                                color = BuleInk, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                        items(trips, key = { it.id }) { trip ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(trip.departureTime, color = BuleRed, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text(trip.pattern, color = BuleInk, fontSize = 14.sp)
                            }
                        }
                    }
                }
            route.directions.forEach { direction ->
                    item(key = "${route.lineId}-${direction.id}-header") {
                        Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                            Text(
                                direction.label,
                                color = BuleRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                "${direction.origin} → ${direction.destination}",
                                color = BuleInk,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text("${direction.stops.size} paradas", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                    items(direction.stops.size, key = { index -> "${route.lineId}-${direction.id}-$index" }) { index ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                (index + 1).toString(),
                                color = BuleRed,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            Text(direction.stops[index], color = BuleInk, fontSize = 14.sp)
                        }
                    }
                }
                item {
                    Text(
                        "As horas publicadas por Avanza son saídas de cabeceira. Non indican a hora exacta de paso por cada parada.",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        }
    }
}
