package com.example.piggy_bank

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "PiggyBank.db", null, 3) {

    override fun onCreate(db: SQLiteDatabase?) {

        //bảng đầu tiên bảng tài khoản người dùng
        db?.execSQL("""
            CREATE TABLE Users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT, 
                username TEXT,                             
                password TEXT,                         
                parent_id INTEGER DEFAULT NULL,
                FOREIGN KEY(parent_id) REFERENCES Users(user_id)
            )
        """)

        // tại 2 tài khoản mặc định
        db?.execSQL("INSERT INTO Users (username, password) VALUES ('linh', '160906')")
        db?.execSQL("INSERT INTO Users (username, password) VALUES ('my', '030906')")

        //Tổng hợp tất cả doanh mục
        //mục chi có type là 0 còn thu là 1
        db?.execSQL("""
            CREATE TABLE Categories (
                cat_id INTEGER PRIMARY KEY AUTOINCREMENT, 
                cat_name TEXT,                           
                cat_icon TEXT,                          
                type INTEGER                              
            )
        """)

        // các doanh mục chi
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Ăn uống', 'ic_food', 0)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Di chuyển', 'ic_transport', 0)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Quần áo', 'ic_clothes', 0)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Mỹ phẩm', 'ic_beauty', 0)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Giáo dục', 'ic_education', 0)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Tiền nhà', 'ic_house', 0)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Sức khỏe', 'ic_health', 0)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Giải trí', 'ic_entertainment', 0)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Ăn vặt', 'ic_snack', 0)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Điện thoại', 'ic_phone', 0)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Điện nước', 'ic_electric', 0)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Khác', 'ic_other', 0)")

        //Các doanh mục thu
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Lương', 'ic_salary', 1)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Thưởng', 'ic_bonus', 1)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Freelance', 'ic_freelance', 1)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Bán hàng', 'ic_shop', 1)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Đầu tư', 'ic_invest', 1)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Lì xì', 'ic_gift', 1)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Cho thuê', 'ic_rent', 1)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Học bổng', 'ic_scholarship', 1)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Hoàn tiền', 'ic_refund', 1)")
        db?.execSQL("INSERT INTO Categories (cat_name, cat_icon, type) VALUES ('Khác', 'ic_other', 1)")


        //này là quang trọng nhất
        //Lưu khoảng thu hay chi khi nhập vào thì nó sẽ lưu trong bảng này
        db?.execSQL("""
            CREATE TABLE Transactions (
                trans_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,                            
                cat_id INTEGER,                             
                amount REAL,                                
                type INTEGER,                               
                note TEXT,                                  
                date DATE,                                  
                FOREIGN KEY(user_id) REFERENCES Users(user_id),
                FOREIGN KEY(cat_id) REFERENCES Categories(cat_id)
            )
        """)

        //này là bảng để lưu các hạn mức
        //Khi đặt hạn mức nó sẽ lưu trong này
        db?.execSQL("""
             CREATE TABLE Budgets (
                budget_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                amount_limit REAL,
                month INTEGER,
                year INTEGER,
                warn_level INTEGER DEFAULT 0,
                FOREIGN KEY(user_id) REFERENCES Users(user_id)
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS Budgets")
        db?.execSQL("DROP TABLE IF EXISTS Transactions")
        db?.execSQL("DROP TABLE IF EXISTS Categories")
        db?.execSQL("DROP TABLE IF EXISTS Users")
        onCreate(db)
    }

    // Hàm đăng nhập
    fun login(username: String, password: String): Int {
        val db = readableDatabase
        //truy vấn dữ liệu trong bảng Users
        val cursor = db.rawQuery(
            "SELECT user_id FROM Users WHERE username = ? AND password = ?",
            arrayOf(username, password)
        )

        val userId = if (cursor.moveToFirst()) cursor.getInt(0) else -1
        cursor.close()
        return userId
    }

    // hàm đăng ký
    fun register(username: String, password: String): Boolean {

        val db = readableDatabase

        // check xem thử có bị trùng không
        val cursor = db.rawQuery(
            "SELECT user_id FROM Users WHERE username = ?",
            arrayOf(username)
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        if (exists) return false

        //thêm vào Bảng
        val values = ContentValues().apply {
            put("username", username)
            put("password", password)
        }
        writableDatabase.insert("Users", null, values)
        return true
    }

    //Hàm xóa tài khoản
    fun deleteUser(userId: Int) {
        // tìm dòng có id đó ,xóa khỏi DB
        writableDatabase.delete("Users", "user_id = ?", arrayOf(userId.toString()))
    }

    //Hàm lọc theo Type
    // sẽ trả về danh sách doanh mục của thu hoặc chi
    fun getCategories(type: Int): List<Category> {
        val list = mutableListOf<Category>()
        val cursor = readableDatabase.rawQuery(
            "SELECT cat_id, cat_name, cat_icon, type FROM Categories WHERE type = ?",
            arrayOf(type.toString())
        )

        while (cursor.moveToNext()) {
            list.add(
                Category(
                    catId   = cursor.getInt(0),
                    catName = cursor.getString(1),
                    catIcon = cursor.getString(2),
                    type    = cursor.getInt(3)
                )
            )
        }
        cursor.close()
        return list
    }

    // thêm giao dịch thu or chi
    fun addTransaction(userId: Int, catId: Int, amount: Double, type: Int, note: String, date: String) {
        val values = ContentValues().apply {
            put("user_id", userId)
            put("cat_id", catId)
            put("amount", amount)
            put("type", type)
            put("note", note)
            put("date", date)
        }
        writableDatabase.insert("Transactions", null, values)
    }

    fun getTotalExpenseByDate(userId: Int, date: String): Double {
        val cursor = readableDatabase.rawQuery(
            "SELECT SUM(amount) FROM Transactions WHERE user_id = ? AND type = 0 AND date = ?",
            arrayOf(userId.toString(), date)
        )
        val total = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        return total
    }

    fun getTotalIncomeByDate(userId: Int, date: String): Double {
        val cursor = readableDatabase.rawQuery(
            "SELECT SUM(amount) FROM Transactions WHERE user_id = ? AND type = 1 AND date = ?",
            arrayOf(userId.toString(), date)
        )
        val total = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        return total
    }


    fun getTotalExpenseByMonth(userId: Int, month: Int, year: Int): Double {
        val monthStr = "%04d-%02d".format(year, month) // VD: "2026-03"
        val cursor = readableDatabase.rawQuery(
            "SELECT SUM(amount) FROM Transactions WHERE user_id = ? AND type = 0 AND strftime('%Y-%m', date) = ?",
            arrayOf(userId.toString(), monthStr)
        )
        val total = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        return total
    }

    fun getTotalIncomeByMonth(userId: Int, month: Int, year: Int): Double {
        val monthStr = "%04d-%02d".format(year, month) // VD: "2026-03"
        val cursor = readableDatabase.rawQuery(
            "SELECT SUM(amount) FROM Transactions WHERE user_id = ? AND type = 1 AND strftime('%Y-%m', date) = ?",
            arrayOf(userId.toString(), monthStr)
        )
        val total = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        return total
    }


    fun getTransactionsByMonth(userId: Int, type: Int, month: Int, year: Int): List<Triple<String, Double, String>> {

        val monthStr = "%04d-%02d".format(year, month)
        val list = mutableListOf<Triple<String, Double, String>>()
        val cursor = readableDatabase.rawQuery("""
            SELECT c.cat_name, SUM(t.amount), c.cat_icon
            FROM Transactions t
            JOIN Categories c ON t.cat_id = c.cat_id
            WHERE t.user_id = ? AND t.type = ? AND strftime('%Y-%m', t.date) = ?
            GROUP BY c.cat_name
        """, arrayOf(userId.toString(), type.toString(), monthStr))
        while (cursor.moveToNext()) {
            list.add(Triple(cursor.getString(0), cursor.getDouble(1), cursor.getString(2)))
        }
        cursor.close()
        return list
    }


    //Hàm đẻ update tài khoản
    //Đôit tên đăng nhập, mật khẩu đăng nhập
    fun updateProfile(userId: Int, newName: String, newPass: String?): Boolean {

        // Kiểm tra tên mới có bị trùng với user khác không
        val cursor = readableDatabase.rawQuery(
            "SELECT user_id FROM Users WHERE username = ? AND user_id != ?",
            arrayOf(newName, userId.toString())
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        if (exists) return false

        // Cập nhật tên
        val values = android.content.ContentValues().apply {
            put("username", newName)
            if (newPass != null) put("password", newPass) // Chỉ cập nhật pass nếu có nhập mới
        }
        writableDatabase.update("Users", values, "user_id = ?", arrayOf(userId.toString()))
        return true
    }

    //Này để lưu Khi ma đặt hạn mức nó sẽ lưu vào bảng budget
    fun saveBudget(userId: Int, amountLimit: Double, month: Int, year: Int) {
        val cursor = readableDatabase.rawQuery(
            "SELECT budget_id FROM Budgets WHERE user_id = ? AND month = ? AND year = ?",
            arrayOf(userId.toString(), month.toString(), year.toString())
        )
        val exists   = cursor.moveToFirst()
        val budgetId = if (exists) cursor.getInt(0) else -1
        cursor.close()

        val values = ContentValues().apply {
            put("user_id",      userId)
            put("amount_limit", amountLimit)
            put("month",        month)
            put("year",         year)
            put("warn_level",   0)
        }

        if (exists) {
            writableDatabase.update("Budgets", values, "budget_id = ?", arrayOf(budgetId.toString()))
        } else {
            writableDatabase.insert("Budgets", null, values)
        }
    }

    //Đăng nhập với tài khoản trẻ em
    fun loginChild(username: String, password: String, parentId: Int): Int {
        val cursor = readableDatabase.rawQuery(
            "SELECT user_id FROM Users WHERE username = ? AND password = ? AND parent_id = ?",
            arrayOf(username, password, parentId.toString())
        )
        val userId = if (cursor.moveToFirst()) cursor.getInt(0) else -1
        cursor.close()
        return userId
    }


    fun getUserIdByUsername(username: String): Int {
        val cursor = readableDatabase.rawQuery(
            "SELECT user_id FROM Users WHERE username = ?",
            arrayOf(username)
        )
        val userId = if (cursor.moveToFirst()) cursor.getInt(0) else -1
        cursor.close()
        return userId
    }

    //đăng ký tài khoản trẻ em
    fun registerChild(username: String, password: String, parentId: Int): Boolean {

        val cursor = readableDatabase.rawQuery(
            "SELECT user_id FROM Users WHERE username = ?",
            arrayOf(username)
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        if (exists) return false


        val values = android.content.ContentValues().apply {
            put("username",  username)
            put("password",  password)
            put("parent_id", parentId)
        }
        writableDatabase.insert("Users", null, values)
        return true
    }

    //Hàm này để lấy ra danh sách cách giao dịch thu chi ra ngày
    //Sử dụng trong cái listView ở trang View í
    fun getTransactionListByDate(userId: Int, date: String): List<TransactionDetail> {
        val list = mutableListOf<TransactionDetail>()
        val cursor = readableDatabase.rawQuery("""
        SELECT t.trans_id, c.cat_name, t.note, t.amount, t.type
        FROM Transactions t
        JOIN Categories c ON t.cat_id = c.cat_id
        WHERE t.user_id = ? AND t.date = ?
        ORDER BY t.trans_id DESC
    """, arrayOf(userId.toString(), date))
        while (cursor.moveToNext()) {
            list.add(TransactionDetail(
                transId = cursor.getInt(0),
                catName = cursor.getString(1),
                note    = cursor.getString(2),
                amount  = cursor.getDouble(3),
                type    = cursor.getInt(4)
            ))
        }
        cursor.close()
        return list
    }

    //hàm để xóa đi 1 giao dịch
    //Này nó cũng được dùng trong cái listView của trang Home
    fun deleteTransaction(transId: Int) {
        writableDatabase.delete("Transactions", "trans_id = ?", arrayOf(transId.toString()))
    }


    //nè cái đây để cảnh báo khi vượt quá hạn mức chi tiêu đã đặt
    // Lấy hạn mức của tháng hiện tại
    fun getBudget(userId: Int, month: Int, year: Int): Double {
        val cursor = readableDatabase.rawQuery(
            "SELECT amount_limit FROM Budgets WHERE user_id = ? AND month = ? AND year = ?",
            arrayOf(userId.toString(), month.toString(), year.toString())
        )
        val limit = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        return limit
    }

    // Lấy mức cảnh báo hiện tại
    fun getWarnLevel(userId: Int, month: Int, year: Int): Int {
        val cursor = readableDatabase.rawQuery(
            "SELECT warn_level FROM Budgets WHERE user_id = ? AND month = ? AND year = ?",
            arrayOf(userId.toString(), month.toString(), year.toString())
        )
        val level = if (cursor.moveToFirst()) cursor.getInt(0) else 0
        cursor.close()
        return level
    }


    // Cập nhật mức cảnh báo
    fun setWarnLevel(userId: Int, month: Int, year: Int, level: Int) {
        val values = ContentValues().apply {
            put("warn_level", level)
        }
        writableDatabase.update(
            "Budgets", values,
            "user_id = ? AND month = ? AND year = ?",
            arrayOf(userId.toString(), month.toString(), year.toString())
        )
    }


}
