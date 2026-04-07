package com.example.ltddd


import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore

class UserViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val _users = mutableStateListOf<User>()
    val users: List<User> = _users

    init {
        // Lắng nghe dữ liệu thời gian thực từ Firebase
        listenToUsers()
    }

    private fun listenToUsers() {
        db.collection("users").addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            if (snapshot != null) {
                _users.clear()
                val list = snapshot.toObjects(User::class.java)
                _users.addAll(list)
            }
        }
    }

    // Chức năng THÊM
    fun addUser(username: String, pass: String, role: String) {
        val id = db.collection("users").document().id
        val newUser = User(id, username, pass, role)
        db.collection("users").document(id).set(newUser)
    }

    // Chức năng XÓA
    fun deleteUser(userId: String) {
        db.collection("users").document(userId).delete()
    }

    // Chức năng SỬA
    fun updateUser(userId: String, newUsername: String, newPass: String, newRole: String) {
        val updatedData = mapOf(
            "username" to newUsername,
            "password" to newPass,
            "role" to newRole
        )
        db.collection("users").document(userId).update(updatedData)
    }
}