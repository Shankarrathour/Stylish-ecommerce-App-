package com.example.stylishapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";

    private BottomNavigationView bottomNav;
    private FloatingActionButton fab;   // cart FAB

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);   // your XML with ScrollView + BottomNav

        fab = findViewById(R.id.fabAdd);
        bottomNav = findViewById(R.id.bottom_navigation);

        // Bottom nav item click
        bottomNav.setOnNavigationItemSelectedListener(
                new BottomNavigationView.OnNavigationItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(MenuItem item) {
                        int itemId = item.getItemId();

                        if (itemId == R.id.nav_home) {
                            Toast.makeText(MainActivity.this, "Home Selected", Toast.LENGTH_SHORT).show();
                            // You are already on home ScrollView, nothing else to do
                            return true;

                        } else if (itemId == R.id.nav_wishlist) {
                            Toast.makeText(MainActivity.this, "Wishlist Selected", Toast.LENGTH_SHORT).show();
                            // In future you can open WishlistActivity or Fragment
                            return true;

                        } else if (itemId == R.id.nav_cart) {
                            Toast.makeText(MainActivity.this, "Cart Selected", Toast.LENGTH_SHORT).show();
                            // You can also open CartActivity here
                            return true;

                        } else if (itemId == R.id.nav_search) {
                            Toast.makeText(MainActivity.this, "Search Selected", Toast.LENGTH_SHORT).show();
                            // Open Search screen if you want
                            return true;

                        } else if (itemId == R.id.nav_setting) {
                            // 👉 Here we add Logout
                            showLogoutDialog();
                            return true;
                        }

                        return false;
                    }
                });

        // Default selected item is Home
        bottomNav.setSelectedItemId(R.id.nav_home);

        // Floating cart button click
        if (fab == null) {
            Log.e(TAG, "FAB is null! Check id or layout.");
            Toast.makeText(this, "UI initialization error (check logs)", Toast.LENGTH_LONG).show();
            return;
        }

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Cart Selected", Toast.LENGTH_SHORT).show();
                // Open cart screen in future
            }
        });
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Do you really want to logout?")
                .setPositiveButton("Logout", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        logoutUser();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void logoutUser() {
        // Firebase logout
        FirebaseAuth.getInstance().signOut();

        // Go back to Login screen and clear back stack
        Intent intent = new Intent(MainActivity.this, LoginActvity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();

        Toast.makeText(MainActivity.this, "Logged out", Toast.LENGTH_SHORT).show();
    }
}
