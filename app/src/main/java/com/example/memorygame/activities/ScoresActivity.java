/*
 * Projet  : MemoryGame
 * Fichier : ScoresActivity.java
 * Description : Liste des scores (SQLite) avec SimpleCursorAdapter, sélection et AlertDialog
 * Responsable : Haigoun Yassir
 */
package com.example.memorygame.activities;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.memorygame.R;
import com.example.memorygame.utils.DatabaseHelper;

public class ScoresActivity extends AppCompatActivity {

    private ListView lvScores;
    private SimpleCursorAdapter adapter;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scores);

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle(R.string.scores_title);

        databaseHelper = new DatabaseHelper(this);

        lvScores = findViewById(R.id.lvScores);
        Button btnReset = findViewById(R.id.btnResetScores);
        Button btnBack = findViewById(R.id.btnBack);

        adapter = new SimpleCursorAdapter(this,
                android.R.layout.simple_list_item_2,
                databaseHelper.afficherScores(),
                new String[]{"titre", "details"},
                new int[]{android.R.id.text1, android.R.id.text2},
                0);
        lvScores.setAdapter(adapter);

        lvScores.setOnItemClickListener((parent, view, position, id) -> {
            Cursor c = (Cursor) parent.getItemAtPosition(position);
            new AlertDialog.Builder(this)
                    .setTitle("Détails du score")
                    .setMessage("Joueur : " + c.getString(c.getColumnIndexOrThrow("pseudo"))
                            + "\nNiveau : " + c.getString(c.getColumnIndexOrThrow("niveau"))
                            + "\nTemps : " + c.getInt(c.getColumnIndexOrThrow("temps")) + "s"
                            + "\nScore : " + c.getInt(c.getColumnIndexOrThrow("score")) + " pts")
                    .setPositiveButton("OK", null)
                    .show();
        });

        lvScores.setOnItemLongClickListener((parent, view, position, id) -> {
            android.widget.PopupMenu pm = new android.widget.PopupMenu(this, view);
            pm.getMenu().add("Supprimer ce score");
            pm.setOnMenuItemClickListener(item -> {
                boolean ok = databaseHelper.supprimerScore(id) > 0;
                Toast.makeText(this, ok ? "Score supprimé" : "Échec",
                        Toast.LENGTH_SHORT).show();
                actualiserListe();
                return true;
            });
            pm.show();
            return true;
        });

        btnReset.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Réinitialiser")
                    .setMessage("Voulez-vous vraiment effacer tous les scores ?")
                    .setPositiveButton("Oui", (d, w) -> {
                        databaseHelper.supprimerTousLesScores();
                        actualiserListe();
                    })
                    .setNegativeButton("Non", null)
                    .show();
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void actualiserListe() {
        adapter.changeCursor(databaseHelper.afficherScores());
    }

    @Override
    protected void onDestroy() {
        if (adapter != null) adapter.changeCursor(null);
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }
}
