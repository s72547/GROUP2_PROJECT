package com.example.studentrevisiontracker;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class StudySessionAdapter extends RecyclerView.Adapter<StudySessionAdapter.SessionViewHolder> {

    private Context context;
    private ArrayList<StudySession> sessionList;
    private DatabaseHelper dbHelper;
    private OnSessionStatusChangedListener listener;

    public interface OnSessionStatusChangedListener { void onSessionStatusChanged(); }

    public void setOnSessionStatusChangedListener(OnSessionStatusChangedListener listener) {
        this.listener = listener;
    }

    public StudySessionAdapter(Context context, ArrayList<StudySession> sessionList, DatabaseHelper dbHelper) {
        this.context = context;
        this.sessionList = sessionList;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_session, parent, false);
        return new SessionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        StudySession session = sessionList.get(position);

        holder.tvDate.setText(session.getDate());
        holder.tvDuration.setText(session.getDuration() + "h");
        holder.tvNotes.setText(session.getNotes());
        holder.tvNotes.setVisibility(session.getNotes().isEmpty() ? View.GONE : View.VISIBLE);


        holder.tvStatus.setText(session.getStatus());
        if ("Complete".equalsIgnoreCase(session.getStatus())) {
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
            holder.btnMarkComplete.setVisibility(View.GONE);
        } else {
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_orange_dark));
            holder.btnMarkComplete.setVisibility(View.VISIBLE);
            holder.btnMarkComplete.setOnClickListener(v -> {
                if (dbHelper.updateSessionStatus(session.getId(), "Complete")) {
                    session.setStatus("Complete");
                    notifyItemChanged(position);
                    if (listener != null) listener.onSessionStatusChanged();
                }
            });
        }
    }

    @Override
    public int getItemCount() { return sessionList.size(); }

    static class SessionViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvDuration, tvNotes, tvStatus;
        Button btnMarkComplete;

        public SessionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvSessionDate);
            tvDuration = itemView.findViewById(R.id.tvSessionDuration);
            tvNotes = itemView.findViewById(R.id.tvSessionNotes);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnMarkComplete = itemView.findViewById(R.id.btnMarkComplete);
        }
    }
}