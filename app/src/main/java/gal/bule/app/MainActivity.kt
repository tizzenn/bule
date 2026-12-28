package gal.bule.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gal.bule.app.data.urban.OfficialUrbanLine
import gal.bule.app.data.urban.UrbanLineCatalog

private val BuleRed = Color(0xFFE5232E)
private val BuleInk = Color(0xFF171717)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val urbanLines = assets.open("ourense/urban-lines.json").bufferedReader().use {
            UrbanLineCatalog.parse(it.readText()).lines
        }
        setContent {
            MaterialTheme {
                BuleHome(urbanLines)
            }
        }
    }
}

@Composable
private fun BuleHome(lines: List<OfficialUrbanLine>) {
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
                "${lines.size} fichas visibles na web de Avanza",
                color = Color.DarkGray,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(lines, key = { it.id }) { line ->
                    LineCard(line)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "A axuda de Avanza cita 18 servizos e unha liña 15 que non aparece no selector actual. Percorridos, paradas e horarios están en proceso de importación e contraste.",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun LineCard(line: OfficialUrbanLine) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth().clickable {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(line.sourceUrl)))
        },
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = BuleRed)
            ) {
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
                Text("Abrir ficha oficial · percorrido e horarios", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}
