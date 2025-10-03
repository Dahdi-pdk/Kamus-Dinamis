package com.kamuskimial;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Environment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.List;

public class ExportHelper {
    private final Context ctx;
    private final DBHelper dbHelper;

    public ExportHelper(Context ctx, DBHelper dbHelper) {
        this.ctx = ctx;
        this.dbHelper = dbHelper;
    }

    // Export to JSON, returns absolute file path or null
    public String exportToJson() {
        return exportToJson("", "");
    }

    public String exportToJson(String subdir, String filename) {
        return exportToJson(subdir, filename, true);
    }

    public String exportToJson(String subdir, String filename, boolean usePublic) {
        try {
            List<Term> terms = dbHelper.getAllTerms();
            JSONArray arr = new JSONArray();
            for (Term t : terms) {
                JSONObject o = new JSONObject();
                o.put("id", t.getId());
                o.put("name", t.getName());
                o.put("definition", t.getDefinition());
                o.put("category", t.getCategory());
                o.put("created_at", t.getCreatedAt());
                JSONArray refs = new JSONArray();
                for (Reference r : dbHelper.getReferencesForTerm(t.getId())) {
                    JSONObject ro = new JSONObject();
                    ro.put("id", r.getId());
                    ro.put("title", r.getTitle());
                    ro.put("url", r.getUrl());
                    refs.put(ro);
                }
                o.put("references", refs);
                arr.put(o);
            }

            File d = getExportDir(subdir, usePublic);
            if (!d.exists() && !d.mkdirs()) return null;
            String name = (filename != null && filename.length() > 0) ? filename : ("terms_export_" + System.currentTimeMillis() + ".json");
            if (!name.endsWith(".json")) name = name + ".json";
            File f = new File(d, name);
            BufferedWriter bw = new BufferedWriter(new FileWriter(f));
            bw.write(arr.toString(2));
            bw.close();
            return f.getAbsolutePath();
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    // Export to CSV (simple tabular), returns absolute file path or null
    public String exportToCsv() {
        return exportToCsv("", "");
    }
    public String exportToCsv(String subdir, String filename) {
        return exportToCsv(subdir, filename, true);
    }

    public String exportToCsv(String subdir, String filename, boolean usePublic) {
        try {
            List<Term> terms = dbHelper.getAllTerms();
            File d = getExportDir(subdir, usePublic);
            if (!d.exists() && !d.mkdirs()) return null;
            String name = (filename != null && filename.length() > 0) ? filename : ("terms_export_" + System.currentTimeMillis() + ".csv");
            if (!name.endsWith(".csv")) name = name + ".csv";
            File f = new File(d, name);
            BufferedWriter bw = new BufferedWriter(new FileWriter(f));
            // header
            bw.write("term_id,name,definition,category,created_at,ref_id,ref_title,ref_url\n");
            for (Term t : terms) {
                List<Reference> refs = dbHelper.getReferencesForTerm(t.getId());
                if (refs.isEmpty()) {
                    bw.write(escapeCsv(String.valueOf(t.getId())) + "," + escapeCsv(t.getName()) + "," + escapeCsv(t.getDefinition()) + "," + escapeCsv(t.getCategory()) + "," + t.getCreatedAt() + ",,,\n");
                } else {
                    for (Reference r : refs) {
                        bw.write(escapeCsv(String.valueOf(t.getId())) + "," + escapeCsv(t.getName()) + "," + escapeCsv(t.getDefinition()) + "," + escapeCsv(t.getCategory()) + "," + t.getCreatedAt() + "," + escapeCsv(String.valueOf(r.getId())) + "," + escapeCsv(r.getTitle()) + "," + escapeCsv(r.getUrl()) + "\n");
                    }
                }
            }
            bw.close();
            return f.getAbsolutePath();
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    // Export to a standalone copy of the SQLite DB file (copy of chemistry.db)
    public String exportToSqlite() {
        return exportToSqlite("", "");
    }

    public String exportToSqlite(String subdir, String filename) {
        return exportToSqlite(subdir, filename, true);
    }

    public String exportToSqlite(String subdir, String filename, boolean usePublic) {
        try {
            File src = ctx.getDatabasePath("chemistry.db");
            if (src == null || !src.exists()) return null;
            File d = getExportDir(subdir);
            if (usePublic) d = getExportDir(subdir, true);
            else d = getExportDir(subdir, false);
            if (!d.exists() && !d.mkdirs()) return null;
            String name = (filename != null && filename.length() > 0) ? filename : ("chemistry_export_" + System.currentTimeMillis() + ".db");
            if (!name.endsWith(".db")) name = name + ".db";
            File dst = new File(d, name);
            copyFile(src, dst);
            return dst.getAbsolutePath();
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    private File getExportDir(String subdir) {
        return getExportDir(subdir, true);
    }

    private File getExportDir(String subdir, boolean usePublic) {
        File base = null;
        if (usePublic) {
            try {
                // Try to use the public Documents directory
                File docs = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOCUMENTS);
                if (docs != null) {
                    base = new File(docs, "kamuskimia_exports");
                }
            } catch (Exception ex) {
                // ignore and fallback
                base = null;
            }
        }

        // Fallback to app-specific external files directory
        if (base == null) {
            base = ctx.getExternalFilesDir("exports");
            if (base == null) base = new File(ctx.getFilesDir(), "exports");
        }

        if (subdir != null && subdir.length() > 0) {
            return new File(base, subdir);
        }
        return base;
    }

    private void copyFile(File src, File dst) throws Exception {
        java.io.FileInputStream in = new java.io.FileInputStream(src);
        java.io.FileOutputStream out = new java.io.FileOutputStream(dst);
        byte[] buf = new byte[8192];
        int len;
        while ((len = in.read(buf)) > 0) {
            out.write(buf, 0, len);
        }
        in.close();
        out.close();
    }

    private String escapeCsv(String s) {
        if (s == null) return "";
        String out = s.replace("\"", "\"\"");
        if (out.contains(",") || out.contains("\n") || out.contains("\r") || out.contains("\"")) {
            out = "\"" + out + "\"";
        }
        return out;
    }
}
