package com.example.ltddd
data class User(
    val id: String = "",
    val username: String = "",
    val password: String = "",
    val role: String = ""
) {
    // Firebase cần constructor không tham số để chuyển đổi dữ liệu
    constructor() : this("", "", "", "")
}