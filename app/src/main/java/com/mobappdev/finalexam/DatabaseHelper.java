package com.mobappdev.finalexam;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Batas maksimum SKS. Ubah angka ini kalau soal meminta x yang lain.
    public static final int MAX_CREDITS = 24;

    private static final String DB_NAME = "enrollment.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE students (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nim TEXT UNIQUE NOT NULL, " +
                "name TEXT NOT NULL, " +
                "password TEXT NOT NULL)");

        db.execSQL("CREATE TABLE subjects (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "code TEXT NOT NULL, " +
                "name TEXT NOT NULL, " +
                "credits INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE enrollments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "student_id INTEGER NOT NULL, " +
                "subject_id INTEGER NOT NULL, " +
                "UNIQUE(student_id, subject_id))");

        // Data mata kuliah awal
        String[][] seed = {
                {"IS101", "Introduction to Information Systems", "3"},
                {"IS102", "Programming Fundamentals", "4"},
                {"IS103", "Database Systems", "4"},
                {"IS104", "Mobile Application Development", "3"},
                {"IS105", "Web Programming", "3"},
                {"IS106", "Data Structures", "4"},
                {"IS107", "Computer Networks", "3"},
                {"IS108", "Systems Analysis and Design", "3"},
                {"IS109", "Probability and Statistics", "3"},
                {"IS110", "Operating Systems", "3"},
                {"IS111", "Human Computer Interaction", "2"},
                {"IS112", "Information Security", "3"}
        };
        for (String[] s : seed) {
            ContentValues v = new ContentValues();
            v.put("code", s[0]);
            v.put("name", s[1]);
            v.put("credits", Integer.parseInt(s[2]));
            db.insert("subjects", null, v);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS enrollments");
        db.execSQL("DROP TABLE IF EXISTS subjects");
        db.execSQL("DROP TABLE IF EXISTS students");
        onCreate(db);
    }

    // ---------- Password hash (SHA-256) ----------
    private String hash(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(text.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return text;
        }
    }

    // ---------- Student ----------
    /** @return true kalau berhasil, false kalau NIM sudah terdaftar */
    public boolean registerStudent(String nim, String name, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("nim", nim);
        v.put("name", name);
        v.put("password", hash(password));
        return db.insert("students", null, v) != -1;
    }

    /** @return id student kalau login benar, -1 kalau salah */
    public int login(String nim, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM students WHERE nim=? AND password=?",
                new String[]{nim, hash(password)});
        int id = -1;
        if (c.moveToFirst()) id = c.getInt(0);
        c.close();
        return id;
    }

    public String getStudentName(int studentId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT name FROM students WHERE id=?",
                new String[]{String.valueOf(studentId)});
        String name = "";
        if (c.moveToFirst()) name = c.getString(0);
        c.close();
        return name;
    }

    // ---------- Subjects ----------
    public List<Subject> getAllSubjects() {
        List<Subject> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, code, name, credits FROM subjects ORDER BY code", null);
        while (c.moveToNext()) {
            list.add(new Subject(c.getInt(0), c.getString(1), c.getString(2), c.getInt(3)));
        }
        c.close();
        return list;
    }

    // ---------- Enrollment ----------
    public List<Integer> getEnrolledSubjectIds(int studentId) {
        List<Integer> ids = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT subject_id FROM enrollments WHERE student_id=?",
                new String[]{String.valueOf(studentId)});
        while (c.moveToNext()) ids.add(c.getInt(0));
        c.close();
        return ids;
    }

    /** Simpan ulang seluruh pilihan mata kuliah milik student. */
    public void saveEnrollment(int studentId, List<Integer> subjectIds) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("enrollments", "student_id=?", new String[]{String.valueOf(studentId)});
            for (int subjectId : subjectIds) {
                ContentValues v = new ContentValues();
                v.put("student_id", studentId);
                v.put("subject_id", subjectId);
                db.insert("enrollments", null, v);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<Subject> getEnrolledSubjects(int studentId) {
        List<Subject> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT s.id, s.code, s.name, s.credits FROM subjects s " +
                        "JOIN enrollments e ON e.subject_id = s.id " +
                        "WHERE e.student_id=? ORDER BY s.code",
                new String[]{String.valueOf(studentId)});
        while (c.moveToNext()) {
            list.add(new Subject(c.getInt(0), c.getString(1), c.getString(2), c.getInt(3)));
        }
        c.close();
        return list;
    }

    public int getTotalCredits(int studentId) {
        int total = 0;
        for (Subject s : getEnrolledSubjects(studentId)) total += s.credits;
        return total;
    }
}
