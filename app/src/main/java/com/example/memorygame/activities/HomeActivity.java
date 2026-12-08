/*
 * Projet  : MemoryGame
 * Fichier : HomeActivity.java
 * Description : Interface d'accueil (saisie pseudo + difficulté)
 * Responsable : Hmimssa El Mehdi
 */
package com.example.memorygame.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.memorygame.R;

public class HomeActivity extends AppCompatActivity {

    private EditText etPseudo;
    private RadioGroup rgDifficulty;
    private Button btnPlay, btnScores;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.home_title);
        }

        etPseudo = findViewById(R.id.etPseudo);
        rgDifficulty = findViewById(R.id.rgDifficulty);
        btnPlay = findViewById(R.id.btnPlay);
        btnScores = findViewById(R.id.btnScores);

        btnPlay.setOnClickListener(v -> {
            String pseudo = etPseudo.getText().toString().trim();
            if (pseudo.isEmpty()) {
                Toast.makeText(this, "Veuillez saisir un pseudo", Toast.LENGTH_SHORT).show();
                return;
            }
            int selectedId = rgDifficulty.getCheckedRadioButtonId();
            RadioButton rb = findViewById(selectedId);
            String niveau = rb.getText().toString();

            Intent intent = new Intent(HomeActivity.this,
                    com.example.memorygame.activities.GameActivity.class);
            intent.putExtra("pseudo", pseudo);
            intent.putExtra("niveau", niveau);
            startActivity(intent);
        });

        btnScores.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this,
                    com.example.memorygame.activities.ScoresActivity.class);
            startActivity(intent);
        });

        btnPlay.setOnLongClickListener(v -> {
            PopupMenu popup = new PopupMenu(HomeActivity.this, v);
            popup.getMenuInflater().inflate(R.menu.menu_popup, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_info) {
                    showAlert("Info", "Appuyez pour lancer la partie !");
                    return true;
                }
                return false;
            });
            popup.show();
            return true;
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_about) {
            showAlert("À propos", "Jeu de mémoire - G5_6\nVersion 1.0");
            return true;
        } else if (id == R.id.action_reset) {
            new AlertDialog.Builder(this)
                    .setTitle("Confirmation")
                    .setMessage("Voulez-vous réinitialiser le pseudo et la difficulté ?")
                    .setPositiveButton("Oui", (d, w) -> {
                        etPseudo.setText("");
                        rgDifficulty.check(R.id.rbEasy);
                    })
                    .setNegativeButton("Non", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAlert(String title, String msg) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show();
    }
}