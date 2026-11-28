package com.example.netmirror;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;

import com.example.netmirror.data.UserPreferencesManager;
import com.example.netmirror.databinding.ActivityMainBinding;
import com.example.netmirror.ui.home.HomeFragment;
import com.example.netmirror.ui.movies.MoviesFragment;
import com.example.netmirror.ui.onboarding.OnboardingActivity;
import com.example.netmirror.ui.profile.ProfileFragment;
import com.example.netmirror.ui.tv.TvShowsFragment;
import com.example.netmirror.ui.watchlist.WatchlistFragment;
import com.example.netmirror.util.ThemeHelper;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private ActivityResultLauncher<Intent> editPreferencesLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyActivityTheme(this);
        super.onCreate(savedInstanceState);

        UserPreferencesManager prefsManager = new UserPreferencesManager(this);
        if (!prefsManager.isOnboardingCompleted()) {
            startActivity(new Intent(this, OnboardingActivity.class));
            finish();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return insets;
        });

        editPreferencesLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
                        if (current instanceof HomeFragment) {
                            ((HomeFragment) current).refreshHomeData();
                        } else if (current instanceof ProfileFragment) {
                            ((ProfileFragment) current).refreshProfileSummary();
                        }
                    }
                }
        );

        // Load HomeFragment only on fresh launch (not after screen rotation)
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }
        setupBottomNav();
    }

    private void setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment());
                return true;
            }
            if (id == R.id.nav_movies) {
                loadFragment(new MoviesFragment());
                return true;
            }
            if (id == R.id.nav_tv) {
                loadFragment(new TvShowsFragment());
                return true;
            }
            if (id == R.id.nav_watchlist) {
                loadFragment(new WatchlistFragment());
                return true;
            }
            if (id == R.id.nav_profile) {
                loadFragment(new ProfileFragment());
                return true;
            }
            return true;
        });
    }

    public void openEditPreferences() {
        Intent intent = new Intent(this, OnboardingActivity.class);
        intent.putExtra(OnboardingActivity.EXTRA_EDIT_MODE, true);
        editPreferencesLauncher.launch(intent);
    }

    public void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
