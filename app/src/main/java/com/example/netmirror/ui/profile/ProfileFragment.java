package com.example.netmirror.ui.profile;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.example.netmirror.BuildConfig;
import com.example.netmirror.R;
import com.example.netmirror.data.UserPreferencesManager;
import com.example.netmirror.databinding.FragmentProfileBinding;
import com.example.netmirror.model.LanguageOption;
import com.example.netmirror.util.LocaleHelper;
import com.example.netmirror.util.PreferenceOptionsProvider;
import com.example.netmirror.util.ThemeHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

/**
 * Displays appearance & language settings, support/legal actions (share, rate, privacy policy),
 * and app information.
 */
public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private UserPreferencesManager prefsManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefsManager = new UserPreferencesManager(requireContext());

        binding.tvVersion.setText(getString(R.string.profile_version_format, BuildConfig.VERSION_NAME));

        setupClickListeners();
        refreshProfileSummary();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null && prefsManager != null) {
            refreshProfileSummary();
        }
    }

    public void refreshProfileSummary() {
        if (binding == null || !isAdded()) {
            return;
        }
        Context ctx = requireContext();
        binding.tvAppThemeValue.setText(ThemeHelper.getThemeDisplayName(ctx, prefsManager.getAppTheme()));
        binding.tvAppLanguageValue.setText(resolveAppLanguageDisplay(prefsManager.getAppLanguage()));
    }

    private void setupClickListeners() {
        binding.rowAppTheme.setOnClickListener(v -> showThemePickerDialog());
        binding.rowAppLanguage.setOnClickListener(v -> showAppLanguagePickerDialog());
//        binding.rowShareApp.setOnClickListener(v -> shareApp());
        binding.rowRateUs.setOnClickListener(v -> rateApp());
//        binding.rowPrivacyPolicy.setOnClickListener(v -> showPrivacyPolicyDialog());
        binding.rowAbout.setOnClickListener(v -> showAboutDialog());
    }

    private void showThemePickerDialog() {
        String[] keys = ThemeHelper.getThemeKeys();
        String[] labels = new String[keys.length];
        String currentTheme = prefsManager.getAppTheme();
        int checkedIndex = 0;

        for (int i = 0; i < keys.length; i++) {
            labels[i] = ThemeHelper.getThemeDisplayName(requireContext(), keys[i]);
            if (keys[i].equals(currentTheme)) {
                checkedIndex = i;
            }
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_choose_theme)
                .setSingleChoiceItems(labels, checkedIndex, (dialog, which) -> {
                    String selectedKey = keys[which];
                    dialog.dismiss();
                    if (!selectedKey.equals(currentTheme) && getActivity() != null) {
                        ThemeHelper.selectTheme(requireActivity(), selectedKey);
                    }
                })
                .setNegativeButton(R.string.profile_cancel, null)
                .show();
    }

    private void showAppLanguagePickerDialog() {
        List<LanguageOption> options = PreferenceOptionsProvider.getAppLanguages();
        String[] labels = new String[options.size()];
        String currentCode = prefsManager.getAppLanguage();
        if (currentCode == null || currentCode.isEmpty()) {
            currentCode = "en";
        }

        int checkedIndex = 0;
        for (int i = 0; i < options.size(); i++) {
            LanguageOption option = options.get(i);
            String nativeName = option.getNativeName();
            if (nativeName != null && !nativeName.isEmpty() && !nativeName.equalsIgnoreCase(option.getEnglishName())) {
                labels[i] = option.getEnglishName() + " (" + nativeName + ")";
            } else {
                labels[i] = option.getEnglishName();
            }
            if (option.getCode().equals(currentCode)) {
                checkedIndex = i;
            }
        }

        final String activeCode = currentCode;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_choose_language)
                .setSingleChoiceItems(labels, checkedIndex, (dialog, which) -> {
                    String selectedCode = options.get(which).getCode();
                    dialog.dismiss();
                    if (!selectedCode.equals(activeCode)) {
                        prefsManager.setAppLanguage(selectedCode);
                        LocaleHelper.applyLanguage(selectedCode);
                        refreshProfileSummary();
                    }
                })
                .setNegativeButton(R.string.profile_cancel, null)
                .show();
    }

//    private void shareApp() {
//        Context context = requireContext();
//        Bitmap bm = BitmapFactory.decodeResource(
//                getResources(),
//                R.mipmap.banner
//        );
//        if (bm == null) {
//            Toast.makeText(context, "Unable to load share image", Toast.LENGTH_SHORT).show();
//            return;
//        }
//        File cacheDir = context.getExternalCacheDir();
//        if (cacheDir == null) {
//            cacheDir = context.getCacheDir();
//        }
//        File file = new File(cacheDir, "image.png");
//        try (FileOutputStream outStream = new FileOutputStream(file)) {
//            bm.compress(Bitmap.CompressFormat.PNG, 100, outStream);
//            outStream.flush();
//        } catch (Exception e) {
//            e.printStackTrace();
//            Toast.makeText(context, "Unable to share app", Toast.LENGTH_SHORT).show();
//            return;
//        }
//        Uri imageUri;
//        try {
//            imageUri = FileProvider.getUriForFile(
//                    context,
//                    context.getPackageName() + ".provider",
//                    file
//            );
//        } catch (Exception e) {
//            e.printStackTrace();
//            Toast.makeText(context, "Unable to share image", Toast.LENGTH_SHORT).show();
//            return;
//        }
//        Intent shareIntent = new Intent(Intent.ACTION_SEND);
//        shareIntent.setType("image/png");
//        shareIntent.putExtra(
//                Intent.EXTRA_TEXT,
//                "https://play.google.com/store/apps/details?id="
//                        + context.getPackageName()
//        );
//        shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
//        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//        shareIntent.setClipData(
//                ClipData.newUri(
//                        context.getContentResolver(),
//                        "Shared Image",
//                        imageUri
//                )
//        );
//        startActivity(Intent.createChooser(shareIntent, "Share App Using"));
//
//     /*   String packageName = requireContext().getPackageName();
//        Intent shareIntent = new Intent(Intent.ACTION_SEND);
//        shareIntent.setType("text/plain");
//        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
//        shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.profile_share_message, packageName));
//        startActivity(Intent.createChooser(shareIntent, getString(R.string.profile_share_chooser_title)));*/
//    }

    private void rateApp() {
        Context context = requireContext();
        Uri uri = Uri.parse(
                "market://details?id=" + context.getPackageName()
        );
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Uri webUri = Uri.parse(
                    "https://play.google.com/store/apps/details?id="
                            + context.getPackageName()
            );
            Intent webIntent = new Intent(Intent.ACTION_VIEW, webUri);
            try {
                startActivity(webIntent);
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(
                        context,
                        "Unable to open Play Store",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
       /* String packageName = requireContext().getPackageName();
        Intent marketIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=" + packageName));
        try {
            startActivity(marketIntent);
        } catch (ActivityNotFoundException e) {
            Intent webIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageName));
            try {
                startActivity(webIntent);
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(requireContext(), R.string.profile_rate_fallback, Toast.LENGTH_SHORT).show();
            }
        }*/
    }

//    private void showPrivacyPolicyDialog() {
//        Context context = requireContext();
//        String privacyPolicyUrl = Ad_Manager.Privacy_policy;
//        if (privacyPolicyUrl != null && !privacyPolicyUrl.trim().isEmpty()) {
//            if (privacyPolicyUrl.startsWith("http://")
//                    || privacyPolicyUrl.startsWith("https://")) {
//                openChromeCustomTabUrl(context, privacyPolicyUrl);
//            } else {
//                Toast.makeText(
//                        context,
//                        "Invalid privacy policy URL",
//                        Toast.LENGTH_SHORT
//                ).show();
//            }
//        } else {
//            Toast.makeText(
//                    context,
//                    R.string.profile_privacy_policy_message,
//                    Toast.LENGTH_SHORT
//            ).show();
//        }
//       /* new MaterialAlertDialogBuilder(requireContext())
//                .setTitle(R.string.profile_privacy_policy)
//                .setMessage(R.string.profile_privacy_policy_message)
//                .setPositiveButton(R.string.profile_ok, null)
//                .show();*/
//    }

    private void openChromeCustomTabUrl(Context context, String webUrl) {
        try {
            CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder();
            builder.setToolbarColor(Color.BLACK);
            CustomTabsIntent customTabsIntent = builder.build();
            customTabsIntent.launchUrl(context, Uri.parse(webUrl));
        } catch (Exception e) {
            openWebUrlInBrowser(context, webUrl);
        }
    }

    private void openWebUrlInBrowser(Context context, String webUrl) {
        try {
            Uri uri = Uri.parse(webUrl);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            if (intent.resolveActivity(context.getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(
                        context,
                        "No browser found",
                        Toast.LENGTH_SHORT
                ).show();
            }
        } catch (Exception e) {
            e.printStackTrace();

            Toast.makeText(
                    context,
                    "Unable to open privacy policy",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_about_title)
                .setMessage(getString(R.string.profile_about_message, BuildConfig.VERSION_NAME))
                .setPositiveButton(R.string.profile_ok, null)
                .show();
    }

    private String resolveAppLanguageDisplay(String code) {
        String target = (code == null || code.isEmpty()) ? "en" : code;
        for (LanguageOption option : PreferenceOptionsProvider.getAppLanguages()) {
            if (option.getCode().equals(target)) {
                return option.getEnglishName();
            }
        }
        return "English";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
