package com.example.tipcalculate1   // ⚠️ must match folder name

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.ceil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TipCalculatorApp()
        }
    }
}

@Composable
fun TipCalculatorApp() {
    Surface(modifier = Modifier.fillMaxSize()) {
        TipCalculatorUI()
    }
}

@Composable
fun TipCalculatorUI() {

    // ---------------- INPUT STATE ----------------
    var billInput by remember { mutableStateOf("") }
    var peopleInput by remember { mutableStateOf("") }
    var tipInput by remember { mutableStateOf("") }
    var roundUp by remember { mutableStateOf(false) }

    // ---------------- RESULT STATE ----------------
    var resultAmount by remember { mutableStateOf<Double?>(null) }

    // ---------------- PARSE ----------------
    val bill = billInput.toDoubleOrNull()
    val people = peopleInput.toIntOrNull()
    val tipPercent = tipInput.toDoubleOrNull()

    // ---------------- VALIDATION ----------------
    val isBillValid = bill != null && bill > 0
    val isPeopleValid = people != null && people >= 1
    val isTipValid = tipPercent != null && tipPercent >= 0

    val isFormValid = isBillValid && isPeopleValid && isTipValid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        Text("Bill Split & Tip Calculator", fontSize = 26.sp)

        // ---------------- BILL INPUT ----------------
        OutlinedTextField(
            value = billInput,
            onValueChange = { billInput = it },
            label = { Text("Bill Amount") },
            isError = !isBillValid && billInput.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )
        if (!isBillValid && billInput.isNotBlank()) {
            Text("Bill must be greater than 0", color = MaterialTheme.colorScheme.error)
        }

        // ---------------- PEOPLE INPUT ----------------
        OutlinedTextField(
            value = peopleInput,
            onValueChange = { peopleInput = it },
            label = { Text("Number of People") },
            isError = !isPeopleValid && peopleInput.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )
        if (!isPeopleValid && peopleInput.isNotBlank()) {
            Text("Number of people must be at least 1", color = MaterialTheme.colorScheme.error)
        }

        // ---------------- TIP INPUT ----------------
        OutlinedTextField(
            value = tipInput,
            onValueChange = { tipInput = it },
            label = { Text("Tip Percentage") },
            isError = !isTipValid && tipInput.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )
        if (!isTipValid && tipInput.isNotBlank()) {
            Text("Tip percentage must be 0 or greater", color = MaterialTheme.colorScheme.error)
        }

        // ---------------- ROUND UP ----------------
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(
                checked = roundUp,
                onCheckedChange = { roundUp = it }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Round Up Per Person Amount")
        }

        // ---------------- CALCULATE BUTTON ----------------
        Button(
            onClick = {
                val tipAmount = bill!! * (tipPercent!! / 100)
                val total = bill + tipAmount
                var perPerson = total / people!!

                if (roundUp) {
                    perPerson = ceil(perPerson)
                }

                resultAmount = perPerson
            },
            enabled = isFormValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }

        // ---------------- RESULT DISPLAY ----------------
        resultAmount?.let {
            Text(
                text = "Per Person Amount: ₹ ${"%.2f".format(it)}",
                fontSize = 22.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TipCalculatorPreview() {
    TipCalculatorApp()
}