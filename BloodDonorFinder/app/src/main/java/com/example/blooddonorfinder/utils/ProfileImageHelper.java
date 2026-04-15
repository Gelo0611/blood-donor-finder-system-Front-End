package com.example.blooddonorfinder.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.example.blooddonorfinder.R;
import com.example.blooddonorfinder.api.RetrofitClient;

public class ProfileImageHelper {

    private static final String PREF_NAME = "user_session";
    private static final String KEY_PROFILE_PICTURE = "profile_picture";

    public static void saveProfilePicture(Context context, String profilePicturePath) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_PROFILE_PICTURE, profilePicturePath).apply();
    }

    public static String getProfilePicture(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_PROFILE_PICTURE, "");
    }

    public static void loadProfilePicture(Context context, ImageView imageView) {
        String profilePicture = getProfilePicture(context);
        loadProfilePictureFromPath(context, imageView, profilePicture);
    }

    public static void loadProfilePictureFromPath(Context context, ImageView imageView, String profilePicturePath) {
        if (profilePicturePath == null || profilePicturePath.trim().isEmpty()) {
            Log.d("PROFILE_DEBUG", "profilePicturePath is empty");
            imageView.setImageResource(R.drawable.profile_placeholder);
            return;
        }

        String cleanPath = profilePicturePath.trim().replace("\\", "/");

        while (cleanPath.startsWith("/")) {
            cleanPath = cleanPath.substring(1);
        }

        String baseUrl = RetrofitClient.BASE_URL;
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/";
        }

        String tempImageUrl;

        if (cleanPath.startsWith("http://") || cleanPath.startsWith("https://")) {
            tempImageUrl = cleanPath;
        } else if (cleanPath.startsWith("storage/")) {
            tempImageUrl = baseUrl + cleanPath;
        } else if (cleanPath.startsWith("uploads/")) {
            tempImageUrl = baseUrl + "storage/" + cleanPath;
        } else if (cleanPath.startsWith("public/storage/")) {
            tempImageUrl = baseUrl + cleanPath.replaceFirst("public/", "");
        } else {
            tempImageUrl = baseUrl + "storage/uploads/profile_pictures/" + cleanPath;
        }

        final String imageUrl = tempImageUrl + (tempImageUrl.contains("?") ? "&" : "?") + "t=" + System.currentTimeMillis();

        Log.d("PROFILE_DEBUG", "Saved profile path: " + profilePicturePath);
        Log.d("PROFILE_DEBUG", "Normalized path: " + cleanPath);
        Log.d("PROFILE_DEBUG", "Final image URL: " + imageUrl);

        Glide.with(context)
                .load(imageUrl)
                .circleCrop()
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .skipMemoryCache(true)
                .placeholder(R.drawable.profile_placeholder)
                .error(R.drawable.profile_placeholder)
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        Log.e("PROFILE_DEBUG", "Glide load failed for URL: " + imageUrl, e);
                        imageView.setImageResource(R.drawable.profile_placeholder);
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        Log.d("PROFILE_DEBUG", "Glide load success for URL: " + imageUrl);
                        return false;
                    }
                })
                .into(imageView);
    }
}