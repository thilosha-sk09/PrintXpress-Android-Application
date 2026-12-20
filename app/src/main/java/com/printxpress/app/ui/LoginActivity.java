package com.printxpress.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.printxpress.app.data.UserRepository;
import com.printxpress.app.databinding.ActivityLoginBinding;
import com.printxpress.app.model.User;
import com.printxpress.app.util.Constants;
import com.printxpress.app.util.SessionManager;
import com.printxpress.app.util.UiUtils;
import com.printxpress.app.util.Validator;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private UserRepository users;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        users = new UserRepository(this);

        String prefill = getIntent().getStringExtra(Constants.EXTRA_PREFILL_IDENTIFIER);
        if (prefill != null) binding.etIdentifier.setText(prefill);

        UiUtils.clearErrorOnType(binding.tilIdentifier, binding.tilPassword);

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });
        binding.tvRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String identifier = UiUtils.text(binding.tilIdentifier);
        String password = binding.etPassword.getText() == null ? "" : binding.etPassword.getText().toString();

        boolean ok = true;
        if (identifier.isEmpty()) {
            binding.tilIdentifier.setError("Enter your email or phone number");
            ok = false;
        } else if (!Validator.isEmail(identifier) && !Validator.isPhone(identifier)) {
            binding.tilIdentifier.setError("That doesn't look like an email or a mobile number");
            ok = false;
        }
        if (password.isEmpty()) {
            binding.tilPassword.setError("Enter your password");
            ok = false;
        }
        if (!ok) return;

        binding.btnLogin.setEnabled(false);
        User user = users.login(identifier, password);
        binding.btnLogin.setEnabled(true);

        if (user == null) {
            // same message whether the account or the password was wrong, so we don't reveal which accounts exist
            Snackbar.make(binding.getRoot(), "Incorrect email/phone or password", Snackbar.LENGTH_LONG).show();
            return;
        }

        new SessionManager(this).login(user.id);
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
