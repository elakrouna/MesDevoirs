package tn.isim.mesdevoirs.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import tn.isim.mesdevoirs.data.dao.DevoirDao;
import tn.isim.mesdevoirs.data.dao.MatiereDao;
import tn.isim.mesdevoirs.data.entity.Devoir;
import tn.isim.mesdevoirs.data.entity.Matiere;

/**
 * Base de données Room de l'application (fichier "mesdevoirs.db").
 * Singleton : une seule instance pour toute l'application.
 */
@Database(entities = {Matiere.class, Devoir.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract MatiereDao matiereDao();
    public abstract DevoirDao devoirDao();

    private static volatile AppDatabase INSTANCE;

    /** Threads en arrière-plan pour les écritures (interdites sur le thread principal). */
    public static final ExecutorService executor = Executors.newFixedThreadPool(2);

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "mesdevoirs.db")
                            .addCallback(new Callback() {
                                @Override
                                public void onOpen(@NonNull SupportSQLiteDatabase db) {
                                    super.onOpen(db);
                                    // Active les clés étrangères (nécessaire pour CASCADE)
                                    db.execSQL("PRAGMA foreign_keys = ON");
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}