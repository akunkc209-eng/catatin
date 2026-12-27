package id.riicode.catatin.ui

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.riicode.catatin.data.Db
import id.riicode.catatin.data.Note
import kotlinx.coroutines.launch

class NotesViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = Db.get(app).notes()
    val notes = dao.all()
    var editing by mutableStateOf<Note?>(null)
        private set
    var query by mutableStateOf("")

    fun open(note: Note) { editing = note }

    fun create() = viewModelScope.launch {
        if (editing == null) Note().let { editing = it.copy(id = dao.insert(it)) }
    }

    fun change(note: Note) {
        val next = note.copy(updatedAt = System.currentTimeMillis())
        editing = next
        viewModelScope.launch { dao.update(next) }
    }

    fun close() {
        val note = editing ?: return
        editing = null
        if (note.title.isBlank() && note.body.isBlank()) viewModelScope.launch { dao.delete(note) }
    }

    fun delete() {
        val note = editing ?: return
        editing = null
        viewModelScope.launch { dao.delete(note) }
    }
}
