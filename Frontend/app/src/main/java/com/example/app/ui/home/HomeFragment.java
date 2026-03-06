package com.example.app.ui.home;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.app.DeleteActivity;
import com.example.app.MainActivity;
import com.example.app.R;
import com.example.app.databinding.FragmentHomeBinding;
import com.example.app.network.APIHandler;
import com.example.app.EditActivity;
import com.example.app.ui.organizations.OrganizationsActivity;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private Button editButton;
    private Button organizationsButton;
    private String username;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        HomeViewModel homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        final TextView textView = binding.textHome;
        homeViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);

        int userId = requireActivity().getSharedPreferences("auth", requireActivity().MODE_PRIVATE)
                .getInt("userId", -1);
        Button deleteBtn = root.findViewById(R.id.deleteAcctBtn);
        editButton = root.findViewById(R.id.editAcctbtn);
        organizationsButton = root.findViewById(R.id.organizationsBtn);
        APIHandler api = new APIHandler(getContext());
        SharedPreferences prefs = requireActivity().getSharedPreferences("auth", requireActivity().MODE_PRIVATE);
        username = prefs.getString("username", "");
        deleteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                api.deleteRequestByCredentials(username,
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Intent intent = new Intent(requireContext(), DeleteActivity.class);
                                startActivity(intent);
                            }
                        },
                        new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                Log.e("VOLLEY", "Error class: " + error.getClass().getSimpleName());

                                if (error.networkResponse != null) {
                                    Log.e("VOLLEY", "Status code: " + error.networkResponse.statusCode);
                                    Log.e("VOLLEY", "Body: " + new String(error.networkResponse.data));
                                } else {
                                    Log.e("VOLLEY", "No network response (timeout or connection issue)");
                                }
                            }

                        }
                );

            }
        });
        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when editAccount button is pressed, use intent to switch to Edit Activity */
                Intent intent = new Intent(requireContext(), EditActivity.class);
                startActivity(intent);
            }
        });
        organizationsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(requireContext(), OrganizationsActivity.class);
                startActivity(intent);
            }
        });

        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}