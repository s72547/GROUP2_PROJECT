package com.example.studentrevisiontracker;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.util.ArrayList;

public class SubjectDetailActivity extends AppCompatActivity implements StudySessionAdapter.OnSessionStatusChangedListener {

    private TextView tvSubjectName, tvProgress, tvStatus, tvProgressPercentage, tvSessionCount;
    private Button btnAddSession, btnMarkCompleted;
    private RecyclerView recyclerSession;
    private LinearProgressIndicator progressBar;

    private int subjectId;
    private int targetHours = 0;
    private DatabaseHelper dbHelper;
    private ArrayList<StudySession> sessionList;
    private StudySessionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_detail);

        dbHelper = new DatabaseHelper(this);
        initViews();
        loadSubjectData();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tvSubjectName = findViewById(R.id.tvSubjectName);
        tvProgress = findViewById(R.id.tvProgress);
        tvStatus = findViewById(R.id.tvStatus);
        tvProgressPercentage = findViewById(R.id.tvProgressPercentage);
        tvSessionCount = findViewById(R.id.tvSessionCount);
        btnAddSession = findViewById(R.id.btnAddSession);
        btnMarkCompleted = findViewById(R.id.btnMarkCompleted);
        progressBar = findViewById(R.id.progressBar);
        recyclerSession = findViewById(R.id.recyclerSession);

        subjectId = getIntent().getIntExtra("subject_id", -1);
        tvSubjectName.setText(getIntent().getStringExtra("subject_name"));

        sessionList = new ArrayList<>();
        adapter = new StudySessionAdapter(this, sessionList, dbHelper);
        adapter.setOnSessionStatusChangedListener(this);
        recyclerSession.setLayoutManager(new LinearLayoutManager(this));
        recyclerSession.setAdapter(adapter);

        btnAddSession.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddStudySessionActivity.class);
            intent.putExtra("subject_id", subjectId);
            startActivity(intent);
        });

        btnMarkCompleted.setOnClickListener(v -> {
            if (dbHelper.updateSubjectStatus(subjectId, "Completed")) {
                loadSubjectData();
                Toast.makeText(this, "Subject Completed!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadSubjectData() {
        Cursor c = dbHelper.getSubjectById(subjectId);
        if (c != null && c.moveToFirst()) {
            targetHours = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.SUBJECT_TARGET));
            String status = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.SUBJECT_STATUS));
            tvStatus.setText(status);
            btnMarkCompleted.setEnabled(!"Completed".equals(status));
            c.close();
        }
        loadSessions();
    }

    private void loadSessions() {
        Cursor c = dbHelper.getSessionsBySubject(subjectId);
        sessionList.clear();
        double completedDuration = 0;

        if (c != null) {
            while (c.moveToNext()) {
                StudySession s = new StudySession(
                        c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.SESSION_ID)),
                        subjectId,
                        c.getString(c.getColumnIndexOrThrow(DatabaseHelper.SESSION_DATE)),
                        c.getDouble(c.getColumnIndexOrThrow(DatabaseHelper.SESSION_DURATION)),
                        c.getString(c.getColumnIndexOrThrow(DatabaseHelper.SESSION_NOTES)),
                        c.getString(c.getColumnIndexOrThrow(DatabaseHelper.SESSION_STATUS))
                );
                sessionList.add(s);
                if ("Complete".equalsIgnoreCase(s.getStatus())) {
                    completedDuration += s.getDuration();
                }
            }
            c.close();
        }
        adapter.notifyDataSetChanged();
        updateProgressUI(completedDuration);
    }

    private void updateProgressUI(double total) {
        tvSessionCount.setText("(" + sessionList.size() + ")");
        tvProgress.setText(total + "/" + targetHours + "h");

        int percent = (targetHours > 0) ? (int)((total / targetHours) * 100) : 0;
        percent = Math.min(percent, 100);

        progressBar.setProgress(percent);
        tvProgressPercentage.setText(percent + "%");
    }

    @Override
    public void onSessionStatusChanged() { loadSessions(); }

    @Override
    protected void onResume() { super.onResume(); loadSessions(); }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }
}