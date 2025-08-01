package jp.ac.kit.kyoin_assist;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TabHost;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;

public class StudentDashboardActivity extends AppCompatActivity {

    private KyoinAssistDBHelper dbHelper;
    private String studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        Intent intent = getIntent();
        studentId = intent.getStringExtra("STUDENT_ID");

        dbHelper = new KyoinAssistDBHelper(this);

        setupTabs();
        loadAllData();
    }

    @SuppressWarnings("deprecation")
    private void setupTabs() {
        TabHost tabHost = findViewById(android.R.id.tabhost);
        tabHost.setup();

        TabHost.TabSpec spec1 = tabHost.newTabSpec("tab1");
        spec1.setIndicator("基本情報");
        spec1.setContent(R.id.tab_basic_info);
        tabHost.addTab(spec1);

        TabHost.TabSpec spec2 = tabHost.newTabSpec("tab2");
        spec2.setIndicator("成績一覧");
        spec2.setContent(R.id.tab_grades);
        tabHost.addTab(spec2);

        TabHost.TabSpec spec3 = tabHost.newTabSpec("tab3");
        spec3.setIndicator("出欠記録");
        spec3.setContent(R.id.tab_attendance);
        tabHost.addTab(spec3);

        tabHost.setCurrentTab(0);
    }

    private void loadAllData() {
        loadBasicInfo();
        loadGrades();
        loadAttendance();
    }

    @SuppressLint("SetTextI18n")
    private void loadBasicInfo() {
        TextView tvStudentName = findViewById(R.id.tv_student_name);
        TextView tvStudentClass = findViewById(R.id.tv_student_class);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            String sql = "SELECT s." + KyoinAssistDBHelper.COLUMN_STUDENT_NAME + ", g." + KyoinAssistDBHelper.COLUMN_GROUP_NAME +
                    " FROM " + KyoinAssistDBHelper.TABLE_STUDENTS + " s" +
                    " LEFT JOIN " + KyoinAssistDBHelper.TABLE_GROUPS + " g ON s." + KyoinAssistDBHelper.COLUMN_STUDENT_CLASS_ID + " = g." + KyoinAssistDBHelper.COLUMN_GROUPS_ID +
                    " WHERE s." + KyoinAssistDBHelper.COLUMN_STUDENTS_ID + " = ?";
            cursor = db.rawQuery(sql, new String[]{studentId});

            if (cursor.moveToFirst()) {
                String name = cursor.getString(0);
                String className = cursor.getString(1);
                tvStudentName.setText("生徒名: " + name);
                tvStudentClass.setText("クラス: " + (className != null ? className : "未所属"));
            }
        } finally {
            if (cursor != null) cursor.close();
            if (db.isOpen()) db.close();
        }
    }

    private void loadGrades() {
        ListView lvGrades = findViewById(R.id.tab_grades);
        ArrayList<HashMap<String, String>> listData = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(KyoinAssistDBHelper.TABLE_GRADES, null,
                KyoinAssistDBHelper.COLUMN_GRADES_STUDENT_ID + " = ?", new String[]{studentId}, null, null, null)) {

            while (cursor.moveToNext()) {
                HashMap<String, String> item = new HashMap<>();
                item.put("main", cursor.getString(cursor.getColumnIndexOrThrow(KyoinAssistDBHelper.COLUMN_GRADES_SUBJECT)));
                item.put("sub", cursor.getString(cursor.getColumnIndexOrThrow(KyoinAssistDBHelper.COLUMN_GRADES_SCORE)) + "点");
                listData.add(item);
            }
        } finally {
            if (db.isOpen()) db.close();
        }
        SimpleAdapter adapter = new SimpleAdapter(this, listData, android.R.layout.simple_list_item_2,
                new String[]{"main", "sub"}, new int[]{android.R.id.text1, android.R.id.text2});
        lvGrades.setAdapter(adapter);
    }

    private void loadAttendance() {
        ListView lvAttendance = findViewById(R.id.tab_attendance);
        ArrayList<HashMap<String, String>> listData = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            String sql = "SELECT a." + KyoinAssistDBHelper.COLUMN_ATTENDANCE_DATE + ", a." + KyoinAssistDBHelper.COLUMN_ATTENDANCE_STATUS + ", g." + KyoinAssistDBHelper.COLUMN_GROUP_NAME +
                    " FROM " + KyoinAssistDBHelper.TABLE_ATTENDANCE_RECORDS + " a" +
                    " LEFT JOIN " + KyoinAssistDBHelper.TABLE_GROUPS + " g ON a." + KyoinAssistDBHelper.COLUMN_ATTENDANCE_CONTEXT_ID + " = g." + KyoinAssistDBHelper.COLUMN_GROUPS_ID +
                    " WHERE a." + KyoinAssistDBHelper.COLUMN_ATTENDANCE_STUDENT_ID + " = ?" +
                    " ORDER BY a." + KyoinAssistDBHelper.COLUMN_ATTENDANCE_DATE + " DESC";
            cursor = db.rawQuery(sql, new String[]{studentId});

            while (cursor.moveToNext()) {
                HashMap<String, String> item = new HashMap<>();
                String date = cursor.getString(0);
                String status = cursor.getString(1);
                String groupName = cursor.getString(2);
                item.put("main", date);
                item.put("sub", (groupName != null ? groupName : "不明") + " - " + status);
                listData.add(item);
            }
        } finally {
            if (cursor != null) cursor.close();
            if (db.isOpen()) db.close();
        }
        SimpleAdapter adapter = new SimpleAdapter(this, listData, android.R.layout.simple_list_item_2,
                new String[]{"main", "sub"}, new int[]{android.R.id.text1, android.R.id.text2});
        lvAttendance.setAdapter(adapter);
    }
}