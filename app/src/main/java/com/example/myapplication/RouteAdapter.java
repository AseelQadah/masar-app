package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class RouteAdapter extends RecyclerView.Adapter<RouteAdapter.ViewHolder> {

    private Context context;
    private ArrayList<TripItem> routeList;

    public RouteAdapter(Context context, ArrayList<TripItem> routeList) {
        this.context = context;
        this.routeList = routeList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_trip_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TripItem item = routeList.get(position);
        holder.txtCountry.setText(item.getCountryName() + " (" + item.getDuration() + " days)");
        holder.txtStatus.setText(item.isVisited() ? "Status: Visited" : "Status: Pending");
        holder.ratingBar.setRating(item.getRating());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, CountryDetailActivity.class);
            intent.putExtra("ITEM_INDEX", position);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return routeList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtCountry, txtStatus;
        RatingBar ratingBar;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCountry = itemView.findViewById(R.id.txtItemCountry);
            txtStatus = itemView.findViewById(R.id.txtItemStatus);
            ratingBar = itemView.findViewById(R.id.ratingBarItem);
        }
    }
}