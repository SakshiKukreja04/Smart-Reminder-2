package com.example.smartreminderapp.worker;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.smartreminderapp.database.DBHelper;
import com.example.smartreminderapp.model.ReminderModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Worker class updated for Roll No: 52.
 * Implements self-rescheduling every 5 minutes.
 */
public class ReminderWorker extends Worker {

    private static final String TAG = "ReminderWorker_52";
    private static final String CHANNEL_ID = "REMINDER_CHANNEL_52";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "Worker execution started at: " + new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date()));

        checkAndNotifyReminders();

        // Schedule next run in 5 minutes (Roll 52 % 4 = 0)
        scheduleNextRun();

        return Result.success();
    }

    private void checkAndNotifyReminders() {
        DBHelper dbHelper = new DBHelper(getApplicationContext());
        List<ReminderModel> reminders = dbHelper.getAllReminders();

        long currentTimeMillis = System.currentTimeMillis();
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());

        for (ReminderModel reminder : reminders) {
            try {
                Date reminderDate = sdf.parse(reminder.getTime());
                if (reminderDate != null) {
                    Calendar reminderCal = Calendar.getInstance();
                    Calendar tempCal = Calendar.getInstance();
                    tempCal.setTime(reminderDate);

                    reminderCal.set(Calendar.HOUR_OF_DAY, tempCal.get(Calendar.HOUR_OF_DAY));
                    reminderCal.set(Calendar.MINUTE, tempCal.get(Calendar.MINUTE));
                    reminderCal.set(Calendar.SECOND, 0);

                    long reminderTimeMillis = reminderCal.getTimeInMillis();

                    // Tolerance: Check if it's within the last 5 minutes (since we run every 5 mins)
                    long diff = currentTimeMillis - reminderTimeMillis;
                    if (diff >= 0 && diff <= 5 * 60 * 1000) { 
                        // Notification message for Roll 52 (Last digit 2)
                        sendNotification(reminder.getTitle(), "Reminder: Check your scheduled task");
                        Log.d(TAG, "Notification sent for: " + reminder.getTitle());
                    }
                }
            } catch (ParseException e) {
                Log.e(TAG, "Parse Error: " + e.getMessage());
            }
        }
    }

    private void scheduleNextRun() {
        OneTimeWorkRequest nextRequest = new OneTimeWorkRequest.Builder(ReminderWorker.class)
                .setInitialDelay(5, TimeUnit.MINUTES)
                .build();

        WorkManager.getInstance(getApplicationContext()).enqueueUniqueWork(
                "SmartReminderTask_52",
                ExistingWorkPolicy.REPLACE, 
                nextRequest
        );
        Log.d(TAG, "Next run scheduled in 5 minutes.");
    }

    private void sendNotification(String title, String message) {
        NotificationManager nm = (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Reminders 52", NotificationManager.IMPORTANCE_HIGH);
            nm.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        nm.notify((int) System.currentTimeMillis(), builder.build());
    }
}
