package com.example.booksearchapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SearchResultsAdapter extends RecyclerView.Adapter<SearchResultsAdapter.VH> {

    public interface OnBookClickListener {
        void onBookClick(Book book);
    }

    private final List<Book> items = new ArrayList<>();
    private final OnBookClickListener listener;

    public SearchResultsAdapter(OnBookClickListener listener){
        this.listener = listener;
    }

    public void setItems(List<Book> list){
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtTitle, txtAuthor;
        Button btnBookNow;

        VH(@NonNull View v){
            super(v);
            txtTitle = v.findViewById(R.id.txtBookTitle);
            txtAuthor = v.findViewById(R.id.txtBookAuthor);
            btnBookNow = v.findViewById(R.id.btnBookNow);
        }
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_result, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Book b = items.get(pos);
        h.txtTitle.setText(b.title);
        h.txtAuthor.setText(b.author);
        h.btnBookNow.setOnClickListener(v -> {
            if (listener != null) listener.onBookClick(b);
        });
    }

    @Override
    public int getItemCount() { return items.size(); }
}
