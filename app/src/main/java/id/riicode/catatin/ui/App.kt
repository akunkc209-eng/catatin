package id.riicode.catatin.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

private val Plum = Color(0xFF30246E)
private val Teal = Color(0xFF587EBE)
private val Coral = Color(0xFFFF6F91)

private fun Modifier.glass(): Modifier {
    val shape = RoundedCornerShape(30.dp)
    return clip(shape)
        .background(Color.Black.copy(alpha = .3f))
        .background(Color.White.copy(alpha = .18f))
        .border(1.dp, Color.White.copy(alpha = .6f), shape)
}

@Composable
fun App(vm: NotesViewModel = viewModel()) {
    MaterialTheme(colorScheme = darkColorScheme(primary = Coral, onPrimary = Plum, surface = Plum)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Plum, Teal)))) {
            CompositionLocalProvider(LocalContentColor provides Color.White) {
                Box(Modifier.safeDrawingPadding().padding(16.dp)) {
                    if (vm.editing == null) NoteList(vm) else Editor(vm)
                }
            }
        }
    }
}

@Composable
private fun Field(value: String, hint: String, modifier: Modifier, single: Boolean = false, onChange: (String) -> Unit) {
    TextField(
        value, onChange, modifier.glass(), singleLine = single,
        placeholder = { Text(hint, color = Color.White) },
        colors = TextFieldDefaults.colors(
            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
private fun NoteList(vm: NotesViewModel) {
    val all by vm.notes.collectAsState(emptyList())
    val shown = all.filter { it.title.contains(vm.query, true) || it.body.contains(vm.query, true) }
    Box(Modifier.fillMaxSize()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Halo! Mau catat apa?", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Field(vm.query, "Cari catatan", Modifier.fillMaxWidth(), true) { vm.query = it }
            if (shown.isEmpty()) Text(if (all.isEmpty()) "Belum ada catatan." else "Tidak ketemu.")
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 80.dp)) {
                items(shown, key = { it.id }) { note ->
                    Column(Modifier.fillMaxWidth().glass().clickable { vm.open(note) }.padding(20.dp)) {
                        Text((if (note.pinned) "📌 " else "") + note.title.ifBlank { "Tanpa judul" }, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (note.body.isNotBlank()) Text(note.body, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { vm.create() }, containerColor = Coral, contentColor = Plum,
            modifier = Modifier.align(Alignment.BottomEnd)
        ) { Text("+ Catatan") }
    }
}

@Composable
private fun Editor(vm: NotesViewModel) {
    val note = vm.editing ?: return
    var confirm by remember { mutableStateOf(false) }
    BackHandler { vm.close() }
    Column(Modifier.fillMaxSize().imePadding(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton({ vm.close() }) { Text("‹ Kembali", color = Color.White) }
            Row {
                TextButton({ vm.change(note.copy(pinned = !note.pinned)) }) { Text(if (note.pinned) "Lepas pin" else "Pin", color = Color.White) }
                TextButton({ confirm = true }) { Text("Hapus", color = Color.White) }
            }
        }
        Field(note.title, "Judul", Modifier.fillMaxWidth(), true) { vm.change(note.copy(title = it)) }
        Field(note.body, "Tulis di sini…", Modifier.fillMaxWidth().weight(1f)) { vm.change(note.copy(body = it)) }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Hapus catatan ini?") },
        confirmButton = { TextButton({ vm.delete() }) { Text("Hapus") } },
        dismissButton = { TextButton({ confirm = false }) { Text("Batal") } }
    )
}
