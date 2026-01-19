package com.wilson.dispatchintakescanner.Utilities;

import android.content.Context;
import android.database.Cursor;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class PostScannedData extends AsyncTask<String, Void, Boolean> {
    DBHelper mydb;
    String mdate;
    //String farm;

    private Context context;

    public PostScannedData(Context context) {
        this.context = context;
    }

    @Override
    protected Boolean doInBackground(String... params) {

        String farm = params[0];
        mdate = params[1];
        Log.e("myfarm",farm);
        Log.e("mydate",mdate);
        //Toast.makeText(context, farm, Toast.LENGTH_SHORT).show();
        // Retrieve data from SQLite database
        mydb = new DBHelper(context);
        Cursor cursor = mydb.getDispatchDataToTransfer(mdate);

        JSONArray jsonArray = new JSONArray();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String scanqty = cursor.getString(cursor.getColumnIndex("scanqty"));
                String lineid = cursor.getString(cursor.getColumnIndex("dispatchlineid"));
                if (scanqty != null) {
                    JSONObject jsonObject = new JSONObject();
                    try {

                        jsonObject.put("scanqty", cursor.getString(cursor.getColumnIndex("scanqty")));
                        jsonObject.put("lineid", cursor.getString(cursor.getColumnIndex("dispatchlineid")));
                        jsonObject.put("farm", farm);


                        // Add more columns as needed
                        jsonArray.put(jsonObject);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

            } while (cursor.moveToNext());

            cursor.close();
        }

        // Send data to server using OkHttp
        String serverUrl = "https://www.aaagrowers.co.ke/api/packlist-api-v2.php";
        String jsonData = jsonArray.toString();
        Log.e("myjson",jsonData);

        OkHttpClient client = new OkHttpClient();

        MediaType mediaType = MediaType.parse("application/json");
        RequestBody requestBody = RequestBody.create(mediaType, jsonData);

        Request request = new Request.Builder()
                .url(serverUrl)
                .post(requestBody)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                return true; // Data uploaded successfully
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return false; // Data upload failed
    }

    @Override
    protected void onPostExecute(Boolean success) {
        if (success) {
            Toast.makeText(context, "Data uploaded successfully", Toast.LENGTH_SHORT).show();
            // Update sync status in SQLite database
            // For example, mark the synced records with sync_status = 1
            // db.execSQL("UPDATE your_table SET sync_status = 1 WHERE sync_status = 0");
        } else {
            Toast.makeText(context, "Data upload failed", Toast.LENGTH_SHORT).show();
        }
    }
}