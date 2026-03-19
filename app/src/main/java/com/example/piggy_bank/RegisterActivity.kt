package com.example.piggy_bank

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RegisterActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = DatabaseHelper(this) // Khởi tạo DB

        val edtUser = findViewById<EditText>(R.id.edtUser)
        val edtPass = findViewById<EditText>(R.id.edtPass)
        val edtConfirm = findViewById<EditText>(R.id.edtConfirm)
        val edtParentName = findViewById<EditText>(R.id.edtParentName)
        val cbIsChild     = findViewById<CheckBox>(R.id.cbIsChild)
        val btnRegister = findViewById<Button>(R.id.btnRegister)


        //Khi nhấn vào checkbox, hiển thị textView nhập tên bố/mẹ
        cbIsChild.setOnCheckedChangeListener { _, isChecked ->
            edtParentName.visibility = if (isChecked) View.VISIBLE else View.GONE
        }


        btnRegister.setOnClickListener {

            val username = edtUser.text.toString().trim()
            val password = edtPass.text.toString().trim()
            val confirm  = edtConfirm.text.toString().trim()
            val isChild    = cbIsChild.isChecked
            val parentName = edtParentName.text.toString().trim()


            if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirm) {
                Toast.makeText(this, "Mật khẩu nhập lại không chính xác!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isChild && parentName.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên tài khoản bố/mẹ!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            if (isChild) {
                val parentId = db.getUserIdByUsername(parentName)
                if (parentId == -1) {
                    Toast.makeText(this, "Không tìm thấy tài khoản bố/mẹ!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val success = db.registerChild(username, password, parentId)
                if (success) {
                    Toast.makeText(this, "Đăng ký tài khoản trẻ em thành công!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Tên tài khoản đã tồn tại!", Toast.LENGTH_SHORT).show()
                }
            }

            //Đăng ký tài khoản thường
            else {
                val success = db.register(username, password)
                if (success) {
                    Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Tên tài khoản đã tồn tại!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}