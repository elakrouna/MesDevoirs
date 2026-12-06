package tn.isim.mesdevoirs.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entité ENFANT : un devoir appartient à une seule matière (relation 1—N).
 * - foreignKeys : matiereId doit correspondre à un id existant dans la table matiere.
 * - onDelete = CASCADE : si on supprime la matière, ses devoirs sont supprimés aussi.
 * - indices : accélère la recherche des devoirs d'une matière.
 */
@Entity(
        tableName = "devoir",
        foreignKeys = @ForeignKey(
                entity = Matiere.class,
                parentColumns = "id",
                childColumns = "matiereId",
                onDelete = ForeignKey.CASCADE),
        indices = @Index("matiereId")
)
public class Devoir {

    @PrimaryKey(autoGenerate = true)
    private int id;

    // Clé étrangère vers Matiere.id
    private int matiereId;

    @NonNull
    private String titre;

    private String description;

    // Date limite en millisecondes (facile à comparer et à trier)
    private long dateLimite;

    // true = devoir terminé
    private boolean estFait;

    public Devoir(int matiereId, @NonNull String titre, String description, long dateLimite) {
        this.matiereId = matiereId;
        this.titre = titre;
        this.description = description;
        this.dateLimite = dateLimite;
        this.estFait = false; // un nouveau devoir n'est pas encore fait
    }

    // ----- Getters / Setters -----
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMatiereId() { return matiereId; }
    public void setMatiereId(int matiereId) { this.matiereId = matiereId; }

    @NonNull
    public String getTitre() { return titre; }
    public void setTitre(@NonNull String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public long getDateLimite() { return dateLimite; }
    public void setDateLimite(long dateLimite) { this.dateLimite = dateLimite; }

    public boolean isEstFait() { return estFait; }
    public void setEstFait(boolean estFait) { this.estFait = estFait; }
}