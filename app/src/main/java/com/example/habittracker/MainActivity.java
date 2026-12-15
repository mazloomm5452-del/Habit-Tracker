
package com.example.habittracker;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import android.view.ViewGroup;
import android.view.Gravity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {

    private LinearLayout habitContainer;
    private TextView summaryText;

    private ArrayList<String> habits;
    private Set<String> completedHabits;

    private android.content.SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        habitContainer = findViewById(R.id.habitContainer);
        summaryText = findViewById(R.id.summaryText);

        Button addButton = findViewById(R.id.addButton);

        preferences = getSharedPreferences(
                "HabitData", MODE_PRIVATE
        );

        habits = new ArrayList<>(
                preferences.getStringSet(
                        "habits", new HashSet<>()
                )
        );

        completedHabits = new HashSet<>(
                preferences.getStringSet(
                        getTodayKey(), new HashSet<>()
                )
        );

        addButton.setOnClickListener(v -> showAddDialog());

        showHabits();
    }

    private String getTodayKey() {
        return new SimpleDateFormat(
                "yyyyMMdd", Locale.getDefault()
        ).format(new Date());
    }

    private void showAddDialog() {

        EditText input = new EditText(this);
        input.setHint("مثلاً: مطالعه روزانه");

        new AlertDialog.Builder(this)
                .setTitle("افزودن عادت جدید")
                .setView(input)
                .setPositiveButton("ثبت", (dialog, which) -> {

                    String name = input.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(
                                this,
                                "نام عادت را وارد کنید",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    if (habits.contains(name)) {
                        Toast.makeText(
                                this,
                                "این عادت قبلاً ثبت شده است",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    habits.add(name);
                    saveHabits();
                    showHabits();

                })
                .setNegativeButton("انصراف", null)
                .show();
    }

    private void showHabits() {

        habitContainer.removeAllViews();

        for (String habit : habits) {

            CheckBox checkBox = new CheckBox(this);

            checkBox.setText(habit);
            checkBox.setTextSize(17);
            checkBox.setPadding(12, 12, 12, 12);
            checkBox.setGravity(Gravity.CENTER_VERTICAL);

            checkBox.setChecked(
                    completedHabits.contains(habit)
            );

            checkBox.setOnCheckedChangeListener(
                    (buttonView, isChecked) -> {

                        if (isChecked) {
                            completedHabits.add(habit);
                        } else {
                            completedHabits.remove(habit);
                        }

                        saveCompletedHabits();
                        updateSummary();
                    }
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            params.bottomMargin = 10;

            checkBox.setBackgroundColor(0xFFFFFFFF);

            habitContainer.addView(checkBox, params);
        }

        updateSummary();
    }

    private void updateSummary() {

        summaryText.setText(
                "امروز " + completedHabits.size()
                + " عادت از " + habits.size()
                + " عادت انجام شده است"
        );
    }

    private void saveHabits() {

        preferences.edit()
                .putStringSet(
                        "habits",
                        new HashSet<>(habits)
                )
                .apply();
    }

    private void saveCompletedHabits() {

        preferences.edit()
                .putStringSet(
                        getTodayKey(),
                        new HashSet<>(completedHabits)
                )
                .apply();
    }
}
