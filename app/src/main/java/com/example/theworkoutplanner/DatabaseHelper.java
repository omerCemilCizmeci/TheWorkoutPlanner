package com.example.theworkoutplanner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite helper that owns two tables: users (for login authentication) and
 * workouts (the main domain entity). All CRUD operations for both go through
 * this class.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "workout_planner.db";
    private static final int DB_VERSION = 1;

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";
    public static final String COL_SECURITY_ANSWER = "security_answer";

    // Workouts table
    public static final String TABLE_WORKOUTS = "workouts";
    public static final String COL_WORKOUT_ID = "workout_id";
    public static final String COL_WORKOUT_NAME = "name";
    public static final String COL_MUSCLE_GROUP = "muscle_group";
    public static final String COL_SETS = "sets";
    public static final String COL_REPS = "reps";
    public static final String COL_DURATION = "duration_minutes";
    public static final String COL_NOTES = "notes";
    public static final String COL_DAY_OF_WEEK = "day_of_week";
    public static final String COL_OWNER_USERNAME = "owner_username";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsers = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT UNIQUE NOT NULL, "
                + COL_PASSWORD + " TEXT NOT NULL, "
                + COL_SECURITY_ANSWER + " TEXT NOT NULL"
                + ")";
        db.execSQL(createUsers);

        String createWorkouts = "CREATE TABLE " + TABLE_WORKOUTS + " ("
                + COL_WORKOUT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_WORKOUT_NAME + " TEXT NOT NULL, "
                + COL_MUSCLE_GROUP + " TEXT, "
                + COL_SETS + " INTEGER, "
                + COL_REPS + " INTEGER, "
                + COL_DURATION + " INTEGER, "
                + COL_NOTES + " TEXT, "
                + COL_DAY_OF_WEEK + " TEXT, "
                + COL_OWNER_USERNAME + " TEXT NOT NULL"
                + ")";
        db.execSQL(createWorkouts);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORKOUTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // -------------------- USER OPERATIONS --------------------

    /**
     * Register a new user. Returns the row id, or -1 if the username is taken.
     */
    public long registerUser(String username, String password, String securityAnswer) {
        if (username == null || username.trim().isEmpty()) return -1;
        if (userExists(username)) return -1;

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username.trim());
        values.put(COL_PASSWORD, password);
        values.put(COL_SECURITY_ANSWER, securityAnswer);
        long id = db.insert(TABLE_USERS, null, values);
        db.close();
        return id;
    }

    public boolean userExists(String username) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USERNAME + "=?", new String[]{username.trim()},
                null, null, null);
        boolean exists = c.moveToFirst();
        c.close();
        db.close();
        return exists;
    }

    /**
     * Validate login credentials. Username, password and security answer must
     * all match the stored record.
     */
    public boolean authenticate(String username, String password, String securityAnswer) {
        if (username == null || password == null || securityAnswer == null) return false;
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_USERS,
                new String[]{COL_USER_ID},
                COL_USERNAME + "=? AND " + COL_PASSWORD + "=? AND " + COL_SECURITY_ANSWER + "=?",
                new String[]{username.trim(), password, securityAnswer.trim()},
                null, null, null);
        boolean ok = c.moveToFirst();
        c.close();
        db.close();
        return ok;
    }

    // -------------------- WORKOUT CRUD --------------------

    /** Create. Returns the new row id. */
    public long addWorkout(Workout w) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_WORKOUT_NAME, w.getName());
        values.put(COL_MUSCLE_GROUP, w.getMuscleGroup());
        values.put(COL_SETS, w.getSets());
        values.put(COL_REPS, w.getReps());
        values.put(COL_DURATION, w.getDurationMinutes());
        values.put(COL_NOTES, w.getNotes());
        values.put(COL_DAY_OF_WEEK, w.getDayOfWeek());
        values.put(COL_OWNER_USERNAME, w.getUsername());
        long id = db.insert(TABLE_WORKOUTS, null, values);
        db.close();
        return id;
    }

    /** Read all workouts for a user. */
    public List<Workout> getWorkoutsForUser(String username) {
        List<Workout> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_WORKOUTS, null,
                COL_OWNER_USERNAME + "=?", new String[]{username},
                null, null, COL_WORKOUT_ID + " DESC");
        while (c.moveToNext()) {
            list.add(cursorToWorkout(c));
        }
        c.close();
        db.close();
        return list;
    }

    /** Read a single workout by id. */
    public Workout getWorkout(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_WORKOUTS, null,
                COL_WORKOUT_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        Workout w = null;
        if (c.moveToFirst()) {
            w = cursorToWorkout(c);
        }
        c.close();
        db.close();
        return w;
    }

    /** Update an existing workout. Returns rows affected. */
    public int updateWorkout(Workout w) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_WORKOUT_NAME, w.getName());
        values.put(COL_MUSCLE_GROUP, w.getMuscleGroup());
        values.put(COL_SETS, w.getSets());
        values.put(COL_REPS, w.getReps());
        values.put(COL_DURATION, w.getDurationMinutes());
        values.put(COL_NOTES, w.getNotes());
        values.put(COL_DAY_OF_WEEK, w.getDayOfWeek());
        int rows = db.update(TABLE_WORKOUTS, values,
                COL_WORKOUT_ID + "=?", new String[]{String.valueOf(w.getId())});
        db.close();
        return rows;
    }

    /** Delete a workout. Returns rows deleted. */
    public int deleteWorkout(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_WORKOUTS,
                COL_WORKOUT_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    private Workout cursorToWorkout(Cursor c) {
        Workout w = new Workout();
        w.setId(c.getLong(c.getColumnIndexOrThrow(COL_WORKOUT_ID)));
        w.setName(c.getString(c.getColumnIndexOrThrow(COL_WORKOUT_NAME)));
        w.setMuscleGroup(c.getString(c.getColumnIndexOrThrow(COL_MUSCLE_GROUP)));
        w.setSets(c.getInt(c.getColumnIndexOrThrow(COL_SETS)));
        w.setReps(c.getInt(c.getColumnIndexOrThrow(COL_REPS)));
        w.setDurationMinutes(c.getInt(c.getColumnIndexOrThrow(COL_DURATION)));
        w.setNotes(c.getString(c.getColumnIndexOrThrow(COL_NOTES)));
        w.setDayOfWeek(c.getString(c.getColumnIndexOrThrow(COL_DAY_OF_WEEK)));
        w.setUsername(c.getString(c.getColumnIndexOrThrow(COL_OWNER_USERNAME)));
        return w;
    }
}
