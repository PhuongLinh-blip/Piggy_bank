package com.example.piggy_bank

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Calendar
import android.widget.CalendarView
import android.widget.ListView
import java.text.SimpleDateFormat
import java.util.Locale

class HomeActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private var selectedDateStr: String = "" // Ngày đang chọn dạng "yyyy-MM-dd"
    private lateinit var transactionAdapter: TransactionAdapter
    private var transactionList = mutableListOf<TransactionDetail>()


    //Hàm chung để định dạng tiền .000 chứ , xấu
    private fun formatMoney(amount: Double): String {
        return String.format("%,.0f", amount).replace(",", ".") + "đ"
    }


    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = DatabaseHelper(this) // Khởi tạo DB

        val btnAddExpense = findViewById<LinearLayout>(R.id.btnAddExpense)
        val btnAccount = findViewById<LinearLayout>(R.id.btnAccount)
        val btnSummary = findViewById<LinearLayout>(R.id.btnSummary)
        val calendarView  = findViewById<CalendarView>(R.id.calendarView)
        val listView = findViewById<ListView>(R.id.listView)

        val tvHeaderDate = findViewById<TextView>(R.id.tvHeaderDate)
        val dateDisplay = SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN"))
        tvHeaderDate.text = dateDisplay.format(Calendar.getInstance().time)


        // Ngày mặc định là hôm nay
        val calendar = Calendar.getInstance()
        val dbFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        selectedDateStr = dbFormat.format(calendar.time)

        // Lắng nghe khi chọn ngày trên lịch
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            calendar.set(year, month, dayOfMonth)
            selectedDateStr = dbFormat.format(calendar.time)
            updateUI()
        }

        transactionAdapter = TransactionAdapter(
            context   = this,
            list      = transactionList,
            db        = db,
            onDeleted = { updateUI() }
        )
        listView.adapter = transactionAdapter


        btnAddExpense.setOnClickListener {
            val intent = Intent(this, AddExpenseActivity::class.java)
            startActivity(intent)
        }


        btnSummary.setOnClickListener {
            val intent = Intent(this, StatsActivity::class.java)
            startActivity(intent)
        }

        btnAccount.setOnClickListener {
            val intent = Intent( this, AccountActivity::class.java )
            startActivity(intent)
        }

    }
    override fun onResume() {
        super.onResume()
        if (!SessionManager.isLoggedIn) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        updateUI()
        checkBudgetWarning()
    }

    private fun updateUI() {
        val tvTotalExpense = findViewById<TextView>(R.id.tvTotalExpense)
        val tvTotalIncome  = findViewById<TextView>(R.id.tvTotalIncome)
        val tvTotalNet     = findViewById<TextView>(R.id.tvTotalNet)

        val userId  = SessionManager.currentUserId
        val expense = db.getTotalExpenseByDate(userId, selectedDateStr)
        val income  = db.getTotalIncomeByDate(userId, selectedDateStr)
        val net     = income - expense

        tvTotalExpense.text = formatMoney(expense)
        tvTotalIncome.text  = formatMoney(income)
        tvTotalNet.text     = formatMoney(net)

        //load danh sách giao dịch theo ngày
        transactionList.clear()
        transactionList.addAll(db.getTransactionListByDate(userId, selectedDateStr))
        transactionAdapter.notifyDataSetChanged()
    }
    private fun checkBudgetWarning() {
        val calendar = Calendar.getInstance()
        val month  = calendar.get(Calendar.MONTH) + 1
        val year   = calendar.get(Calendar.YEAR)
        val userId = SessionManager.currentUserId

        val budget = db.getBudget(userId, month, year)
        if (budget == 0.0) return

        val totalExpense = db.getTotalExpenseByMonth(userId, month, year)
        val percent      = (totalExpense / budget) * 100.0
        val warnLevel    = db.getWarnLevel(userId, month, year)


        if (percent > 100.0) {
            showWarningDialog(
                title   = "Vượt hạn mức chi tiêu",
                message = """
                Tháng $month/$year
                
                Hạn mức đã đặt  :  ${formatMoney(budget)}
                Đã chi tiêu       :  ${formatMoney(totalExpense)}
                Vượt quá           :  ${formatMoney(totalExpense - budget)}
                
                Bạn đã vượt quá hạn mức chi tiêu trong tháng này!
            """.trimIndent(),
                color   = "#E53935"
            )
        } else if (percent >= 100.0) {
            showWarningDialog(
                title   = "Đã đạt hạn mức chi tiêu",
                message = """
                Tháng $month/$year
                
                Hạn mức đã đặt  :  ${formatMoney(budget)}
                Đã chi tiêu       :  ${formatMoney(totalExpense)}
                
                Bạn đã chi tiêu đúng hạn mức trong tháng này.
            """.trimIndent(),
                color   = "#FF6600"
            )
        } else if (percent >= 90.0) {
            showWarningDialog(
                title   = "Sắp vượt hạn mức chi tiêu",
                message = """
                Tháng $month/$year
                
                Hạn mức đã đặt  :  ${formatMoney(budget)}
                Đã chi tiêu       :  ${formatMoney(totalExpense)}  (${String.format("%.0f", percent)}%)
                Còn lại              :  ${formatMoney(budget - totalExpense)}
                
                Bạn sắp chạm mức chi tiêu cho phép rồi!
            """.trimIndent(),
                color   = "#FFA000"
            )
        }
    }

    private fun showWarningDialog(title: String, message: String, color: String) {
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Đã hiểu") { d, _ -> d.dismiss() }
            .create()
        dialog.show()
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
            .setTextColor(android.graphics.Color.parseColor(color))
    }
}