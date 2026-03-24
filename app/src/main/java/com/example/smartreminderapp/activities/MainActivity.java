package com.example.smartreminderapp.activities;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.example.smartreminderapp.R;
import com.example.smartreminderapp.database.DBHelper;
import com.example.smartreminderapp.model.ReminderModel;
import com.example.smartreminderapp.worker.ReminderWorker;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * MainActivity updated for Roll No: 52.
 * Orange and Yellow UI with Category field.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity_52";

    private EditText etTitle, etDescription, etTime;
    private Spinner spinnerCategory;
    private TextView tvLocation;
    private Button btnGetLocation, btnAddReminder, btnViewReminders;

    private DBHelper dbHelper;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_CODE = 1000;
    private static final int NOTIFICATION_PERMISSION_CODE = 1001;

    private SQLiteDatabase inspectionDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        inspectionDatabase = dbHelper.getWritableDatabase();

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etTime = findViewById(R.id.etTime);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        tvLocation = findViewById(R.id.tvLocation);
        btnGetLocation = findViewById(R.id.btnGetLocation);
        btnAddReminder = findViewById(R.id.btnAddReminder);
        btnViewReminders = findViewById(R.id.btnViewReminders);

        // Setting up the Category Spinner
        String[] categories = {"Work", "Personal", "Urgent", "Others"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        btnGetLocation.setOnClickListener(v -> requestLocationPermission());
        btnAddReminder.setOnClickListener(v -> handleAddReminder());
        btnViewReminders.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewRemindersActivity.class);
            startActivity(intent);
        });

        etTime.setOnClickListener(v -> showTimePickerDialog());

        startBackgroundWorker();
        checkNotificationPermission();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (inspectionDatabase != null && inspectionDatabase.isOpen()) {
            inspectionDatabase.close();
        }
    }

    private void startBackgroundWorker() {
        // Roll 52 % 4 = 0 -> 5 minutes interval
        // We use OneTimeWorkRequest with self-rescheduling for exact timing
        OneTimeWorkRequest reminderRequest = new OneTimeWorkRequest.Builder(ReminderWorker.class)
                .build();

        WorkManager.getInstance(this).enqueueUniqueWork(
                "SmartReminderTask_52",
                ExistingWorkPolicy.KEEP, 
                reminderRequest
        );
        Log.d(TAG, "WorkManager cycle started (5-minute self-rescheduling for Roll 52).");
    }

    private void showTimePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minuteSet) -> {
                    String am_pm = (hourOfDay < 12) ? "am" : "pm";
                    int hr = (hourOfDay == 0 || hourOfDay == 12) ? 12 : hourOfDay % 12;
                    String timeString = String.format(Locale.getDefault(), "%02d:%02d %s", hr, minuteSet, am_pm);
                    etTime.setText(timeString);
                }, hour, minute, false);

        timePickerDialog.show();
    }

    private void handleAddReminder() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String location = tvLocation.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (title.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Title and Time are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        ReminderModel newReminder = new ReminderModel();
        newReminder.setTitle(title);
        newReminder.setDescription(description.isEmpty() ? "No Description" : description);
        newReminder.setTime(time);
        newReminder.setLocation(location);
        newReminder.setCategory(category); 

        long id = dbHelper.insertReminder(newReminder);
        if (id != -1) {
            Toast.makeText(this, "Reminder Saved Successfully!", Toast.LENGTH_SHORT).show();
            clearForm();
        }
    }

    private void clearForm() {
        etTitle.setText("");
        etDescription.setText("");
        etTime.setText("");
        tvLocation.setText("Latitude: -, Longitude: -");
        spinnerCategory.setSelection(0);
    }

    private void requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_CODE);
        } else {
            fetchLocation();
        }
    }

    private void fetchLocation() {
        tvLocation.setText("Fetching location...");
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                tvLocation.setText(String.format(Locale.getDefault(), "Lat: %.4f, Lng: %.4f", location.getLatitude(), location.getLongitude()));
            } else {
                tvLocation.setText("Location not found");
            }
        });
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_CODE);
            }
        }
    }
}
