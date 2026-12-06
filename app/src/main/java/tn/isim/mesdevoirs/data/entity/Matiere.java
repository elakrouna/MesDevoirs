package tn.isim.mesdevoirs.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entité PARENT : une matière (ex. "Développement mobile").
 * Room crée automatiquement la table "matiere" à partir de cette classe.
 */
@Entity(tableName = "matiere")
public class Matiere {

    // Clé primaire générée automatiquement (1, 2, 3...)
    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    private String nom;

    private String enseignant;

    private String emailEnseignant;

    public Matiere(@NonNull String nom, String enseignant, String emailEnseignant) {
        this.nom = nom;
        this.enseignant = enseignant;
        this.emailEnseignant = emailEnseignant;
    }

    // ----- Getters / Setters (utilisés par Room) -----
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @NonNull
    public String getNom() { return nom; }
    public void setNom(@NonNull String nom) { this.nom = nom; }

    public String getEnseignant() { return enseignant; }
    public void setEnseignant(String enseignant) { this.enseignant = enseignant; }

    public String getEmailEnseignant() { return emailEnseignant; }
    public void setEmailEnseignant(String emailEnseignant) { this.emailEnseignant = emailEnseignant; }
}