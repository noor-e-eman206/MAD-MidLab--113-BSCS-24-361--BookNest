package com.example.booknest.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.booknest.R;

/** Books tab: will list all books. */
public class LibraryInfoFragment extends Fragment {

    public LibraryInfoFragment() {
        // Empty constructor required for fragments
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Turn the XML layout into a View
        return inflater.inflate(R.layout.fragment_library_info, container, false);
    }
}