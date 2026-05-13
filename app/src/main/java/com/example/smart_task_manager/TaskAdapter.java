package com.example.smart_task_manager;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    ArrayList<TaskModel> taskList;
    Context context;

    FirebaseFirestore db;
    String userId;

    public TaskAdapter(ArrayList<TaskModel> taskList, Context context, FirebaseFirestore db, String userId) {
        this.taskList = taskList;
        this.context = context;
        this.db = db;
        this.userId = userId;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {

        TaskModel task = taskList.get(position);
        holder.tvTask.setText(task.getText());


        holder.checkComplete.setOnCheckedChangeListener(null);

        // ✅ set checkbox state
        holder.checkComplete.setChecked(task.isCompleted());

        // ✅ strike-through
        if (task.isCompleted()) {
            holder.tvTask.setPaintFlags(holder.tvTask.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvTask.setPaintFlags(0);
        }

        // ✅ checkbox click
        holder.checkComplete.setOnCheckedChangeListener((buttonView, isChecked) -> {

            db.collection("users")
                    .document(userId)
                    .collection("tasks")
                    .document(task.getId())
                    .update("isCompleted", isChecked)
                    .addOnSuccessListener(aVoid -> {
                        task.setCompleted(isChecked);
                        notifyItemChanged(position);
                    });
        });

        // 🔴 DELETE
        holder.btnDelete.setOnClickListener(v -> {

            if (task.getId() == null) {
                Toast.makeText(context, "Task ID missing", Toast.LENGTH_SHORT).show();
                return;
            }

            db.collection("users")
                    .document(userId)
                    .collection("tasks")
                    .document(task.getId())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        taskList.remove(position);
                        notifyItemRemoved(position);
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(context, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        // ✏ EDIT
        holder.btnEdit.setOnClickListener(v -> {

            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            EditText input = new EditText(context);
            input.setText(task.getText());

            builder.setView(input);

            builder.setPositiveButton("Update", (dialog, which) -> {

                String newText = input.getText().toString().trim();

                if (newText.isEmpty()) {
                    Toast.makeText(context, "Cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }

                db.collection("users")
                        .document(userId)
                        .collection("tasks")
                        .document(task.getId())
                        .update("text", newText)
                        .addOnSuccessListener(aVoid -> {
                            task.setText(newText);
                            notifyItemChanged(position);
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(context, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
            });

            builder.setNegativeButton("Cancel", null);
            builder.show();
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {

        TextView tvTask;
        ImageView btnEdit, btnDelete;
        CheckBox checkComplete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTask = itemView.findViewById(R.id.tvTask);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            checkComplete = itemView.findViewById(R.id.checkComplete); // ✅ HERE
        }
    }
}