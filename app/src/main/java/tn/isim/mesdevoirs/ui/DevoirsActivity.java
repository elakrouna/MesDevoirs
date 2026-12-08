package tn.isim.mesdevoirs.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import tn.isim.mesdevoirs.R;
import tn.isim.mesdevoirs.data.entity.Devoir;
import tn.isim.mesdevoirs.data.entity.Matiere;
import tn.isim.mesdevoirs.databinding.ActivityDevoirsBinding;
import tn.isim.mesdevoirs.util.IntentUtils;
import tn.isim.mesdevoirs.util.PrefsManager;
import tn.isim.mesdevoirs.viewmodel.DevoirViewModel;
import tn.isim.mesdevoirs.viewmodel.MatiereViewModel;

/**
 * Liste des devoirs d'UNE matière (reçue en extra depuis MainActivity).
 * Tri par urgence (ou par titre selon le réglage), état coloré, Intents implicites.
 */
public class DevoirsActivity extends AppCompatActivity implements DevoirAdapter.OnDevoirListener {

    public static final String EXTRA_MATIERE_ID = "extra_matiere_id";
    public static final String EXTRA_MATIERE_NOM = "extra_matiere_nom";
    private static final int PAS_D_ID = -1;

    private ActivityDevoirsBinding binding;
    private DevoirViewModel devoirViewModel;
    private int matiereId;
    private String nomMatiere = "";
    private Matiere matiereCourante;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityDevoirsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Lecture des extras de l'Intent explicite
        matiereId = getIntent().getIntExtra(EXTRA_MATIERE_ID, PAS_D_ID);
        String nomExtra = getIntent().getStringExtra(EXTRA_MATIERE_NOM);
        if (matiereId == PAS_D_ID) { // robustesse
            finish();
            return;
        }
        if (nomExtra != null) {
            nomMatiere = nomExtra;
            setTitle(nomMatiere);
        }

        // Matière : pour le nom et l'e-mail de l'enseignant
        MatiereViewModel matiereViewModel = new ViewModelProvider(this).get(MatiereViewModel.class);
        matiereViewModel.getMatiere(matiereId).observe(this, m -> {
            if (m == null) return;
            matiereCourante = m;
            nomMatiere = m.getNom();
            setTitle(nomMatiere);
        });

        DevoirAdapter adapter = new DevoirAdapter(this);
        binding.recyclerDevoirs.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerDevoirs.setAdapter(adapter);

        PrefsManager prefs = new PrefsManager(this);
        devoirViewModel = new ViewModelProvider(this).get(DevoirViewModel.class);
        devoirViewModel.getDevoirs(matiereId).observe(this, liste -> {
            List<Devoir> affichage = new ArrayList<>(liste);
            // Réglage "tri par titre" (par défaut : tri par date, déjà fait par la requête SQL)
            if (PrefsManager.TRI_TITRE.equals(prefs.getTri())) {
                Collator collator = Collator.getInstance(); // respecte les accents
                Collections.sort(affichage, (a, b) -> {
                    if (a.isEstFait() != b.isEstFait()) return a.isEstFait() ? 1 : -1; // non faits d'abord
                    return collator.compare(a.getTitre(), b.getTitre());
                });
            }
            adapter.submitList(affichage);
            binding.textVide.setVisibility(affichage.isEmpty() ? View.VISIBLE : View.GONE);
        });

        // + : nouveau devoir pour cette matière
        binding.fabAjouter.setOnClickListener(v -> {
            Intent intent = new Intent(this, DevoirFormActivity.class);
            intent.putExtra(DevoirFormActivity.EXTRA_MATIERE_ID, matiereId);
            startActivity(intent);
        });
    }

    // ----- Actions remontées par l'adaptateur -----

    @Override
    public void onDevoirClick(Devoir d) {
        Intent intent = new Intent(this, DevoirFormActivity.class);
        intent.putExtra(DevoirFormActivity.EXTRA_MATIERE_ID, matiereId);
        intent.putExtra(DevoirFormActivity.EXTRA_DEVOIR_ID, d.getId());
        startActivity(intent);
    }

    @Override
    public void onFaitChange(Devoir d, boolean estFait) {
        // On crée une copie modifiée (ne jamais modifier l'objet affiché directement)
        Devoir copie = new Devoir(d.getMatiereId(), d.getTitre(), d.getDescription(), d.getDateLimite());
        copie.setId(d.getId());
        copie.setEstFait(estFait);
        devoirViewModel.update(copie);
    }

    @Override
    public void onCalendrier(Devoir d) {
        IntentUtils.ajouterAuCalendrier(this, d, nomMatiere);
    }

    @Override
    public void onPartager(Devoir d) {
        IntentUtils.partager(this, d, nomMatiere);
    }

    // ----- Menu : e-mail à l'enseignant -----

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_devoirs, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_email) {
            String email = (matiereCourante != null) ? matiereCourante.getEmailEnseignant() : null;
            IntentUtils.envoyerEmail(this, email, nomMatiere);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}