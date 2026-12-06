package tn.isim.mesdevoirs.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import tn.isim.mesdevoirs.data.database.Repository;
import tn.isim.mesdevoirs.data.entity.Devoir;

/** ViewModel des devoirs (utilisé au sprint 2). */
public class DevoirViewModel extends AndroidViewModel {

    private final Repository repository;

    public DevoirViewModel(@NonNull Application application) {
        super(application);
        repository = new Repository(application);
    }

    public LiveData<List<Devoir>> getDevoirs(int matiereId) { return repository.getDevoirs(matiereId); }

    public LiveData<Devoir> getDevoir(int id) { return repository.getDevoir(id); }

    public void insert(Devoir d) { repository.insertDevoir(d); }

    public void update(Devoir d) { repository.updateDevoir(d); }

    public void delete(Devoir d) { repository.deleteDevoir(d); }
}