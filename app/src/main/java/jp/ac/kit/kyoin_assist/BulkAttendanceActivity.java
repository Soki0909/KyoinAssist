package jp.ac.kit.kyoin_assist;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class BulkAttendanceActivity extends AppCompatActivity {

    private EditText etYear, etMonth, etDay;
    private KyoinAssistDBHelper dbHelper;
    private AttendanceAdapter adapter;
    private ArrayList<AttendanceStatus> studentList;
    private String groupId, groupType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bulk_attendance);

        Intent intent = getIntent();
        groupId = intent.getStringExtra("GROUP_ID");
        groupType = intent.getStringExtra("GROUP_TYPE");

        dbHelper = new KyoinAssistDBHelper(this);
        studentList = new ArrayList<>();

        ListView lvBulkAttendance = findViewById(R.id.lv_bulk_attendance);
        Button btSave = findViewById(R.id.bt_save_attendance);
        Button btShowDate = findViewById(R.id.bt_show_date);
        etYear = findViewById(R.id.et_year);
        etMonth = findViewById(R.id.et_month);
        etDay = findViewById(R.id.et_day);

        setCurrentDate();

        adapter = new AttendanceAdapter(this, studentList);
        lvBulkAttendance.setAdapter(adapter);

        btShowDate.setOnClickListener(v -> {
            studentList.clear();
            loadStudents();
        });
        btSave.setOnClickListener(v -> saveAttendanceData());

        loadStudents();
    }

    private void setCurrentDate() {
        Calendar calendar = Calendar.getInstance();
        etYear.setText(String.valueOf(calendar.get(Calendar.YEAR)));
        etMonth.setText(String.valueOf(calendar.get(Calendar.MONTH) + 1));
        etDay.setText(String.valueOf(calendar.get(Calendar.DAY_OF_MONTH)));
    }

    private void loadStudents() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String yearStr = etYear.getText().toString();
        String monthStr = etMonth.getText().toString();
        String dayStr = etDay.getText().toString();
        if (yearStr.isEmpty() || monthStr.isEmpty() || dayStr.isEmpty()) return;

        String selectedDate = String.format(Locale.US, "%s-%02d-%02d",
                yearStr, Integer.parseInt(monthStr), Integer.parseInt(dayStr));

        // 登録済みの出欠データを取得
        HashMap<String, String> registeredStatusMap = new HashMap<>();
        try (Cursor attendanceCursor = db.query(KyoinAssistDBHelper.TABLE_ATTENDANCE_RECORDS,
                new String[]{KyoinAssistDBHelper.COLUMN_ATTENDANCE_STUDENT_ID, KyoinAssistDBHelper.COLUMN_ATTENDANCE_STATUS},
                KyoinAssistDBHelper.COLUMN_ATTENDANCE_CONTEXT_ID + " = ? AND " + KyoinAssistDBHelper.COLUMN_ATTENDANCE_DATE + " = ?",
                new String[]{groupId, selectedDate}, null, null, null)) {
            while (attendanceCursor.moveToNext()) {
                registeredStatusMap.put(attendanceCursor.getString(0), attendanceCursor.getString(1));
            }
        }

        // 生徒一覧を取得し、出欠データをマージ
        Cursor studentCursor = null;
        try {
            if ("class".equals(groupType)) {
                studentCursor = db.query(KyoinAssistDBHelper.TABLE_STUDENTS,
                        new String[]{KyoinAssistDBHelper.COLUMN_STUDENTS_ID, KyoinAssistDBHelper.COLUMN_STUDENT_NAME},
                        KyoinAssistDBHelper.COLUMN_STUDENT_CLASS_ID + " = ?", new String[]{groupId}, null, null, null);
            } else if ("club".equals(groupType)) {
                String sql = "SELECT s." + KyoinAssistDBHelper.COLUMN_STUDENTS_ID + ", s." + KyoinAssistDBHelper.COLUMN_STUDENT_NAME +
                        " FROM " + KyoinAssistDBHelper.TABLE_STUDENTS + " s INNER JOIN " + KyoinAssistDBHelper.TABLE_STUDENT_CLUB_JUNCTION + " j" +
                        " ON s." + KyoinAssistDBHelper.COLUMN_STUDENTS_ID + " = j." + KyoinAssistDBHelper.COLUMN_JUNCTION_STUDENT_ID +
                        " WHERE j." + KyoinAssistDBHelper.COLUMN_JUNCTION_CLUB_ID + " = ?";
                studentCursor = db.rawQuery(sql, new String[]{groupId});
            }

            if (studentCursor != null) {
                while (studentCursor.moveToNext()) {
                    String id = studentCursor.getString(0);
                    String name = studentCursor.getString(1);
                    String initialStatus = registeredStatusMap.getOrDefault(id, "出席");
                    studentList.add(new AttendanceStatus(id, name, initialStatus));
                }
            }
        } finally {
            if (studentCursor != null) studentCursor.close();
            if (db.isOpen()) db.close();
        }
        adapter.notifyDataSetChanged();
    }

    private void saveAttendanceData() {
        String yearStr = etYear.getText().toString();
        String monthStr = etMonth.getText().toString();
        String dayStr = etDay.getText().toString();
        if (yearStr.isEmpty() || monthStr.isEmpty() || dayStr.isEmpty()) {
            Toast.makeText(this, "年月日をすべて入力してください", Toast.LENGTH_SHORT).show();
            return;
        }
        String selectedDate = String.format(Locale.US, "%s-%02d-%02d", yearStr, Integer.parseInt(monthStr), Integer.parseInt(dayStr));

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (AttendanceStatus item : studentList) {
                ContentValues values = new ContentValues();
                values.put(KyoinAssistDBHelper.COLUMN_ATTENDANCE_STUDENT_ID, item.getStudentId());
                values.put(KyoinAssistDBHelper.COLUMN_ATTENDANCE_DATE, selectedDate);
                values.put(KyoinAssistDBHelper.COLUMN_ATTENDANCE_STATUS, item.getStatus());
                values.put(KyoinAssistDBHelper.COLUMN_ATTENDANCE_CONTEXT_ID, groupId);
                db.insertWithOnConflict(KyoinAssistDBHelper.TABLE_ATTENDANCE_RECORDS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            }
            db.setTransactionSuccessful();
            Toast.makeText(this, selectedDate + "の出欠を保存しました", Toast.LENGTH_SHORT).show();
        } finally {
            db.endTransaction();
            if (db.isOpen()) db.close();
        }
        finish();
    }
}