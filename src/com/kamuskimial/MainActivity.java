package com.kamuskimial;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.view.View;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;

public class MainActivity extends Activity {
    private DBHelper db;
    private TermAdapter adapter;
    private ListView listView;
    private TextView emptyView;
    private static final int REQ_WRITE = 1001;
    // pending export parameters when requesting permission
    private String pendingFormat;
    private String pendingSubdir;
    private String pendingFilename;
    private boolean pendingUsePublic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_main);

            db = new DBHelper(this);
            adapter = new TermAdapter(this);

            listView = findViewById(R.id.listView);
            listView.setAdapter(adapter);

            emptyView = findViewById(R.id.emptyView);

            SearchView sv = findViewById(R.id.searchView);
            sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    performSearch(query);
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    performSearch(newText);
                    return true;
                }
            });

            Button btnAdd = findViewById(R.id.btnAdd);
            btnAdd.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent i = new Intent(MainActivity.this, AddEditActivity.class);
                    startActivity(i);
                }
            });

            Button btnExport = findViewById(R.id.btnExport);
            btnExport.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showExportDialog();
                }
            });

            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    Term t = adapter.getItemAt(position);
                    Intent i = new Intent(MainActivity.this, DetailActivity.class);
                    i.putExtra("term_id", t.getId());
                    startActivity(i);
                }
            });
        } catch (Exception ex) {
            ex.printStackTrace();
            Toast.makeText(this, "Startup error: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void performSearch(String q) {
        List<Term> results;
        if (q == null || q.trim().length() == 0) {
            results = db.getAllTerms();
        } else {
            results = db.searchTerms(q);
        }
        adapter.setItems(results);
        emptyView.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void refreshList() {
        performSearch("");
    }

    private void showExportDialog() {
        final String[] options = new String[]{"JSON", "CSV", "SQLite DB"};
        new AlertDialog.Builder(this)
                .setTitle("Export format")
                .setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String fmt = options[which];
                        // Prompt for directory (subfolder) and filename
                        showExportOptionsInput(fmt);
                    }
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void showExportOptionsInput(final String format) {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        final android.widget.EditText etDir = new android.widget.EditText(this);
        etDir.setHint("Subfolder (optional)");
        final android.widget.EditText etName = new android.widget.EditText(this);
        etName.setHint("Filename (optional)");
        layout.setPadding(24,12,24,12);
        layout.addView(etDir);
        layout.addView(etName);

        new AlertDialog.Builder(this)
                .setTitle("Export options")
                .setView(layout)
                .setPositiveButton("Export", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String subdir = etDir.getText().toString().trim();
                        String name = etName.getText().toString().trim();
                        attemptExport(format, subdir, name);
                    }
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void attemptExport(String format, String subdir, String filename) {
        boolean wantsPublic = true; // try public Documents by default
        // On older Android versions, ensure we have WRITE_EXTERNAL_STORAGE
        if (Build.VERSION.SDK_INT >= 23 && Build.VERSION.SDK_INT <= 28) {
            if (checkCallingOrSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                // request permission and save pending params
                pendingFormat = format;
                pendingSubdir = subdir;
                pendingFilename = filename;
                pendingUsePublic = true;
                // requestPermissions may not be available at compile time for older compileSdk; call reflectively
                try {
                    java.lang.reflect.Method m = Activity.class.getMethod("requestPermissions", String[].class, int.class);
                    m.invoke(this, new Object[]{new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_WRITE});
                } catch (Exception ex) {
                    // if we cannot request, fallback to exporting to app folder
                    Toast.makeText(this, "Cannot request permission programmatically; exporting to app folder.", Toast.LENGTH_LONG).show();
                    new ExportTask(format, subdir, filename, false).execute();
                }
                return;
            }
        }
        // Start export; if it fails due to permission on newer devices we'll fallback inside ExportTask
        new ExportTask(format, subdir, filename, wantsPublic).execute();
    }

    private class ExportTask extends AsyncTask<Void, Void, String> {
        private final String format;
        private final String subdir;
        private final String filename;
        private final boolean usePublic;

        ExportTask(String format) { this(format, "", "", true); }
        ExportTask(String format, String subdir, String filename) { this(format, subdir, filename, true); }
        ExportTask(String format, String subdir, String filename, boolean usePublic) { this.format = format; this.subdir = subdir; this.filename = filename; this.usePublic = usePublic; }

        @Override
        protected void onPreExecute() {
            Toast.makeText(MainActivity.this, "Starting export...", Toast.LENGTH_SHORT).show();
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                ExportHelper helper = new ExportHelper(MainActivity.this, db);
                String out = null;
                if ("JSON".equals(format)) out = helper.exportToJson(subdir, filename, usePublic);
                else if ("CSV".equals(format)) out = helper.exportToCsv(subdir, filename, usePublic);
                else out = helper.exportToSqlite(subdir, filename, usePublic);

                // If attempt to use public storage failed (null) and we had requested public, try fallback to app dir
                if (out == null && usePublic) {
                    // try again but force app-specific folder
                    if ("JSON".equals(format)) return helper.exportToJson(subdir, filename, false);
                    if ("CSV".equals(format)) return helper.exportToCsv(subdir, filename, false);
                    return helper.exportToSqlite(subdir, filename, false);
                }
                return out;
            } catch (Exception ex) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(String path) {
            if (path != null) {
                Toast.makeText(MainActivity.this, "Export saved: " + path, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(MainActivity.this, "Export failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_WRITE) {
            boolean granted = grantResults != null && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if (granted) {
                // proceed with pending using public
                if (pendingFormat != null) {
                    new ExportTask(pendingFormat, pendingSubdir == null ? "" : pendingSubdir, pendingFilename == null ? "" : pendingFilename, true).execute();
                }
            } else {
                Toast.makeText(this, "Permission denied — exporting to app folder instead.", Toast.LENGTH_LONG).show();
                if (pendingFormat != null) {
                    new ExportTask(pendingFormat, pendingSubdir == null ? "" : pendingSubdir, pendingFilename == null ? "" : pendingFilename, false).execute();
                }
            }
            // clear pending
            pendingFormat = null; pendingSubdir = null; pendingFilename = null; pendingUsePublic = false;
        }
    }
}