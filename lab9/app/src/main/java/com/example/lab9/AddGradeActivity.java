package com.example.lab9;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;

import com.example.lab9.datamodel.Course;
import com.example.lab9.datamodel.Student;

import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;

public class AddGradeActivity extends AppCompatActivity {

    public static final String EXTRA_STUDENTS = "students";
    public static final String EXTRA_COURSES = "courses";
    public static final String EXTRA_STUDENT_POSITION = "student_position";
    public static final String EXTRA_COURSE_POSITION = "course_position";
    public static final String EXTRA_GRADE = "grade";
    public static final String EXTRA_EXAM_DATE = "exam_date";

    private Spinner spStudent;
    private Spinner spCourse;
    private SeekBar sbGrade;
    private TextView tvGradeValue;
    private DatePicker dpExamDate;
    private ArrayList<Student> students;
    private ArrayList<Course> courses;

    @Override
    @SuppressWarnings("unchecked")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_grade);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        spStudent = findViewById(R.id.spStudent);
        spCourse = findViewById(R.id.spCourse);
        sbGrade = findViewById(R.id.sbGrade);
        tvGradeValue = findViewById(R.id.tvGradeValue);
        dpExamDate = findViewById(R.id.dpExamDate);

        students = IntentCompat.getSerializableExtra(getIntent(), EXTRA_STUDENTS, ArrayList.class);
        courses = IntentCompat.getSerializableExtra(getIntent(), EXTRA_COURSES, ArrayList.class);
        if (students == null || courses == null || students.isEmpty() || courses.isEmpty()) {
            Toast.makeText(this, R.string.err_no_students_courses, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        spStudent.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, students));
        spCourse.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, courses));

        tvGradeValue.setText(String.valueOf(sbGrade.getProgress() + 1));
        sbGrade.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvGradeValue.setText(String.valueOf(progress + 1));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void save() {
        int studentPosition = spStudent.getSelectedItemPosition();
        int coursePosition = spCourse.getSelectedItemPosition();
        if (students.get(studentPosition).hasGrade(courses.get(coursePosition))) {
            Toast.makeText(this, R.string.err_grade_exists, Toast.LENGTH_LONG).show();
            return;
        }

        Date examDate = new GregorianCalendar(dpExamDate.getYear(), dpExamDate.getMonth(),
                dpExamDate.getDayOfMonth()).getTime();
        Intent result = new Intent();
        result.putExtra(EXTRA_STUDENT_POSITION, studentPosition);
        result.putExtra(EXTRA_COURSE_POSITION, coursePosition);
        result.putExtra(EXTRA_GRADE, sbGrade.getProgress() + 1);
        result.putExtra(EXTRA_EXAM_DATE, examDate);
        setResult(RESULT_OK, result);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
