package com.example.uas_wahdah.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.uas_wahdah.model.Incident

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "cyber_incident.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "incidents"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_DESC = "description"
        private const val COL_CATEGORY = "category"
        private const val COL_GENDER = "gender"
        private const val COL_DATE = "date"
        private const val COL_IMAGE = "imagePath"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME(
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT,
                $COL_DESC TEXT,
                $COL_CATEGORY TEXT,
                $COL_GENDER TEXT,
                $COL_DATE TEXT,
                $COL_IMAGE TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertIncident(incident: Incident): Long {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put(COL_TITLE, incident.title)
        cv.put(COL_DESC, incident.description)
        cv.put(COL_CATEGORY, incident.category)
        cv.put(COL_GENDER, incident.gender)
        cv.put(COL_DATE, incident.date)
        cv.put(COL_IMAGE, incident.imagePath)
        return db.insert(TABLE_NAME, null, cv)
    }

    fun getAllIncidents(): MutableList<Incident> {
        val list = mutableListOf<Incident>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)
        if (cursor.moveToFirst()) {
            do {
                val incident = Incident(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                    gender = cursor.getString(cursor.getColumnIndexOrThrow(COL_GENDER)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)),
                    imagePath = cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE))
                )
                list.add(incident)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateIncident(incident: Incident): Int {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put(COL_TITLE, incident.title)
        cv.put(COL_DESC, incident.description)
        cv.put(COL_CATEGORY, incident.category)
        cv.put(COL_GENDER, incident.gender)
        cv.put(COL_DATE, incident.date)
        cv.put(COL_IMAGE, incident.imagePath)
        return db.update(TABLE_NAME, cv, "$COL_ID=?", arrayOf(incident.id.toString()))
    }

    fun deleteIncident(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_NAME, "$COL_ID=?", arrayOf(id.toString()))
    }
}