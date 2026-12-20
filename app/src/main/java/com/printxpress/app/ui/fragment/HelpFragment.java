package com.printxpress.app.ui.fragment;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.printxpress.app.data.ContentRepository;
import com.printxpress.app.databinding.FragmentHelpBinding;
import com.printxpress.app.ui.adapter.FaqAdapter;
import com.printxpress.app.util.Constants;

/** Print guidelines, FAQs and the ways to reach customer support. */
public class HelpFragment extends Fragment {

    private FragmentHelpBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHelpBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.rvFaq.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvFaq.setAdapter(new FaqAdapter(new ContentRepository(requireContext()).getFaqs()));

        binding.btnCall.setOnClickListener(v ->
                open(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Constants.SUPPORT_PHONE))));
        binding.btnWhatsapp.setOnClickListener(v ->
                open(new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + Constants.SUPPORT_WHATSAPP))));
        binding.btnEmail.setOnClickListener(v -> {
            Intent mail = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + Constants.SUPPORT_EMAIL));
            mail.putExtra(Intent.EXTRA_SUBJECT, "Design help - PrintXpress");
            open(mail);
        });
    }

    /** Not every phone has a dialer / mail app / browser, so fail politely. */
    private void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), "No app found to open this", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
