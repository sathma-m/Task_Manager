package com.example.smart_task_manager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import androidx.appcompat.app.AlertDialog;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.widget.EditText;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;

import android.widget.TextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

public class UserInfoActivity extends AppCompatActivity {

    TextView tvName, tvEmail;
    Button btnEdit, btnDeveloper, btnLogout;

    FirebaseAuth mAuth;
    FirebaseFirestore db;
    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_info);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);

        btnEdit = findViewById(R.id.btnEdit);
        btnDeveloper = findViewById(R.id.btnDeveloper);
        btnLogout = findViewById(R.id.btnLogout);

        // 🔥 Firebase init
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() != null) {
            userId = mAuth.getCurrentUser().getUid();
            loadUserData();
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
        }

        // 🔹 Developer Info
        btnDeveloper.setOnClickListener(v -> {
            startActivity(new Intent(UserInfoActivity.this, DeveloperInfoActivity.class));
        });

        // 🔹 Logout
        btnLogout.setOnClickListener(v -> showLogoutDialog());

        // 🔹 Edit (for now just toast)
        btnEdit.setOnClickListener(v -> showEditDialog());
    }

    // 🔥 Load user data from Firestore
    private void loadUserData() {
        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        String email = documentSnapshot.getString("email");

                        tvName.setText(name);
                        tvEmail.setText(email);
                    }

                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void showEditDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();

        // remove white corners
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dialog.show();

        // size + center
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setDimAmount(0.6f);
            dialog.getWindow().setGravity(Gravity.CENTER);
        }

        EditText etName = view.findViewById(R.id.etName);
        EditText etEmail = view.findViewById(R.id.etEmail);
        Button btnOk = view.findViewById(R.id.btnOk);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        // 🔥 Pre-fill current data
        etName.setText(tvName.getText().toString());
        etEmail.setText(tvEmail.getText().toString());

        btnOk.setOnClickListener(v -> {

            String newName = etName.getText().toString().trim();
            String newEmail = etEmail.getText().toString().trim();

            if (newName.isEmpty()) {
                etName.setError("Enter name");
                return;
            }

            if (newEmail.isEmpty()) {
                etEmail.setError("Enter email");
                return;
            }

            // 🔥 Update Firestore
            updateUserData(newName, newEmail);

            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
    }

    private void updateUserData(String name, String email) {

        db.collection("users")
                .document(userId)
                .update("name", name, "email", email)
                .addOnSuccessListener(unused -> {

                    // update UI instantly
                    tvName.setText(name);
                    tvEmail.setText(email);

                    Toast.makeText(this, "Updated successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void showLogoutDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_logout, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();

        // remove white background
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dialog.show();

        // size + center
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.85),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setGravity(Gravity.CENTER);
            dialog.getWindow().setDimAmount(0.6f);
        }

        Button btnOk = view.findViewById(R.id.btnOk);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        // ✅ LOGOUT
        btnOk.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(UserInfoActivity.this, LoginActivity.class));
            finish();
        });

        // ❌ CANCEL
        btnCancel.setOnClickListener(v -> dialog.dismiss());
    }
}