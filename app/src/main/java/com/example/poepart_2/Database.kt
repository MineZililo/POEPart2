package com.example.poepart_2

import android.content.ContentValues
import android.content.Context
import android.database.Cursor // <- You were missing this import
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val DB_NAME = "Users.db"
        const val DB_VERSION = 2
        const val TABLE_NAME = "Users"

        const val COL_ID = "id"
        const val COL_USERNAME = "username"
        const val COL_NAME = "name"
        const val COL_SURNAME = "surname"
        const val COL_EMAIL = "email"
        const val COL_PASSWORD = "password"
        const val COL_PHONE = "phone"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val sql = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USERNAME TEXT NOT NULL UNIQUE,
                $COL_NAME TEXT NOT NULL,
                $COL_SURNAME TEXT NOT NULL,
                $COL_EMAIL TEXT NOT NULL UNIQUE,
                $COL_PASSWORD TEXT NOT NULL,
                $COL_PHONE TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(sql)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // INSERT USER
    fun insertUser(
        username: String,
        name: String,
        surname: String,
        email: String,
        password: String,
        phone: String
    ): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USERNAME, username)
            put(COL_NAME, name)
            put(COL_SURNAME, surname)
            put(COL_EMAIL, email)
            put(COL_PASSWORD, password)
            put(COL_PHONE, phone)
        }
        return db.insert(TABLE_NAME, null, values)
    }

    // CHECK USER FOR LOGIN
    fun checkUser(usernameOrEmail: String, password: String): Boolean {
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM $TABLE_NAME WHERE ($COL_USERNAME = ? OR $COL_EMAIL = ?) AND $COL_PASSWORD = ?",
            arrayOf(usernameOrEmail, usernameOrEmail, password)
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    // CHECK IF USERNAME EXISTS
    fun isUsernameTaken(username: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT 1 FROM $TABLE_NAME WHERE $COL_USERNAME = ? COLLATE NOCASE",
            arrayOf(username)
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    // CHECK IF EMAIL EXISTS
    fun isEmailTaken(email: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT 1 FROM $TABLE_NAME WHERE $COL_EMAIL = ? COLLATE NOCASE",
            arrayOf(email)
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    // GET ALL USERS - only one version now
    fun getAllUsers(): List<User> {
        val db = readableDatabase
        val userList = mutableListOf<User>()
        val cursor = db.query(
            TABLE_NAME,
            null,
            null,
            null,
            null,
            null,
            null
        )

        while (cursor.moveToNext()) {
            val user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                username = cursor.getString(cursor.getColumnIndexOrThrow(COL_USERNAME)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                surname = cursor.getString(cursor.getColumnIndexOrThrow(COL_SURNAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD)),
                phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE))
            )
            userList.add(user)
        }
        cursor.close()
        return userList
    }

    // UPDATE EMAIL
    fun updateUser(id: Int, newEmail: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_EMAIL, newEmail)
        }
        return db.update(
            TABLE_NAME,
            values,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
    }

    // DELETE USER
    fun deleteUser(id: Int): Int {
        val db = writableDatabase
        return db.delete(
            TABLE_NAME,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
    }
}