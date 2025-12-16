package com.example.stylishapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

public class SettingsFragment extends Fragment {

    private TextView tvLogout;
    private FirebaseAuth mAuth;
    private GoogleSignInClient googleSignInClient;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        tvLogout = view.findViewById(R.id.tvLogout);
        mAuth = FirebaseAuth.getInstance();

        // Google sign-in client (same config as LoginActvity)
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(requireContext(), gso);

        tvLogout.setOnClickListener(v -> logout(v));

        return view;
    }

    private void logout(View v) {
        // 1) Firebase logout
        mAuth.signOut();

        // 2) Google logout (if user logged with Google)
        googleSignInClient.signOut();

        Snackbar.make(v, "Logged out successfully", Snackbar.LENGTH_SHORT).show();

        // 3) Go to LoginActvity and clear back stack
        Intent intent = new Intent(requireActivity(), LoginActvity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        requireActivity().finish();
    }
}
