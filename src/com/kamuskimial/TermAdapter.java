package com.kamuskimial;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class TermAdapter extends BaseAdapter {
    private final Context context;
    private final List<Term> items = new ArrayList<>();

    public TermAdapter(Context context) {
        this.context = context;
    }

    public void setItems(List<Term> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    public Term getItemAt(int position) {
        return items.get(position);
    }

    @Override
    public int getCount() { return items.size(); }

    @Override
    public Term getItem(int position) { return items.get(position); }

    @Override
    public long getItemId(int position) { return items.get(position).getId(); }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_term, parent, false);
            h = new ViewHolder();
            h.tvName = convertView.findViewById(R.id.tvName);
            h.tvPreview = convertView.findViewById(R.id.tvPreview);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        Term t = items.get(position);
        h.tvName.setText(t.getName());
        String def = t.getDefinition();
        if (def == null) def = "";
        h.tvPreview.setText(def.length() > 200 ? def.substring(0, 200) + "..." : def);

        return convertView;
    }

    private static class ViewHolder {
        TextView tvName;
        TextView tvPreview;
    }
}
