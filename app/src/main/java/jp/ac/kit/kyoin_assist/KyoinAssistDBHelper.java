package jp.ac.kit.kyoin_assist;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class KyoinAssistDBHelper extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 2;
    private static final String DATABASE_NAME = "KyoinAssist.db";

    // --- テーブル名の定数 ---
    public static final String TABLE_TEACHERS = "teachers";
    public static final String TABLE_GROUPS = "`groups`";
    public static final String TABLE_STUDENTS = "students";
    public static final String TABLE_STUDENT_CLUB_JUNCTION = "student_club_junction";
    public static final String TABLE_ATTENDANCE_RECORDS = "attendance_records";
    public static final String TABLE_GRADES = "grades";

    // --- teachersテーブルのカラム ---
    public static final String COLUMN_TEACHERS_ID = "_id";
    public static final String COLUMN_TEACHER_ID_STR = "teacher_id_str";
    public static final String COLUMN_TEACHER_NAME = "name";
    public static final String COLUMN_PASSWORD_HASH = "password_hash";

    // --- groupsテーブルのカラム ---
    public static final String COLUMN_GROUPS_ID = "_id";
    public static final String COLUMN_GROUP_NAME = "group_name";
    public static final String COLUMN_GROUP_TYPE = "group_type";

    // --- studentsテーブルのカラム ---
    public static final String COLUMN_STUDENTS_ID = "_id";
    public static final String COLUMN_STUDENT_NAME = "student_name";
    public static final String COLUMN_STUDENT_CLASS_ID = "class_id";

    // --- student_club_junctionテーブルのカラム ---
    public static final String COLUMN_JUNCTION_STUDENT_ID = "student_id";
    public static final String COLUMN_JUNCTION_CLUB_ID = "club_id";

    // --- attendance_recordsテーブルのカラム ---
    public static final String COLUMN_ATTENDANCE_ID = "_id";
    public static final String COLUMN_ATTENDANCE_STUDENT_ID = "student_id";
    public static final String COLUMN_ATTENDANCE_DATE = "date";
    public static final String COLUMN_ATTENDANCE_STATUS = "status";
    public static final String COLUMN_ATTENDANCE_CONTEXT_ID = "context_id";

    // --- gradesテーブルのカラム ---
    public static final String COLUMN_GRADES_ID = "_id";
    public static final String COLUMN_GRADES_STUDENT_ID = "student_id";
    public static final String COLUMN_GRADES_SUBJECT = "subject";
    public static final String COLUMN_GRADES_SCORE = "score";

    public KyoinAssistDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        final String SQL_CREATE_TEACHERS_TABLE = "CREATE TABLE " + TABLE_TEACHERS + " (" +
                COLUMN_TEACHERS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TEACHER_ID_STR + " TEXT NOT NULL UNIQUE, " +
                COLUMN_TEACHER_NAME + " TEXT NOT NULL, " +
                COLUMN_PASSWORD_HASH + " TEXT NOT NULL);";

        final String SQL_CREATE_GROUPS_TABLE = "CREATE TABLE " + TABLE_GROUPS + " (" +
                COLUMN_GROUPS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_GROUP_NAME + " TEXT NOT NULL, " +
                COLUMN_GROUP_TYPE + " TEXT NOT NULL);";

        final String SQL_CREATE_STUDENTS_TABLE = "CREATE TABLE " + TABLE_STUDENTS + " (" +
                COLUMN_STUDENTS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_STUDENT_NAME + " TEXT NOT NULL, " +
                COLUMN_STUDENT_CLASS_ID + " INTEGER, " +
                "FOREIGN KEY(" + COLUMN_STUDENT_CLASS_ID + ") REFERENCES " + TABLE_GROUPS + "(" + COLUMN_GROUPS_ID + "));";

        final String SQL_CREATE_STUDENT_CLUB_JUNCTION_TABLE = "CREATE TABLE " + TABLE_STUDENT_CLUB_JUNCTION + " (" +
                COLUMN_JUNCTION_STUDENT_ID + " INTEGER, " +
                COLUMN_JUNCTION_CLUB_ID + " INTEGER, " +
                "PRIMARY KEY(" + COLUMN_JUNCTION_STUDENT_ID + ", " + COLUMN_JUNCTION_CLUB_ID + "), " +
                "FOREIGN KEY(" + COLUMN_JUNCTION_STUDENT_ID + ") REFERENCES " + TABLE_STUDENTS + "(" + COLUMN_STUDENTS_ID + "), " +
                "FOREIGN KEY(" + COLUMN_JUNCTION_CLUB_ID + ") REFERENCES " + TABLE_GROUPS + "(" + COLUMN_GROUPS_ID + "));";

        final String SQL_CREATE_ATTENDANCE_RECORDS_TABLE = "CREATE TABLE " + TABLE_ATTENDANCE_RECORDS + " (" +
                COLUMN_ATTENDANCE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ATTENDANCE_STUDENT_ID + " INTEGER NOT NULL, " +
                COLUMN_ATTENDANCE_DATE + " TEXT NOT NULL, " +
                COLUMN_ATTENDANCE_STATUS + " TEXT NOT NULL, " +
                COLUMN_ATTENDANCE_CONTEXT_ID + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COLUMN_ATTENDANCE_STUDENT_ID + ") REFERENCES " + TABLE_STUDENTS + "(" + COLUMN_STUDENTS_ID + "), " +
                "UNIQUE (" + COLUMN_ATTENDANCE_STUDENT_ID + ", " + COLUMN_ATTENDANCE_DATE + ", " + COLUMN_ATTENDANCE_CONTEXT_ID + "));";

        final String SQL_CREATE_GRADES_TABLE = "CREATE TABLE " + TABLE_GRADES + " (" +
                COLUMN_GRADES_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_GRADES_STUDENT_ID + " INTEGER NOT NULL, " +
                COLUMN_GRADES_SUBJECT + " TEXT NOT NULL, " +
                COLUMN_GRADES_SCORE + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COLUMN_GRADES_STUDENT_ID + ") REFERENCES " + TABLE_STUDENTS + "(" + COLUMN_STUDENTS_ID + "));";

        db.execSQL(SQL_CREATE_TEACHERS_TABLE);
        db.execSQL(SQL_CREATE_GROUPS_TABLE);
        db.execSQL(SQL_CREATE_STUDENTS_TABLE);
        db.execSQL(SQL_CREATE_STUDENT_CLUB_JUNCTION_TABLE);
        db.execSQL(SQL_CREATE_ATTENDANCE_RECORDS_TABLE);
        db.execSQL(SQL_CREATE_GRADES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GRADES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTENDANCE_RECORDS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENT_CLUB_JUNCTION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GROUPS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TEACHERS);
        onCreate(db);
    }
}