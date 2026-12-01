package com.kosoo.photoorganizer;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** 미리보기 그리드 어댑터. */
public class PhotoAdapter extends BaseAdapter {

    private final Context ctx;
    private final LayoutInflater inflater;
    private final List<PhotoItem> data = new ArrayList<>();
    private boolean showRegion = true;
    private int thumbSizePx = 320;

    public PhotoAdapter(Context c) {
        this.ctx = c;
        this.inflater = LayoutInflater.from(c);
        this.thumbSizePx = (int) (c.getResources().getDisplayMetrics().density * 104);
    }

    public void setData(List<PhotoItem> items, boolean showRegion) {
        data.clear();
        data.addAll(items);
        this.showRegion = showRegion;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return data.size();
    }

    @Override
    public PhotoItem getItem(int position) {
        return data.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView;
        if (v == null) {
            v = inflater.inflate(R.layout.item_photo, parent, false);
        }
        PhotoItem item = data.get(position);
        ImageView iv = v.findViewById(R.id.ivThumb);
        TextView badge = v.findViewById(R.id.tvBadge);
        TextView manual = v.findViewById(R.id.tvManual);

        Thumbs.load(ctx, item, iv, thumbSizePx);

        String label;
        if (showRegion) {
            label = item.displayRegion() + " > " + item.category;
        } else {
            label = item.category;
        }
        badge.setText(label);
        if (item.manual) {
            manual.setVisibility(View.VISIBLE);
            manual.setText("수동 지정");
        } else {
            manual.setVisibility(View.GONE);
        }
        return v;
    }
}
