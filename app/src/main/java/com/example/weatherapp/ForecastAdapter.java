package com.example.weatherapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.List;

public class ForecastAdapter extends RecyclerView.Adapter<ForecastAdapter.ForecastViewHolder> {

    private Context context;
    private List<ForecastItem> forecastItemList;

    public ForecastAdapter(Context context, List<ForecastItem> forecastItemList) {
        this.context = context;
        this.forecastItemList = forecastItemList;
    }

    @NonNull
    @Override
    public ForecastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.forecast_item, parent, false);
        return new ForecastViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ForecastViewHolder holder, int position) {
        ForecastItem forecastItem = forecastItemList.get(position);
        holder.tvForecastTime.setText(forecastItem.getTime());
        holder.tvForecastTemp.setText(forecastItem.getTemperature());
        Picasso.get().load(forecastItem.getIconUrl()).into(holder.ivForecastIcon);
    }

    @Override
    public int getItemCount() {
        return forecastItemList.size();
    }

    public static class ForecastViewHolder extends RecyclerView.ViewHolder {
        TextView tvForecastTime, tvForecastTemp;
        ImageView ivForecastIcon;

        public ForecastViewHolder(@NonNull View itemView) {
            super(itemView);
            tvForecastTime = itemView.findViewById(R.id.tvForecastTime);
            tvForecastTemp = itemView.findViewById(R.id.tvForecastTemp);
            ivForecastIcon = itemView.findViewById(R.id.ivForecastIcon);
        }
    }
}
