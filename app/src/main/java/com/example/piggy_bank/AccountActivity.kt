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

    private lateinit var db: DatabaseHelper


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_account)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = DatabaseHelper(this)// khởi tạo

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        tvName = findViewById(R.id.tvProfileName)
        imgAvatarProfile = findViewById(R.id.imgAvatar) // Đảm bảo ID này khớp với XML

        val txtEditProfile = findViewById<TextView>(R.id.txtEditProfile)
        val txtSetLimit = findViewById<TextView>(R.id.txtSetLimit)
        val txtManageSub = findViewById<TextView>(R.id.txtManageSubAccount)
        val txtDelete = findViewById<TextView>(R.id.txtDeleteAccount)

        tvName.text = SessionManager.currentUserName

        txtEditProfile.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        txtSetLimit.setOnClickListener {
            startActivity(Intent(this, SpendingLimitActivity::class.java))
        }

        txtManageSub.setOnClickListener {
            startActivity(Intent(this, ManagerSubAccountActivity::class.java))
        }

        txtDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Xác nhận")
                .setMessage("Bạn có chắc muốn xóa tài khoản không")
                .setPositiveButton("Xóa") { _, _ ->
                    db.deleteUser(SessionManager.currentUserId)
                    SessionManager.logout()
                    Toast.makeText(this, "Đã xóa tài khoản", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Hủy") { dialog, _ -> dialog.dismiss() }
                .show()
        }

        btnBack.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        btnLogout.setOnClickListener {
            SessionManager.logout()
            Toast.makeText(this, "Bạn đã đăng xuất!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        tvName.text = SessionManager.currentUserName
    }

}