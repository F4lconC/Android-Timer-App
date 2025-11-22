package com.example.myapplication

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Calendar

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "database.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "Sessions"
        private const val COLUMN_ID = "id"
        private const val COLUMN_DATE = "date"
        private const val COLUMN_STARTING_TIME = "startingTime"
        private const val COLUMN_SESSION_LENGTH = "sessionLength"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_DESCRIPTION = "description"

    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE Sessions ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "date TEXT NOT NULL,"
                + "startingTime TEXT NOT NULL,"
                + "sessionLength INTEGER NOT NULL,"
                + "title TEXT,"
                + "description TEXT)")
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        TODO("Not yet implemented")
    }

    fun insertSession(date: String, startingTime : String, sessionLength: Int, title: String, description : String) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_DATE, date)
            put(COLUMN_STARTING_TIME, startingTime)
            put(COLUMN_SESSION_LENGTH, sessionLength)
            put(COLUMN_TITLE, title)
            put(COLUMN_DESCRIPTION, description)
        }
        db.insert("Sessions", null, values)
        db.close()
    }

    fun clearTable() {
        val db = this.writableDatabase
        db.execSQL("DELETE FROM $TABLE_NAME") // Replace TABLE_NAME with your actual table name
        db.close()
    }


    fun getTotalWorkToday(): Int {
        val db = this.readableDatabase

        val formatter = SimpleDateFormat("dd/MM/yyyy")
        val calendar: Calendar = Calendar.getInstance()
        val today = formatter.format(calendar.time)

        val query = """
        SELECT SUM($COLUMN_SESSION_LENGTH) AS totalWork
        FROM $TABLE_NAME
        WHERE date = '$today'
    """
        val cursor = db.rawQuery(query, null)

        var totalSales = 0
        if (cursor.moveToFirst()) {
            totalSales = cursor.getInt(cursor.getColumnIndex("totalWork")) ?: 0
        }
        cursor.close()
        db.close()
        return totalSales
    }

    fun logAllRecords(): Int {
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_NAME" // Replace TABLE_NAME with your actual table name
        val cursor = db.rawQuery(query, null)
        var allRecords = "["


        if (cursor.moveToFirst()) {
            do {
                val date = cursor.getString(cursor.getColumnIndex(COLUMN_DATE)) // Replace with your actual column name
                val startingTime = cursor.getString(cursor.getColumnIndex(COLUMN_STARTING_TIME)) // Replace with your actual column name
                val sessionLength = cursor.getInt(cursor.getColumnIndex(COLUMN_SESSION_LENGTH)) // Replace with your actual column name
                val title = cursor.getString(cursor.getColumnIndex(COLUMN_TITLE)) // Replace with your actual column name
                val description = cursor.getString(cursor.getColumnIndex(COLUMN_DESCRIPTION)) // Replace with your actual column name

                // Create a SaleRecord object and add it to the list
                allRecords += """("$date", "$startingTime", "$sessionLength", "$title", "$description"), """
            } while (cursor.moveToNext())
        }
        allRecords += "]"
        cursor.close()
        db.close()
        println(allRecords)
        return 1
    }

}