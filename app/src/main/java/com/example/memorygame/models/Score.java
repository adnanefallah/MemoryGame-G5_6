/*
 * Projet  : MemoryGame
 * Fichier : Score.java
 * Description : Modèle de données pour un score de joueur
 * Responsable(s) :
 * - Fallah Adnane
 * - Haigoun Yassir
 * - Hmimssa El Mehdi
 * - Jardini Sara
 */
package com.example.memorygame.models;

public class Score {
    private String pseudo;
    private String niveau;
    private int temps;
    private int score;

    public Score(String pseudo, String niveau, int temps, int score) {
        this.pseudo = pseudo;
        this.niveau = niveau;
        this.temps = temps;
        this.score = score;
    }

    public String getPseudo() { return pseudo; }
    public String getNiveau() { return niveau; }
    public int getTemps() { return temps; }
    public int getScore() { return score; }

    @Override
    public String toString() {
        return pseudo + " - " + niveau + " - " + temps + "s - " + score + " pts";
    }
}