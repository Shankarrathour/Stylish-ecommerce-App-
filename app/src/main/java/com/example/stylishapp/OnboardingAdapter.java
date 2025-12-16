package com.example.stylishapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder> {

    private List<OnboardingItem> list;

    public OnboardingAdapter(List<OnboardingItem> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public OnboardingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_onboarding, parent, false);   // your single-page layout
        return new OnboardingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OnboardingViewHolder holder, int position) {
        OnboardingItem item = list.get(position);
        holder.imgOnboard.setImageResource(item.getImageRes());
        holder.txtTitle.setText(item.getTitle());
        holder.txtDesc.setText(item.getDescription());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class OnboardingViewHolder extends RecyclerView.ViewHolder {
        ImageView imgOnboard;
        TextView txtTitle, txtDesc;

        OnboardingViewHolder(@NonNull View itemView) {
            super(itemView);
            imgOnboard = itemView.findViewById(R.id.imgOnboarding);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtDesc = itemView.findViewById(R.id.txtDesc);
        }
    }
}
