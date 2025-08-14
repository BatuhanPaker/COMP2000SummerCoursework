package com.example.booksearchapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class BookListAdapter extends RecyclerView.Adapter<BookListAdapter.VH> {

    public interface OnBookClick {
        void onClick(BookEntity book);
    }

    private final List<BookEntity> items = new ArrayList<>();
    private final OnBookClick listener;

    public BookListAdapter(OnBookClick listener) {
        this.listener = listener;
    }

    public void submit(List<BookEntity> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtTitle, txtAuthor;
        VH(@NonNull View v) {
            super(v);

            txtTitle = v.findViewById(R.id.txtBookTitleRow);
            txtAuthor = v.findViewById(R.id.txtBookAuthorRow);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_book, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        BookEntity b = items.get(pos);
        h.txtTitle.setText(b.title);
        h.txtAuthor.setText(b.author + (b.available ? " • Available" : " • Unavailable"));
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(b);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
