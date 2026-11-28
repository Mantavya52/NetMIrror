package com.example.netmirror.util;

import android.content.Context;
import android.content.res.ColorStateList;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.netmirror.R;
import com.example.netmirror.model.GenreOption;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.MaterialColors;

import java.util.Objects;

/**
 * Populates styled genre filter chips for Movies and TV Shows screens.
 */
public final class GenreChipHelper {

    public interface OnGenreSelectedListener {
        void onGenreSelected(@Nullable Integer genreId);
    }

    private GenreChipHelper() {
    }

    public static void populateGenreChips(ChipGroup chipGroup,
                                          boolean useTvGenreIds,
                                          @Nullable Integer selectedGenreId,
                                          OnGenreSelectedListener listener) {
        Context context = chipGroup.getContext();
        chipGroup.removeAllViews();

        Chip allChip = buildFilterChip(context, context.getString(R.string.filter_all_genres), null, listener);
        boolean checkedAssigned = selectedGenreId == null;
        if (checkedAssigned) {
            allChip.setChecked(true);
        }
        chipGroup.addView(allChip);

        for (GenreOption genre : PreferenceOptionsProvider.getGenres()) {
            String label = PreferenceOptionsProvider.getLocalizedGenreName(
                    context, genre.getMovieGenreId(), genre.getName());
            int genreId = useTvGenreIds ? genre.getTvGenreId() : genre.getMovieGenreId();
            Chip chip = buildFilterChip(context, label, genreId, listener);
            if (!checkedAssigned && Objects.equals(genreId, selectedGenreId)) {
                chip.setChecked(true);
                checkedAssigned = true;
            }
            chipGroup.addView(chip);
        }
    }

    private static Chip buildFilterChip(Context context,
                                        String label,
                                        @Nullable Integer genreId,
                                        OnGenreSelectedListener listener) {
        Chip chip = new Chip(context);
        chip.setText(label);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);

        int accent = ThemeHelper.resolveColor(context, androidx.appcompat.R.attr.colorPrimary);
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{}
        };
        int unselectedBg = MaterialColors.getColor(
                chip, com.google.android.material.R.attr.colorSurfaceVariant);
        int unselectedText = MaterialColors.getColor(
                chip, com.google.android.material.R.attr.colorOnSurface);
        int onPrimary = ThemeHelper.resolveColor(context, com.google.android.material.R.attr.colorOnPrimary);

        chip.setChipBackgroundColor(new ColorStateList(states, new int[]{accent, unselectedBg}));
        chip.setTextColor(new ColorStateList(states, new int[]{onPrimary, unselectedText}));
        chip.setChipStrokeWidth(0f);

        chip.setOnClickListener(v -> listener.onGenreSelected(genreId));
        return chip;
    }
}
