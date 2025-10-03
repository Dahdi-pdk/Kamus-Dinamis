package com.kamuskimial;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "chemistry.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_TERMS = "terms";
    public static final String TABLE_REFERENCES = "term_references";
    // reference table columns
    public static final String COL_REF_ID = "id";
    public static final String COL_REF_TERM_ID = "term_id";
    public static final String COL_REF_TITLE = "title";
    public static final String COL_REF_URL = "url";

    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_DEFINITION = "definition";
    public static final String COL_CATEGORY = "category";
    public static final String COL_CREATED_AT = "created_at";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_TERMS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_DEFINITION + " TEXT NOT NULL, "
                + COL_CATEGORY + " TEXT, "
                + COL_CREATED_AT + " INTEGER" + ");";
        db.execSQL(sql);
        // Create index on name for fast duplicate check/search
        db.execSQL("CREATE INDEX idx_terms_name ON " + TABLE_TERMS + "(" + COL_NAME + ");");

        // Create references table
        String sqlRef = "CREATE TABLE " + TABLE_REFERENCES + " ("
                + COL_REF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_REF_TERM_ID + " INTEGER NOT NULL, "
                + COL_REF_TITLE + " TEXT, "
                + COL_REF_URL + " TEXT" + ");";
        db.execSQL(sqlRef);
        db.execSQL("CREATE INDEX idx_references_term ON " + TABLE_REFERENCES + "(" + COL_REF_TERM_ID + ");");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // add references table without dropping existing data
            String sqlRef = "CREATE TABLE " + TABLE_REFERENCES + " ("
                    + COL_REF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_REF_TERM_ID + " INTEGER NOT NULL, "
                    + COL_REF_TITLE + " TEXT, "
                    + COL_REF_URL + " TEXT" + ");";
            db.execSQL(sqlRef);
            db.execSQL("CREATE INDEX idx_references_term ON " + TABLE_REFERENCES + "(" + COL_REF_TERM_ID + ");");
        }
    }

    // Insert, returns row id or -1
    public long insertTerm(Term term) {
        if (term == null) return -1;
        if (isDuplicate(term.getName(), -1)) return -2; // duplicate

        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, term.getName().trim());
        cv.put(COL_DEFINITION, term.getDefinition().trim());
        cv.put(COL_CATEGORY, term.getCategory());
        cv.put(COL_CREATED_AT, term.getCreatedAt());
        long id = db.insert(TABLE_TERMS, null, cv);
        db.close();
        return id;
    }

    // Update, returns number of rows updated or -1 for duplicate
    public int updateTerm(Term term) {
        if (term == null) return 0;
        if (isDuplicate(term.getName(), term.getId())) return -1;

        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, term.getName().trim());
        cv.put(COL_DEFINITION, term.getDefinition().trim());
        cv.put(COL_CATEGORY, term.getCategory());
        int rows = db.update(TABLE_TERMS, cv, COL_ID + " = ?", new String[]{String.valueOf(term.getId())});
        db.close();
        return rows;
    }

    public int deleteTerm(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_TERMS, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public Term getTerm(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_TERMS, null, COL_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);
        Term t = null;
        if (c != null) {
            if (c.moveToFirst()) {
                t = cursorToTerm(c);
            }
            c.close();
        }
        db.close();
        return t;
    }

    public List<Term> getAllTerms() {
        List<Term> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_TERMS, null, null, null, null, null, COL_NAME + " COLLATE NOCASE ASC");
        if (c != null) {
            while (c.moveToNext()) {
                list.add(cursorToTerm(c));
            }
            c.close();
        }
        db.close();
        return list;
    }

    public List<Term> searchTerms(String query) {
        List<Term> list = new ArrayList<>();
        if (query == null) return list;
        String q = "%" + query.trim() + "%";
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_TERMS, null, COL_NAME + " LIKE ? OR " + COL_DEFINITION + " LIKE ?", new String[]{q, q}, null, null, COL_NAME + " COLLATE NOCASE ASC");
        if (c != null) {
            while (c.moveToNext()) list.add(cursorToTerm(c));
            c.close();
        }
        db.close();
        return list;
    }

    private Term cursorToTerm(Cursor c) {
        Term t = new Term();
        t.setId(c.getLong(c.getColumnIndexOrThrow(COL_ID)));
        t.setName(c.getString(c.getColumnIndexOrThrow(COL_NAME)));
        t.setDefinition(c.getString(c.getColumnIndexOrThrow(COL_DEFINITION)));
        t.setCategory(c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)));
        t.setCreatedAt(c.getLong(c.getColumnIndexOrThrow(COL_CREATED_AT)));
        return t;
    }

    // Check duplicate by name (case-insensitive). If excludeId >=0, exclude that row.
    public boolean isDuplicate(String name, long excludeId) {
        if (name == null) return false;
        String n = name.trim();
        if (n.length() == 0) return false;
        SQLiteDatabase db = getReadableDatabase();
        String sql;
        Cursor c;
        if (excludeId >= 0) {
            sql = "SELECT " + COL_ID + " FROM " + TABLE_TERMS + " WHERE LOWER(" + COL_NAME + ") = LOWER(?) AND " + COL_ID + " != ? LIMIT 1";
            c = db.rawQuery(sql, new String[]{n, String.valueOf(excludeId)});
        } else {
            sql = "SELECT " + COL_ID + " FROM " + TABLE_TERMS + " WHERE LOWER(" + COL_NAME + ") = LOWER(?) LIMIT 1";
            c = db.rawQuery(sql, new String[]{n});
        }
        boolean dup = false;
        if (c != null) {
            dup = c.moveToFirst();
            c.close();
        }
        db.close();
        return dup;
    }

    // Reference CRUD
    public long addReference(Reference r) {
        if (r == null) return -1;
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_REF_TERM_ID, r.getTermId());
        cv.put(COL_REF_TITLE, r.getTitle());
        cv.put(COL_REF_URL, r.getUrl());
        long id = db.insert(TABLE_REFERENCES, null, cv);
        db.close();
        return id;
    }

    public List<Reference> getReferencesForTerm(long termId) {
        List<Reference> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_REFERENCES, null, COL_REF_TERM_ID + " = ?", new String[]{String.valueOf(termId)}, null, null, COL_REF_ID + " ASC");
        if (c != null) {
            while (c.moveToNext()) {
                Reference r = new Reference();
                r.setId(c.getLong(c.getColumnIndexOrThrow(COL_REF_ID)));
                r.setTermId(c.getLong(c.getColumnIndexOrThrow(COL_REF_TERM_ID)));
                r.setTitle(c.getString(c.getColumnIndexOrThrow(COL_REF_TITLE)));
                r.setUrl(c.getString(c.getColumnIndexOrThrow(COL_REF_URL)));
                list.add(r);
            }
            c.close();
        }
        db.close();
        return list;
    }

    public int deleteReferencesForTerm(long termId) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_REFERENCES, COL_REF_TERM_ID + " = ?", new String[]{String.valueOf(termId)});
        db.close();
        return rows;
    }

    public int deleteReference(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_REFERENCES, COL_REF_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public int updateReference(Reference r) {
        if (r == null) return 0;
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_REF_TITLE, r.getTitle());
        cv.put(COL_REF_URL, r.getUrl());
        int rows = db.update(TABLE_REFERENCES, cv, COL_REF_ID + " = ?", new String[]{String.valueOf(r.getId())});
        db.close();
        return rows;
    }
}
