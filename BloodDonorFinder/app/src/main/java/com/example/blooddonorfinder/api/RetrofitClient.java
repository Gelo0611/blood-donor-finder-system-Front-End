package com.example.blooddonorfinder.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {


    public static final String BASE_URL = "http://10.0.2.2/blood-donor-finder/public/";
    //public static final String BASE_URL = "http://192.168.1.9/blood-donor-finder/public/";
    //public static final String BASE_URL = "http://172.16.44.121/blood-donor-finder/public/";
    private static Retrofit retrofit = null;

    public static ApiService getApiService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}