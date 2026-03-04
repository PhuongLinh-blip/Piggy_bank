object DataManager {

    data class Transaction(
        val amount: Double,
        val type: String,
        val category: String,
        val date: Long,

        )
    var isLoggedIn: Boolean = false
    var currentUserName: String = ""

    private val userTransactions: MutableMap<String, MutableList<Transaction>> = mutableMapOf()

    // Trả về list của user hiện tại, chưa login thì rỗng
    val transactions: List<Transaction>
        get() = if (isLoggedIn) userTransactions[currentUserName] ?: mutableListOf()
        else emptyList()

    fun login(name: String) {
        isLoggedIn = true
        currentUserName = name
        if (!userTransactions.containsKey(name)) {
            userTransactions[name] = mutableListOf()
        }
    }

    fun logout() {
        isLoggedIn = false
        currentUserName = ""
        // Không xóa userTransactions → đăng nhập lại vẫn còn data
    }



    fun addTransaction(transaction: Transaction) {
        if (!isLoggedIn) return
        userTransactions[currentUserName]?.add(transaction)
    }

    fun totalIncomeByMonth(month: Int, year: Int): Long {
        val cal = java.util.Calendar.getInstance()
        cal.set(year, month, 1, 0, 0, 0)
        val start = cal.timeInMillis
        cal.add(java.util.Calendar.MONTH, 1)
        val end = cal.timeInMillis
        return transactions
            .filter { it.type == "income" && it.date in start until end }
            .sumOf { it.amount }
            .toLong()
    }

    fun totalExpenseByMonth(month: Int, year: Int): Long {
        val cal = java.util.Calendar.getInstance()
        cal.set(year, month, 1, 0, 0, 0)
        val start = cal.timeInMillis
        cal.add(java.util.Calendar.MONTH, 1)
        val end = cal.timeInMillis
        return transactions
            .filter { it.type == "expense" && it.date in start until end }
            .sumOf { it.amount }
            .toLong()
    }
    fun totalExpenseByDate(date: Long): Long {
        return transactions
            .filter { it.type == "expense" && isSameDay(it.date, date) }
            .sumOf { it.amount }
            .toLong()
    }

    fun totalIncomeByDate(date: Long): Long {
        return transactions
            .filter { it.type == "income" && isSameDay(it.date, date) }
            .sumOf { it.amount }
            .toLong()
    }

    fun totalNetByDate(date: Long): Long {
        return totalIncomeByDate(date) - totalExpenseByDate(date)
    }

    fun isSameDay(time1: Long, time2: Long): Boolean {
        val cal1 = java.util.Calendar.getInstance().apply { timeInMillis = time1 }
        val cal2 = java.util.Calendar.getInstance().apply { timeInMillis = time2 }

        return cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
                cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR)
    }
}