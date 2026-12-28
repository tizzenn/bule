package gal.bule.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BuleRed = Color(0xFFE5232E)
private val BuleInk = Color(0xFF171717)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                BuleHome()
            }
        }
    }
}

@Composable
private fun BuleHome() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF7F7F7)
    ) {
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
                Text("GAL", color = BuleRed, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(28.dp))
            Text("Ourense urbano", color = BuleInk, fontSize = 22.sp, fontWeight = FontWeight.Bold)\n            Spacer(Modifier.height(4.dp))\n            Text("Comezamos polo servizo urbano da cidade.", color = Color.DarkGray, fontSize = 14.sp)
            Spacer(Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("Liñas e paradas de Ourense", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Estamos a preparar a importación dos datos oficiais de mOUbil e o contraste cos horarios públicos de Avanza.", color = Color.Gray)
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("Primeira cobertura", color = BuleInk, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item { CoverageCard("Ourense", "Transporte urbano", "En preparación") }
                item { CoverageCard("Galicia", "Autobús metropolitano e interurbano", "En preparación") }
            }
            Spacer(Modifier.weight(1f))
            Text(
                "Os horarios e servizos aparecerán só cando estean contrastados coa súa fonte.",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun CoverageCard(place: String, description: String, status: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(place, color = BuleInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(description, color = Color.Gray, fontSize = 13.sp)
            }
            Text(status, color = BuleRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
