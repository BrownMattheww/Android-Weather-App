package uk.ac.hope.mcse.android.coursework;

import java.util.List;

public class WeatherResponse {
    public String name; // Place name
    public Main main;
    public List<Weather> weather;
    public Wind wind;
    public Clouds clouds;
    public int visibility;

    public static class Main {
        public float temp;
        public int humidity;
        public int pressure;
    }

    public static class Weather {
        public String main;
        public String description;
    }

    public static class Wind {
        public float speed;
    }

    public static class Clouds {
        public int all; // Cloudiness in %
    }
}
