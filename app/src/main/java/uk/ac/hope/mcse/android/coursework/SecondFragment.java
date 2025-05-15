package uk.ac.hope.mcse.android.coursework;

import android.annotation.SuppressLint;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;


import java.io.IOException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import uk.ac.hope.mcse.android.coursework.databinding.FragmentSecondBinding;

public class SecondFragment extends Fragment {

    private FragmentSecondBinding binding;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentSecondBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String cityName = "Unknown";
        if (getArguments() != null) {
            cityName = getArguments().getString("city", "Unknown");
        }

        binding.tvCity.setText(cityName);

        Geocoder geocoder = new Geocoder(requireContext());
        try {
            List<Address> addresses = geocoder.getFromLocationName(cityName, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                double latitude = address.getLatitude();
                double longitude = address.getLongitude();

                fetchWeatherData(latitude, longitude);

            } else {
                Log.e("Geocoder", "No address found");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //API Call
    private void fetchWeatherData(double latitude, double longitude) {
        WeatherService service = ApiClient.getClient().create(WeatherService.class);
        String apiKey = "6576a76e17353962d0aaea9389301ca1";
        Call<WeatherResponse> call = service.getWeatherByCoordinates(
                latitude,
                longitude,
                "metric",
                apiKey
        );

        //Fetch details from API and Set and Log Variables
        call.enqueue(new Callback<WeatherResponse>() {
            @SuppressLint({"SetTextI18n", "DefaultLocale"})
            @Override
            public void onResponse(@NonNull Call<WeatherResponse> call, Response<WeatherResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    WeatherResponse weather = response.body();

                    String city = weather.name;
                    float temp = weather.main.temp;
                    int humidity = weather.main.humidity;
                    float windSpeed = weather.wind.speed;
                    String description = weather.weather != null && !weather.weather.isEmpty()
                            ? weather.weather.get(0).description
                            : "N/A";
                    int visibility = weather.visibility;

                    binding.tvCity.setText(city);
                    binding.tvTemperature.setText(String.format("%.1f°C", temp));
                    binding.tvDescription.setText(description);
                    binding.tvHumidity.setText("Humidity\n" + humidity + "%");
                    binding.tvWind.setText("Wind\n" + windSpeed + " m/s");
                    binding.tvVisibility.setText("Visibility\n" + visibility + " m");

                    updateBackground(description);

                } else {
                    Log.e("API", "Response failed: " + response.message());
                }
            }

            //Check if API call Worked
            @Override
            public void onFailure(@NonNull Call<WeatherResponse> call, Throwable t) {
                Log.e("API", "Call failed: " + t.getMessage());
            }
        });
    }

    private void updateBackground(String weatherDescription){
        String desc = weatherDescription.toLowerCase();

        if (desc.contains("rain")) {
            binding.getRoot().setBackgroundResource(R.drawable.rainy_background);
            binding.ivWeatherIcon.setImageResource(R.drawable.rainy);
        }
        if (desc.contains("clear")) {
            binding.getRoot().setBackgroundResource(R.drawable.sunny_background);
            binding.ivWeatherIcon.setImageResource(R.drawable.sunny);
        }
        if (desc.contains("cloud")) {
            binding.getRoot().setBackgroundResource(R.drawable.cloudy_background);
            binding.ivWeatherIcon.setImageResource(R.drawable.cloudy);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
