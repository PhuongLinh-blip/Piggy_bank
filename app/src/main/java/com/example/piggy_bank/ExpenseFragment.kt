package com.example.piggy_bank

import android.app.DatePickerDialog
import android.graphics.Color
import android.icu.util.Calendar
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [ExpenseFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class ExpenseFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private lateinit var db: DatabaseHelper
    private var selectedCategory: Category? = null // Danh mục đang được chọn
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        return inflater.inflate(R.layout.fragment_expense, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = DatabaseHelper(requireContext()) // Khởi tạo DB


        val tvDate = view.findViewById<TextView>(R.id.tvDate)
        val btnSelectDate = view.findViewById<ImageView>(R.id.btnSelectDate)
        val tvSelected = view.findViewById<TextView>(R.id.tvSelectedCategory)
        val recyclerView = view.findViewById<RecyclerView>(R.id.rvCategory)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val etAmount = view.findViewById<EditText>(R.id.etAmount)

        setupMoneyInput(etAmount)

        val etNote = view.findViewById<EditText>(R.id.etNote)


        //Xử lý chọn ngày
        val calendar = Calendar.getInstance()
        val datePickerListener =
            DatePickerDialog.OnDateSetListener { _, year, month, day ->
                calendar.set(year, month, day)

                val format = SimpleDateFormat("dd/MM/yyyy (EEE)", Locale("vi", "VN"))
                tvDate.text = format.format(calendar.time)
            }
        val openPicker = {
            DatePickerDialog(
                requireContext(),
                datePickerListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        // có 2 cách để mở lịch
        tvDate.setOnClickListener { openPicker() }
        btnSelectDate.setOnClickListener { openPicker() }



        recyclerView.layoutManager = GridLayoutManager(requireContext(), 3)

        val categories = db.getCategories(0) // type = 0 là chi
        recyclerView.adapter = CategoryAdapter(categories) { category ->
            selectedCategory = category
            tvSelected.text = category.catName // Hiển thị tên danh mục đã chọn
        }


        btnSave.setOnClickListener {

            val amountText = etAmount.text.toString()
            val note       = etNote.text.toString()

            if (amountText.isEmpty() || selectedCategory == null) {
                Toast.makeText(requireContext(), "Nhập thiếu thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Format ngày thành "yyyy-MM-dd" để lưu vào DB
            val dbDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val dateStr = dbDateFormat.format(calendar.time)

            db.addTransaction(
                userId  = SessionManager.currentUserId,
                catId   = selectedCategory!!.catId,
                amount = amountText.replace(".", "").toDouble(),
                type    = 0,
                note    = note,
                date    = dateStr
            )

            Toast.makeText(requireContext(), "Đã lưu!", Toast.LENGTH_SHORT).show()
            requireActivity().finish()

            etAmount.text.clear()
            tvSelected.text = "Chưa chọn danh mục"
        }
    }


    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ExpenseFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ExpenseFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}