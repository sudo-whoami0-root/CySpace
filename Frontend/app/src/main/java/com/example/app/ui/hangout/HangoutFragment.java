package com.example.app.ui.hangout;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.app.databinding.FragmentHangoutBinding;

public class HangoutFragment extends Fragment {

    private FragmentHangoutBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        HangoutViewModel hangoutViewModel =
                new ViewModelProvider(this).get(HangoutViewModel.class);

        binding = FragmentHangoutBinding.inflate(inflater, container, false);

        hangoutViewModel.getText().observe(getViewLifecycleOwner(), text -> {
            binding.textHangout.setText(text);
        });

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}