package com.printxpress.app.ui;

import android.os.Bundle;

import com.google.android.material.textfield.TextInputLayout;
import com.printxpress.app.data.UserRepository;
import com.printxpress.app.databinding.ActivityEditProfileBinding;
import com.printxpress.app.model.User;
import com.printxpress.app.util.UiUtils;
import com.printxpress.app.util.Validator;

public class EditProfileActivity extends BaseActivity {

    private ActivityEditProfileBinding binding;
    private UserRepository users;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setupToolbar(binding.toolbar, "Edit profile");

        userId = currentUserId();
        users = new UserRepository(this);

        User user = users.getById(userId);
        if (user == null) {
            finish();
            return;
        }
        binding.etName.setText(user.fullName);
        binding.etEmail.setText(user.email == null ? "" : user.email);
        binding.etPhone.setText(user.phone == null ? "" : user.phone);

        UiUtils.clearErrorOnType(binding.tilName, binding.tilEmail, binding.tilPhone,
                binding.tilCurrent, binding.tilNew, binding.tilConfirm);
        binding.btnSave.setOnClickListener(v -> saveDetails());
        binding.btnChangePassword.setOnClickListener(v -> changePassword());
    }

    private void saveDetails() {
        String name = UiUtils.text(binding.tilName);
        String email = UiUtils.text(binding.tilEmail);
        String phone = UiUtils.text(binding.tilPhone);

        boolean ok = show(binding.tilName, Validator.checkName(name));
        ok &= show(binding.tilEmail, Validator.checkEmail(email, false));
        ok &= show(binding.tilPhone, Validator.checkPhone(phone, false));
        if (email.isEmpty() && phone.isEmpty()) {
            binding.tilEmail.setError("Keep at least an email or a phone number");
            ok = false;
        }
        if (!ok) return;

        // another customer may already own this email / number
        if (!email.isEmpty() && users.emailExists(email, userId)) {
            binding.tilEmail.setError("Another account already uses this email");
            return;
        }
        if (!phone.isEmpty() && users.phoneExists(phone, userId)) {
            binding.tilPhone.setError("Another account already uses this number");
            return;
        }

        if (users.updateProfile(userId, name, email, phone)) {
            toast("Profile updated");
            finish();
        } else {
            toast("Could not update your profile");
        }
    }

    private void changePassword() {
        String current = binding.etCurrent.getText() == null ? "" : binding.etCurrent.getText().toString();
        String newPass = binding.etNew.getText() == null ? "" : binding.etNew.getText().toString();
        String confirm = binding.etConfirm.getText() == null ? "" : binding.etConfirm.getText().toString();

        boolean ok = show(binding.tilCurrent, current.isEmpty() ? "Enter your current password" : null);
        ok &= show(binding.tilNew, Validator.checkPassword(newPass));
        ok &= show(binding.tilConfirm, Validator.checkPasswordMatch(newPass, confirm));
        if (!ok) return;

        if (users.changePassword(userId, current, newPass)) {
            toast("Password updated");
            binding.etCurrent.setText("");
            binding.etNew.setText("");
            binding.etConfirm.setText("");
        } else {
            binding.tilCurrent.setError("That is not your current password");
        }
    }

    private boolean show(TextInputLayout layout, String error) {
        layout.setError(error);
        return error == null;
    }
}
