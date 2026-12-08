/*
 * Projet  : MemoryGame
 * Fichier : ResultActivity.java
 * Description : Affichage du résultat et navigation
 * Responsable : Fallah Adnane
 */
package com.example.memorygame.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.memorygame.R;
import com.example.memorygame.utils.DatabaseHelper;

public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle(R.string.result_title);

        String pseudo = getIntent().getStringExtra("pseudo");
        String niveau = getIntent().getStringExtra("niveau");
        int score = getIntent().getIntExtra("score", 0);
        int temps = getIntent().getIntExtra("temps", 0);
        int paires = getIntent().getIntExtra("paires", 0);
        boolean reussi = getIntent().getBooleanExtra("reussi", false);

        TextView tvTitle = findViewById(R.id.tvResultTitle);
        TextView tvDetails = findViewById(R.id.tvResultDetails);
        Button btnReplay = findViewById(R.id.btnReplay);
        Button btnScores = findViewById(R.id.btnScoresFromResult);
        Button btnHome = findViewById(R.id.btnHome);

        tvTitle.setText(reussi ? R.string.result_win : R.string.result_lose);
        String details = "Joueur : " + pseudo
                + "\nNiveau : " + niveau
                + "\nPaires trouvées : " + paires
                + "\nTemps écoulé : " + temps + "s"
                + "\nScore : " + score + " pts";
        tvDetails.setText(details);

        DatabaseHelper databaseHelper = new DatabaseHelper(this);
        databaseHelper.ajouterScore(pseudo, niveau, temps, score);
        databaseHelper.close();

        btnReplay.setOnClickListener(v -> {
            Intent i = new Intent(ResultActivity.this, GameActivity.class);
            i.putExtra("pseudo", pseudo);
            i.putExtra("niveau", niveau);
            startActivity(i);
            finish();
        });

        btnScores.setOnClickListener(v -> {
            startActivity(new Intent(ResultActivity.this, ScoresActivity.class));
        });

        btnHome.setOnClickListener(v -> {
            Intent i = new Intent(ResultActivity.this, HomeActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
            finish();
        });
    }
}