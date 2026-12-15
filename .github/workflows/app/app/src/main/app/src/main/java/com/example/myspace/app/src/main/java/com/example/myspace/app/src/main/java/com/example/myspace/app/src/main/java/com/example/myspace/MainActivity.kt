package com.example.myspace

import android.content.pm.ApplicationInfo
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Store(this)
        setContent { MaterialTheme { App(store) } }
    }

    @Composable
    fun App(store: Store) {
        var unlocked by remember { mutableStateOf(store.pin == null) }
        var screen by remember { mutableStateOf("home") }
        var clones by remember { mutableStateOf(store.clones()) }

        if (!unlocked) return LockScreen(store.pin!!) { unlocked = true }

        when (screen) {
            "add" -> AddScreen(
                onBack = { screen = "home" },
                onPick = { pkg ->
                    val c = Clone(pkg, store.nextUserId(pkg))
                    if (Engine.install(c.pkg, c.userId)) {
                        store.add(c); clones = store.clones()
                    } else toast("Engine connected nahi hai (README dekho)")
                    screen = "home"
                })
            "settings" -> SettingsScreen(store) { screen = "home" }
            else -> HomeScreen(clones,
                onAdd = { screen = "add" },
                onSettings = { screen = "settings" },
                onOpen = { if (!Engine.launch(it.pkg, it.userId)) toast("Launch fail / engine nahi hai") },
                onRemove = { Engine.remove(it.pkg, it.userId); store.remove(it); clones = store.clones() })
        }
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    private fun label(pkg: String) = runCatching {
        packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
    }.getOrDefault(pkg)

    private fun icon(pkg: String): Drawable? = runCatching { packageManager.getApplicationIcon(pkg) }.getOrNull()

    @Composable
    fun AppIcon(pkg: String) {
        val d = remember(pkg) { icon(pkg) } ?: return
        Image(d.toBitmap(96, 96).asImageBitmap(), null, Modifier.size(48.dp))
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun HomeScreen(clones: List<Clone>, onAdd: () -> Unit, onSettings: () -> Unit,
                   onOpen: (Clone) -> Unit, onRemove: (Clone) -> Unit) {
        var menu by remember { mutableStateOf<Clone?>(null) }
        Scaffold(
            topBar = { TopAppBar(title = { Text("My Space") },
                actions = { TextButton(onSettings) { Text("Settings") } }) },
            floatingActionButton = { FloatingActionButton(onAdd) { Text("+") } }
        ) { pad ->
            LazyVerticalGrid(GridCells.Fixed(3), Modifier.padding(pad).padding(8.dp)) {
                items(clones) { c ->
                    Column(Modifier.padding(8.dp).clickable { onOpen(c) }, horizontalAlignment = Alignment.CenterHorizontally) {
                        AppIcon(c.pkg)
                        Text(label(c.pkg), maxLines = 1, style = MaterialTheme.typography.bodySmall)
                        Text("#${c.userId + 1}", style = MaterialTheme.typography.labelSmall)
                        TextButton({ menu = c }) { Text("Remove") }
                    }
                }
            }
        }
        menu?.let { c ->
            AlertDialog(onDismissRequest = { menu = null },
                title = { Text("Remove clone?") }, text = { Text(label(c.pkg)) },
                confirmButton = { TextButton({ onRemove(c); menu = null }) { Text("Remove") } },
                dismissButton = { TextButton({ menu = null }) { Text("Cancel") } })
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun AddScreen(onBack: () -> Unit, onPick: (String) -> Unit) {
        val apps = remember {
            packageManager.getInstalledApplications(0)
                .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null && it.packageName != packageName }
                .sortedBy { label(it.packageName).lowercase() }
        }
        Scaffold(topBar = { TopAppBar(title = { Text("Add app") },
            navigationIcon = { TextButton(onBack) { Text("Back") } }) }) { pad ->
            LazyColumn(Modifier.padding(pad)) {
                items(apps) { a: ApplicationInfo ->
                    Row(Modifier.fillMaxWidth().clickable { onPick(a.packageName) }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(a.packageName); Spacer(Modifier.width(12.dp)); Text(label(a.packageName))
                    }
                }
            }
        }
    }

    @Composable
    fun LockScreen(pin: String, onOk: () -> Unit) {
        var input by remember { mutableStateOf("") }
        Column(Modifier.fillMaxSize().padding(32.dp), Arrangement.Center) {
            Text("PIN dalo", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(input, { input = it; if (it == pin) onOk() }, singleLine = true)
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SettingsScreen(store: Store, onBack: () -> Unit) {
        var pin by remember { mutableStateOf(store.pin ?: "") }
        Scaffold(topBar = { TopAppBar(title = { Text("Settings") },
            navigationIcon = { TextButton(onBack) { Text("Back") } }) }) { pad ->
            Column(Modifier.padding(pad).padding(16.dp)) {
                Text("App lock PIN (khaali = lock off)")
                OutlinedTextField(pin, { pin = it }, singleLine = true)
                Button({ store.pin = pin.ifBlank { null }; toast("Saved"); onBack() }) { Text("Save") }
            }
        }
    }
}
