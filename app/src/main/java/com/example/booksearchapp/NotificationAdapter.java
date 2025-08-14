package com.example.booksearchapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.VH> {
    private final List<NotificationItem> items = new ArrayList<>();

    public void setItems(List<NotificationItem> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtMessage, txtWhen;
        VH(@NonNull View v) {
            super(v);
            txtMessage = v.findViewById(R.id.txtMessage);
            txtWhen    = v.findViewById(R.id.txtWhen);
        }
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        NotificationItem n = items.get(pos);
        h.txtMessage.setText(n.message);
        String whenStr = DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM, DateFormat.SHORT).format(new Date(n.when));
        h.txtWhen.setText(whenStr);
    }

    @Override public int getItemCount() { return items.size(); }
}
