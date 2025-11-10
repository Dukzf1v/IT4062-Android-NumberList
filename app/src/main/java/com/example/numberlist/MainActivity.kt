package com.example.numberlist

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var etNumber: EditText
    private lateinit var radioOdd: RadioButton
    private lateinit var radioEven: RadioButton
    private lateinit var radioPrime: RadioButton
    private lateinit var radioSquare: RadioButton
    private lateinit var radioPerfect: RadioButton
    private lateinit var radioFibonacci: RadioButton
    private lateinit var llNumberList: LinearLayout
    private lateinit var tvNoNumbers: TextView
    private lateinit var scrollView: ScrollView

    private val radioButtons = mutableListOf<RadioButton>()
    private var isUpdatingRadioButtons = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupListeners()
        updateNumberList()
    }

    private fun initViews() {
        etNumber = findViewById(R.id.etNumber)
        radioOdd = findViewById(R.id.radioOdd)
        radioEven = findViewById(R.id.radioEven)
        radioPrime = findViewById(R.id.radioPrime)
        radioSquare = findViewById(R.id.radioSquare)
        radioPerfect = findViewById(R.id.radioPerfect)
        radioFibonacci = findViewById(R.id.radioFibonacci)
        llNumberList = findViewById(R.id.llNumberList)
        tvNoNumbers = findViewById(R.id.tvNoNumbers)
        scrollView = findViewById(R.id.scrollView)

        radioButtons.addAll(listOf(radioOdd, radioEven, radioPrime, radioSquare, radioPerfect, radioFibonacci))
    }

    private fun setupListeners() {
        etNumber.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                updateNumberList()
            }
        })

        radioButtons.forEach { radioButton ->
            radioButton.setOnCheckedChangeListener { button, isChecked ->
                if (isChecked && !isUpdatingRadioButtons) {
                    isUpdatingRadioButtons = true
                    radioButtons.forEach { if (it != button) it.isChecked = false }
                    isUpdatingRadioButtons = false
                    updateNumberList()
                }
            }
        }
    }

    private fun updateNumberList() {
        val inputText = etNumber.text.toString().trim()

        if (inputText.isEmpty()) {
            showNoNumbersMessage()
            return
        }

        val maxNumber = inputText.toIntOrNull()
        if (maxNumber == null || maxNumber <= 0) {
            showNoNumbersMessage()
            return
        }

        val numbers = when {
            radioOdd.isChecked -> getOddNumbers(maxNumber)
            radioEven.isChecked -> getEvenNumbers(maxNumber)
            radioPrime.isChecked -> getPrimeNumbers(maxNumber)
            radioSquare.isChecked -> getSquareNumbers(maxNumber)
            radioPerfect.isChecked -> getPerfectNumbers(maxNumber)
            radioFibonacci.isChecked -> getFibonacciNumbers(maxNumber)
            else -> emptyList()
        }

        if (numbers.isEmpty()) {
            showNoNumbersMessage()
        } else {
            showNumberList(numbers)
        }
    }

    private fun showNumberList(numbers: List<Int>) {
        llNumberList.removeAllViews()
        tvNoNumbers.visibility = TextView.GONE
        scrollView.visibility = ScrollView.VISIBLE

        numbers.forEachIndexed { index, number ->
            val textView = TextView(this)
            textView.text = number.toString()
            textView.textSize = 16f
            val padding = (16 * resources.displayMetrics.density).toInt()
            textView.setPadding(padding, padding, padding, padding)

            llNumberList.addView(textView)

            if (index < numbers.size - 1) {
                val divider = View(this)
                val dividerParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    (1 * resources.displayMetrics.density).toInt()
                )
                divider.layoutParams = dividerParams
                divider.setBackgroundColor(0xFFE0E0E0.toInt())
                llNumberList.addView(divider)
            }
        }
    }

    private fun showNoNumbersMessage() {
        llNumberList.removeAllViews()
        scrollView.visibility = ScrollView.GONE
        tvNoNumbers.visibility = TextView.VISIBLE
    }

    private fun getOddNumbers(max: Int): List<Int> {
        return (1 until max).filter { it % 2 != 0 }
    }

    private fun getEvenNumbers(max: Int): List<Int> {
        return (2 until max).filter { it % 2 == 0 }
    }

    private fun getPrimeNumbers(max: Int): List<Int> {
        if (max <= 2) return emptyList()
        return (2 until max).filter { isPrime(it) }
    }

    private fun isPrime(n: Int): Boolean {
        if (n < 2) return false
        if (n == 2) return true
        if (n % 2 == 0) return false

        var i = 3
        while (i * i <= n) {
            if (n % i == 0) return false
            i += 2
        }
        return true
    }

    private fun getSquareNumbers(max: Int): List<Int> {
        val squares = mutableListOf<Int>()
        var i = 1
        while (true) {
            val square = i * i
            if (square >= max) break
            squares.add(square)
            i++
        }
        return squares
    }

    private fun getPerfectNumbers(max: Int): List<Int> {
        return (1 until max).filter { isPerfect(it) }
    }

    private fun isPerfect(n: Int): Boolean {
        if (n < 2) return false

        var sum = 1
        var i = 2

        while (i * i <= n) {
            if (n % i == 0) {
                sum += i
                if (i * i != n) {
                    sum += n / i
                }
            }
            i++
        }

        return sum == n
    }

    private fun getFibonacciNumbers(max: Int): List<Int> {
        if (max <= 1) return emptyList()

        val fibonacci = mutableListOf<Int>()
        var a = 0
        var b = 1

        while (b < max) {
            fibonacci.add(b)
            val next = a + b
            a = b
            b = next
        }

        return fibonacci
    }
}
