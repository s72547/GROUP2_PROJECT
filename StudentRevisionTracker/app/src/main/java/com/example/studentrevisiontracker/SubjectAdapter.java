package com.example.studentrevisiontracker;

import android.content.Intent;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.util.List;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.ViewHolder> {

    private List<Subject> subjectList;
    private DatabaseHelper dbHelper;

    public SubjectAdapter(List<Subject> subjectList, DatabaseHelper dbHelper) {
        this.subjectList = subjectList;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subject, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Subject subject = subjectList.get(position);

        Cursor cursor = dbHelper.getSessionsBySubject(subject.id);
        double totalHours = 0;
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SESSION_STATUS));
                if ("Complete".equals(status)) {
                    totalHours += cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.SESSION_DURATION));
                }
            }
            cursor.close();
        }

        holder.tvSubjectName.setText(subject.name);
        holder.tvTargetHours.setText("Target: " + subject.targetHours + "h");
        holder.tvProgressText.setText(totalHours + "/" + subject.targetHours + " hours");

        // Decimal-safe progress calculation
        int percent = (subject.targetHours > 0) ? (int) ((totalHours / subject.targetHours) * 100) : 0;
        percent = Math.min(percent, 100);
        holder.progressBar.setProgress(percent);
        holder.tvProgressPercentage.setText(percent + "%");

        // Apply Status Chip Styling
        holder.tvStatus.setText(subject.status);
        if ("Completed".equalsIgnoreCase(subject.status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.chip_completed);
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_green_dark));
        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.chip_in_progress);
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_orange_dark));
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), SubjectDetailActivity.class);
            intent.putExtra("subject_id", subject.id);
            intent.putExtra("subject_name", subject.name);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return subjectList.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubjectName, tvTargetHours, tvStatus, tvProgressText, tvProgressPercentage;
        LinearProgressIndicator progressBar;

        ViewHolder(View itemView) {
            super(itemView);
            tvSubjectName = itemView.findViewById(R.id.item_tvSubjectName);
            tvTargetHours = itemView.findViewById(R.id.item_tvTargetHours);
            tvStatus = itemView.findViewById(R.id.item_tvStatus);
            tvProgressText = itemView.findViewById(R.id.item_tvProgressText);
            tvProgressPercentage = itemView.findViewById(R.id.item_tvProgressPercentage);
            progressBar = itemView.findViewById(R.id.item_progressBar);
        }
    }
}