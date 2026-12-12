package com.example.cybertracker
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) { MainScreen() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val scope = rememberCoroutineScope()
    val posts by db.postDao().getAll().collectAsState(initial = emptyList())
    var text by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (selectedTab == 0) "Plan 6 Bulan" else "Blog Harian") }) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, label = { Text("Plan") }, icon = {})
                NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab == 1 }, label = { Text("Blog") }, icon = {})
            }
        }
    ) { pad ->
        Box(modifier = Modifier.padding(pad).fillMaxSize()) {
            if (selectedTab == 0) {
                LazyColumn(modifier = Modifier.padding(16.dp)) {
                    val plans = listOf(
                        "Bulan 1: Jaringan & Linux",
                        "Bulan 2: Web Security (OWASP Top 10)",
                        "Bulan 3: Privilege Escalation",
                        "Bulan 4: CTF & Lab Praktik",
                        "Bulan 5: Incident Response",
                        "Bulan 6: Sertifikasi & Portofolio"
                    )
                    items(plans) { plan ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text(text = plan, modifier = Modifier.padding(16.dp))
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text("Catatan hari ini...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (text.isNotBlank()) {
                                scope.launch {
                                    db.postDao().insert(Post(date = java.time.LocalDate.now().toString(), content = text))
                                    text = ""
                                }
                            }
                        },
                        modifier = Modifier.padding(top = 8.dp)
                    ) { Text("Simpan") }
                    Spacer(modifier = Modifier.height(16.dp))
                    LazyColumn {
                        items(posts) { post ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(text = post.date, style = MaterialTheme.typography.labelSmall)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = post.content)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
