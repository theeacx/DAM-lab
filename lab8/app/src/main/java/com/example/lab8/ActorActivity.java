package com.example.lab8;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;

public class ActorActivity extends AppCompatActivity implements ActorAdapter.OnActorListener{

    private final ArrayList<Actor> actors = new ArrayList<>();
    private ActorAdapter adapter;
    private RecyclerView rv;
    private ActivityResultLauncher<Intent> formLauncher;

    private static final String PREFS = "actors_pref";
    private static final String KEY_LAST = "last_actor";
    private static final String TXT_FILE = "added.txt";
    private static final String BIN_FILE = "added.bin";
    private static final String JSON_FILE = "added.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_actor);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setTitle(R.string.actors_title);
        if(getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        actors.add(new Actor("Tom Hanks", "USA", LocalDate.of(1956, 7, 9),

                "https://picsum.photos/seed/tomhanks/600/900", true));

        actors.add(new Actor("Meryl Streep", "USA", LocalDate.of(1949, 6, 22),

                "https://picsum.photos/seed/merylstreep/600/900", true));

        actors.add(new Actor("Brad Pitt", "USA", LocalDate.of(1963, 12, 18),

                "https://picsum.photos/seed/bradpitt/600/900", true));

        actors.add(new Actor("Denzel Washington", "USA", LocalDate.of(1954, 12, 28),

                "https://picsum.photos/seed/denzelwashington/600/900", true));

        actors.add(new Actor("Shah Rukh Khan", "India", LocalDate.of(1965, 11, 2),

                "https://picsum.photos/seed/shahrukhkhan/600/900", false));

        actors.add(new Actor("Amitabh Bachchan", "India", LocalDate.of(1942, 10, 11),

                "https://picsum.photos/seed/amitabhbachchan/600/900", false));

        actors.add(new Actor("Aamir Khan", "India", LocalDate.of(1965, 3, 14),

                "https://picsum.photos/seed/aamirkhan/600/900", false));

        actors.add(new Actor("Deepika Padukone", "India", LocalDate.of(1986, 1, 5),

                "https://picsum.photos/seed/deepikapadukone/600/900", false));

        actors.add(new Actor("Florin Piersic", "Romania", LocalDate.of(1936, 1, 27),

                "https://picsum.photos/seed/florinpiersic/600/900", false));

        actors.add(new Actor("Amza Pellea", "Romania", LocalDate.of(1931, 4, 7),

                "https://picsum.photos/seed/amzapellea/600/900", false));

        actors.add(new Actor("Victor Rebengiuc", "Romania", LocalDate.of(1933, 6, 14),

                "https://picsum.photos/seed/victorrebengiuc/600/900", false));

        actors.add(new Actor("Marcel Iureș", "Romania", LocalDate.of(1951, 8, 2),

                "https://picsum.photos/seed/marceliures/600/900", false));

        loadTextFile();
        loadBinaryFile();
        loadJsonFile();

        rv = findViewById(R.id.rvActors);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter =  new ActorAdapter(actors, this);
        rv.setAdapter(adapter);

        formLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result ->{
            if(result.getResultCode() != RESULT_OK || result.getData() == null) {
                return;
            }

            Intent data = result.getData();
            Actor actor = IntentCompat.getSerializableExtra(data, AddActorActivity.EXTRA_ACTOR, Actor.class);
            int position = data.getIntExtra(AddActorActivity.EXTRA_POSITION,-1);

            if(actor == null) {
                return;
            }

            if(position == -1) {
                actors.add(actor);
                adapter.notifyItemInserted(actors.size()-1);
                rv.scrollToPosition(actors.size()-1);
                Toast.makeText(this, R.string.msg_actor_added, Toast.LENGTH_SHORT).show();
                saveTextFile(actor);
                saveBinaryFile(actor);
                saveJsonFile(actor);
            } else {
                actors.set(position,actor);
                adapter.notifyItemChanged(position);
                Toast.makeText(this, R.string.msg_actor_updated, Toast.LENGTH_SHORT).show();
            }
            saveLastActor(actor.getName());
        });

        findViewById(R.id.fabAddActor).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                formLauncher.launch(new Intent(getApplicationContext(), AddActorActivity.class));
            }
        });
        setupSwipeToDelete();
        Toast.makeText(this, "Last saved actor: "+ loadLastActor(), Toast.LENGTH_LONG).show();
    }

    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                if(position != RecyclerView.NO_POSITION){
                    final Actor removed = actors.remove(position);
                    adapter.notifyItemRemoved(position);

                    Snackbar.make(rv, getString(R.string.actor_deleted, removed.getName()), Snackbar.LENGTH_LONG)
                            .setAnchorView(R.id.fabAddActor)
                            .setAction(R.string.undo, v->{
                                int restoredAt = Math.min(position,actors.size());
                                actors.add(restoredAt, removed);
                                adapter.notifyItemInserted(restoredAt);
                                rv.scrollToPosition(restoredAt);
                            }).show();
                }
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(rv);
    }

    @Override
    public void onActorClick(int position) {
        Intent intent = new Intent(this, AddActorActivity.class);
        intent.putExtra(AddActorActivity.EXTRA_ACTOR, actors.get(position));
        intent.putExtra(AddActorActivity.EXTRA_POSITION, position);
        formLauncher.launch(intent);
    }

    @Override
    public void onFamousChanged(int position, boolean famous) {
        actors.get(position).setHollywoodFamous(famous);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void saveLastActor(String name) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(KEY_LAST, name).apply();
    }

    private String loadLastActor() {
        return getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_LAST, "NOBODY");
    }

    private void saveTextFile(Actor actor) {
        try {
            FileOutputStream out = openFileOutput(TXT_FILE,MODE_APPEND);
            out.write((actor + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void loadTextFile() {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(openFileInput(TXT_FILE), StandardCharsets.UTF_8));
            String line;
            while((line = reader.readLine())!= null) {
                if(!line.isEmpty()) {
                    actors.add(Actor.fromString(line));
                }
            }
        } catch (FileNotFoundException e) {
            Log.e("ActorActivity", "no file yet");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void saveBinaryFile(Actor actor) {
        try {
            DataOutputStream out = new DataOutputStream(openFileOutput(BIN_FILE, MODE_APPEND));
            out.writeUTF(actor.getName());
            out.writeUTF(actor.getCitizenship());
            out.writeLong(actor.getDateOfBirth().toEpochDay());
            out.writeUTF(actor.getImageUrl());
            out.writeBoolean(actor.isHollywoodFamous());
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void loadBinaryFile() {
        try {
            DataInputStream in = new DataInputStream(openFileInput(BIN_FILE));
            while(in.available() >0) {
                String name = in.readUTF();
                String citizenship = in.readUTF();
                LocalDate born = LocalDate.ofEpochDay(in.readLong());
                String url = in.readUTF();
                boolean isFamous = in.readBoolean();
                actors.add(new Actor(name, citizenship,born, url, isFamous));
            }
        } catch (FileNotFoundException e) {
            Log.e("ActorActivity", "bin file not existent yet");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void saveJsonFile(Actor actor) {
        try (FileOutputStream out = openFileOutput(JSON_FILE, MODE_APPEND)) {
            JSONObject obj = new JSONObject();
            obj.put("name", actor.getName());
            obj.put("citizenship", actor.getCitizenship());
            obj.put("dateOfBirth", actor.getDateOfBirth().toString());
            obj.put("imageUrl", actor.getImageUrl());
            obj.put("hollywoodFamous", actor.isHollywoodFamous());
            out.write((obj.toString() + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException | JSONException e) {
            throw new RuntimeException(e);
        }
    }

    private void loadJsonFile() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                openFileInput(JSON_FILE), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                JSONObject obj = new JSONObject(line);
                actors.add(new Actor(
                        obj.getString("name"),
                        obj.getString("citizenship"),
                        LocalDate.parse(obj.getString("dateOfBirth")),
                        obj.getString("imageUrl"),
                        obj.getBoolean("hollywoodFamous")));
            }
        } catch (FileNotFoundException e) {
            Log.e("ActorActivity", "no json file yet");
        } catch (IOException | JSONException e) {
            throw new RuntimeException(e);
        }
    }



}