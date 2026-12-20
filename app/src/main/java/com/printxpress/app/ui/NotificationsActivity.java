package com.printxpress.app.ui;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.printxpress.app.R;
import com.printxpress.app.data.NotificationRepository;
import com.printxpress.app.databinding.ActivityNotificationsBinding;
import com.printxpress.app.model.AppNotification;
import com.printxpress.app.ui.adapter.NotificationAdapter;
import com.printxpress.app.util.UiUtils;

import java.util.List;

/** The in-app inbox: order confirmations, status updates and promotions. */
public class NotificationsActivity extends BaseActivity {

    private ActivityNotificationsBinding binding;
    private NotificationRepository repository;
    private NotificationAdapter adapter;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNotificationsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setupToolbar(binding.toolbar, "Notifications");

        userId = currentUserId();
        repository = new NotificationRepository(this);
        adapter = new NotificationAdapter();
        binding.rvList.setLayoutManager(new LinearLayoutManager(this));
        binding.rvList.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    @Override
    protected void onPause() {
        // unread items stay bold while the screen is open, and are marked as read when the user leaves
        repository.markAllRead(userId);
        super.onPause();
    }

    private void load() {
        List<AppNotification> list = repository.getForUser(userId);
        adapter.setItems(list);
        UiUtils.show(binding.tvEmpty, list.isEmpty());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.notifications_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_mark_read) {
            repository.markAllRead(userId);
            load();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
