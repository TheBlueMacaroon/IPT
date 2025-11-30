package com.example.weatherapp;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AppFunction extends AppCompatActivity {

    private EditText etCity;
    private Button btnSearch;
    private ImageView ivWeatherIcon;
    private TextView tvCityName, tvTemperature, tvWeatherCondition, tvHumidity, tvWindSpeed;
    private Toolbar toolbar;
    private RecyclerView rvForecast;
    private ForecastAdapter forecastAdapter;
    private List<ForecastItem> forecastItemList;

    private final String API_KEY = "9FHLvSPJW+L3hDi0a1n3ww==OLZHjysYViK75xo0"; // Replace with your OpenWeatherMap API key

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_function);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        invalidateOptionsMenu();


        etCity = findViewById(R.id.etCity);
        btnSearch = findViewById(R.id.btnSearch);
        ivWeatherIcon = findViewById(R.id.ivWeatherIcon);
        tvCityName = findViewById(R.id.tvCityName);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvWeatherCondition = findViewById(R.id.tvWeatherCondition);
        tvHumidity = findViewById(R.id.tvHumidity);
        tvWindSpeed = findViewById(R.id.tvWindSpeed);

        rvForecast = findViewById(R.id.rvForecast);
        rvForecast.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        forecastItemList = new ArrayList<>();
        forecastAdapter = new ForecastAdapter(this, forecastItemList);
        rvForecast.setAdapter(forecastAdapter);


        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String city = etCity.getText().toString().trim();
                if (!city.isEmpty()) {
                    getWeatherData(city);
                } else {
                    Toast.makeText(AppFunction.this, "Please enter a city name", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_home) {
            Toast.makeText(AppFunction.this, "Home clicked", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_menu) {
            Toast.makeText(AppFunction.this, "Menu clicked", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void getWeatherData(String city) {
        String weatherUrl = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + API_KEY + "&units=metric";
        String forecastUrl = "https://api.openweathermap.org/data/2.5/forecast?q=" + city + "&appid=" + API_KEY + "&units=metric";

        RequestQueue requestQueue = Volley.newRequestQueue(this);

        // Request for current weather
        JsonObjectRequest weatherRequest = new JsonObjectRequest(Request.Method.GET, weatherUrl, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            String cityName = response.getString("name");
                            JSONObject main = response.getJSONObject("main");
                            double temp = main.getDouble("temp");
                            int humidity = main.getInt("humidity");

                            JSONObject wind = response.getJSONObject("wind");
                            double windSpeed = wind.getDouble("speed");

                            JSONObject weather = response.getJSONArray("weather").getJSONObject(0);
                            String weatherCondition = weather.getString("main");
                            String icon = weather.getString("icon");
                            String iconUrl = "https://openweathermap.org/img/wn/" + icon + "@2x.png";

                            tvCityName.setText(cityName);
                            tvTemperature.setText(String.format("%.0f°C", temp));
                            tvWeatherCondition.setText(weatherCondition);
                            tvHumidity.setText("Humidity: " + humidity + "%");
                            tvWindSpeed.setText("Wind: " + windSpeed + " km/h");
                            Picasso.get().load(iconUrl).into(ivWeatherIcon);

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(AppFunction.this, "Error parsing current weather data", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(AppFunction.this, "Error fetching current weather data", Toast.LENGTH_SHORT).show();
                    }
                });

        // Request for forecast
        JsonObjectRequest forecastRequest = new JsonObjectRequest(Request.Method.GET, forecastUrl, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            forecastItemList.clear();
                            JSONArray list = response.getJSONArray("list");
                            for (int i = 0; i < list.length(); i++) {
                                JSONObject item = list.getJSONObject(i);
                                long dt = item.getLong("dt");
                                JSONObject main = item.getJSONObject("main");
                                double temp = main.getDouble("temp");
                                JSONObject weather = item.getJSONArray("weather").getJSONObject(0);
                                String icon = weather.getString("icon");
                                String iconUrl = "https://openweathermap.org/img/wn/" + icon + ".png";

                                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
                                String time = sdf.format(new Date(dt * 1000));

                                forecastItemList.add(new ForecastItem(time, iconUrl, String.format("%.0f°C", temp)));
                            }
                            forecastAdapter.notifyDataSetChanged();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(AppFunction.this, "Error parsing forecast data", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(AppFunction.this, "Error fetching forecast data", Toast.LENGTH_SHORT).show();
                    }
                });

        requestQueue.add(weatherRequest);
        requestQueue.add(forecastRequest);
    }
}
