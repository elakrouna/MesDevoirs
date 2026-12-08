package tn.isim.mesdevoirs.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import java.util.Calendar;

import tn.isim.mesdevoirs.R;
import tn.isim.mesdevoirs.data.entity.Devoir;
import tn.isim.mesdevoirs.databinding.ActivityDevoirFormBinding;
import tn.isim.mesdevoirs.util.DateUtils;
import tn.isim.mesdevoirs.viewmodel.DevoirViewModel;

/**
 * Formulaire d'ajout / modification d'un devoir.
 * Extras reçus : EXTRA_MATIERE_ID (obligatoire), EXTRA_DEVOIR_ID (seulement en modification).
 */
public class DevoirFormActivity extends AppCompatActivity {

    public static final String EXTRA_MATIERE_ID = "extra_matiere_id";
    public static final String EXTRA_DEVOIR_ID = "extra_devoir_id";
    private static final String CLE_DATE = "cle_date"; // pour garder la date à la rotation
    private static final int PAS_D_ID = -1;

    private ActivityDevoirFormBinding binding;
    private DevoirViewModel viewModel;
    private int matiereId;
    private int devoirId;
    private long dateChoisie = 0;   // 0 = pas encore de date
    private Devoir devoirCourant;   // en mode modification

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityDevoirFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        viewModel = new ViewModelProvider(this).get(DevoirViewModel.class);

        matiereId = getIntent().getIntExtra(EXTRA_MATIERE_ID, PAS_D_ID);
        devoirId = getIntent().getIntExtra(EXTRA_DEVOIR_ID, PAS_D_ID);

        // Robustesse : sans matière, ce formulaire n'a pas de sens
        if (matiereId == PAS_D_ID) {
            finish();
            return;
        }

        // Rotation : on récupère la date déjà choisie
        if (savedInstanceState != null) {
            dateChoisie = savedInstanceState.getLong(CLE_DATE, 0);
            afficherDate();
        }

        if (devoirId == PAS_D_ID) {
            setTitle(R.string.title_nouveau_devoir);
        } else {
            setTitle(R.string.title_modifier_devoir);
            binding.btnSupprimer.setVisibility(View.VISIBLE);
            viewModel.getDevoir(devoirId).observe(this, d -> {
                if (d == null) return;
                devoirCourant = d;
                if (savedInstanceState == null) { // premier affichage uniquement
                    binding.editTitre.setText(d.getTitre());
                    binding.editDescription.setText(d.getDescription());
                    dateChoisie = d.getDateLimite();
                    afficherDate();
                }
            });
        }

        binding.btnDate.setOnClickListener(v -> choisirDate());
        binding.btnEnregistrer.setOnClickListener(v -> enregistrer());
        binding.btnSupprimer.setOnClickListener(v -> confirmerSuppression());
    }

    /** Sauvegarde la date avant une rotation (aucune perte de saisie). */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(CLE_DATE, dateChoisie);
    }

    /** Ouvre le sélecteur de date. */
    private void choisirDate() {
        Calendar c = Calendar.getInstance();
        if (dateChoisie != 0) c.setTimeInMillis(dateChoisie);

        new DatePickerDialog(this, (picker, annee, mois, jour) -> {
            Calendar choix = Calendar.getInstance();
            choix.set(annee, mois, jour, 0, 0, 0);
            choix.set(Calendar.MILLISECOND, 0);
            dateChoisie = choix.getTimeInMillis();
            afficherDate();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    /** Affiche la date choisie sur le bouton. */
    private void afficherDate() {
        if (dateChoisie != 0) {
            binding.btnDate.setText(getString(R.string.date_limite, DateUtils.formater(dateChoisie)));
            binding.textErreurDate.setVisibility(View.GONE);
        }
    }

    private void enregistrer() {
        String titre = texte(binding.editTitre.getText());
        String description = texte(binding.editDescription.getText());

        // Robustesse : titre obligatoire
        if (titre.isEmpty()) {
            binding.layoutTitre.setError(getString(R.string.err_titre_vide));
            return;
        }
        binding.layoutTitre.setError(null);

        // Robustesse : date obligatoire
        if (dateChoisie == 0) {
            binding.textErreurDate.setVisibility(View.VISIBLE);
            return;
        }

        Devoir d = new Devoir(matiereId, titre, description, dateChoisie);
        if (devoirId == PAS_D_ID) {
            viewModel.insert(d);
            Toast.makeText(this, R.string.msg_devoir_ajoute, Toast.LENGTH_SHORT).show();
        } else {
            d.setId(devoirId);
            if (devoirCourant != null) d.setEstFait(devoirCourant.isEstFait()); // on garde l'état "fait"
            viewModel.update(d);
            Toast.makeText(this, R.string.msg_devoir_modifie, Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private void confirmerSuppression() {
        if (devoirCourant == null) return;
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_suppr_devoir)
                .setPositiveButton(R.string.btn_supprimer, (dlg, w) -> {
                    viewModel.delete(devoirCourant);
                    Toast.makeText(this, R.string.msg_devoir_supprime, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.btn_annuler, null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private static String texte(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }
}