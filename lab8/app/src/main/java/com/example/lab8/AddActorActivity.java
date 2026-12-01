package com.example.lab8;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.time.LocalDate;

public class AddActorActivity extends AppCompatActivity {

    public static final String EXTRA_ACTOR = "actor";
    public static final String EXTRA_POSITION = "position";

    private EditText etName, etCitizenship;
    private DatePicker dpBirth;
    private CheckBox cbFamous;
    private Button btnSave;
    private int position = -1;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_actor);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) ->
        {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right,
                    systemBars.bottom);
            return insets;
        });

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etName = findViewById(R.id.etActorName);
        etCitizenship = findViewById(R.id.etCitizenship);
        dpBirth = findViewById(R.id.dpBirth);
        cbFamous = findViewById(R.id.cbFamousForm);
        btnSave = findViewById(R.id.btnSaveActor);

        dpBirth.setMaxDate(System.currentTimeMillis());
        dpBirth.updateDate(1990, 0, 1);

        Intent intent = getIntent();
        Actor existing = IntentCompat.getSerializableExtra(intent, EXTRA_ACTOR,
                Actor.class);
        if (existing != null) {
            position = intent.getIntExtra(EXTRA_POSITION, -1);
            fillForm(existing);
            setTitle(R.string.edit_actor_title);
            btnSave.setText(R.string.btn_update_actor);
        } else {
            setTitle(R.string.add_actor_title);
        }

        btnSave.setOnClickListener(v -> saveActor());
    }

    private void fillForm(Actor actor) {
        etName.setText(actor.getName());
        etCitizenship.setText(actor.getCitizenship());
        LocalDate d = actor.getDateOfBirth();
        dpBirth.updateDate(d.getYear(), d.getMonthValue() - 1, d.getDayOfMonth());
        cbFamous.setChecked(actor.isHollywoodFamous());
    }

    private void saveActor() {
        String name = etName.getText().toString().trim();
        String citizenship = etCitizenship.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError(getString(R.string.err_actor_name));
            etName.requestFocus();
            return;
        }
        if (citizenship.isEmpty()) {
            etCitizenship.setError(getString(R.string.err_citizenship));
            etCitizenship.requestFocus();
            return;
        }

        LocalDate birthDate = LocalDate.of(
                dpBirth.getYear(), dpBirth.getMonth() + 1, dpBirth.getDayOfMonth());


        String imageUrl = "https://picsum.photos/seed/" + Uri.encode(name) + "/200/300";
        Actor actor = new Actor(name, citizenship, birthDate, imageUrl, cbFamous.isChecked());

        Intent data = new Intent();
        data.putExtra(EXTRA_ACTOR, actor);
        if (position != -1) {
            data.putExtra(EXTRA_POSITION, position);
        }
        setResult(RESULT_OK, data);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}