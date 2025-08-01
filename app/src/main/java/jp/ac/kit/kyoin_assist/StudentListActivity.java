package jp.ac.kit.kyoin_assist;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;

public class StudentListActivity extends AppCompatActivity {

    private KyoinAssistDBHelper dbHelper;
    private ArrayList<HashMap<String, String>> listData;
    private SimpleAdapter adapter;

    private String groupId;
    private String groupType;

    @SuppressWarnings("unchecked")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        Intent intent = getIntent();
        groupId = intent.getStringExtra("GROUP_ID");
        groupType = intent.getStringExtra("GROUP_TYPE");

        dbHelper = new KyoinAssistDBHelper(this);
        ListView lvStudents = findViewById(R.id.lv_students);
        Button btBulkAttendance = findViewById(R.id.bt_bulk_attendance);
        listData = new ArrayList<>();

        adapter = new SimpleAdapter(
                this, listData, android.R.layout.simple_list_item_1,
                new String[]{"main"}, new int[]{android.R.id.text1}
        );
        lvStudents.setAdapter(adapter);

        lvStudents.setOnItemClickListener((parent, view, position, id) -> {
            HashMap<String, String> item = (HashMap<String, String>) parent.getItemAtPosition(position);
            String studentId = item.get("id");

            Intent dashboardIntent = new Intent(StudentListActivity.this, StudentDashboardActivity.class);
            dashboardIntent.putExtra("STUDENT_ID", studentId);
            startActivity(dashboardIntent);
        });

        btBulkAttendance.setOnClickListener(v -> {
            Intent bulkIntent = new Intent(StudentListActivity.this, BulkAttendanceActivity.class);
            bulkIntent.putExtra("GROUP_ID", groupId);
            bulkIntent.putExtra("GROUP_TYPE", groupType);
            startActivity(bulkIntent);
        });

        loadStudentsFromDB();
    }

    private void loadStudentsFromDB() {
        listData.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        try {
            if ("class".equals(groupType)) {
                cursor = db.query(KyoinAssistDBHelper.TABLE_STUDENTS,
                        new String[]{KyoinAssistDBHelper.COLUMN_STUDENTS_ID, KyoinAssistDBHelper.COLUMN_STUDENT_NAME},
                        KyoinAssistDBHelper.COLUMN_STUDENT_CLASS_ID + " = ?",
                        new String[]{groupId}, null, null, null
                );
            } else if ("club".equals(groupType)) {
                String sql = "SELECT s." + KyoinAssistDBHelper.COLUMN_STUDENTS_ID + ", s." + KyoinAssistDBHelper.COLUMN_STUDENT_NAME +
                        " FROM " + KyoinAssistDBHelper.TABLE_STUDENTS + " s" +
                        " INNER JOIN " + KyoinAssistDBHelper.TABLE_STUDENT_CLUB_JUNCTION + " j" +
                        " ON s." + KyoinAssistDBHelper.COLUMN_STUDENTS_ID + " = j." + KyoinAssistDBHelper.COLUMN_JUNCTION_STUDENT_ID +
                        " WHERE j." + KyoinAssistDBHelper.COLUMN_JUNCTION_CLUB_ID + " = ?";
                cursor = db.rawQuery(sql, new String[]{groupId});
            }

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    HashMap<String, String> item = new HashMap<>();
                    item.put("id", cursor.getString(0));
                    item.put("main", cursor.getString(1));
                    listData.add(item);
                }
            }
        } finally {
            if (cursor != null) cursor.close();
            if (db.isOpen()) db.close();
        }
        adapter.notifyDataSetChanged();
    }
}