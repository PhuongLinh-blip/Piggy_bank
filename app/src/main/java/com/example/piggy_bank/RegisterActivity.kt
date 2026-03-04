package com.example.piggy_bank

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val edtUser = findViewById<EditText>(R.id.edtUser)
        val edtPass = findViewById<EditText>(R.id.edtPass)
        val edtConfirm = findViewById<EditText>(R.id.edtConfirm)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnRegister.setOnClickListener {
            val user = edtUser.text.toString().trim()
            val pass = edtPass.text.toString().trim()
            val confirm = edtConfirm.text.toString().trim()

            if(user.isEmpty() || pass.isEmpty() || confirm.isEmpty() ){
                Toast.makeText(this, "vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()

            }else if(pass != confirm){
                Toast.makeText(this, "Mật khẩu nhập lại không chính xác! ", Toast.LENGTH_SHORT).show()

            }else{
                //này để lưu tạm tài khoản vừa mới tạo để bên đăng nhập
                val sharedPref = getSharedPreferences("ACCOUNT", MODE_PRIVATE)
                val editor = sharedPref.edit()
                editor.putString("username", user)
                editor.putString("password", pass)
                editor.apply()

                Toast.makeText(this, "Bạn đã đăng ký thành công!", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            }
        }

    }
}