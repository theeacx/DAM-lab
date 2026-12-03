package com.example.lab9;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab9.datamodel.Course;
import com.example.lab9.datamodel.Enrollment;
import com.example.lab9.datamodel.Student;
import com.example.lab9.datamodel.StudentCard;
import com.example.lab9.datamodel.StudyGroup;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private final ArrayList<StudyGroup> groups = new ArrayList<>();
    private final ArrayList<Course> courses = new ArrayList<>();
    private final ArrayList<Student> students = new ArrayList<>();

    private Spinner spGroupFilter;
    private TextView tvCount;
    private TabLayout tabs;
    private StudentAdapter studentAdapter;
    private ArrayAdapter<String> statsAdapter;
    private int filterPosition = 0;

    private ActivityResultLauncher<Intent> groupLauncher;
    private ActivityResultLauncher<Intent> studentLauncher;
    private ActivityResultLauncher<Intent> courseLauncher;
    private ActivityResultLauncher<Intent> gradeLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fillSampleData();
        registerLaunchers();

        spGroupFilter = findViewById(R.id.spGroupFilter);
        tvCount = findViewById(R.id.tvCount);
        tabs = findViewById(R.id.tabs);

        RecyclerView rvStudents = findViewById(R.id.rvStudents);
        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        studentAdapter = new StudentAdapter(this::confirmDelete);
        rvStudents.setAdapter(studentAdapter);

        ListView lvStats = findViewById(R.id.lvStats);
        statsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        lvStats.setAdapter(statsAdapter);

        spGroupFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterPosition = position;
                loadStudents();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                loadStats();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        findViewById(R.id.btnAddStudent).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddStudentActivity.class);
            intent.putExtra(AddStudentActivity.EXTRA_GROUPS, groups);
            studentLauncher.launch(intent);
        });

        refresh();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add_group) {
            groupLauncher.launch(new Intent(this, AddGroupActivity.class));
            return true;
        }
        if (id == R.id.action_add_course) {
            courseLauncher.launch(new Intent(this, AddCourseActivity.class));
            return true;
        }
        if (id == R.id.action_add_grade) {
            Intent intent = new Intent(this, AddGradeActivity.class);
            intent.putExtra(AddGradeActivity.EXTRA_STUDENTS, students);
            intent.putExtra(AddGradeActivity.EXTRA_COURSES, courses);
            gradeLauncher.launch(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void registerLaunchers() {
        groupLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                return;
            }
            StudyGroup group = IntentCompat.getSerializableExtra(result.getData(), AddGroupActivity.EXTRA_GROUP, StudyGroup.class);
            if (group != null) {
                groups.add(group);
                refresh();
            }
        });

        courseLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                return;
            }
            Course course = IntentCompat.getSerializableExtra(result.getData(), AddCourseActivity.EXTRA_COURSE, Course.class);
            if (course != null) {
                courses.add(course);
                refresh();
            }
        });

        studentLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                return;
            }
            Student student = IntentCompat.getSerializableExtra(result.getData(), AddStudentActivity.EXTRA_STUDENT, Student.class);
            if (student != null) {
                students.add(student);
                refresh();
            }
        });

        gradeLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                return;
            }
            Intent data = result.getData();
            int studentPosition = data.getIntExtra(AddGradeActivity.EXTRA_STUDENT_POSITION, -1);
            int coursePosition = data.getIntExtra(AddGradeActivity.EXTRA_COURSE_POSITION, -1);
            int grade = data.getIntExtra(AddGradeActivity.EXTRA_GRADE, 0);
            Date examDate = IntentCompat.getSerializableExtra(data, AddGradeActivity.EXTRA_EXAM_DATE, Date.class);
            if (studentPosition < 0 || coursePosition < 0 || examDate == null) {
                return;
            }
            students.get(studentPosition).getGrades()
                    .add(new Enrollment(courses.get(coursePosition), grade, examDate));
            refresh();
        });
    }

    private void refresh() {
        loadFilter();
        loadStudents();
        loadStats();
    }

    private void loadFilter() {
        List<String> names = new ArrayList<>();
        names.add(getString(R.string.all_groups));
        for (StudyGroup group : groups) {
            names.add(group.getName());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names);
        spGroupFilter.setAdapter(adapter);
        spGroupFilter.setSelection(Math.min(filterPosition, names.size() - 1));
    }

    private void loadStudents() {
        List<Student> shown = new ArrayList<>();
        for (Student student : students) {
            if (filterPosition == 0 || student.getGroup().equals(groups.get(filterPosition - 1))) {
                shown.add(student);
            }
        }
        Collections.sort(shown, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        studentAdapter.setItems(shown);
        tvCount.setText(getString(R.string.students_count, shown.size()));
    }

    private void loadStats() {
        List<String> lines = new ArrayList<>();
        int tab = tabs.getSelectedTabPosition();
        if (tab == 0) {
            List<StudyGroup> sorted = new ArrayList<>(groups);
            Collections.sort(sorted, (a, b) -> Double.compare(groupAverage(b), groupAverage(a)));
            for (StudyGroup group : sorted) {
                int count = 0;
                for (Student student : students) {
                    if (student.getGroup().equals(group)) {
                        count++;
                    }
                }
                lines.add(getString(R.string.stat_group, group.getName(), count, formatGrade(groupAverage(group))));
            }
        } else if (tab == 1) {
            List<Course> sorted = new ArrayList<>(courses);
            Collections.sort(sorted, (a, b) -> Double.compare(courseAverage(b), courseAverage(a)));
            for (Course course : sorted) {
                lines.add(getString(R.string.stat_course, course.getTitle(), course.getCredits(),
                        courseGradesCount(course), formatGrade(courseAverage(course))));
            }
        } else {
            List<Student> sorted = new ArrayList<>();
            for (Student student : students) {
                if (student.getAverage() != null) {
                    sorted.add(student);
                }
            }
            Collections.sort(sorted, (a, b) -> Double.compare(b.getAverage(), a.getAverage()));
            for (int i = 0; i < Math.min(3, sorted.size()); i++) {
                Student student = sorted.get(i);
                lines.add(getString(R.string.stat_top, i + 1, student.getName(), student.getGroup().getName(),
                        formatGrade(student.getAverage())));
            }
        }
        statsAdapter.clear();
        statsAdapter.addAll(lines);
    }

    private double groupAverage(StudyGroup group) {
        double sum = 0;
        int count = 0;
        for (Student student : students) {
            if (student.getGroup().equals(group)) {
                for (Enrollment enrollment : student.getGrades()) {
                    sum += enrollment.getGrade();
                    count++;
                }
            }
        }
        return count == 0 ? 0 : sum / count;
    }

    private double courseAverage(Course course) {
        double sum = 0;
        int count = 0;
        for (Student student : students) {
            for (Enrollment enrollment : student.getGrades()) {
                if (enrollment.getCourse().equals(course)) {
                    sum += enrollment.getGrade();
                    count++;
                }
            }
        }
        return count == 0 ? 0 : sum / count;
    }

    private int courseGradesCount(Course course) {
        int count = 0;
        for (Student student : students) {
            for (Enrollment enrollment : student.getGrades()) {
                if (enrollment.getCourse().equals(course)) {
                    count++;
                }
            }
        }
        return count;
    }

    private String formatGrade(Double grade) {
        return grade == null || grade == 0 ? "-" : String.format(Locale.getDefault(), "%.2f", grade);
    }

    private void confirmDelete(Student student) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, student.getName()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    students.remove(student);
                    refresh();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void fillSampleData() {
        StudyGroup g1087 = new StudyGroup("1087", 2, "Economic Informatics");
        StudyGroup g1091 = new StudyGroup("1091", 2, "Economic Informatics");
        StudyGroup g1106 = new StudyGroup("1106", 3, "Cybernetics");
        groups.add(g1087);
        groups.add(g1091);
        groups.add(g1106);

        Course mobile = new Course("Mobile Applications", "Prof. Marinescu", 5, 1, false);
        Course databases = new Course("Databases", "Prof. Ionescu", 6, 1, false);
        Course networks = new Course("Computer Networks", "Prof. Radu", 4, 2, false);
        Course statistics = new Course("Statistics", "Prof. Popa", 3, 2, true);
        courses.add(mobile);
        courses.add(databases);
        courses.add(networks);
        courses.add(statistics);

        Student andrei = addStudent("Andrei Popescu", "andrei.popescu@stud.ase.ro", 2004, 3, 14, 800f, true, g1087, "ST-1001", 120.5f);
        Student maria = addStudent("Maria Ionescu", "maria.ionescu@stud.ase.ro", 2004, 11, 2, 500f, true, g1087, "ST-1002", 45f);
        Student alexandru = addStudent("Alexandru Dumitru", "alex.dumitru@stud.ase.ro", 2003, 7, 21, 0f, false, g1087, null, 0f);
        Student elena = addStudent("Elena Stan", "elena.stan@stud.ase.ro", 2004, 1, 30, 650.5f, true, g1091, "ST-2001", 80f);
        Student mihai = addStudent("Mihai Georgescu", "mihai.georgescu@stud.ase.ro", 2004, 5, 9, 0f, false, g1091, "ST-2002", 12.75f);
        Student ioana = addStudent("Ioana Constantin", "ioana.constantin@stud.ase.ro", 2003, 9, 17, 900f, true, g1091, "ST-2003", 200f);
        Student radu = addStudent("Radu Marin", "radu.marin@stud.ase.ro", 2002, 12, 5, 450f, true, g1106, "ST-3001", 33.3f);
        Student diana = addStudent("Diana Toma", "diana.toma@stud.ase.ro", 2002, 4, 25, 0f, false, g1106, "ST-3002", 150f);

        addGrade(andrei, mobile, 10, 2026, 1, 20);
        addGrade(andrei, databases, 9, 2026, 1, 25);
        addGrade(andrei, networks, 8, 2026, 6, 10);
        addGrade(maria, mobile, 9, 2026, 1, 20);
        addGrade(maria, databases, 7, 2026, 1, 25);
        addGrade(alexandru, mobile, 5, 2026, 1, 20);
        addGrade(alexandru, databases, 6, 2026, 1, 25);
        addGrade(elena, mobile, 8, 2026, 1, 20);
        addGrade(elena, databases, 10, 2026, 1, 25);
        addGrade(elena, statistics, 9, 2026, 6, 12);
        addGrade(mihai, databases, 4, 2026, 1, 25);
        addGrade(mihai, networks, 6, 2026, 6, 10);
        addGrade(ioana, mobile, 10, 2026, 1, 20);
        addGrade(ioana, databases, 10, 2026, 1, 25);
        addGrade(ioana, networks, 9, 2026, 6, 10);
        addGrade(radu, databases, 8, 2026, 1, 25);
        addGrade(radu, statistics, 7, 2026, 6, 12);
        addGrade(diana, networks, 9, 2026, 6, 10);
        addGrade(diana, statistics, 10, 2026, 6, 12);
    }

    private Student addStudent(String name, String email, int year, int month, int day, float scholarship,
                               boolean budget, StudyGroup group, String cardNumber, float balance) {
        StudentCard card = cardNumber == null ? null
                : new StudentCard(cardNumber, date(2023, 10, 1), balance);
        Student student = new Student(name, email, date(year, month, day), scholarship, budget, group, card);
        students.add(student);
        return student;
    }

    private void addGrade(Student student, Course course, int grade, int year, int month, int day) {
        student.getGrades().add(new Enrollment(course, grade, date(year, month, day)));
    }

    private Date date(int year, int month, int day) {
        return new GregorianCalendar(year, month - 1, day).getTime();
    }
}
