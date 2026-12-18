package com.example.theworkoutplanner;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Third activity that powers Create / Update / Delete for a workout. When
 * launched without an EXTRA_WORKOUT_ID it acts as the create form; when an
 * id is passed it loads the workout, lets the user edit, and exposes a
 * delete button.
 */
public class AddEditWorkoutActivity extends AppCompatActivity {

    public static final String EXTRA_WORKOUT_ID = "extra_workout_id";
    public static final String EXTRA_USERNAME = "extra_username";

    private DatabaseHelper db;
    private long workoutId = -1;
    private String username;

    private EditText etName, etMuscleGroup, etDayOfWeek, etSets, etReps, etDuration, etNotes;
    private Button btnSave, btnDelete;
    private TextView tvScreenTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_workout);

        db = new DatabaseHelper(this);

        Intent intent = getIntent();
        username = intent.getStringExtra(EXTRA_USERNAME);
        workoutId = intent.getLongExtra(EXTRA_WORKOUT_ID, -1);

        tvScreenTitle = findViewById(R.id.tvScreenTitle);
        etName = findViewById(R.id.etName);
        etMuscleGroup = findViewById(R.id.etMuscleGroup);
        etDayOfWeek = findViewById(R.id.etDayOfWeek);
        etSets = findViewById(R.id.etSets);
        etReps = findViewById(R.id.etReps);
        etDuration = findViewById(R.id.etDuration);
        etNotes = findViewById(R.id.etNotes);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        if (workoutId == -1) {
            tvScreenTitle.setText(R.string.add_workout_title);
            btnDelete.setVisibility(View.GONE);
        } else {
            tvScreenTitle.setText(R.string.edit_workout_title);
            btnDelete.setVisibility(View.VISIBLE);
            loadWorkout();
        }

        btnSave.setOnClickListener(v -> save());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadWorkout() {
        Workout w = db.getWorkout(workoutId);
        if (w == null) {
            // Was deleted somehow - fall back to add mode.
            workoutId = -1;
            btnDelete.setVisibility(View.GONE);
            return;
        }
        etName.setText(w.getName());
        etMuscleGroup.setText(w.getMuscleGroup());
        etDayOfWeek.setText(w.getDayOfWeek());
        etSets.setText(w.getSets() > 0 ? String.valueOf(w.getSets()) : "");
        etReps.setText(w.getReps() > 0 ? String.valueOf(w.getReps()) : "");
        etDuration.setText(w.getDurationMinutes() > 0 ? String.valueOf(w.getDurationMinutes()) : "");
        etNotes.setText(w.getNotes());
    }

    private void save() {
        String name = etName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            etName.setError(getString(R.string.please_fill_all_fields));
            etName.requestFocus();
            return;
        }

        Workout w = new Workout();
        w.setId(workoutId);
        w.setName(name);
        w.setMuscleGroup(etMuscleGroup.getText().toString().trim());
        w.setDayOfWeek(etDayOfWeek.getText().toString().trim());
        w.setSets(parseIntSafe(etSets.getText().toString()));
        w.setReps(parseIntSafe(etReps.getText().toString()));
        w.setDurationMinutes(parseIntSafe(etDuration.getText().toString()));
        w.setNotes(etNotes.getText().toString().trim());
        w.setUsername(username);

        if (workoutId == -1) {
            db.addWorkout(w);
        } else {
            db.updateWorkout(w);
        }
        Toast.makeText(this, R.string.workout_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    db.deleteWorkout(workoutId);
                    Toast.makeText(this, R.string.workout_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private int parseIntSafe(String s) {
        if (TextUtils.isEmpty(s)) return 0;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
