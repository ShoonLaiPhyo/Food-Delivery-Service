package com.example.fooddeliveryservice;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class GeocodingUtil {

    public static double[] getLatLng(String address) throws Exception {

        String urlStr =
                "https://nominatim.openstreetmap.org/search"
                        + "?q=" + address.replace(" ", "%20")
                        + "&format=json&limit=1";

        URL url = new URL(urlStr);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestProperty("User-Agent", "JavaFX-App");

        BufferedReader br = new BufferedReader(
                new InputStreamReader(con.getInputStream())
        );

        String json = br.readLine();
        br.close();

        if (json == null || json.equals("[]")) {
            return null;
        }

        String lat = json.split("\"lat\":\"")[1].split("\"")[0];
        String lon = json.split("\"lon\":\"")[1].split("\"")[0];

        return new double[]{
                Double.parseDouble(lat),
                Double.parseDouble(lon)
        };
    }
}

