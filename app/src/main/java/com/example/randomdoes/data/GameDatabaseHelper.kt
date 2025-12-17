package com.example.randomdoes.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Простая SQLite-база с зонами и действиями для игры.
 * Таблицы:
 *  - body_zones(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)
 *  - actions(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)
 */
class GameDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_ZONES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL
            );
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_ACTIONS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL
            );
            """.trimIndent()
        )

        insertInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ZONES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ACTIONS")
        onCreate(db)
    }

    private fun insertInitialData(db: SQLiteDatabase) {
        val zones = listOf(
            "Губы",
            "Шея",
            "Щёки",
            "Грудь",
            "Живот",
            "Спина",
            "Гениталии",
            "Попа",
            "Бедро",
            "Ступни"
        )

        val actions = listOf(
            "Поцеловать",
            "Облизать",
            "Сделать массаж",
            "Пощекотать",
            "Нежно укусить",
            "Дышать"
        )

        db.beginTransaction()
        try {
            zones.forEach { name ->
                db.execSQL("INSERT INTO $TABLE_ZONES($COLUMN_NAME) VALUES (?)", arrayOf(name))
            }
            actions.forEach { name ->
                db.execSQL("INSERT INTO $TABLE_ACTIONS($COLUMN_NAME) VALUES (?)", arrayOf(name))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getRandomZoneAndAction(): Pair<String, String>? {
        val db = readableDatabase

        val zoneCursor = db.rawQuery(
            "SELECT $COLUMN_NAME FROM $TABLE_ZONES ORDER BY RANDOM() LIMIT 1",
            null
        )
        val actionCursor = db.rawQuery(
            "SELECT $COLUMN_NAME FROM $TABLE_ACTIONS ORDER BY RANDOM() LIMIT 1",
            null
        )

        var zone: String? = null
        var action: String? = null

        zoneCursor.use {
            if (it.moveToFirst()) {
                zone = it.getString(0)
            }
        }
        actionCursor.use {
            if (it.moveToFirst()) {
                action = it.getString(0)
            }
        }

        return if (zone != null && action != null) {
            zone!! to action!!
        } else {
            null
        }
    }

    companion object {
        private const val DATABASE_NAME = "romantic_game.db"
        private const val DATABASE_VERSION = 2

        private const val TABLE_ZONES = "body_zones"
        private const val TABLE_ACTIONS = "actions"

        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
    }
}


