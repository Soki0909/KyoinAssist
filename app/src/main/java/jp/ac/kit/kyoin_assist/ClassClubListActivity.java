package jp.ac.kit.kyoin_assist;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;

public class ClassClubListActivity extends AppCompatActivity {

    private KyoinAssistDBHelper dbHelper;
    private ArrayList<HashMap<String, String>> listData;
    private SimpleAdapter adapter;

    @SuppressWarnings("unchecked")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_club_list);

        ListView lvClassClub = findViewById(R.id.lv_class_club);
        dbHelper = new KyoinAssistDBHelper(this);
        listData = new ArrayList<>();

        adapter = new SimpleAdapter(
                this, listData, android.R.layout.simple_list_item_2,
                new String[]{"main", "sub"}, new int[]{android.R.id.text1, android.R.id.text2}
        );
        lvClassClub.setAdapter(adapter);

        lvClassClub.setOnItemClickListener((parent, view, position, id) -> {
            HashMap<String, String> item = (HashMap<String, String>) parent.getItemAtPosition(position);
            String groupId = item.get("id");
            String groupType = item.get("type");

            Intent intent = new Intent(ClassClubListActivity.this, StudentListActivity.class);
            intent.putExtra("GROUP_ID", groupId);
            intent.putExtra("GROUP_TYPE", groupType);
            startActivity(intent);
        });

        loadGroupsFromDB();
    }

    private void loadGroupsFromDB() {
        listData.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(KyoinAssistDBHelper.TABLE_GROUPS, null, null, null, null, null, null)) {

            while (cursor.moveToNext()) {
                HashMap<String, String> item = new HashMap<>();
                String id = cursor.getString(cursor.getColumnIndexOrThrow(KyoinAssistDBHelper.COLUMN_GROUPS_ID));
                String groupName = cursor.getString(cursor.getColumnIndexOrThrow(KyoinAssistDBHelper.COLUMN_GROUP_NAME));
                String groupType = cursor.getString(cursor.getColumnIndexOrThrow(KyoinAssistDBHelper.COLUMN_GROUP_TYPE));

                item.put("id", id);
                item.put("type", groupType);
                item.put("main", groupName);
                item.put("sub", "class".equals(groupType) ? "クラス" : "部活動");
                listData.add(item);
            }
        } finally {
            if (db.isOpen()) db.close();
        }
        adapter.notifyDataSetChanged();
    }
}