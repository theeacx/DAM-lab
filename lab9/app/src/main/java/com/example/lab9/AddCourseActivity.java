package com.example.lab9;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab9.datamodel.Course;

public class AddCourseActivity extends AppCompatActivity {

    public static final String EXTRA_COURSE = "course";

    private EditText etTitle;
    private EditText etTeacher;
    private EditText etCredits;
    private RadioGroup rgSemester;
    private CheckBox cbOptional;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_course);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etTitle = findViewById(R.id.etTitle);
        etTeacher = findViewById(R.id.etTeacher);
        etCredits = findViewById(R.id.etCredits);
        rgSemester = findViewById(R.id.rgSemester);
        cbOptional = findViewById(R.id.cbOptional);

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void save() {
        String title = etTitle.getText().toString().trim();
        String teacher = etTeacher.getText().toString().trim();
        if (title.isEmpty()) {
            etTitle.setError(getString(R.string.err_required));
            return;
        }
        if (teacher.isEmpty()) {
            etTeacher.setError(getString(R.string.err_required));
            return;
        }
        int credits;
        try {
            credits = Integer.parseInt(etCredits.getText().toString().trim());
        } catch (NumberFormatException e) {
            etCredits.setError(getString(R.string.err_number));
            return;
        }
        if (credits < 1 || credits > 10) {
            etCredits.setError(getString(R.string.err_credits));
            return;
        }

        int semester = rgSemester.getCheckedRadioButtonId() == R.id.rbSemester2 ? 2 : 1;
        Course course = new Course(title, teacher, credits, semester, cbOptional.isChecked());
        Intent result = new Intent();
        result.putExtra(EXTRA_COURSE, course);
        setResult(RESULT_OK, result);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
