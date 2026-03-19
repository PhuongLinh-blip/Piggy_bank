package com.example.piggy_bank


//Này là để lưu trạng thái đăng nhập
object SessionManager {
    var isLoggedIn: Boolean = false
    var currentUserId: Int = -1
    var currentUserName: String = ""


    fun login(userId: Int, userName: String) {
        isLoggedIn = true
        currentUserId = userId
        currentUserName = userName
    }


    fun logout() {
        isLoggedIn = false
        currentUserId = -1
        currentUserName = ""
    }
}