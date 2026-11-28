package com.example.netmirror.util;

import android.view.View;

import com.example.netmirror.databinding.LayoutStateOverlayBinding;

public final class StateOverlayHelper {

    private StateOverlayHelper() {
    }

    public static void bind(LayoutStateOverlayBinding overlay,
                            Resource<?> state,
                            Runnable onRetry) {
        if (overlay == null || state == null) return;

        overlay.btnRetry.setOnClickListener(v -> {
            if (onRetry != null) onRetry.run();
        });

        switch (state.status) {
            case LOADING:
                overlay.overlayRoot.setVisibility(View.VISIBLE);
                overlay.progressBar.setVisibility(View.VISIBLE);
                overlay.layoutError.setVisibility(View.GONE);
                break;
            case ERROR:
                overlay.overlayRoot.setVisibility(View.VISIBLE);
                overlay.progressBar.setVisibility(View.GONE);
                overlay.layoutError.setVisibility(View.VISIBLE);
                if (state.messageResId != 0) {
                    overlay.tvErrorMessage.setText(state.messageResId);
                } else {
                    overlay.tvErrorMessage.setText(state.message);
                }
                break;
            case SUCCESS:
                overlay.overlayRoot.setVisibility(View.GONE);
                overlay.progressBar.setVisibility(View.GONE);
                overlay.layoutError.setVisibility(View.GONE);
                break;
        }
    }
}