package com.example.stylishapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.android.gms.tasks.Task;

public class LoginActvity extends AppCompatActivity {

    private static final int RC_GOOGLE_SIGN_IN = 1001;

    private EditText edtEmail, edtPassword;
    private ImageView imgTogglePassword, imgGoogleLogin;
    private TextView txtSignUp, txtForgot, btnLogin;

    private boolean passwordVisible = false;

    private FirebaseAuth mAuth;
    private GoogleSignInClient googleSignInClient;
    private View rootView; // for Snackbar

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Initialize Firebase
        FirebaseApp.initializeApp(this);
        setContentView(R.layout.activity_login_actvity);

        mAuth = FirebaseAuth.getInstance();
        rootView = findViewById(android.R.id.content);

        // Views
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        imgTogglePassword = findViewById(R.id.imgTogglePassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtSignUp = findViewById(R.id.txtSignUp);
        txtForgot = findViewById(R.id.txtForgot);
        imgGoogleLogin = findViewById(R.id.imgGoogleLogin);

        // Google Sign-In configuration
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id)) // make sure this exists in strings.xml
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        // Password show/hide
        imgTogglePassword.setOnClickListener(view -> {
            passwordVisible = !passwordVisible;
            if (passwordVisible) {
                edtPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            } else {
                edtPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
            edtPassword.setSelection(edtPassword.getText().length());
        });

        // Email/Password login
        btnLogin.setOnClickListener(view -> loginWithEmailPassword());

        // Go to SignUpActivity
        txtSignUp.setOnClickListener(view -> {
            Intent intent = new Intent(LoginActvity.this, SignUpActivity.class);
            startActivity(intent);
        });

        // Forgot password (send reset email)
        txtForgot.setOnClickListener(view -> sendPasswordReset());

        // Google login
        imgGoogleLogin.setOnClickListener(view -> signInWithGoogle());
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            goToMain();
        }
    }

    private void loginWithEmailPassword() {
        String email = edtEmail.getText().toString().trim();
        String pass = edtPassword.getText().toString().trim();

        if (email.isEmpty()) {
            edtEmail.setError("Enter username or email");
            edtEmail.requestFocus();
            return;
        }
        if (pass.isEmpty()) {
            edtPassword.setError("Enter password");
            edtPassword.requestFocus();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Snackbar.make(rootView, "Login successful", Snackbar.LENGTH_SHORT).show();
                        goToMain();
                    } else {
                        String msg = (task.getException() != null)
                                ? task.getException().getMessage()
                                : "Login failed";
                        Snackbar.make(rootView, "Login failed: " + msg, Snackbar.LENGTH_LONG).show();
                    }
                });
    }

    private void sendPasswordReset() {
        String email = edtEmail.getText().toString().trim();
        if (email.isEmpty()) {
            edtEmail.setError("Enter your email first");
            edtEmail.requestFocus();
            return;
        }

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Snackbar.make(rootView, "Password reset email sent", Snackbar.LENGTH_LONG).show();
                    } else {
                        String msg = (task.getException() != null)
                                ? task.getException().getMessage()
                                : "Failed";
                        Snackbar.make(rootView, "Failed: " + msg, Snackbar.LENGTH_LONG).show();
                    }
                });
    }

    private void signInWithGoogle() {
        Intent signInIntent = googleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_GOOGLE_SIGN_IN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_GOOGLE_SIGN_IN) {
            Task<GoogleSignInAccount> task =
                    GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account);
            } catch (ApiException e) {
                Snackbar.make(rootView,
                        "Google sign-in failed: " + e.getMessage(),
                        Snackbar.LENGTH_LONG).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(GoogleSignInAccount acct) {
        AuthCredential credential = GoogleAuthProvider.getCredential(acct.getIdToken(), null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Snackbar.make(rootView, "Google login successful", Snackbar.LENGTH_SHORT).show();
                        goToMain();
                    } else {
                        String msg = (task.getException() != null)
                                ? task.getException().getMessage()
                                : "Auth failed";
                        Snackbar.make(rootView, "Firebase auth failed: " + msg, Snackbar.LENGTH_LONG).show();
                    }
                });
    }
    private void goToMain() {
        Intent intent = new Intent(LoginActvity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
