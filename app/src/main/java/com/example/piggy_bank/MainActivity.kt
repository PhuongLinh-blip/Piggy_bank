package com.example.piggy_bank

import android.annotation.SuppressLint
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var sharedPref: SharedPreferences

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = DatabaseHelper(this)
        sharedPref = getSharedPreferences("REMEMBER_LOGIN", MODE_PRIVATE)

        val edtName    = findViewById<EditText>(R.id.edtName)
        val edtMk      = findViewById<EditText>(R.id.edtMk)
        val cbRemember = findViewById<CheckBox>(R.id.cbRemember)
        val btnLogin   = findViewById<Button>(R.id.btnLogin)
        val btnDangky  = findViewById<Button>(R.id.btnDangky)

        // Nếu đã lưu thông tin trước đó thì tự động điền vào
        val savedUsername = sharedPref.getString("username", "")
        val savedPassword = sharedPref.getString("password", "")
        val isRemembered  = sharedPref.getBoolean("remember", false)

        if (isRemembered && !savedUsername.isNullOrEmpty()) {
            edtName.setText(savedUsername)
            edtMk.setText(savedPassword)
            cbRemember.isChecked = true
        }

        btnLogin.setOnClickListener {
            val username = edtName.text.toString().trim()
            val password = edtMk.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userId = db.login(username, password)

            if (userId != -1) {
                // Nếu tick ghi nhớ thì lưu lại, không thì xóa
                val editor = sharedPref.edit()
                if (cbRemember.isChecked) {
                    editor.putString("username", username)
                    editor.putString("password", password)
                    editor.putBoolean("remember", true)
                } else {
                    editor.clear()
                }
                editor.apply()

                SessionManager.login(userId, username)
                Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Sai tài khoản hoặc mật khẩu!", Toast.LENGTH_SHORT).show()
            }
        }

        btnDangky.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}