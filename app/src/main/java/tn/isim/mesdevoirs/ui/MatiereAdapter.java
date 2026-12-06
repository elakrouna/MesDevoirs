package tn.isim.mesdevoirs.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import tn.isim.mesdevoirs.R;
import tn.isim.mesdevoirs.data.entity.Matiere;
import tn.isim.mesdevoirs.data.entity.MatiereAvecStats;
import tn.isim.mesdevoirs.databinding.ItemMatiereBinding;

/**
 * Adaptateur de la liste des matières.
 * ListAdapter + DiffUtil : seules les lignes modifiées sont redessinées
 * (pas de notifyDataSetChanged()).
 */
public class MatiereAdapter extends ListAdapter<MatiereAvecStats, MatiereAdapter.MatiereViewHolder> {

    /** Interface : les clics sont "remontés" à l'Activity, qui décide quoi faire. */
    public interface OnMatiereClickListener {
        void onMatiereClick(MatiereAvecStats item);      // clic simple : ouvrir les devoirs
        void onMatiereLongClick(MatiereAvecStats item);  // clic long : modifier
    }

    private final OnMatiereClickListener listener;

    public MatiereAdapter(OnMatiereClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    /** DiffUtil compare l'ancienne et la nouvelle liste pour trouver les différences. */
    private static final DiffUtil.ItemCallback<MatiereAvecStats> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<MatiereAvecStats>() {
                @Override
                public boolean areItemsTheSame(@NonNull MatiereAvecStats a, @NonNull MatiereAvecStats b) {
                    // Même matière ? (même identifiant)
                    return a.matiere.getId() == b.matiere.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull MatiereAvecStats a, @NonNull MatiereAvecStats b) {
                    // Même contenu affiché ?
                    return a.matiere.getNom().equals(b.matiere.getNom())
                            && Objects.equals(a.matiere.getEnseignant(), b.matiere.getEnseignant())
                            && a.total == b.total
                            && a.faits == b.faits;
                }
            };

    @NonNull
    @Override
    public MatiereViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMatiereBinding binding = ItemMatiereBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MatiereViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MatiereViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    /** Une ligne de la liste. */
    static class MatiereViewHolder extends RecyclerView.ViewHolder {
        private final ItemMatiereBinding binding;

        MatiereViewHolder(ItemMatiereBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(MatiereAvecStats item, OnMatiereClickListener listener) {
            Matiere m = item.matiere;
            binding.textNom.setText(m.getNom());

            // L'enseignant est facultatif : on cache la ligne s'il est vide
            String enseignant = m.getEnseignant();
            if (enseignant == null || enseignant.trim().isEmpty()) {
                binding.textEnseignant.setVisibility(View.GONE);
            } else {
                binding.textEnseignant.setVisibility(View.VISIBLE);
                binding.textEnseignant.setText(enseignant);
            }

            // Calcul métier : pourcentage de devoirs terminés
            int pourcentage = item.getPourcentage();
            binding.progressAvancement.setProgress(pourcentage);
            binding.textStats.setText(binding.getRoot().getContext().getString(
                    R.string.stats_matiere, item.faits, item.total, pourcentage));

            binding.getRoot().setOnClickListener(v -> listener.onMatiereClick(item));
            binding.getRoot().setOnLongClickListener(v -> {
                listener.onMatiereLongClick(item);
                return true;
            });
        }
    }
}
