package uk.ac.hope.mcse.android.coursework;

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
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import uk.ac.hope.mcse.android.coursework.databinding.FragmentSecondBinding;

public class SecondFragment extends Fragment {

    private FragmentSecondBinding binding;
    private String apiKey = "6576a76e17353962d0aaea9389301ca1";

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
            cityName = getArguments().getString("city", "unknown");
        }

        TextView cityTextView = view.findViewById(R.id.tv_city);
        cityTextView.setText(cityName);

        //Geocoder - gets latitude and longitude for API weather call.
        Geocoder geocoder = new Geocoder(requireContext());
        try {
            List<Address> addresses = geocoder.getFromLocationName(cityName, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                double latitude = address.getLatitude();
                double longitude = address.getLongitude();

                Log.d("Geocoder", "Lat: " + latitude + ", Lon: " + longitude);

            } else {
                Log.e("Geocoder", "No address found");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void fetchWeatherData(double latitude, double longitude) {
        WeatherService service = ApiClient.getClient().create(WeatherService.class);
        Call<WeatherResponse> call = service.getWeatherByCoordinates(
                latitude,
                longitude,
                "minutely,hourly",
                "imperial",
                "6576a76e17353962d0aaea9389301ca1"
        );

        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                if (response.isSuccessful() && response.body() != null){
                    WeatherResponse weather = response.body();
                    float temp = weather.current.temp;
                    int humidity = weather.current.humidity;
                    float windSpeed = weather.current.wind_speed;
                    float uv = weather.current.uvi;

                } else {
                    Log.e("API", "Response failed: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {

            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
