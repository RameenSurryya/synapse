package com.synapse.domain;

public class Course {

    private int courseId;
    private final String courseCode;
    private final String courseName;

    public Course(String courseCode, String courseName) {
        ValidationException.check(courseCode != null && !courseCode.isBlank(), "Course code is required.");
        ValidationException.check(courseName != null && !courseName.isBlank(), "Course name is required.");
        this.courseCode = courseCode.trim().toUpperCase();
        this.courseName = courseName.trim();
    }

    public Course(int courseId, String courseCode, String courseName) {
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.courseName = courseName;
    }

    // Accepts text like "CS3014 - Software Design and Architecture"
    public static Course parse(String text) {
        ValidationException.check(text != null && text.contains("-"),
                "Enter the course as \"CODE - Name\", e.g. CS3014 - Software Design and Architecture.");
        String[] parts = text.split("-", 2);
        return new Course(parts[0], parts[1]);
    }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }

    @Override
    public String toString() {
        return courseCode + " - " + courseName;
    }
}