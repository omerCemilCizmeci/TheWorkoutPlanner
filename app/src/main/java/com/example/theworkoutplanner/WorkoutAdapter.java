package com.example.theworkoutplanner;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for the workout list. Binds {@link Workout} entries to
 * a CardView-based row layout and surfaces a click callback used by the host
 * activity to launch the edit screen.
 */
public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder> {

    public interface OnWorkoutClickListener {
        void onWorkoutClick(Workout workout);
    }

    private final List<Workout> workouts = new ArrayList<>();
    private final OnWorkoutClickListener listener;

    public WorkoutAdapter(OnWorkoutClickListener listener) {
        this.listener = listener;
    }

    public void setWorkouts(List<Workout> newWorkouts) {
        workouts.clear();
        if (newWorkouts != null) {
            workouts.addAll(newWorkouts);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_workout, parent, false);
        return new WorkoutViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        Workout w = workouts.get(position);
        holder.bind(w, listener);
    }

    @Override
    public int getItemCount() {
        return workouts.size();
    }

    static class WorkoutViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvSubtitle;
        private final TextView tvDetails;

        WorkoutViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvWorkoutName);
            tvSubtitle = itemView.findViewById(R.id.tvWorkoutSubtitle);
            tvDetails = itemView.findViewById(R.id.tvWorkoutDetails);
        }

        void bind(final Workout w, final OnWorkoutClickListener listener) {
            tvName.setText(w.getName());

            String subtitle;
            if (!TextUtils.isEmpty(w.getMuscleGroup()) && !TextUtils.isEmpty(w.getDayOfWeek())) {
                subtitle = w.getMuscleGroup() + " · " + w.getDayOfWeek();
            } else if (!TextUtils.isEmpty(w.getMuscleGroup())) {
                subtitle = w.getMuscleGroup();
            } else if (!TextUtils.isEmpty(w.getDayOfWeek())) {
                subtitle = w.getDayOfWeek();
            } else {
                subtitle = "";
            }
            tvSubtitle.setText(subtitle);
            tvSubtitle.setVisibility(TextUtils.isEmpty(subtitle) ? View.GONE : View.VISIBLE);

            StringBuilder details = new StringBuilder();
            if (w.getSets() > 0 && w.getReps() > 0) {
                details.append(w.getSets()).append(" sets × ").append(w.getReps()).append(" reps");
            }
            if (w.getDurationMinutes() > 0) {
                if (details.length() > 0) details.append(" · ");
                details.append(w.getDurationMinutes()).append(" min");
            }
            tvDetails.setText(details.toString());
            tvDetails.setVisibility(details.length() == 0 ? View.GONE : View.VISIBLE);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onWorkoutClick(w);
            });
        }
    }
}
