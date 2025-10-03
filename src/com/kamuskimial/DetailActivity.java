package com.kamuskimial;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class DetailActivity extends Activity {
    private DBHelper db;
    private long termId = -1;
    private TextView tvName, tvCategory, tvDefinition;
    private TextView tvRefsLabel;
    private LinearLayout refListContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_detail);

            db = new DBHelper(this);
            tvName = findViewById(R.id.tvDetailName);
            tvCategory = findViewById(R.id.tvDetailCategory);
            tvDefinition = findViewById(R.id.tvDetailDefinition);
            tvRefsLabel = findViewById(R.id.tvRefsLabel);
            refListContainer = findViewById(R.id.refListContainer);

            Button btnEdit = findViewById(R.id.btnEdit);
            Button btnDelete = findViewById(R.id.btnDelete);

            Intent i = getIntent();
            if (i != null && i.hasExtra("term_id")) {
                termId = i.getLongExtra("term_id", -1);
            }

            btnEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (termId >= 0) {
                        Intent it = new Intent(DetailActivity.this, AddEditActivity.class);
                        it.putExtra(AddEditActivity.EXTRA_TERM_ID, termId);
                        startActivity(it);
                    }
                }
            });

            btnDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmDelete();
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
        loadTerm();
    }

    private void loadTerm() {
        if (termId < 0) return;
        Term t = db.getTerm(termId);
        if (t == null) {
            Toast.makeText(this, "Term not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        tvName.setText(t.getName());
        String cat = t.getCategory();
        tvCategory.setText(cat == null || cat.length() == 0 ? "" : cat);
        tvDefinition.setText(t.getDefinition());
        // load references
        refListContainer.removeAllViews();
        for (Reference r : db.getReferencesForTerm(termId)) {
            TextView tv = new TextView(this);
            String title = (r.getTitle() == null || r.getTitle().length() == 0) ? r.getUrl() : r.getTitle();
            tv.setText(title);
            tv.setTextColor(0xFF0000EE);
            tv.setPadding(0,8,0,8);
            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Intent browser = new Intent(Intent.ACTION_VIEW, Uri.parse(r.getUrl()));
                        startActivity(browser);
                    } catch (Exception ex) {
                        Toast.makeText(DetailActivity.this, "Unable to open link", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            refListContainer.addView(tv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        tvRefsLabel.setVisibility(refListContainer.getChildCount() > 0 ? View.VISIBLE : View.GONE);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setMessage(getString(R.string.confirm_delete))
                .setPositiveButton(getString(R.string.ok), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        performDelete();
                    }
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void performDelete() {
        if (termId < 0) return;
        int rows = db.deleteTerm(termId);
        if (rows > 0) {
            // delete references too
            db.deleteReferencesForTerm(termId);
            Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Unable to delete", Toast.LENGTH_SHORT).show();
        }
    }
}
