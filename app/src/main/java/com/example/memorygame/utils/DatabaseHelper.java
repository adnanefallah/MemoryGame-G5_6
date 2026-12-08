/*
 * Projet  : MemoryGame
 * Fichier : DatabaseHelper.java
 * Description : Base SQLite (approche directe avec SQLiteOpenHelper) - table scores
 */
package com.example.memorygame.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "memorygame.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE scores (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "pseudo TEXT NOT NULL, " +
                "niveau TEXT NOT NULL, " +
                "temps INTEGER NOT NULL, " +
                "score INTEGER NOT NULL)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 : aucune migration nécessaire.
    }

    // ===== INSERT =====
    public long ajouterScore(String pseudo, String niveau, int temps, int score) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("pseudo", pseudo);
        values.put("niveau", niveau);
        values.put("temps", temps);
        values.put("score", score);
        return db.insert("scores", null, values);
    }

    // ===== SELECT : classement du meilleur au moins bon score =====
    // id AS _id : nécessaire à SimpleCursorAdapter
    // titre / details : colonnes calculées pour l'affichage dans la liste
    public Cursor afficherScores() {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, pseudo, niveau, temps, score, " +
                "pseudo || ' - ' || score || ' pts' AS titre, " +
                "niveau || ' - ' || temps || 's' AS details " +
                "FROM scores ORDER BY score DESC", null);
    }

    // ===== DELETE =====
    public int supprimerScore(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("scores", "id = ?", new String[]{String.valueOf(id)});
    }

    public int supprimerTousLesScores() {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("scores", null, null);
    }
}
