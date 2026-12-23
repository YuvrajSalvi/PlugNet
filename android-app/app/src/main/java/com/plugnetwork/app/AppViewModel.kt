package com.plugnetwork.app

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val db = PlugDb.get(app)
    private val dao = db.dao()
    private val prefs = app.getSharedPreferences("settings", Context.MODE_PRIVATE)
    val contacts = dao.contacts()
    var name by mutableStateOf(prefs.getString("name", "PLUG user")!!)
        private set
    var secureScreen by mutableStateOf(prefs.getBoolean("secure", true))
        private set
    var id by mutableStateOf(Identity.id())
        private set

    fun messages(contactId: String) = dao.messages(contactId)
    fun rename(v: String) { name = v.take(40); prefs.edit().putString("name", name).apply() }
    fun secure(v: Boolean) { secureScreen = v; prefs.edit().putBoolean("secure", v).apply() }

    private fun toast(s: String) = Toast.makeText(getApplication<Application>(), s, Toast.LENGTH_SHORT).show()

    fun addContact(qr: String) {
        val card = ContactCard.decode(qr)
        when {
            card == null -> toast("Not a valid PLUG code")
            card.id == id -> toast("That is your own code")
            else -> viewModelScope.launch {
                dao.save(Contact(card.id, card.name, card.publicKey)); toast("Saved ${card.name}")
            }
        }
    }
    fun remove(contactId: String) = viewModelScope.launch {
        dao.deleteMessages(contactId); dao.deleteContact(contactId)
    }
    fun draft(contactId: String, text: String) = viewModelScope.launch {
        dao.add(Message(contactId = contactId, text = text, time = System.currentTimeMillis()))
    }
    fun wipe() = viewModelScope.launch {
        withContext(Dispatchers.IO) { db.clearAllTables(); Identity.delete() }
        prefs.edit().clear().apply()
        name = "PLUG user"; secureScreen = true; id = Identity.id()
    }
}
