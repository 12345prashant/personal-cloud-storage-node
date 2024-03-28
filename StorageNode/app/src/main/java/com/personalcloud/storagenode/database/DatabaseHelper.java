package com.personalcloud.storagenode.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.personalcloud.storagenode.model.FileMetadata;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "personal_cloud.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_FILES = "files";

    public static final String COLUMN_ID = "id";
    public static final String COLUMN_UUID = "uuid";
    public static final String COLUMN_ORIGINAL_NAME = "original_name";
    public static final String COLUMN_STORED_NAME = "stored_name";
    public static final String COLUMN_SIZE = "size";
    public static final String COLUMN_CONTENT_TYPE = "content_type";
    public static final String COLUMN_CREATED_AT = "created_at";
    public static final String COLUMN_MODIFIED_AT = "modified_at";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_FILES + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_UUID + " TEXT UNIQUE NOT NULL, "
                + COLUMN_ORIGINAL_NAME + " TEXT NOT NULL, "
                + COLUMN_STORED_NAME + " TEXT NOT NULL, "
                + COLUMN_SIZE + " INTEGER NOT NULL, "
                + COLUMN_CONTENT_TYPE + " TEXT, "
                + COLUMN_CREATED_AT + " INTEGER NOT NULL, "
                + COLUMN_MODIFIED_AT + " INTEGER NOT NULL"
                + ");";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FILES);

        onCreate(db);
    }

    /**
     * Insert metadata into database.
     */
    public long insertFile(FileMetadata metadata) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COLUMN_UUID, metadata.getUuid());
        values.put(COLUMN_ORIGINAL_NAME, metadata.getOriginalName());
        values.put(COLUMN_STORED_NAME, metadata.getStoredName());
        values.put(COLUMN_SIZE, metadata.getSize());
        values.put(COLUMN_CONTENT_TYPE, metadata.getContentType());
        values.put(COLUMN_CREATED_AT, metadata.getCreatedAt());
        values.put(COLUMN_MODIFIED_AT, metadata.getModifiedAt());

        long id = db.insert(TABLE_FILES, null, values);

        db.close();

        return id;
    }

    /**
     * Fetch metadata by UUID.
     */
    public FileMetadata getFileByUuid(String uuid) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_FILES,
                null,
                COLUMN_UUID + "=?",
                new String[]{uuid},
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {

            FileMetadata metadata = mapCursor(cursor);

            cursor.close();
            db.close();

            return metadata;
        }

        if (cursor != null) {
            cursor.close();
        }

        db.close();

        return null;
    }

    /**
     * Fetch all files.
     */
    public List<FileMetadata> getAllFiles() {

        List<FileMetadata> files = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_FILES +
                        " ORDER BY " + COLUMN_CREATED_AT + " DESC",
                null
        );

        while (cursor.moveToNext()) {

            files.add(mapCursor(cursor));

        }

        cursor.close();

        db.close();

        return files;
    }

    /**
     * Delete metadata.
     */
    public boolean deleteFile(String uuid) {

        SQLiteDatabase db = this.getWritableDatabase();

        int rows = db.delete(
                TABLE_FILES,
                COLUMN_UUID + "=?",
                new String[]{uuid}
        );

        db.close();

        return rows > 0;
    }

    /**
     * Convert Cursor -> FileMetadata
     */
    private FileMetadata mapCursor(Cursor cursor) {

        FileMetadata metadata = new FileMetadata();

        metadata.setId(
                cursor.getLong(
                        cursor.getColumnIndexOrThrow(COLUMN_ID)
                )
        );

        metadata.setUuid(
                cursor.getString(
                        cursor.getColumnIndexOrThrow(COLUMN_UUID)
                )
        );

        metadata.setOriginalName(
                cursor.getString(
                        cursor.getColumnIndexOrThrow(COLUMN_ORIGINAL_NAME)
                )
        );

        metadata.setStoredName(
                cursor.getString(
                        cursor.getColumnIndexOrThrow(COLUMN_STORED_NAME)
                )
        );

        metadata.setSize(
                cursor.getLong(
                        cursor.getColumnIndexOrThrow(COLUMN_SIZE)
                )
        );

        metadata.setContentType(
                cursor.getString(
                        cursor.getColumnIndexOrThrow(COLUMN_CONTENT_TYPE)
                )
        );

        metadata.setCreatedAt(
                cursor.getLong(
                        cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT)
                )
        );

        metadata.setModifiedAt(
                cursor.getLong(
                        cursor.getColumnIndexOrThrow(COLUMN_MODIFIED_AT)
                )
        );

        return metadata;
    }
}