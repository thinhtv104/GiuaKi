package com.example.ltddd

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    UserScreen()
                }
            }
        }
    }
}

@Composable
fun UserScreen(viewModel: UserViewModel = viewModel()) {
    // State cho Thêm mới
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }

    // State cho Dialog Chỉnh sửa
    var showEditDialog by remember { mutableStateOf(false) }
    var userToEdit by remember { mutableStateOf<User?>(null) }
    var editUsername by remember { mutableStateOf("") }
    var editPassword by remember { mutableStateOf("") }
    var editRole by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("QUẢN LÝ USER (FIREBASE)", style = MaterialTheme.typography.headlineSmall, color = Color.Blue)

        Spacer(modifier = Modifier.height(8.dp))

        // Khu vực nhập liệu
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role") }, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                if (username.isNotBlank()) {
                    viewModel.addUser(username, password, role)
                    username = ""; password = ""; role = ""
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("THÊM MỚI")
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        // Danh sách hiển thị
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(viewModel.users) { user ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "User: ${user.username}", style = MaterialTheme.typography.titleMedium)
                            Text(text = "Role: ${user.role}", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                        }

                        // Nút Sửa
                        IconButton(onClick = {
                            userToEdit = user
                            editUsername = user.username
                            editPassword = user.password
                            editRole = user.role
                            showEditDialog = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFFFFA500))
                        }

                        // Nút Xóa
                        IconButton(onClick = { viewModel.deleteUser(user.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }

    // Hộp thoại chỉnh sửa (Pop-up)
    if (showEditDialog && userToEdit != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Cập nhật thông tin") },
            text = {
                Column {
                    TextField(value = editUsername, onValueChange = { editUsername = it }, label = { Text("Username") })
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(value = editPassword, onValueChange = { editPassword = it }, label = { Text("Password") })
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(value = editRole, onValueChange = { editRole = it }, label = { Text("Role") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateUser(userToEdit!!.id, editUsername, editPassword, editRole)
                    showEditDialog = false
                }) { Text("LƯU") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("HỦY") }
            }
        )
    }
}