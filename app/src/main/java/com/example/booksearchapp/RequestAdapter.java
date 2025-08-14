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

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.VH> {

    public interface RequestAction {
        void onApprove(RequestItem r);
        void onDeny(RequestItem r);
    }

    private final List<RequestItem> items = new ArrayList<>();
    private final RequestAction action;

    public RequestAdapter(RequestAction action) { this.action = action; }

    public void setItems(List<RequestItem> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtUser, txtTitle, txtIssue, txtReturn;
        Button btnApprove, btnDeny;
        VH(@NonNull View v) {
            super(v);
            txtUser = v.findViewById(R.id.txtReqUser);
            txtTitle = v.findViewById(R.id.txtReqTitle);
            txtIssue = v.findViewById(R.id.txtReqIssue);
            txtReturn = v.findViewById(R.id.txtReqReturn);
            btnApprove = v.findViewById(R.id.btnApprove);
            btnDeny = v.findViewById(R.id.btnDeny);
        }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_request, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        RequestItem r = items.get(pos);
        h.txtUser.setText(r.username != null ? ("@" + r.username) : "@");
        h.txtTitle.setText(r.book_title != null ? r.book_title : "(unknown)");
        h.txtIssue.setText("Issue: " + (r.issue_date != null ? r.issue_date : "-"));
        h.txtReturn.setText("Return: " + (r.return_date != null ? r.return_date : "-"));
        h.btnApprove.setOnClickListener(v -> { if (action != null) action.onApprove(r); });
        h.btnDeny.setOnClickListener(v -> { if (action != null) action.onDeny(r); });
    }

    @Override public int getItemCount() { return items.size(); }
}
