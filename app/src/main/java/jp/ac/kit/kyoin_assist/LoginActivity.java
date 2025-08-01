package jp.ac.kit.kyoin_assist;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etTeacherId;
    private EditText etPassword;
    private KyoinAssistDBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etTeacherId = findViewById(R.id.et_teacher_id);
        etPassword = findViewById(R.id.et_password);
        Button btLogin = findViewById(R.id.bt_login);

        dbHelper = new KyoinAssistDBHelper(this);

        btLogin.setOnClickListener(v -> login());

        // 開発用の仮データを挿入（初回のみ）
        insertInitialData();
    }

    private void login() {
        String teacherId = etTeacherId.getText().toString();
        String password = etPassword.getText().toString();

        if (teacherId.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "IDとパスワードを入力してください", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        try {
            String[] selectionArgs = {teacherId, password};
            cursor = db.query(
                    KyoinAssistDBHelper.TABLE_TEACHERS,
                    null,
                    KyoinAssistDBHelper.COLUMN_TEACHER_ID_STR + " = ? AND " + KyoinAssistDBHelper.COLUMN_PASSWORD_HASH + " = ?",
                    selectionArgs,
                    null, null, null
            );

            if (cursor.getCount() > 0) {
                Toast.makeText(this, "ログイン成功", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, ClassClubListActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "IDまたはパスワードが違います", Toast.LENGTH_SHORT).show();
            }
        } finally {
            if (cursor != null) cursor.close();
            if (db.isOpen()) db.close();
        }
    }

    private void insertInitialData() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // 各テーブルの件数を確認し、データがなければ挿入
        if (isTableEmpty(db, KyoinAssistDBHelper.TABLE_TEACHERS)) {
            db.execSQL("INSERT INTO " + KyoinAssistDBHelper.TABLE_TEACHERS + " (teacher_id_str, name, password_hash) VALUES ('t-kume', '久米 蒼輝', 'password123');");
        }
        if (isTableEmpty(db, KyoinAssistDBHelper.TABLE_GROUPS)) {
            db.execSQL("INSERT INTO " + KyoinAssistDBHelper.TABLE_GROUPS + " (group_name, group_type) VALUES ('1年A組', 'class');");
            db.execSQL("INSERT INTO " + KyoinAssistDBHelper.TABLE_GROUPS + " (group_name, group_type) VALUES ('サッカー部', 'club');");
        }
        if (isTableEmpty(db, KyoinAssistDBHelper.TABLE_STUDENTS)) {
            db.execSQL("INSERT INTO " + KyoinAssistDBHelper.TABLE_STUDENTS + " (student_name, class_id) VALUES ('山田 太郎', 1);");
            db.execSQL("INSERT INTO " + KyoinAssistDBHelper.TABLE_STUDENTS + " (student_name, class_id) VALUES ('鈴木 花子', 1);");
            db.execSQL("INSERT INTO " + KyoinAssistDBHelper.TABLE_STUDENTS + " (student_name, class_id) VALUES ('佐藤 次郎', 1);");
            db.execSQL("INSERT INTO " + KyoinAssistDBHelper.TABLE_STUDENTS + " (student_name, class_id) VALUES ('田中 三郎', 1);");
            db.execSQL("INSERT INTO " + KyoinAssistDBHelper.TABLE_STUDENT_CLUB_JUNCTION + " (student_id, club_id) VALUES (1, 2);");
            db.execSQL("INSERT INTO " + KyoinAssistDBHelper.TABLE_STUDENT_CLUB_JUNCTION + " (student_id, club_id) VALUES (4, 2);");
        }
        if (isTableEmpty(db, KyoinAssistDBHelper.TABLE_GRADES)) {
            db.execSQL("INSERT INTO " + KyoinAssistDBHelper.TABLE_GRADES + " (student_id, subject, score) VALUES (1, '数学I', 85);");
            db.execSQL("INSERT INTO " + KyoinAssistDBHelper.TABLE_GRADES + " (student_id, subject, score) VALUES (1, '英語', 72);");
        }
        if (isTableEmpty(db, KyoinAssistDBHelper.TABLE_ATTENDANCE_RECORDS)) {
            db.execSQL("INSERT INTO " + KyoinAssistDBHelper.TABLE_ATTENDANCE_RECORDS + " (student_id, date, status, context_id) VALUES (1, '2025-07-21', '出席', 1);");
            db.execSQL("INSERT INTO " + KyoinAssistDBHelper.TABLE_ATTENDANCE_RECORDS + " (student_id, date, status, context_id) VALUES (1, '2025-07-22', '遅刻', 1);");
        }
        db.close();
    }

    private boolean isTableEmpty(SQLiteDatabase db, String tableName) {
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + tableName, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        return count == 0;
    }
}