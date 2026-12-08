/*
 * Projet  : MemoryGame
 * Fichier : GameActivity.java
 * Description : Jeu de mémoire avec chronomètre - cycles de vie redéfinis
 * Responsable : Jardini Sara
 */
package com.example.memorygame.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.Gravity;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.memorygame.R;
import com.example.memorygame.models.Score;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameActivity extends AppCompatActivity {

    private static final String TAG = "GameActivity";
    private GridLayout gridCards;
    private TextView tvTime, tvMoves, tvPairs;
    private String pseudo, niveau;
    private int totalPairs, pairsFound = 0, moves = 0, timeLeft = 60;
    private CountDownTimer timer;
    private int firstIndex = -1, secondIndex = -1;
    private boolean lock = false;
    private List<String> values;
    private TextView[] cards;
    private boolean[] matched;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        Log.d(TAG, "onCreate");

        pseudo = getIntent().getStringExtra("pseudo");
        niveau = getIntent().getStringExtra("niveau");
        if (pseudo == null) pseudo = "Joueur";
        if (niveau == null) niveau = "Facile";

        gridCards = findViewById(R.id.gridCards);
        tvTime = findViewById(R.id.tvTime);
        tvMoves = findViewById(R.id.tvMoves);
        tvPairs = findViewById(R.id.tvPairs);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Partie - " + pseudo);
        }

        setupGame();
        startTimer();
    }

    private void setupGame() {
        int pairCount;
        int cols;
        switch (niveau) {
            case "Moyen":
                pairCount = 6;
                cols = 3;
                timeLeft = 45;
                break;
            case "Difficile":
                pairCount = 8;
                cols = 4;
                timeLeft = 40;
                break;
            default:
                pairCount = 4;
                cols = 2;
                timeLeft = 60;
                break;
        }
        totalPairs = pairCount;
        gridCards.setColumnCount(cols);
        gridCards.setRowCount((pairCount * 2) / cols);
        tvPairs.setText(getString(R.string.label_pairs, 0, totalPairs));

        values = new ArrayList<>();
        for (int i = 0; i < pairCount; i++) {
            values.add("C" + i);
            values.add("C" + i);
        }
        Collections.shuffle(values);

        cards = new TextView[values.size()];
        matched = new boolean[values.size()];

        final int columns = cols;
        final int rows = (pairCount * 2) / cols;

        // On attend que la grille soit mesurée pour adapter la taille des cartes
        // à l'espace réellement disponible (largeur ET hauteur).
        gridCards.post(() -> {
            int margin = 6;
            int cell = Math.min(gridCards.getWidth() / columns,
                                gridCards.getHeight() / rows);
            int cardSize = cell - 2 * margin;

            // Grille centrée horizontalement
            LinearLayout.LayoutParams lp =
                    (LinearLayout.LayoutParams) gridCards.getLayoutParams();
            lp.width = cell * columns;
            lp.gravity = Gravity.CENTER_HORIZONTAL;
            gridCards.setLayoutParams(lp);

            for (int i = 0; i < values.size(); i++) {
                final int idx = i;
                TextView tv = new TextView(this);
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = cardSize;
                params.height = cardSize;
                params.setMargins(margin, margin, margin, margin);
                tv.setLayoutParams(params);
                tv.setGravity(Gravity.CENTER);
                tv.setText("?");
                tv.setTextSize(24);
                tv.setTextColor(getResources().getColor(R.color.white));
                tv.setBackgroundResource(R.drawable.bg_card_back);
                tv.setOnClickListener(v -> onCardClick(idx));
                cards[i] = tv;
                gridCards.addView(tv);
            }
        });
    }

    private void onCardClick(int idx) {
        if (lock || matched[idx] || idx == firstIndex) return;
        revealCard(idx, true);

        if (firstIndex == -1) {
            firstIndex = idx;
        } else {
            secondIndex = idx;
            moves++;
            tvMoves.setText("Coups : " + moves);
            checkMatch();
        }
    }

    private void revealCard(int idx, boolean show) {
        if (show) {
            cards[idx].setText(values.get(idx));
            cards[idx].setBackgroundColor(ContextCompat.getColor(this, R.color.card_front));
            cards[idx].setTextColor(getResources().getColor(R.color.black));
        } else {
            cards[idx].setText("?");
            cards[idx].setBackgroundResource(R.drawable.bg_card_back);
            cards[idx].setTextColor(getResources().getColor(R.color.white));
        }
    }

    private void checkMatch() {
        lock = true;
        if (values.get(firstIndex).equals(values.get(secondIndex))) {
            matched[firstIndex] = true;
            matched[secondIndex] = true;
            cards[firstIndex].setBackgroundColor(getResources().getColor(R.color.card_matched));
            cards[secondIndex].setBackgroundColor(getResources().getColor(R.color.card_matched));
            pairsFound++;
            tvPairs.setText(getString(R.string.label_pairs, pairsFound, totalPairs));
            firstIndex = -1;
            secondIndex = -1;
            lock = false;
            if (pairsFound == totalPairs) endGame(true);
        } else {
            cards[firstIndex].postDelayed(() -> {
                revealCard(firstIndex, false);
                revealCard(secondIndex, false);
                firstIndex = -1;
                secondIndex = -1;
                lock = false;
            }, 800);
        }
    }

    private void startTimer() {
        timer = new CountDownTimer(timeLeft * 1000L, 1000) {
            @Override
            public void onTick(long ms) {
                timeLeft = (int) (ms / 1000);
                tvTime.setText(getString(R.string.label_time, timeLeft));
            }

            @Override
            public void onFinish() {
                endGame(false);
            }
        }.start();
    }

    private void endGame(boolean win) {
        if (timer != null) timer.cancel();
        int score = win ? (pairsFound * 100) - (moves * 5) : pairsFound * 50;
        Intent intent = new Intent(GameActivity.this, ResultActivity.class);
        intent.putExtra("pseudo", pseudo);
        intent.putExtra("niveau", niveau);
        intent.putExtra("score", score);
        intent.putExtra("temps", timeLeft);
        intent.putExtra("paires", pairsFound);
        intent.putExtra("reussi", win);
        startActivity(intent);
        finish();
    }

    // ===== Cycle de vie =====
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        if (timer != null) timer.cancel();
    }
}