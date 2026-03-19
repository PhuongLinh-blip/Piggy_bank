package com.example.piggy_bank

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class EditProfileActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        db = DatabaseHelper(this)


        val btnBack = findViewById<ImageView>(R.id.btnBackEdit)
        val edtName = findViewById<EditText>(R.id.edtEditName)
        val edtPassword = findViewById<EditText>(R.id.edtEditPassword)
        val btnSaveProfile = findViewById<AppCompatButton>(R.id.btnSaveProfile)

        // Hiển thị tên hiện tại vào ô nhập
        edtName.setText(SessionManager.currentUserName)

        btnBack.setOnClickListener { finish() }

        btnSaveProfile.setOnClickListener {
            val newName = edtName.text.toString().trim()
            val newPass = edtPassword.text.toString().trim()


            if (newName.isEmpty()) {
                Toast.makeText(this, "Tên không được để trống!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val success = db.updateProfile(
                userId  = SessionManager.currentUserId,
                newName = newName,
                newPass = if (newPass.isEmpty()) null else newPass
            )
            if (success) {

                SessionManager.currentUserName = newName
                Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
                finish()
            }
            else {
                Toast.makeText(this, "Tên đã tồn tại, vui lòng chọn tên khác!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}