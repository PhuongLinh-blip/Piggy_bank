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

    private lateinit var tvName: TextView
    private lateinit var imgAvatarProfile: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_account)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Ánh xạ View
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        tvName = findViewById(R.id.tvProfileName)
        imgAvatarProfile = findViewById(R.id.imgAvatar) // Đảm bảo ID này khớp với XML

        val txtEditProfile = findViewById<TextView>(R.id.txtEditProfile)
        val txtSetLimit = findViewById<TextView>(R.id.txtSetLimit)
        val txtManageSub = findViewById<TextView>(R.id.txtManageSubAccount)
        val txtDelete = findViewById<TextView>(R.id.txtDeleteAccount)

        // 2. Sự kiện Chỉnh sửa thông tin
        txtEditProfile.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        // 3. Sự kiện Đặt hạn mức chi tiêu
        txtSetLimit.setOnClickListener {
            startActivity(Intent(this, SpendingLimitActivity::class.java))
        }

        // 4. Sự kiện Quản lý tài khoản con
        txtManageSub.setOnClickListener {
            Toast.makeText(this, "Tính năng đang phát triển", Toast.LENGTH_SHORT).show()
        }

        // 5. Nút xóa tài khoản
        txtDelete.setOnClickListener {
            showDeleteConfirmDialog()
        }

        // 6. Nút quay lại
        btnBack.setOnClickListener { finish() }

        // 7. Nút đăng xuất
        btnLogout.setOnClickListener {
            DataManager.logout()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun updateUI() {
        tvName.text = if (DataManager.currentUserName.isNotEmpty())
            DataManager.currentUserName else "Người dùng"

        imgAvatarProfile.setImageResource(R.drawable.product1)
    }

    private fun showDeleteConfirmDialog() {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận")
            .setMessage("Có chắc muốn xóa tài khoản này không?")
            .setPositiveButton("Xóa") { _, _ ->
                getSharedPreferences("ACCOUNT", MODE_PRIVATE).edit().clear().apply()
                DataManager.logout()
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton("Hủy") { dialog, _ -> dialog.dismiss() }
            .create().show()
    }
}