
package com.example.facemasktemp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private EditText ipInput;
    private Button readButton;
    private TextView tempText;
    private TextView maskStatusText;
    private Switch maskSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ipInput = findViewById(R.id.edit_ip);
        readButton = findViewById(R.id.btn_read);
        tempText = findViewById(R.id.text_temperature);
        maskStatusText = findViewById(R.id.text_mask_status);
        maskSwitch = findViewById(R.id.switch_mask_manual);

        readButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String ip = ipInput.getText().toString().trim();
                if (ip.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Enter NodeMCU IP", Toast.LENGTH_SHORT).show();
                    return;
                }
                new FetchTemperatureTask().execute(ip);
            }
        });

        maskSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                maskStatusText.setText("Mask detected (manual)");
            } else {
                maskStatusText.setText("No mask detected (manual)");
            }
        });
    }

    // Simple model for JSON returned by NodeMCU
    static class TemperatureResponse {
        float temperature;
    }

    private class FetchTemperatureTask extends AsyncTask<String, Void, TemperatureResponse> {
        private Exception error;

        @Override
        protected TemperatureResponse doInBackground(String... params) {
            String ip = params[0];
            String urlString = "http://" + ip + "/temperature";
            HttpURLConnection conn = null;
            BufferedReader reader = null;
            try {
                URL url = new URL(urlString);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(4000);
                conn.setReadTimeout(4000);
                conn.setRequestMethod("GET");
                conn.connect();

                int responseCode = conn.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw new IOException("HTTP error code: " + responseCode);
                }

                reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }

                String json = sb.toString();
                Gson gson = new Gson();
                return gson.fromJson(json, TemperatureResponse.class);

            } catch (Exception e) {
                error = e;
                return null;
            } finally {
                if (reader != null) {
                    try { reader.close(); } catch (IOException ignored) {}
                }
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }

        @Override
        protected void onPostExecute(TemperatureResponse result) {
            super.onPostExecute(result);
            if (error != null) {
                Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }
            if (result != null) {
                tempText.setText(String.format("Temperature: %.2f °C", result.temperature));
            } else {
                Toast.makeText(MainActivity.this, "No data received", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
