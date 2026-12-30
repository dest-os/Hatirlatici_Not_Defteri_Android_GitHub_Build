package com.example.hatirlaticinotdefteri;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private EditText titleInput, noteInput;
    private TextView dateText, timeText;
    private long reminderAt = 0;
    private int selectedId = 1;
    private LinearLayout notesContainer;
    private SharedPreferences prefs;
    private String selectedDate = "", selectedTime = "";

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("notes", MODE_PRIVATE);
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);

        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(24, 24, 24, 24);
        page.setBackgroundColor(0xFFF1F5F9);
        scroll.addView(page);
        setContentView(scroll);

        TextView header = new TextView(this);
        header.setText("HATIRLATICI NOT DEFTERİ");
        header.setTextSize(23); header.setTextColor(0xFF123B68); header.setGravity(Gravity.CENTER);
        header.setPadding(0, 10, 0, 22);
        page.addView(header);

        titleInput = new EditText(this); titleInput.setHint("Konu başlığı"); page.addView(titleInput);
        noteInput = new EditText(this); noteInput.setHint("Notunu buraya yaz..."); noteInput.setMinLines(4);
        noteInput.setGravity(Gravity.TOP); page.addView(noteInput);

        dateText = new TextView(this); dateText.setText("Hatırlatma tarihi: seçilmedi"); dateText.setPadding(8, 18, 8, 8); page.addView(dateText);
        Button dateButton = new Button(this); dateButton.setText("Tarih seç (gün / ay / yıl)");
        dateButton.setOnClickListener(v -> chooseDate()); page.addView(dateButton);

        timeText = new TextView(this); timeText.setText("Hatırlatma saati: seçilmedi"); timeText.setPadding(8, 8, 8, 8); page.addView(timeText);
        Button timeButton = new Button(this); timeButton.setText("Saat seç"); timeButton.setOnClickListener(v -> chooseTime()); page.addView(timeButton);

        Button save = new Button(this); save.setText("NOTU KAYDET VE ALARMI KUR");
        save.setOnClickListener(v -> saveNote()); page.addView(save);

        TextView listHeader = new TextView(this); listHeader.setText("KAYITLI NOTLAR"); listHeader.setTextSize(19);
        listHeader.setTextColor(0xFF123B68); listHeader.setPadding(0, 24, 0, 8); page.addView(listHeader);
        notesContainer = new LinearLayout(this); notesContainer.setOrientation(LinearLayout.VERTICAL); page.addView(notesContainer);
        renderNotes();
    }

    private void chooseDate() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            selectedDate = String.format(Locale.getDefault(), "%02d.%02d.%04d", day, month + 1, year);
            dateText.setText("Hatırlatma tarihi: " + selectedDate);
            updateReminderTime();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }
    private void chooseTime() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (view, hour, minute) -> {
            selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
            timeText.setText("Hatırlatma saati: " + selectedTime);
            updateReminderTime();
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }
    private void updateReminderTime() {
        try {
            if (!selectedDate.isEmpty() && !selectedTime.isEmpty()) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
                Date d = sdf.parse(selectedDate + " " + selectedTime);
                reminderAt = d.getTime();
            }
        } catch (Exception ignored) { reminderAt = 0; }
    }
    private void saveNote() {
        String title = titleInput.getText().toString().trim();
        String note = noteInput.getText().toString().trim();
        if (title.isEmpty() && note.isEmpty()) { Toast.makeText(this, "Önce bir not yazın.", Toast.LENGTH_SHORT).show(); return; }
        int id = prefs.getInt("nextId", 1);
        String record = title + "\n" + note + "\n" + (selectedDate.isEmpty() ? "Tarih yok" : selectedDate) + " " + (selectedTime.isEmpty() ? "" : selectedTime);
        prefs.edit().putString("note_" + id, record).putInt("nextId", id + 1).apply();
        if (reminderAt > System.currentTimeMillis()) {
            Intent intent = new Intent(this, ReminderReceiver.class);
            intent.putExtra("title", title.isEmpty() ? "Not hatırlatması" : title);
            intent.putExtra("note", note); intent.putExtra("id", id);
            PendingIntent pi = PendingIntent.getBroadcast(this, id, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarm = (AlarmManager) getSystemService(ALARM_SERVICE);
            try {
                if (Build.VERSION.SDK_INT >= 23) alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderAt, pi);
                else alarm.setExact(AlarmManager.RTC_WAKEUP, reminderAt, pi);
                Toast.makeText(this, "Not kaydedildi, hatırlatma alarmı kuruldu.", Toast.LENGTH_LONG).show();
            } catch (SecurityException e) {
                alarm.set(AlarmManager.RTC_WAKEUP, reminderAt, pi);
                Toast.makeText(this, "Not kaydedildi. Sistem alarmı yaklaşık zamanda çalıştırabilir.", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "Not kaydedildi. Geçmiş tarih/saat için alarm kurulmadı.", Toast.LENGTH_LONG).show();
        }
        titleInput.setText(""); noteInput.setText(""); selectedDate = ""; selectedTime = ""; reminderAt = 0;
        dateText.setText("Hatırlatma tarihi: seçilmedi"); timeText.setText("Hatırlatma saati: seçilmedi");
        renderNotes();
    }
    private void renderNotes() {
        notesContainer.removeAllViews();
        int next = prefs.getInt("nextId", 1);
        for (int i = next - 1; i >= 1; i--) {
            String record = prefs.getString("note_" + i, null);
            if (record == null) continue;
            TextView item = new TextView(this);
            item.setText(record); item.setTextSize(16); item.setTextColor(0xFF172B4D);
            item.setPadding(14, 14, 14, 14); item.setBackgroundColor(0xFFFFFFFF);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, 6, 0, 6);
            notesContainer.addView(item, lp);
            Button delete = new Button(this); delete.setText("Notu sil");
            final int id = i;
            delete.setOnClickListener(v -> {
                prefs.edit().remove("note_" + id).apply();
                Intent alarmIntent = new Intent(this, ReminderReceiver.class);
                PendingIntent pi = PendingIntent.getBroadcast(this, id, alarmIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                ((AlarmManager)getSystemService(ALARM_SERVICE)).cancel(pi);
                renderNotes();
            });
            notesContainer.addView(delete);
        }
    }
}
