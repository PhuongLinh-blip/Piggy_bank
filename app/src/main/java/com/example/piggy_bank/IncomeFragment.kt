package com.example.piggy_bank

import android.app.DatePickerDialog
import java.util.Calendar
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
 * Use the [IncomeFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class IncomeFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    private var selectedCategory: IncomeCategory? = null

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
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_income, container, false)
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvDate = view.findViewById<TextView>(R.id.tvDateIncome)
        val btnSelectDate = view.findViewById<ImageView>(R.id.btnSelectDateIncome)
        val tvSelected = view.findViewById<TextView>(R.id.tvSelectedIncome)

        val calendar = java.util.Calendar.getInstance()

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
                calendar.get(java.util.Calendar.YEAR),
                calendar.get(java.util.Calendar.MONTH),
                calendar.get(java.util.Calendar.DAY_OF_MONTH)
            ).show()
        }

        tvDate.setOnClickListener { openPicker() }
        btnSelectDate.setOnClickListener { openPicker() }

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerIncomeCategory)

        recyclerView.layoutManager = GridLayoutManager(requireContext(), 3)

        val fakeData = listOf(
            IncomeCategory("Lương", android.R.drawable.ic_menu_myplaces),
            IncomeCategory("Thưởng", android.R.drawable.ic_menu_agenda),
            IncomeCategory("Freelance", android.R.drawable.ic_menu_edit),
            IncomeCategory("Bán hàng", android.R.drawable.ic_menu_share),
            IncomeCategory("Đầu tư", android.R.drawable.ic_menu_compass),
            IncomeCategory("Lì xì", android.R.drawable.ic_menu_camera),
            IncomeCategory("Trợ cấp", android.R.drawable.ic_menu_call),
            IncomeCategory("Hoàn tiền", android.R.drawable.ic_menu_revert),
            IncomeCategory("Khác", android.R.drawable.ic_menu_help)
        )

        recyclerView.adapter = IncomeCategoryAdapter(fakeData) { category ->


            selectedCategory = category

            tvSelected.text = "Đã chọn: ${category.Name}"
        }

        val btnSave = view.findViewById<Button>(R.id.btnSaveIncome)
        val etAmount = view.findViewById<EditText>(R.id.etAmountIncome)

        btnSave.setOnClickListener {

            val amountText = etAmount.text.toString()

            if (amountText.isEmpty() || selectedCategory == null) {
                Toast.makeText(requireContext(), "Nhập thiếu thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountText.toDouble()

            DataManager.addTransaction(
                DataManager.Transaction(
                    amount = amount,
                    type = "income",
                    category = selectedCategory!!.Name,
                    date = calendar.timeInMillis
                )
            )

            Toast.makeText(requireContext(), "Đã lưu!", Toast.LENGTH_SHORT).show()
            requireActivity().finish()

            etAmount.text.clear()
            tvSelected.text = "Chưa chọn nguồn thu"
            selectedCategory = null

        }


}

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment IncomeFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            IncomeFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}