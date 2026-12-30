package com.example.reparation;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import java.util.List;

public final class ComponentAdapter extends BaseAdapter {
    private final Context context;
    private final List<ComponentItem> items;
    private OnSelectionChangedListener selectionChangedListener;

    public ComponentAdapter(Context context, List<ComponentItem> items) {
        this.context = context;
        this.items = items;
    }

    public void setOnSelectionChangedListener(OnSelectionChangedListener listener) {
        selectionChangedListener = listener;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public ComponentItem getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        RowHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_component, parent, false);
            holder = new RowHolder(
                    convertView.findViewById(R.id.componentCheckBox),
                    convertView.findViewById(R.id.packageView),
                    convertView.findViewById(R.id.detailsView));
            convertView.setTag(holder);
        } else {
            holder = (RowHolder) convertView.getTag();
        }

        ComponentItem item = items.get(position);
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(item.selected);
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            item.selected = isChecked;
            notifySelectionChanged();
        });
        convertView.setOnClickListener(v -> {
            item.selected = !item.selected;
            holder.checkBox.setChecked(item.selected);
            notifySelectionChanged();
        });
        holder.packageView.setText(item.packageName);

        String componentState = item.error == null ? RootCommands.stateName(item.componentState) : item.error;
        String applicationState = RootCommands.stateName(item.applicationState);
        holder.detailsView.setText(item.className + "\nComposant : " + componentState + "\nPaquet : " + applicationState);
        return convertView;
    }

    private void notifySelectionChanged() {
        if (selectionChangedListener != null) {
            selectionChangedListener.onSelectionChanged();
        }
    }

    public interface OnSelectionChangedListener {
        void onSelectionChanged();
    }

    private static final class RowHolder {
        final CheckBox checkBox;
        final TextView packageView;
        final TextView detailsView;

        RowHolder(CheckBox checkBox, TextView packageView, TextView detailsView) {
            this.checkBox = checkBox;
            this.packageView = packageView;
            this.detailsView = detailsView;
        }
    }
}
