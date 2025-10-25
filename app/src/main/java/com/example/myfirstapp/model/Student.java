package com.example.myfirstapp.model;

public class Student {
    private String name;
    private String studentId;
    private int age;
    private String className;
    private String photoPath; // Thêm đường dẫn ảnh

    public Student(String name, String studentId, int age, String className) {
        this.name = name;
        this.studentId = studentId;
        this.age = age;
        this.className = className;
    }
    // Constructor mới có ảnh
    public Student(String name, String studentId, int age, String className, String photoPath) {
        this.name = name;
        this.studentId = studentId;
        this.age = age;
        this.className = className;
        this.photoPath = photoPath;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }
}
