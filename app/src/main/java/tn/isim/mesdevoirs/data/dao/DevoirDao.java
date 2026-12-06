package tn.isim.mesdevoirs.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import tn.isim.mesdevoirs.data.entity.Devoir;

/** Requêtes sur la table "devoir". */
@Dao
public interface DevoirDao {

    @Insert
    void insert(Devoir devoir);

    @Update
    void update(Devoir devoir);

    @Delete
    void delete(Devoir devoir);

    /**
     * Requête paramétrée (exigée par l'énoncé) : les devoirs d'UNE matière.
     * Tri par urgence : devoirs non faits d'abord, puis par date limite la plus proche.
     */
    @Query("SELECT * FROM devoir WHERE matiereId = :matiereId " +
            "ORDER BY estFait ASC, dateLimite ASC")
    LiveData<List<Devoir>> getByMatiere(int matiereId);

    @Query("SELECT * FROM devoir WHERE id = :id")
    LiveData<Devoir> getById(int id);
}