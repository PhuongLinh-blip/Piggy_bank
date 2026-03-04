package com.example.piggy_bank

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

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

        val edtName = findViewById<EditText>(R.id.edtName)
        val edtMk = findViewById<EditText>(R.id.edtMk)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnDangky = findViewById<Button>(R.id.btnDangky)

        btnLogin.setOnClickListener {
            val name = edtName.text.toString().trim()
            val pass = edtMk.text.toString().trim()

            //Lấy dữ liệu đã lưu
            val sharedPref = getSharedPreferences("ACCOUNT", MODE_PRIVATE)
            val savedUser = sharedPref.getString("username", "")
            val savedPass = sharedPref.getString("password", "")


            if (name.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
            } else if (name == savedUser && pass == savedPass) {

                DataManager.login(name)

                Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Sai tài khoản hoặc mật khẩu!", Toast.LENGTH_SHORT).show()
            }
        }

        btnDangky.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
}