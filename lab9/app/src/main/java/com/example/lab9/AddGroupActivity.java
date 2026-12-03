package com.example.lab9;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab9.datamodel.StudyGroup;

public class AddGroupActivity extends AppCompatActivity {

    public static final String EXTRA_GROUP = "group";

    private EditText etName;
    private EditText etYear;
    private Spinner spSpecialization;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_group);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etName = findViewById(R.id.etName);
        etYear = findViewById(R.id.etYear);
        spSpecialization = findViewById(R.id.spSpecialization);

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void save() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            etName.setError(getString(R.string.err_required));
            return;
        }
        int year;
        try {
            year = Integer.parseInt(etYear.getText().toString().trim());
        } catch (NumberFormatException e) {
            etYear.setError(getString(R.string.err_number));
            return;
        }
        if (year < 1 || year > 4) {
            etYear.setError(getString(R.string.err_year));
            return;
        }

        StudyGroup group = new StudyGroup(name, year, spSpecialization.getSelectedItem().toString());
        Intent result = new Intent();
        result.putExtra(EXTRA_GROUP, group);
        setResult(RESULT_OK, result);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
