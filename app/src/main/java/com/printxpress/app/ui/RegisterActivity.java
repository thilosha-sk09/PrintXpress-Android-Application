package com.printxpress.app.ui;

import android.content.Intent;
import android.os.Bundle;

import com.google.android.material.snackbar.Snackbar;
import com.printxpress.app.data.NotificationRepository;
import com.printxpress.app.data.UserRepository;
import com.printxpress.app.databinding.ActivityRegisterBinding;
import com.printxpress.app.util.Constants;
import com.printxpress.app.util.NotificationHelper;
import com.printxpress.app.util.SessionManager;
import com.printxpress.app.util.UiUtils;
import com.printxpress.app.util.Validator;

public class RegisterActivity extends BaseActivity {

    private ActivityRegisterBinding binding;
    private UserRepository users;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setupToolbar(binding.toolbar, "Create account");
        users = new UserRepository(this);

        UiUtils.clearErrorOnType(binding.tilName, binding.tilEmail, binding.tilPhone,
                binding.tilPassword, binding.tilConfirm);
        binding.btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String name = UiUtils.text(binding.tilName);
        String email = UiUtils.text(binding.tilEmail);
        String phone = UiUtils.text(binding.tilPhone);
        String password = binding.etPassword.getText() == null ? "" : binding.etPassword.getText().toString();
        String confirm = binding.etConfirm.getText() == null ? "" : binding.etConfirm.getText().toString();

        boolean ok = true;
        ok &= show(binding.tilName, Validator.checkName(name));
        ok &= show(binding.tilEmail, Validator.checkEmail(email, false));
        ok &= show(binding.tilPhone, Validator.checkPhone(phone, false));
        ok &= show(binding.tilPassword, Validator.checkPassword(password));
        ok &= show(binding.tilConfirm, Validator.checkPasswordMatch(password, confirm));

        // the customer needs at least one way to log in
        if (email.isEmpty() && phone.isEmpty()) {
            binding.tilEmail.setError("Add an email or a phone number");
            binding.tilPhone.setError("Add an email or a phone number");
            ok = false;
        }
        if (!binding.cbTerms.isChecked()) {
            Snackbar.make(binding.getRoot(), "Please tick the box to continue", Snackbar.LENGTH_LONG).show();
            ok = false;
        }
        if (!ok) return;

        // accounts must be unique
        if (!email.isEmpty() && users.emailExists(email, 0)) {
            binding.tilEmail.setError("An account with this email already exists");
            return;
        }
        if (!phone.isEmpty() && users.phoneExists(phone, 0)) {
            binding.tilPhone.setError("An account with this number already exists");
            return;
        }

        long userId = users.register(name, email, phone, password);
        if (userId <= 0) {
            Snackbar.make(binding.getRoot(), "Could not create the account. Please try again.", Snackbar.LENGTH_LONG).show();
            return;
        }

        String welcome = "Welcome to PrintXpress! Use code WELCOME5 for 5% off your first order.";
        new NotificationRepository(this).add((int) userId, "Welcome aboard", welcome, Constants.NOTE_OFFER);
        new SessionManager(this).login((int) userId);
        NotificationHelper.show(this, Constants.NOTE_OFFER, "Welcome aboard", welcome);

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    /** Shows the error (or clears it) and tells us whether the field was fine. */
    private boolean show(com.google.android.material.textfield.TextInputLayout layout, String error) {
        layout.setError(error);
        return error == null;
    }
}
