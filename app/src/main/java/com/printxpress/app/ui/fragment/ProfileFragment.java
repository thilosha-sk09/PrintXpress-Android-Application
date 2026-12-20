package com.printxpress.app.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.printxpress.app.data.UserRepository;
import com.printxpress.app.databinding.FragmentProfileBinding;
import com.printxpress.app.model.User;
import com.printxpress.app.ui.AddressesActivity;
import com.printxpress.app.ui.EditProfileActivity;
import com.printxpress.app.ui.LoginActivity;
import com.printxpress.app.ui.NotificationsActivity;
import com.printxpress.app.ui.SavedDesignsActivity;
import com.printxpress.app.util.FormatUtils;
import com.printxpress.app.util.SessionManager;
import com.printxpress.app.util.UiUtils;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.rowEdit.setOnClickListener(v -> go(EditProfileActivity.class));
        binding.rowAddresses.setOnClickListener(v -> go(AddressesActivity.class));
        binding.rowDesigns.setOnClickListener(v -> go(SavedDesignsActivity.class));
        binding.rowNotifications.setOnClickListener(v -> go(NotificationsActivity.class));
        binding.rowLogout.setOnClickListener(v -> confirmLogout());
    }

    @Override
    public void onResume() {
        super.onResume();
        // name or contact may have been edited on the next screen
        User user = new UserRepository(requireContext()).getById(new SessionManager(requireContext()).getUserId());
        if (user == null) return;
        UiUtils.styleChip(binding.tvInitials, FormatUtils.initials(user.fullName), 0xFFFFFFFF);
        binding.tvInitials.setTextColor(0xFF155E75);
        binding.tvName.setText(user.fullName);
        binding.tvContact.setText(user.contactLine());
    }

    private void go(Class<?> screen) {
        startActivity(new Intent(requireContext(), screen));
    }

    private void confirmLogout() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Log out?")
                .setMessage("You will need to sign in again to place or track orders.")
                .setPositiveButton("Log out", (d, w) -> {
                    new SessionManager(requireContext()).logout();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Stay signed in", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
