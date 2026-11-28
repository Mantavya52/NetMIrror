package com.example.netmirror.ui.onboarding;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.netmirror.R;
import com.example.netmirror.databinding.ItemOnboardingChipBinding;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

/**
 * Shared UI helper for onboarding chips, selectable cards, step dots, and segmented progress bars.
 */
public final class OnboardingUiHelper {

    private OnboardingUiHelper() {
    }

    public static ItemOnboardingChipBinding inflateChip(LayoutInflater inflater, ViewGroup parent,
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

    public static void applyChipSelectionStyle(ItemOnboardingChipBinding chip, boolean isSelected) {
        Context ctx = chip.getRoot().getContext();
        int accent = resolveAttr(ctx, androidx.appcompat.R.attr.colorPrimary);
        int onPrimary = resolveAttr(ctx, com.google.android.material.R.attr.colorOnPrimary);
        int surface = resolveAttr(ctx, com.google.android.material.R.attr.colorSurface);
        int surfaceVariant = resolveAttr(ctx, com.google.android.material.R.attr.colorSurfaceVariant);
        int onSurface = resolveAttr(ctx, com.google.android.material.R.attr.colorOnSurface);
        int onSurfaceVariant = resolveAttr(ctx, com.google.android.material.R.attr.colorOnSurfaceVariant);

        if (isSelected) {
            chip.cardChip.setCardBackgroundColor(accent);
            chip.cardChip.setStrokeColor(accent);
            chip.tvPrimary.setTextColor(onPrimary);
            chip.tvSecondary.setTextColor(onPrimary);
            chip.tvSecondary.setAlpha(0.85f);
        } else {
            chip.cardChip.setCardBackgroundColor(surface);
            chip.cardChip.setStrokeColor(surfaceVariant);
            chip.tvPrimary.setTextColor(onSurface);
            chip.tvSecondary.setTextColor(onSurfaceVariant);
            chip.tvSecondary.setAlpha(1.0f);
        }
    }

    static void styleSelectableCard(MaterialCardView card, TextView primary,
                                    @Nullable TextView secondary, @Nullable ImageView checkIcon,
                                    boolean isSelected, boolean solidRedFill) {
        Context ctx = card.getContext();
        int accent = resolveAttr(ctx, androidx.appcompat.R.attr.colorPrimary);
        int accentSoft = resolveAttr(ctx, R.attr.accentSoft);
        int onPrimary = resolveAttr(ctx, com.google.android.material.R.attr.colorOnPrimary);
        int surface = resolveAttr(ctx, com.google.android.material.R.attr.colorSurface);
        int surfaceVariant = resolveAttr(ctx, com.google.android.material.R.attr.colorSurfaceVariant);
        int onSurface = resolveAttr(ctx, com.google.android.material.R.attr.colorOnSurface);
        int onSurfaceVariant = resolveAttr(ctx, com.google.android.material.R.attr.colorOnSurfaceVariant);

        if (isSelected) {
            card.setStrokeColor(accent);
            card.setStrokeWidth(dpToPx(ctx, 2));
            if (solidRedFill) {
                card.setCardBackgroundColor(accent);
                primary.setTextColor(onPrimary);
                if (secondary != null) secondary.setTextColor(onPrimary);
            } else {
                card.setCardBackgroundColor(accentSoft);
                primary.setTextColor(onSurface);
                if (secondary != null) secondary.setTextColor(onSurfaceVariant);
            }
            if (checkIcon != null) {
                checkIcon.setVisibility(View.VISIBLE);
            }
        } else {
            card.setStrokeColor(surfaceVariant);
            card.setStrokeWidth(dpToPx(ctx, 1.5f));
            card.setCardBackgroundColor(surface);
            primary.setTextColor(onSurface);
            if (secondary != null) secondary.setTextColor(onSurfaceVariant);
            if (checkIcon != null) {
                checkIcon.setVisibility(View.INVISIBLE);
            }
        }
    }

    static void styleGridOptionCard(MaterialCardView card, TextView label,
                                    ImageView radioDot, boolean isSelected) {
        Context ctx = card.getContext();
        int red = ContextCompat.getColor(ctx, R.color.nmirror_red);
        int redSoft = ContextCompat.getColor(ctx, R.color.nmirror_red_soft);
        int surface = resolveAttr(ctx, com.google.android.material.R.attr.colorSurface);
        int surfaceVariant = resolveAttr(ctx, com.google.android.material.R.attr.colorSurfaceVariant);
        int onSurface = resolveAttr(ctx, com.google.android.material.R.attr.colorOnSurface);

        if (isSelected) {
            card.setStrokeColor(red);
            card.setStrokeWidth(dpToPx(ctx, 2));
            card.setCardBackgroundColor(redSoft);
            label.setTextColor(onSurface);
            radioDot.setImageResource(R.drawable.bg_radio_selected);
        } else {
            card.setStrokeColor(surfaceVariant);
            card.setStrokeWidth(dpToPx(ctx, 1.5f));
            card.setCardBackgroundColor(surface);
            label.setTextColor(onSurface);
            radioDot.setImageResource(R.drawable.bg_radio_unselected);
        }
    }

    static void styleActionButton(MaterialButton button, boolean enabled, String label) {
        Context ctx = button.getContext();
        button.setEnabled(enabled);
        button.setText(label);

        int accent = resolveAttr(ctx, androidx.appcompat.R.attr.colorPrimary);
        int onPrimary = resolveAttr(ctx, com.google.android.material.R.attr.colorOnPrimary);
        int disabledBg = resolveAttr(ctx, com.google.android.material.R.attr.colorSurfaceVariant);
        int disabledText = resolveAttr(ctx, com.google.android.material.R.attr.colorOnSurfaceVariant);

        if (enabled) {
            button.setBackgroundTintList(ColorStateList.valueOf(accent));
            button.setTextColor(onPrimary);
        } else {
            button.setBackgroundTintList(ColorStateList.valueOf(disabledBg));
            button.setTextColor(disabledText);
        }
    }

    static void renderDots(LinearLayout container, int activeIndex, int totalCount) {
        if (container == null) return;
        Context ctx = container.getContext();
        container.removeAllViews();
        int margin = dpToPx(ctx, 4);
        for (int i = 0; i < totalCount; i++) {
            ImageView dot = new ImageView(ctx);
            dot.setImageResource(i == activeIndex
                    ? R.drawable.bg_dot_active
                    : R.drawable.bg_onboarding_dot_inactive);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(margin, 0, margin, 0);
            container.addView(dot, params);
        }
    }

    static void renderSegments(LinearLayout container, int filledCount, int totalCount) {
        if (container == null) return;
        Context ctx = container.getContext();
        container.removeAllViews();
        int accent = resolveAttr(ctx, androidx.appcompat.R.attr.colorPrimary);
        int inactive = resolveAttr(ctx, com.google.android.material.R.attr.colorSurfaceVariant);
        int height = dpToPx(ctx, 3);
        int gap = dpToPx(ctx, 4);

        for (int i = 0; i < totalCount; i++) {
            View segment = new View(ctx);
            segment.setBackgroundColor(i < filledCount ? accent : inactive);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, height, 1f);
            if (i < totalCount - 1) {
                params.setMarginEnd(gap);
            }
            container.addView(segment, params);
        }
    }

    static int resolveAttr(Context context, int attr) {
        TypedValue tv = new TypedValue();
        context.getTheme().resolveAttribute(attr, tv, true);
        return tv.data;
    }

    private static int dpToPx(Context context, float dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics()));
    }
}
