package com.example.stylishapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import java.util.HashMap;
import java.util.Map;
public class SignUpActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private EditText edtEmail, edtPassword, edtPassword1;
    private ImageView imgTogglePassword, imgTogglePassword1, imgGoogleSignUp;
    private TextView btnCreateAccount, txtLogin;
    private View rootView;

    boolean isPasswordVisible = false;
    boolean isConfirmVisible = false;
    private GoogleSignInClient mGoogleSignInClient;
    private static final int RC_SIGN_IN = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        // Root view for Snackbar
        rootView = findViewById(android.R.id.content);

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Views
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtPassword1 = findViewById(R.id.edtPassword1);

        imgTogglePassword = findViewById(R.id.imgTogglePassword);
        imgTogglePassword1 = findViewById(R.id.imgTogglePassword1);
        imgGoogleSignUp = findViewById(R.id.imgGoogleSignUp);

        btnCreateAccount = findViewById(R.id.btnLogin);   // "Create Account" button
        txtLogin = findViewById(R.id.txtSignUp);          // "Login" text at bottom

        imgTogglePassword.setOnClickListener(v -> {
            if (isPasswordVisible) {
                edtPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                edtPassword.setSelection(edtPassword.length());
                isPasswordVisible = false;
            } else {
                edtPassword.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                edtPassword.setSelection(edtPassword.length());
                isPasswordVisible = true;
            }
        });
        imgTogglePassword1.setOnClickListener(v -> {
            if (isConfirmVisible) {
                edtPassword1.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                edtPassword1.setSelection(edtPassword1.length());
                isConfirmVisible = false;
            } else {
                edtPassword1.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                edtPassword1.setSelection(edtPassword1.length());
                isConfirmVisible = true;
            }
        });

        // Email/Password sign up
        btnCreateAccount.setOnClickListener(v -> registerUser());

        // Go to Login screen
        txtLogin.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, LoginActvity.class);
            startActivity(intent);
            finish();
        });
        // Configure Google Sign-In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))   // from strings.xml
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        // Google sign-up click
        imgGoogleSignUp.setOnClickListener(v -> signInWithGoogle());
    }
    private void registerUser() {
        String email = edtEmail.getText().toString().trim();
        String pass = edtPassword.getText().toString().trim();
        String confirm = edtPassword1.getText().toString().trim();

        if (email.isEmpty()) {
            edtEmail.setError("Enter email");
            edtEmail.requestFocus();
            return;
        }if (pass.isEmpty()) {
            edtPassword.setError("Enter password");
            edtPassword.requestFocus();
            return;
        } if (confirm.isEmpty()) {
            edtPassword1.setError("Confirm password");
            edtPassword1.requestFocus();
            return;
        }if (!pass.equals(confirm)) {
            edtPassword1.setError("Passwords do not match");
            edtPassword1.requestFocus();
            return;
        }if (pass.length() < 6) {
            edtPassword.setError("Minimum 6 characters");
            edtPassword.requestFocus();
            return;
        }
        mAuth.createUserWithEmailAndPassword(email, pass)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            saveUserToFirestore(user.getUid(), email);
                        } else {
                            Snackbar.make(rootView, "Sign up failed: user is null", Snackbar.LENGTH_LONG).show();
                        }
                    } else {
                        String msg = (task.getException() != null) ? task.getException().getMessage() : "Unknown error";
                        Snackbar.make(rootView, "Sign up failed: " + msg, Snackbar.LENGTH_LONG).show();
                    }
                });
    }
    private void saveUserToFirestore(String uid, String email) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("uid", uid);
        userMap.put("email", email);
        userMap.put("createdAt", FieldValue.serverTimestamp());
        db.collection("users")
                .document(uid)
                .set(userMap)
                .addOnSuccessListener(unused -> {
                    Snackbar.make(rootView, "Account created successfully!", Snackbar.LENGTH_LONG).show();

                    // After successful saving, go to Login screen (or HomeActivity if you want)
                    Intent intent = new Intent(SignUpActivity.this, LoginActvity.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e ->
                        Snackbar.make(rootView, "Failed to save user: " + e.getMessage(), Snackbar.LENGTH_LONG).show()
                );
    }
    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account);
            } catch (ApiException e) {
                Snackbar.make(rootView,
                        "Google sign in failed: " + e.getMessage(),
                        Snackbar.LENGTH_LONG).show();
            }
        }

}

    private void firebaseAuthWithGoogle(GoogleSignInAccount acct) {
        AuthCredential credential = GoogleAuthProvider.getCredential(acct.getIdToken(), null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            saveGoogleUserToFirestore(user);
                        }
                    } else {
                        Snackbar.make(rootView,
                                "Firebase auth failed",
                                Snackbar.LENGTH_LONG).show();
                    }
                });
    }

    private void saveGoogleUserToFirestore(FirebaseUser user) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("uid", user.getUid());
        userMap.put("email", user.getEmail());
        userMap.put("name", user.getDisplayName());
        userMap.put("photoUrl", user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : null);
        userMap.put("createdAt", FieldValue.serverTimestamp());
        db.collection("users")
                .document(user.getUid())
                .set(userMap, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    Snackbar.make(rootView,
                            "Google sign-up successful!",
                            Snackbar.LENGTH_LONG).show();

                    // Go to Login or Home
                    Intent intent = new Intent(SignUpActivity.this, LoginActvity.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e ->
                        Snackbar.make(rootView,
                                "Failed to save user: " + e.getMessage(),
                                Snackbar.LENGTH_LONG).show()
                );
    }
}
