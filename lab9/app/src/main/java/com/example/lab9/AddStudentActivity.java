package com.example.lab9;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;

import com.example.lab9.datamodel.Student;
import com.example.lab9.datamodel.StudentCard;
import com.example.lab9.datamodel.StudyGroup;

import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;

public class AddStudentActivity extends AppCompatActivity {

    public static final String EXTRA_GROUPS = "groups";
    public static final String EXTRA_STUDENT = "student";

    private EditText etName;
    private EditText etEmail;
    private EditText etScholarship;
    private EditText etCardNumber;
    private EditText etCardBalance;
    private DatePicker dpBirthDate;
    private DatePicker dpCardIssued;
    private Spinner spGroup;
    private CheckBox cbBudget;

    @Override
    @SuppressWarnings("unchecked")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        dpBirthDate = findViewById(R.id.dpBirthDate);
        etScholarship = findViewById(R.id.etScholarship);
        etCardNumber = findViewById(R.id.etCardNumber);
        dpCardIssued = findViewById(R.id.dpCardIssued);
        etCardBalance = findViewById(R.id.etCardBalance);
        spGroup = findViewById(R.id.spGroup);
        cbBudget = findViewById(R.id.cbBudget);

        dpBirthDate.updateDate(2004, 0, 1);

        ArrayList<StudyGroup> groups = IntentCompat.getSerializableExtra(getIntent(), EXTRA_GROUPS, ArrayList.class);
        if (groups == null || groups.isEmpty()) {
            Toast.makeText(this, R.string.err_no_groups, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        ArrayAdapter<StudyGroup> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, groups);
        spGroup.setAdapter(adapter);

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void save() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        if (name.isEmpty()) {
            etName.setError(getString(R.string.err_required));
            return;
        }
        if (!email.contains("@")) {
            etEmail.setError(getString(R.string.err_email));
            return;
        }
        float scholarship;
        try {
            scholarship = Float.parseFloat(etScholarship.getText().toString().trim());
        } catch (NumberFormatException e) {
            etScholarship.setError(getString(R.string.err_number));
            return;
        }

        StudentCard card = null;
        String cardNumber = etCardNumber.getText().toString().trim();
        if (!cardNumber.isEmpty()) {
            float balance;
            try {
                balance = Float.parseFloat(etCardBalance.getText().toString().trim());
            } catch (NumberFormatException e) {
                etCardBalance.setError(getString(R.string.err_number));
                return;
            }
            card = new StudentCard(cardNumber, getDate(dpCardIssued), balance);
        }

        StudyGroup group = (StudyGroup) spGroup.getSelectedItem();
        Student student = new Student(name, email, getDate(dpBirthDate), scholarship, cbBudget.isChecked(), group, card);

        Intent result = new Intent();
        result.putExtra(EXTRA_STUDENT, student);
        setResult(RESULT_OK, result);
        finish();
    }

    private Date getDate(DatePicker picker) {
        return new GregorianCalendar(picker.getYear(), picker.getMonth(), picker.getDayOfMonth()).getTime();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
