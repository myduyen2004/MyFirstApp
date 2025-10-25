package com.example.myfirstapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.myfirstapp.model.Student;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    // Thông tin database
    private static final String DATABASE_NAME = "StudentDB";
    private static final int DATABASE_VERSION = 2;

    // Tên bảng và các cột
    private static final String TABLE_STUDENTS = "students";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_STUDENT_ID = "student_id";
    private static final String COLUMN_AGE = "age";
    private static final String COLUMN_CLASS = "class_name";
    // Thêm cột photo
    private static final String COLUMN_PHOTO = "photo_path";


    // Cập nhật câu lệnh tạo bảng
    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_STUDENTS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_STUDENT_ID + " TEXT UNIQUE NOT NULL, " +
                    COLUMN_AGE + " INTEGER, " +
                    COLUMN_CLASS + " TEXT, " +
                    COLUMN_PHOTO + " TEXT)"; // Thêm cột photo

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tạo bảng khi database được tạo lần đầu
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Xóa bảng cũ và tạo lại khi upgrade
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        onCreate(db);
    }
    // ========== CRUD OPERATIONS ==========

    // Cập nhật method addStudent
    public long addStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, student.getName());
        values.put(COLUMN_STUDENT_ID, student.getStudentId());
        values.put(COLUMN_AGE, student.getAge());
        values.put(COLUMN_CLASS, student.getClassName());
        values.put(COLUMN_PHOTO, student.getPhotoPath()); // Thêm ảnh

        long result = db.insert(TABLE_STUDENTS, null, values);
        db.close();
        return result;
    }

    // Cập nhật method getAllStudents
    public List<Student> getAllStudents() {
        List<Student> studentList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_STUDENTS;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                String studentId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STUDENT_ID));
                int age = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AGE));
                String className = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CLASS));
                String photoPath = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHOTO));

                Student student = new Student(name, studentId, age, className, photoPath);
                studentList.add(student);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return studentList;
    }

    // Cập nhật method updateStudent
    public int updateStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, student.getName());
        values.put(COLUMN_AGE, student.getAge());
        values.put(COLUMN_CLASS, student.getClassName());
        values.put(COLUMN_PHOTO, student.getPhotoPath()); // Cập nhật ảnh

        int result = db.update(TABLE_STUDENTS, values,
                COLUMN_STUDENT_ID + "=?",
                new String[]{student.getStudentId()});
        db.close();
        return result;
    }
    // DELETE - Xóa sinh viên
    public int deleteStudent(String studentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_STUDENTS,
                COLUMN_STUDENT_ID + "=?",
                new String[]{studentId});
        db.close();
        return result; // Số dòng bị xóa
    }

    // DELETE - Xóa tất cả sinh viên
    public void deleteAllStudents() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_STUDENTS);
        db.close();
    }

    // Đếm số lượng sinh viên
    public int getStudentCount() {
        String countQuery = "SELECT * FROM " + TABLE_STUDENTS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    // Kiểm tra sinh viên đã tồn tại chưa
    public boolean isStudentExists(String studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS,
                new String[]{COLUMN_ID},
                COLUMN_STUDENT_ID + "=?",
                new String[]{studentId},
                null, null, null);

        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        db.close();
        return exists;
    }
}
