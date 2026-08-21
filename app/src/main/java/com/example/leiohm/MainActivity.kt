package com.example.leiohm

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val voltageInput = findViewById<EditText>(R.id.voltageInput)
        val resistanceInput = findViewById<EditText>(R.id.resistanceInput)
        val currentInput = findViewById<EditText>(R.id.currentInput)
        val calculateButton = findViewById<Button>(R.id.calculateButton)
        val clearButton = findViewById<Button>(R.id.clearButton)
        val resultText = findViewById<TextView>(R.id.resultText)

        calculateButton.setOnClickListener {
            calculateMissingValue(voltageInput, resistanceInput, currentInput, resultText)
        }

        clearButton.setOnClickListener {
            voltageInput.text.clear()
            resistanceInput.text.clear()
            currentInput.text.clear()
            voltageInput.error = null
            resistanceInput.error = null
            currentInput.error = null
            resultText.text = ""
        }
    }

    private fun calculateMissingValue(
        voltageInput: EditText,
        resistanceInput: EditText,
        currentInput: EditText,
        resultText: TextView
    ) {
        val voltageText = voltageInput.text.toString().trim()
        val resistanceText = resistanceInput.text.toString().trim()
        val currentText = currentInput.text.toString().trim()
        val filledCount = listOf(voltageText, resistanceText, currentText).count { it.isNotEmpty() }

        voltageInput.error = null
        resistanceInput.error = null
        currentInput.error = null
        resultText.text = ""

        if (filledCount != 2) {
            resultText.text = getString(R.string.exactly_two_values)
            return
        }

        val voltage = parseNumber(voltageText)
        val resistance = parseNumber(resistanceText)
        val current = parseNumber(currentText)

        if (voltageText.isNotEmpty() && voltage == null) {
            voltageInput.error = getString(R.string.invalid_value)
            return
        }
        if (resistanceText.isNotEmpty() && resistance == null) {
            resistanceInput.error = getString(R.string.invalid_value)
            return
        }
        if (currentText.isNotEmpty() && current == null) {
            currentInput.error = getString(R.string.invalid_value)
            return
        }

        when {
            voltage == null && resistance != null && current != null -> {
                val calculatedVoltage = resistance * current
                voltageInput.setText(formatNumber(calculatedVoltage))
                resultText.text = getString(R.string.voltage_result, formatNumber(calculatedVoltage))
            }
            resistance == null && voltage != null && current != null -> {
                if (current == 0.0) {
                    currentInput.error = getString(R.string.cannot_divide_by_zero)
                    return
                }
                val calculatedResistance = voltage / current
                resistanceInput.setText(formatNumber(calculatedResistance))
                resultText.text = getString(R.string.resistance_result, formatNumber(calculatedResistance))
            }
            current == null && voltage != null && resistance != null -> {
                if (resistance == 0.0) {
                    resistanceInput.error = getString(R.string.cannot_divide_by_zero)
                    return
                }
                val calculatedCurrent = voltage / resistance
                currentInput.setText(formatNumber(calculatedCurrent))
                resultText.text = getString(R.string.current_result, formatNumber(calculatedCurrent))
            }
        }
    }

    private fun parseNumber(value: String): Double? {
        if (value.isEmpty()) return null
        return value.replace(',', '.').toDoubleOrNull()
    }

    private fun formatNumber(value: Double): String {
        return String.format(Locale.getDefault(), "%.2f", value)
    }
}
