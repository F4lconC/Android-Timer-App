package com.example.myapplication

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Calendar

@SuppressLint("SetTextI18n")
class MainActivity : AppCompatActivity() {

    private lateinit var  hourTextView: TextView
    private lateinit var  minuteTextView: TextView
    private lateinit var  secondTextView: TextView
    private lateinit var startButton: Button
    private lateinit var pauseButton: Button
    private lateinit var endButton: Button
    private lateinit var clockSession: ClockSession
    private lateinit var editTextTitle: EditText
    private lateinit var editTextDescription: EditText
    private val handler = Handler()
    private var seconds = 0 // Timer starts at 0
    private var isRunning = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        hourTextView = findViewById(R.id.hours)
        minuteTextView = findViewById(R.id.minutes)
        secondTextView = findViewById(R.id.seconds)
        startButton = findViewById(R.id.startButton)
        pauseButton = findViewById(R.id.pauseButton)
        endButton = findViewById(R.id.endButton)
        editTextTitle = findViewById(R.id.editTextTitle)
        editTextDescription = findViewById(R.id.editTextDescription)

        endButton.visibility = View.INVISIBLE
        pauseButton.isEnabled = false

        startButton.setOnClickListener{
            startTimer()
            endButton.visibility = View.INVISIBLE
            pauseButton.visibility = View.VISIBLE
            pauseButton.isEnabled = true
            startButton.isEnabled = false
        }
        pauseButton.setOnClickListener{
            stopTimer()
            endButton.visibility = View.VISIBLE
            pauseButton.visibility = View.INVISIBLE
            pauseButton.isEnabled = false
            startButton.isEnabled = true
        }

        endButton.setOnClickListener{
            endSession()
            resetPage()
            endButton.visibility = View.INVISIBLE
            pauseButton.visibility = View.VISIBLE
        }
        val dbHelper = DatabaseHelper(this)
        println(dbHelper.logAllRecords())
    }

    override fun onPause() {
        if (::clockSession.isInitialized && isRunning) {
            stopTimer()
            isRunning = true
        }
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (::clockSession.isInitialized && isRunning) {
            seconds = calculateSecondsPassed(clockSession.date, clockSession.startingTime,)
            println(seconds)
            setTextViewsBySecondsPassed(seconds)
            startTimer()
        }
    }

    private fun calculateSecondsPassed(
        dateStr: String, timeStr: String): Int{

        val currentDateTime = LocalDateTime.now()

        // Define the formatter for date
        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

        // Parse the second date
        val date2 = LocalDateTime.parse("$dateStr $timeStr",
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))

        val dateTime1 = currentDateTime

        val secondsDifference = ChronoUnit.SECONDS.between(date2, dateTime1)

        println("Difference in seconds: $secondsDifference")

        return secondsDifference.toInt()
    }

    private fun setTextViewsBySecondsPassed(secondsPassed: Int) {
        val hour = (secondsPassed / 3600).toString()
        val minute = (secondsPassed % 3600 / 60).toString()
        val second = (secondsPassed % 60).toString()
        hourTextView.text = if (hour.length == 1) "0$hour" else hour
        minuteTextView.text = if (minute.length == 1) "0$minute" else minute
        secondTextView.text = if (second.length == 1) "0$second" else second
    }

    private fun startTimer() {

        if (seconds == 0){
            val formatter = SimpleDateFormat("dd/MM/yyyy")
            val formatter2 = SimpleDateFormat("HH:mm:ss")
            val calendar: Calendar = Calendar.getInstance()
            val date = formatter.format(calendar.time)
            val time = formatter2.format(calendar.time)
            clockSession = ClockSession(date, time)
        }

        if (!isRunning) {
            isRunning = true
            handler.postDelayed(object : Runnable {
                override fun run() {
                    if (isRunning) {
                        seconds++
                        increaseClock()
                        handler.postDelayed(this, 1000) // Update every second
                    }
                }
            }, 1000)
        }
    }

    private fun increaseClock() {
        val second: Int = secondTextView.text.toString().toInt()
        if (second == 59){
            val minute = minuteTextView.text.toString().toInt()
            secondTextView.text = "00"
            if (minute == 59) {
                minuteTextView.text = "00"
                val hour = hourTextView.text.toString().toInt()
                hourTextView.text = if (hour < 9) "0" + (hour + 1) else "" + (hour + 1)
            }
            else
                minuteTextView.text = if (minute < 9) "0" + (minute + 1) else "" + (minute + 1)

        }
        else
            secondTextView.text = if (second < 9) "0" + (second + 1) else "" + (second + 1)

    }

    private fun stopTimer() {
        isRunning = false // Stop the timer
    }

    private fun endSession() {
        clockSession.sessionLength = seconds
        clockSession.title = editTextTitle.text.toString()
        clockSession.description = editTextDescription.text.toString()
        val dbHelper = DatabaseHelper(this)

        dbHelper.insertSession(clockSession.date, clockSession.startingTime, clockSession.sessionLength, clockSession.title, clockSession.description)
    }


    private fun resetPage() {
        hourTextView.text = "00"
        minuteTextView.text = "00"
        secondTextView.text = "00"
        seconds = 0
        editTextTitle.setText("")
        editTextDescription.setText("")
    }
}