package com.example.piggy_bank

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AccountActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_account)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val tvName = findViewById<TextView>(R.id.tvProfileName)
        val txtDelete = findViewById<TextView>(R.id.txtDeleteAccount)
        val receivedName = intent.getStringExtra("USER_NAME")

        tvName.text = if (DataManager.currentUserName.isNotEmpty())
            DataManager.currentUserName else "Người dùng"

        //Nút xóa tài khoản
        txtDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Xác nhận")
                .setMessage("Có chắc muốn xóa tài khoản này không?")
                .setPositiveButton("Xóa") { _, _ ->
                    getSharedPreferences("ACCOUNT", MODE_PRIVATE).edit().clear().apply()

                    DataManager.logout()
                    Toast.makeText(this, "Đã xóa tài khoản", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Hủy") { dialog, _ -> dialog.dismiss() }
                .create().show()
        }
        //Dấu thoát ra bên trên
        btnBack.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
        }
        //Nút đăng xuất
        btnLogout.setOnClickListener {
            Toast.makeText(this, "Bạn đã đăng xuất!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
    }
}