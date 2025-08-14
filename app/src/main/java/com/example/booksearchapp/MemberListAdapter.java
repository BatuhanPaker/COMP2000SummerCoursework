package com.example.booksearchapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class MemberListAdapter extends RecyclerView.Adapter<MemberListAdapter.VH> {

    public interface OnMemberClick {
        void onClick(Member m);
    }

    private final List<Member> items = new ArrayList<>();
    private final OnMemberClick listener;

    public MemberListAdapter(OnMemberClick listener) { this.listener = listener; }

    public void setItems(List<Member> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    public void filter(String q) {

        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtName, txtUsername, txtEmail;
        VH(@NonNull View v) {
            super(v);
            txtName = v.findViewById(R.id.txtName);
            txtUsername = v.findViewById(R.id.txtUsername);
            txtEmail = v.findViewById(R.id.txtEmail);
        }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_member, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        Member m = items.get(pos);
        h.txtName.setText((m.firstname != null ? m.firstname : "") + " " + (m.lastname != null ? m.lastname : ""));
        h.txtUsername.setText(m.username != null ? "@" + m.username : "@");
        h.txtEmail.setText(m.email != null ? m.email : "");
        h.itemView.setOnClickListener(v -> { if (listener != null) listener.onClick(m); });
    }

    @Override public int getItemCount() { return items.size(); }

    public Member getItem(int position) { return items.get(position); }
    public List<Member> getItems() { return new ArrayList<>(items); }
}
