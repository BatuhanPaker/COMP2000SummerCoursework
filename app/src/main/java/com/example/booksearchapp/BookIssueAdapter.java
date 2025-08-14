package com.example.booksearchapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;



import java.util.ArrayList;
import java.util.List;

public class BookIssueAdapter extends RecyclerView.Adapter<BookIssueAdapter.VH> {
    private final List<BookIssue> items = new ArrayList<>();

    public void setItems(List<BookIssue> list){
        items.clear(); items.addAll(list); notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tTitle, tIssue, tReturn;
        VH(@NonNull View v){
            super(v);
            tTitle = v.findViewById(R.id.txtTitle);
            tIssue  = v.findViewById(R.id.txtIssue);
            tReturn = v.findViewById(R.id.txtReturn);
        }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_issue, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        BookIssue bi = items.get(pos);
        h.tTitle.setText(bi.book_title);
        h.tIssue.setText("Issue: " + bi.issue_date);
        h.tReturn.setText("Return: " + bi.return_date);
    }

    @Override public int getItemCount() { return items.size(); }
}
