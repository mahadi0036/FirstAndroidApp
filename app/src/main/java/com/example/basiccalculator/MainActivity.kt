package com.example.basiccalculator

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    private lateinit var tvInput: TextView
    private var currentInput = ""
    private var firstOperand: Double? = null
    private var currentOperator: String? = null
    private var resetInput = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvInput = findViewById(R.id.tvInput)

        // Number buttons
        val btn0: Button = findViewById(R.id.btn0)
        val btn1: Button = findViewById(R.id.btn1)
        val btn2: Button = findViewById(R.id.btn2)
        val btn3: Button = findViewById(R.id.btn3)
        val btn4: Button = findViewById(R.id.btn4)
        val btn5: Button = findViewById(R.id.btn5)
        val btn6: Button = findViewById(R.id.btn6)
        val btn7: Button = findViewById(R.id.btn7)
        val btn8: Button = findViewById(R.id.btn8)
        val btn9: Button = findViewById(R.id.btn9)
        val btnDecimal: Button = findViewById(R.id.btnDecimal)

        // Operation buttons
        val btnPlus: Button = findViewById(R.id.btnPlus)
        val btnMinus: Button = findViewById(R.id.btnMinus)
        val btnMultiply: Button = findViewById(R.id.btnMultiply)
        val btnDivide: Button = findViewById(R.id.btnDivide)
        val btnEquals: Button = findViewById(R.id.btnEquals)
        val btnClear: Button = findViewById(R.id.btnClear)

        // Number button click listener
        val numberClickListener = { btn: Button ->
            if (resetInput) {
                currentInput = ""
                resetInput = false
            }

            if (btn.text == ".") {
                if (currentInput.contains(".")) {
                    // Do nothing if decimal point already exists
                } else {
                    if (currentInput.isEmpty()) {
                        currentInput = "0"
                    }
                    currentInput += btn.text
                    tvInput.text = if (firstOperand != null && currentOperator != null) {
                        "$firstOperand $currentOperator $currentInput"
                    } else {
                        currentInput
                    }
                }
            } else {
                currentInput += btn.text
                tvInput.text = if (firstOperand != null && currentOperator != null) {
                    "$firstOperand $currentOperator $currentInput"
                } else {
                    currentInput
                }
            }
        }

        // Set number click listeners
        listOf(btn0, btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9, btnDecimal).forEach {
            it.setOnClickListener { numberClickListener(it as Button) }
        }

        // Operation button click listener
        val operationClickListener = { operator: String ->
            if (currentInput.isNotEmpty()) {
                try {
                    val inputValue = currentInput.toDouble()

                    if (firstOperand == null) {
                        firstOperand = inputValue
                    } else if (currentOperator != null) {
                        firstOperand = calculate(firstOperand!!, inputValue, currentOperator!!)
                        tvInput.text = "$firstOperand $operator"
                    }

                    currentOperator = operator
                    currentInput = ""
                    resetInput = true
                    if (firstOperand != null) {
                        tvInput.text = "$firstOperand $currentOperator"
                    }

                } catch (e: NumberFormatException) {
                    showToast("Invalid number format")
                }
            } else if (firstOperand != null) {
                currentOperator = operator
                tvInput.text = "$firstOperand $currentOperator"
            } else {
                currentOperator = operator
            }
        }

        // Set operation click listeners
        btnPlus.setOnClickListener { operationClickListener("+") }
        btnMinus.setOnClickListener { operationClickListener("-") }
        btnMultiply.setOnClickListener { operationClickListener("×") }
        btnDivide.setOnClickListener { operationClickListener("÷") }

        // Equals button
        btnEquals.setOnClickListener {
            if (currentInput.isNotEmpty() && firstOperand != null && currentOperator != null) {
                try {
                    val inputValue = currentInput.toDouble()
                    val result = calculate(firstOperand!!, inputValue, currentOperator!!)
                    tvInput.text = result.toString()
                    firstOperand = result
                    currentInput = result.toString()
                    resetInput = true
                    currentOperator = null
                } catch (e: NumberFormatException) {
                    showToast("Invalid number format")
                } catch (e: ArithmeticException) {
                    showToast("Cannot divide by zero")
                }
            }
        }

        // Clear button
        btnClear.setOnClickListener {
            currentInput = ""
            firstOperand = null
            currentOperator = null
            tvInput.text = "0"
            resetInput = false
        }
    }

    private fun calculate(a: Double, b: Double, operator: String): Double {
        return when (operator) {
            "+" -> a + b
            "-" -> a - b
            "×" -> a * b
            "÷" -> {
                if (b == 0.0) throw ArithmeticException("Division by zero")
                a / b
            }
            else -> throw IllegalArgumentException("Unknown operator")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}