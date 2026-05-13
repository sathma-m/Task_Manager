package com.example.smart_task_manager;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import android.widget.ImageView;
import android.content.Intent;

public class HomeActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    Button btnAdd;

    ArrayList<TaskModel> taskList;
    TaskAdapter adapter;

    FirebaseFirestore db;
    FirebaseAuth mAuth;
    String userId;

    ImageView imgProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        recyclerView = findViewById(R.id.recyclerView);
        btnAdd = findViewById(R.id.btnAdd);

        // 🔥 INIT FIREBASE FIRST
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() != null) {
            userId = mAuth.getCurrentUser().getUid();
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        taskList = new ArrayList<>();

        // 🔥 NOW PASS CORRECT VALUES
        adapter = new TaskAdapter(taskList, this, db, userId);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadTasks();

        btnAdd.setOnClickListener(v -> showAddDialog());

        imgProfile = findViewById(R.id.imgProfile);
        imgProfile.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, UserInfoActivity.class));
        });
    }

    // 🔥 LOAD TASKS
    private void loadTasks() {
        db.collection("users")
                .document(userId)
                .collection("tasks")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    taskList.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {

                        String id = doc.getId();
                        String text = doc.getString("text");
                        Boolean completed = doc.getBoolean("isCompleted");

                        if (completed == null) completed = false; // ✅ safe

                        taskList.add(new TaskModel(id, text, completed));
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Load failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    // 🔥 ADD DIALOG
    private void showAddDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_task, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setDimAmount(0.6f);
            dialog.getWindow().setGravity(Gravity.CENTER);
        }

        EditText etTask = view.findViewById(R.id.etTask);
        Button btnOk = view.findViewById(R.id.btnOk);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        btnOk.setOnClickListener(v -> {
            String task = etTask.getText().toString().trim();

            if (!task.isEmpty()) {
                saveTask(task);
                dialog.dismiss();
            } else {
                etTask.setError("Enter a task");
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
    }

    // 🔥 SAVE TASK
    private void saveTask(String task) {

        Map<String, Object> map = new HashMap<>();
        map.put("text", task);
        map.put("isCompleted", false); // ✅ NEW

        db.collection("users")
                .document(userId)
                .collection("tasks")
                .add(map)
                .addOnSuccessListener(documentReference -> {

                    String id = documentReference.getId();

                    taskList.add(new TaskModel(id, task, false)); // ✅ updated
                    adapter.notifyItemInserted(taskList.size() - 1);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}