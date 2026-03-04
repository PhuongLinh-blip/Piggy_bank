package com.example.piggy_bank

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import java.util.Calendar
import java.util.Locale

class StatsFragment : Fragment() {

    private lateinit var pieChart: PieChart
    private lateinit var lnListSpending: LinearLayout


    private var currentMode: String = "expense"
    private var currentMonth: Int = Calendar.getInstance().get(Calendar.MONTH)
    private var currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)


    data class SpendingItem(val category: String, val amount: Float, val color: Int)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_stats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        pieChart = view.findViewById(R.id.pieChart)
        lnListSpending = view.findViewById(R.id.lnListSpending)
        loadCurrentData()
    }

    // 2 hamf để đổi mode thu hay chi
    fun showIncome() {
        currentMode = "income"
        loadCurrentData()
    }

    fun showExpense() {
        currentMode = "expense"
        loadCurrentData()
    }

    //Hàm để đổi tháng
    fun prevMonth() {
        if (currentMonth == 0) {
            currentMonth = 11
            currentYear--
        }
        else {
            currentMonth--
        }
        loadCurrentData()
    }
    fun nextMonth() {
        if (currentMonth == 11) {
            currentMonth = 0
            currentYear++
        } else {
            currentMonth++
        }
        loadCurrentData()
    }

    // hàm lấy dữ liệu theo tháng
    private fun getTransactionsByMonth(month: Int, year: Int): List<DataManager.Transaction> {
        val cal = Calendar.getInstance()
        cal.set(year, month, 1, 0, 0, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        val end = cal.timeInMillis
        return DataManager.transactions.filter { it.date in start until end }
    }


    private fun loadCurrentData() {

        val totalIncome = DataManager.totalIncomeByMonth(currentMonth, currentYear)
        val totalExpense = DataManager.totalExpenseByMonth(currentMonth, currentYear)
        (activity as? StatsActivity)?.updateTotals(totalIncome, totalExpense)

        //Cập nhật label trên activity
        (activity as? StatsActivity)?.updateMonthLabel("Tháng ${currentMonth + 1}/$currentYear")

        // PieChart theo mode + tháng
        val transactions = getTransactionsByMonth(currentMonth, currentYear)
        val data = transactions
            .filter { it.type == currentMode }
            .groupBy { it.category }
            .map { (cat, list) ->
                SpendingItem(cat, list.sumOf { it.amount }.toFloat(), getColor(cat))
            }

        setupPieChart(data)
        setupList(data)
    }

    private fun getColor(category: String) = when (category) {
        "Ăn uống"   -> Color.parseColor("#F06292")
        "Di chuyển" -> Color.parseColor("#CE93D8")
        "Mua sắm"   -> Color.parseColor("#80CBC4")
        "Lương"     -> Color.parseColor("#A5D6A7")
        else        -> Color.parseColor("#EF9A9A")
    }


    private fun setupPieChart(data: List<SpendingItem>) {
        val entries = data.map { PieEntry(it.amount, it.category) }
        val colors = data.map { it.color }

        val dataSet = PieDataSet(entries, "").apply {
            this.colors = colors
            valueTextSize = 11f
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

    private fun setupList(data: List<SpendingItem>) {
        lnListSpending.removeAllViews()
        data.forEach { item ->
            val rowView = LayoutInflater.from(context)
                .inflate(R.layout.item_spending, lnListSpending, false)
            rowView.findViewById<TextView>(R.id.tvItemName).text = item.category
            rowView.findViewById<TextView>(R.id.tvItemAmount).text =
                "%,.0fđ".format(item.amount)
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