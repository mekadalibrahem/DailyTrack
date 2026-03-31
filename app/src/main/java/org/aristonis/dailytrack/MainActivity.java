package org.aristonis.dailytrack;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import org.aristonis.dailytrack.app.AppManager;
import org.aristonis.dailytrack.databinding.ActivityMainBinding;

import java.util.Objects;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding activityBinding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        activityBinding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(activityBinding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(activityBinding.aMainConstraintLayoutRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        AppManager appManager = AppManager.getInstance(getApplicationContext());
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(activityBinding.aMainFragmentContainerViewNavHost.getId());

        if (navHostFragment == null) return;

        NavController navController = navHostFragment.getNavController();


            activityBinding.aMainBottomNavigationViewNav.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                NavOptions navOptions = new NavOptions.Builder()
                        .setPopUpTo(R.id.f_Habits, false)
                        .setLaunchSingleTop(true)
                        .setEnterAnim(androidx.navigation.ui.R.anim.nav_default_enter_anim)
                        .setExitAnim(androidx.navigation.ui.R.anim.nav_default_exit_anim)
                        .build();
                if (itemId == R.id.f_Habits || itemId == R.id.f_Categories) {
                    navController.navigate(itemId, null, navOptions);
                    return true;
                }
                return false;
            });

    }
    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = ((NavHostFragment) Objects.requireNonNull(getSupportFragmentManager()
                .findFragmentById(activityBinding.aMainFragmentContainerViewNavHost.getId()))).getNavController();
        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.f_Categories, R.id.f_Habits).build();
        return NavigationUI.navigateUp(navController, appBarConfiguration) || super.onSupportNavigateUp();
    }
}