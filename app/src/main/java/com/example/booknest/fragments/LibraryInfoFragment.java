package com.example.booknest.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.booknest.R;
import com.example.booknest.utils.IntentHelper;

/**
 * Tab 3: library timings, rules, librarian details and two implicit-intent buttons.
 */
public class LibraryInfoFragment extends Fragment {

    public LibraryInfoFragment() {
        // Fragments need an empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_library_info, container, false);

        TextView tvPhone = view.findViewById(R.id.tvLibrarianPhone);
        tvPhone.setText(getString(R.string.librarian_phone, getString(R.string.library_phone)));

        view.findViewById(R.id.btnCallLibrarian).setOnClickListener(v -> callLibrarian());
        view.findViewById(R.id.btnLibraryWebsite).setOnClickListener(v -> openWebsite());
        return view;
    }

    /** Implicit intent 3: open the dialer with the number filled in (the user presses call). */
    private void callLibrarian() {
        Uri phone = Uri.parse("tel:" + Uri.encode(getString(R.string.library_phone)));
        IntentHelper.startSafely(requireContext(), new Intent(Intent.ACTION_DIAL, phone));
    }

    /** Implicit intent 4: open the library website in a browser. */
    private void openWebsite() {
        Uri website = Uri.parse(getString(R.string.library_website_url));
        IntentHelper.startSafely(requireContext(), new Intent(Intent.ACTION_VIEW, website));
    }
}
