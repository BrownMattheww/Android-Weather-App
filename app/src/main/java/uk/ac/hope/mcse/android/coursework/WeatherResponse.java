package uk.ac.hope.mcse.android.coursework;

public class WeatherResponse {
    public Current current;

    public class Current {
        public float temp;
        public int humidity;
        public float wind_speed;
        public float uvi;
    }
}
