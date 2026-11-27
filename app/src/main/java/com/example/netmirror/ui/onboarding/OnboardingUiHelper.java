package com.example.netmirror.ui.onboarding;

import android.content.Context;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.netmirror.R;
import com.example.netmirror.databinding.ItemOnboardingChipBinding;

/**
 * Shared UI helper for inflating and styling rounded onboarding chips.
 */
final class OnboardingUiHelper {

    private OnboardingUiHelper() {
    }

    static ItemOnboardingChipBinding inflateChip(LayoutInflater inflater, ViewGroup parent,
                                               String primaryText, @Nullable String secondaryText) {
        ItemOnboardingChipBinding chip = ItemOnboardingChipBinding.inflate(inflater, parent, false);
        chip.tvPrimary.setText(primaryText);
        if (secondaryText != null && !secondaryText.isEmpty()) {
            chip.tvSecondary.setText(secondaryText);
            chip.tvSecondary.setVisibility(View.VISIBLE);
        } else {
            chip.tvSecondary.setVisibility(View.GONE);
        }
        return chip;
    }

    static void applyChipSelectionStyle(ItemOnboardingChipBinding chip, boolean isSelected) {
        Context ctx = chip.getRoot().getContext();
        int red = ContextCompat.getColor(ctx, R.color.nmirror_red);
        int white = ContextCompat.getColor(ctx, R.color.text_primary_dark);
        int surface = resolveAttr(ctx, com.google.android.material.R.attr.colorSurface);
        int surfaceVariant = resolveAttr(ctx, com.google.android.material.R.attr.colorSurfaceVariant);
        int onSurface = resolveAttr(ctx, com.google.android.material.R.attr.colorOnSurface);
        int onSurfaceVariant = resolveAttr(ctx, com.google.android.material.R.attr.colorOnSurfaceVariant);

        if (isSelected) {
            chip.cardChip.setCardBackgroundColor(red);
            chip.cardChip.setStrokeColor(red);
            chip.tvPrimary.setTextColor(white);
            chip.tvSecondary.setTextColor(white);
            chip.tvSecondary.setAlpha(0.85f);
        } else {
            chip.cardChip.setCardBackgroundColor(surface);
            chip.cardChip.setStrokeColor(surfaceVariant);
            chip.tvPrimary.setTextColor(onSurface);
            chip.tvSecondary.setTextColor(onSurfaceVariant);
            chip.tvSecondary.setAlpha(1.0f);
        }
    }

    static int resolveAttr(Context context, int attr) {
        TypedValue tv = new TypedValue();
        context.getTheme().resolveAttribute(attr, tv, true);
        return tv.data;
    }
}
