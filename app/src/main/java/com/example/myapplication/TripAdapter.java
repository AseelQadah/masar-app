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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Trip> tripList;

    public TripAdapter(Context context, ArrayList<Trip> tripList) {
        this.context = context;
        this.tripList = tripList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_trip_summary_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Trip trip = tripList.get(position);

        holder.tvTripName.setText(trip.getName());

        SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault());
        holder.tvTripDate.setText("Starts: " + sdf.format(new Date(trip.getStartDate())));

        ArrayList<TripItem> route = trip.getRoute();
        int countryCount = route.size();
        int totalDays = 0;
        float totalRating = 0;
        int ratedItemsCount = 0;

        for (TripItem item : route) {
            totalDays += item.getDuration();
            if (item.getRating() > 0) {
                totalRating += item.getRating();
                ratedItemsCount++;
            }
        }

        holder.tvTripSummary.setText(countryCount + " destinations over " + totalDays + " days");

        if (ratedItemsCount > 0) {
            holder.tripRatingBar.setRating(totalRating / ratedItemsCount);
        } else {
            holder.tripRatingBar.setRating(0);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, TripDetailActivity.class);
            intent.putExtra("SELECTED_TRIP", trip);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return tripList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTripName, tvTripDate, tvTripSummary;
        RatingBar tripRatingBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTripName = itemView.findViewById(R.id.tvTripName);
            tvTripDate = itemView.findViewById(R.id.tvTripDate);
            tvTripSummary = itemView.findViewById(R.id.tvTripSummary);
            tripRatingBar = itemView.findViewById(R.id.tripRatingBar);
        }
    }
}
