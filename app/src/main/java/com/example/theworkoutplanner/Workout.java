package com.example.theworkoutplanner;

/**
 * Workout data model.
 * Represents a single workout entry stored in the SQLite database.
 */
public class Workout {

    private long id;
    private String name;
    private String muscleGroup;
    private int sets;
    private int reps;
    private int durationMinutes;
    private String notes;
    private String dayOfWeek;
    private String username; // The user this workout belongs to.

    public Workout() {
    }

    public Workout(long id, String name, String muscleGroup, int sets, int reps,
                   int durationMinutes, String notes, String dayOfWeek, String username) {
        this.id = id;
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.sets = sets;
        this.reps = reps;
        this.durationMinutes = durationMinutes;
        this.notes = notes;
        this.dayOfWeek = dayOfWeek;
        this.username = username;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMuscleGroup() {
        return muscleGroup;
    }

    public void setMuscleGroup(String muscleGroup) {
        this.muscleGroup = muscleGroup;
    }

    public int getSets() {
        return sets;
    }

    public void setSets(int sets) {
        this.sets = sets;
    }

    public int getReps() {
        return reps;
    }

    public void setReps(int reps) {
        this.reps = reps;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
