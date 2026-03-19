package com.example.piggy_bank

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import java.util.Calendar
import java.util.Locale

class StatsFragment : Fragment() {
    private lateinit var db: DatabaseHelper

    private lateinit var pieChart: PieChart
    private lateinit var lnListSpending: LinearLayout

    private var currentMode: Int = 0
    private var currentMonth: Int = Calendar.getInstance().get(Calendar.MONTH)
    private var currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_stats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext()) // Khởi tạo DB
        pieChart       = view.findViewById(R.id.pieChart)
        lnListSpending = view.findViewById(R.id.lnListSpending)
        loadCurrentData()
    }

    // 2 hamf để đổi mode thu hay chi
    fun showIncome()  { currentMode = 1; loadCurrentData() } // Chuyển sang xem thu
    fun showExpense() { currentMode = 0; loadCurrentData() } // Chuyển sang xem chi


    //Hàm để đổi tháng
    fun prevMonth() {
        if (currentMonth == 1) { currentMonth = 12; currentYear-- }
        else currentMonth--
        loadCurrentData()
    }

    fun nextMonth() {
        if (currentMonth == 12) { currentMonth = 1; currentYear++ }
        else currentMonth++
        loadCurrentData()
    }

    private fun loadCurrentData() {
        val userId = SessionManager.currentUserId

        // Cập nhật tổng thu/chi lên StatsActivity
        val totalIncome  = db.getTotalIncomeByMonth(userId, currentMonth, currentYear)
        val totalExpense = db.getTotalExpenseByMonth(userId, currentMonth, currentYear)
        (activity as? StatsActivity)?.updateTotals(totalIncome.toLong(), totalExpense.toLong())
        (activity as? StatsActivity)?.updateMonthLabel("Tháng $currentMonth/$currentYear")

        // Lấy dữ liệu theo danh mục để vẽ biểu đồ
        val data = db.getTransactionsByMonth(userId, currentMode, currentMonth, currentYear)
        setupPieChart(data)
        setupList(data)
    }

    private fun getColor(index: Int): Int {
        val colors = listOf(
            R.color.chart_1,
            R.color.chart_2,
            R.color.chart_3,
            R.color.chart_4,
            R.color.chart_5,
            R.color.chart_6,
            R.color.chart_7,
            R.color.chart_8,
            R.color.chart_9,
            R.color.chart_10,
            R.color.chart_11,
            R.color.chart_12
        )
        return ContextCompat.getColor(requireContext(), colors[index % colors.size])
    }


    private fun setupPieChart(data: List<Triple<String, Double, String>>) {
        val entries = data.mapIndexed { _, item -> PieEntry(item.second.toFloat(), item.first) }
        val colors  = data.mapIndexed { index, _ -> getColor(index) }

        val dataSet = PieDataSet(entries, "").apply {
            this.colors = colors
            valueTextSize  = 11f
            valueTextColor = Color.WHITE
        }

        pieChart.apply {
            this.data = PieData(dataSet)
            description.isEnabled = false
            isDrawHoleEnabled = true
            holeRadius = 40f
            setHoleColor(Color.WHITE)
            legend.isEnabled = true
            setEntryLabelColor(Color.DKGRAY)
            setEntryLabelTextSize(10f)
            animateY(800)
            invalidate()
        }
    }

    private fun setupList(data: List<Triple<String, Double, String>>) {
        lnListSpending.removeAllViews()
        data.forEach { item ->
            val rowView = LayoutInflater.from(context)
                .inflate(R.layout.item_spending, lnListSpending, false)
            rowView.findViewById<TextView>(R.id.tvItemName).text   = item.first
            rowView.findViewById<TextView>(R.id.tvItemAmount).text = "%,.0fđ".format(item.second)
            lnListSpending.addView(rowView)
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            StatsFragment().apply {
                arguments = Bundle().apply {
                    putString("param1", param1)
                    putString("param2", param2)
                }
            }
    }
}