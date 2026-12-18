package com.example.theworkoutplanner;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Main screen. Hosts a RecyclerView of the logged-in user's workouts plus a
 * FAB that opens {@link AddEditWorkoutActivity} for create. Tapping a row
 * opens the same activity in edit mode.
 */
public class MainActivity extends AppCompatActivity implements WorkoutAdapter.OnWorkoutClickListener {

    private DatabaseHelper db;
    private WorkoutAdapter adapter;
    private RecyclerView rvWorkouts;
    private TextView tvEmpty;
    private TextView tvLoggedInAs;
    private String currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        currentUser = prefs.getString(LoginActivity.PREF_LOGGED_IN_USER, null);
        if (currentUser == null) {
            // Defensive guard - shouldn't happen because LoginActivity is the launcher.
            finish();
            return;
        }

        tvLoggedInAs = findViewById(R.id.tvLoggedInAs);
        tvLoggedInAs.setText(getString(R.string.logged_in_as_template, currentUser));

        rvWorkouts = findViewById(R.id.rvWorkouts);
        tvEmpty = findViewById(R.id.tvEmpty);

        adapter = new WorkoutAdapter(this);
        rvWorkouts.setLayoutManager(new LinearLayoutManager(this));
        rvWorkouts.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditWorkoutActivity.class);
            intent.putExtra(AddEditWorkoutActivity.EXTRA_USERNAME, currentUser);
            startActivity(intent);
        });

        ImageButton btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> logout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        List<Workout> list = db.getWorkoutsForUser(currentUser);
        adapter.setWorkouts(list);
        if (list.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvWorkouts.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvWorkouts.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onWorkoutClick(Workout workout) {
        Intent intent = new Intent(MainActivity.this, AddEditWorkoutActivity.class);
        intent.putExtra(AddEditWorkoutActivity.EXTRA_USERNAME, currentUser);
        intent.putExtra(AddEditWorkoutActivity.EXTRA_WORKOUT_ID, workout.getId());
        startActivity(intent);
    }

    private void logout() {
        getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE)
                .edit()
                .remove(LoginActivity.PREF_LOGGED_IN_USER)
                .apply();
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
