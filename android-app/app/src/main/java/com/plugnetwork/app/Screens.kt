package com.plugnetwork.app

import android.net.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

@Composable fun Title(t: String) = Text(t, style = MaterialTheme.typography.headlineSmall)

@Composable fun ContactsScreen(vm: AppViewModel, contacts: List<Contact>, go: (String) -> Unit) {
    val scan = rememberLauncherForActivityResult(ScanContract()) { r -> r.contents?.let { vm.addContact(it) } }
    Column {
        Title("Contacts")
        Button(onClick = {
            scan.launch(ScanOptions().setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                .setBeepEnabled(false).setOrientationLocked(false))
        }) { Text("Scan contact QR") }
        if (contacts.isEmpty()) Text("No contacts yet")
        LazyColumn {
            items(contacts, key = { it.id }) { c ->
                Column(Modifier.padding(vertical = 8.dp)) {
                    Text("${c.name} · ${c.id.take(8)}")
                    Row {
                        TextButton({ go("chat/${c.id}") }) { Text("Chat") }
                        TextButton({ go("call/${c.id}") }) { Text("Call") }
                        TextButton({ vm.remove(c.id) }) { Text("Delete") }
                    }
                }
            }
        }
    }
}

@Composable fun QrScreen(vm: AppViewModel) {
    val qr = remember(vm.name, vm.id) {
        BarcodeEncoder().encodeBitmap(Identity.card(vm.name.ifBlank { "PLUG user" }), BarcodeFormat.QR_CODE, 800, 800).asImageBitmap()
    }
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Title(vm.name)
        Image(qr, "My contact QR code", Modifier.widthIn(max = 320.dp).fillMaxWidth().aspectRatio(1f))
        Text("ID: ${vm.id}")
        Text("Share in person. Anyone can choose any name, so check the ID.")
    }
}

@Composable fun NetworkScreen() {
    val context = LocalContext.current
    var status by remember { mutableStateOf("Wi-Fi not connected") }
    DisposableEffect(Unit) {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onLinkPropertiesChanged(network: Network, link: LinkProperties) {
                status = "Wi-Fi connected\n" +
                    link.linkAddresses.joinToString("\n") { it.address.hostAddress ?: "" }
            }
            override fun onLost(network: Network) { status = "Wi-Fi not connected" }
        }
        val request = NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI).build()
        cm.registerNetworkCallback(request, callback)
        onDispose { cm.unregisterNetworkCallback(callback) }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Title("Network status")
        Text(status)
        Text("PLUG nodes: not available in Phase 1. No peer discovery yet.")
    }
}

@Composable fun ChatScreen(vm: AppViewModel, c: Contact) {
    val messages by remember(c.id) { vm.messages(c.id) }.collectAsState(emptyList())
    var text by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Title(c.name)
        Text("Saved on this phone only. Sending arrives in Phase 2.")
        LazyColumn(Modifier.weight(1f)) {
            items(messages, key = { it.seq }) { Text("${it.text}  (not sent)", Modifier.padding(6.dp)) }
        }
        Row {
            OutlinedTextField(text, { text = it.take(2000) }, Modifier.weight(1f))
            TextButton({ if (text.isNotBlank()) { vm.draft(c.id, text); text = "" } }) { Text("Save") }
        }
    }
}

@Composable fun CallScreen(c: Contact) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Title("Call ${c.name}")
        Text("Interface only. No audio is recorded or sent. Calls arrive in Phase 3.")
        Button({}, enabled = false) { Text("Call") }
    }
}

@Composable fun SettingsScreen(vm: AppViewModel) {
    var confirm by remember { mutableStateOf(false) }
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Title("Settings and privacy")
        OutlinedTextField(vm.name, vm::rename, label = { Text("Display name") }, singleLine = true)
        Row {
            Text("Block screenshots", Modifier.weight(1f))
            Switch(vm.secureScreen, vm::secure)
        }
        Text("No internet permission. Data stays on this phone; the database is not encrypted yet.")
        OutlinedButton({ confirm = true }) { Text("Delete identity and all data") }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Delete everything?") },
        text = { Text("Contacts will need to scan your new code. This cannot be undone.") },
        confirmButton = { TextButton({ confirm = false; vm.wipe() }) { Text("Delete") } },
        dismissButton = { TextButton({ confirm = false }) { Text("Cancel") } }
    )
}
