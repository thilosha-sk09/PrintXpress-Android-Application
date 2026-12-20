package com.printxpress.app.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.printxpress.app.data.AddressRepository;
import com.printxpress.app.databinding.DialogAddressBinding;
import com.printxpress.app.model.Address;
import com.printxpress.app.util.UiUtils;
import com.printxpress.app.util.Validator;

/** The add/edit address form, shared by the address list and the order form. */
public final class AddressDialog {

    private AddressDialog() { }

    /** @param existing the address to edit, or null to add a new one */
    public static void show(Context context, int userId, Address existing, Runnable onSaved) {
        DialogAddressBinding b = DialogAddressBinding.inflate(LayoutInflater.from(context));
        if (existing != null) {
            b.etLabel.setText(existing.label);
            b.etStreet.setText(existing.street);
            b.etCity.setText(existing.city);
            b.etPostal.setText(existing.postalCode);
            b.cbDefault.setChecked(existing.isDefault);
        }
        UiUtils.clearErrorOnType(b.tilLabel, b.tilStreet, b.tilCity, b.tilPostal);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(existing == null ? "Add address" : "Edit address")
                .setView(b.getRoot())
                .setPositiveButton("Save", null)   // set below so a failed check doesn't close the dialog
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String label = UiUtils.text(b.tilLabel);
            String street = UiUtils.text(b.tilStreet);
            String city = UiUtils.text(b.tilCity);
            String postal = UiUtils.text(b.tilPostal);

            String labelError = Validator.checkRequired(label, "a label, e.g. Home");
            String streetError = Validator.checkAddressLine(street);
            String cityError = Validator.checkRequired(city, "the city");
            String postalError = Validator.checkPostalCode(postal);
            b.tilLabel.setError(labelError);
            b.tilStreet.setError(streetError);
            b.tilCity.setError(cityError);
            b.tilPostal.setError(postalError);
            if (labelError != null || streetError != null || cityError != null || postalError != null) return;

            Address a = existing != null ? existing : new Address();
            a.userId = userId;
            a.label = label;
            a.street = street;
            a.city = city;
            a.postalCode = postal;
            a.isDefault = b.cbDefault.isChecked();

            if (new AddressRepository(context).save(a)) {
                dialog.dismiss();
                if (onSaved != null) onSaved.run();
            } else {
                Toast.makeText(context, "Could not save the address", Toast.LENGTH_SHORT).show();
            }
        }));
        dialog.show();
    }
}
