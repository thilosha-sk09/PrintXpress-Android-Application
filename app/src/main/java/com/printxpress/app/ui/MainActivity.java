package com.printxpress.app.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.printxpress.app.R;
import com.printxpress.app.data.NotificationRepository;
import com.printxpress.app.databinding.ActivityMainBinding;
import com.printxpress.app.ui.fragment.GalleryFragment;
import com.printxpress.app.ui.fragment.HelpFragment;
import com.printxpress.app.ui.fragment.HomeFragment;
import com.printxpress.app.ui.fragment.OrdersFragment;
import com.printxpress.app.ui.fragment.ProfileFragment;
import com.printxpress.app.util.SessionManager;

/** Holds the bottom navigation and swaps the five main tabs. */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NotificationRepository notifications;
    private int unread;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // someone could land here without a session (for example from a notification after logging out)
        if (!new SessionManager(this).isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        notifications = new NotificationRepository(this);

        binding.bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        if (savedInstanceState == null) {
            binding.bottomNav.setSelectedItemId(R.id.nav_home);
        }

        askForNotificationPermission();
    }

    private void showTab(int itemId) {
        Fragment fragment;
        String title;
        if (itemId == R.id.nav_orders) {
            fragment = new OrdersFragment();
            title = "My orders";
        } else if (itemId == R.id.nav_gallery) {
            fragment = new GalleryFragment();
            title = "Design gallery";
        } else if (itemId == R.id.nav_help) {
            fragment = new HelpFragment();
            title = "Design help";
        } else if (itemId == R.id.nav_profile) {
            fragment = new ProfileFragment();
            title = "Profile";
        } else {
            fragment = new HomeFragment();
            title = "PrintXpress";
        }
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(title);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, fragment)
                .commit();
    }

    /** Lets the Home tab jump to another tab (e.g. "see all orders"). */
    public void switchTab(int itemId) {
        binding.bottomNav.setSelectedItemId(itemId);
    }

    private void askForNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (notifications != null) {
            unread = notifications.unreadCount(new SessionManager(this).getUserId());
            if (getSupportActionBar() != null) {
                getSupportActionBar().setSubtitle(unread > 0
                        ? unread + (unread == 1 ? " new notification" : " new notifications") : null);
            }
            invalidateOptionsMenu();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem item = menu.findItem(R.id.action_notifications);
        if (item != null) {
            item.setTitle(unread > 0 ? "Notifications (" + unread + " new)" : "Notifications");
            // the icon is tinted by the toolbar; a small count in the title is enough for the badge
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_notifications) {
            startActivity(new Intent(this, NotificationsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
