package com.kamuskimial;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

public class AddEditActivity extends Activity {
    public static final String EXTRA_TERM_ID = "term_id";

    private EditText etName, etCategory, etDefinition;
    private LinearLayout refContainer;
    private DBHelper db;
    private long editingId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        db = new DBHelper(this);
        etName = findViewById(R.id.etName);
        etCategory = findViewById(R.id.etCategory);
        etDefinition = findViewById(R.id.etDefinition);
        refContainer = findViewById(R.id.refContainer);
        Button btnAddRef = findViewById(R.id.btnAddRef);
        btnAddRef.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addReferenceRow(null);
            }
        });

        Button btnSave = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);

        Intent i = getIntent();
        if (i != null && i.hasExtra(EXTRA_TERM_ID)) {
            editingId = i.getLongExtra(EXTRA_TERM_ID, -1);
            if (editingId >= 0) loadExisting(editingId);
        }

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTerm();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void loadExisting(long id) {
        Term t = db.getTerm(id);
        if (t != null) {
            etName.setText(t.getName());
            etCategory.setText(t.getCategory());
            etDefinition.setText(t.getDefinition());
            // load references
            refContainer.removeAllViews();
            for (Reference r : db.getReferencesForTerm(id)) {
                addReferenceRow(r);
            }
        }
    }

    private void saveTerm() {
        String name = etName.getText().toString().trim();
        String def = etDefinition.getText().toString().trim();
        String cat = etCategory.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Please enter a term name");
            etName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(def)) {
            etDefinition.setError("Please enter a definition");
            etDefinition.requestFocus();
            return;
        }

        Term t = new Term();
        t.setName(name);
        t.setDefinition(def);
        t.setCategory(cat);
        t.setCreatedAt(System.currentTimeMillis());

        long result;
        if (editingId >= 0) {
            t.setId(editingId);
            int rows = db.updateTerm(t);
            if (rows == -1) {
                Toast.makeText(this, "Duplicate term name.", Toast.LENGTH_SHORT).show();
                return;
            }
            result = rows > 0 ? editingId : -1;
        } else {
            result = db.insertTerm(t);
            if (result == -2) {
                Toast.makeText(this, "Duplicate term name.", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (result > 0 || result == editingId) {
            long termId = (editingId >= 0) ? editingId : result;
            // save references: delete old refs if editing then add the new ones
            if (editingId >= 0) {
                db.deleteReferencesForTerm(termId);
            }
            saveReferencesForTerm(termId);
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Unable to save", Toast.LENGTH_SHORT).show();
        }
    }

    private void addReferenceRow(final Reference r) {
        final View row = LayoutInflater.from(this).inflate(R.layout.ref_item, refContainer, false);
        final EditText etRefTitle = row.findViewById(R.id.etRefTitle);
        final EditText etRefUrl = row.findViewById(R.id.etRefUrl);
        Button btnRemove = row.findViewById(R.id.btnRemoveRef);

        if (r != null) {
            etRefTitle.setText(r.getTitle());
            etRefUrl.setText(r.getUrl());
            row.setTag(r.getId());
        }

        btnRemove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Object tag = row.getTag();
                if (tag instanceof Long) {
                    long refId = (Long) tag;
                    db.deleteReference(refId);
                }
                refContainer.removeView(row);
            }
        });

        refContainer.addView(row);
    }

    private void saveReferencesForTerm(long termId) {
        int count = refContainer.getChildCount();
        for (int i = 0; i < count; i++) {
            View row = refContainer.getChildAt(i);
            EditText etRefTitle = row.findViewById(R.id.etRefTitle);
            EditText etRefUrl = row.findViewById(R.id.etRefUrl);
            String title = etRefTitle.getText().toString().trim();
            String url = etRefUrl.getText().toString().trim();
            if (title.length() == 0 && url.length() == 0) continue; // skip empty
            // basic URL normalization
            if (url.length() > 0 && !url.startsWith("http://") && !url.startsWith("https://")) {
                url = "http://" + url;
            }
            Reference ref = new Reference();
            ref.setTermId(termId);
            ref.setTitle(title);
            ref.setUrl(url);
            db.addReference(ref);
        }
    }
}
