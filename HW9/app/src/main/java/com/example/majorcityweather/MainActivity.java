package com.example.majorcityweather;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private Spinner citySpinner;
    private Button weatherButton;
    private ProgressBar progressBar;
    private TextView resultText;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // 各縣市代表地點座標：縣市政府所在地或題目指定的代表市鎮
    private final City[] cities = new City[] {
        new City("台北市 Taipei", 25.0330, 121.5654),
        new City("新北市 New Taipei City", 25.0169, 121.4627),
        new City("桃園市 Taoyuan City", 24.9937, 121.3010),
        new City("新竹市 Hsinchu City", 24.8138, 120.9675),
        new City("苗栗縣 Miaoli County（苗栗市）", 24.5602, 120.8214),
        new City("台中市 Taichung City", 24.1477, 120.6736),
        new City("彰化縣 Changhua County（彰化市）", 24.0717, 120.5414),
        new City("南投縣 Nantou County（南投市）", 23.9157, 120.6639),
        new City("雲林縣 Yunlin County（斗六市）", 23.7092, 120.4313),
        new City("嘉義市 Chiayi City", 23.4801, 120.4491),
        new City("台南市 Tainan City", 22.9999, 120.2269),
        new City("高雄市 Kaohsiung City", 22.6273, 120.3014),
        new City("屏東縣 Pingtung County（屏東市）", 22.6761, 120.4942),
        new City("宜蘭縣 Yilan County（宜蘭市）", 24.7570, 121.7530),
        new City("花蓮縣 Hualien County（花蓮市）", 23.9871, 121.6015),
        new City("台東縣 Taitung County（台東市）", 22.7554, 121.1500),
        new City("基隆市 Keelung City", 25.1276, 121.7392),
        new City("澎湖縣 Penghu County（馬公市）", 23.5711, 119.5793),
        new City("金門縣 Kinmen County（金城鎮）", 24.4321, 118.3171),
        new City("連江縣 Lienchiang County（南竿）", 26.1605, 119.9499)
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        citySpinner = findViewById(R.id.citySpinner);
        weatherButton = findViewById(R.id.weatherButton);
        progressBar = findViewById(R.id.progressBar);
        resultText = findViewById(R.id.resultText);

        String[] names = new String[cities.length];
        for (int i = 0; i < cities.length; i++) names[i] = cities[i].name;

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        citySpinner.setAdapter(adapter);

        weatherButton.setOnClickListener(v -> loadWeather());
    }

    private void loadWeather() {
        final City city = cities[citySpinner.getSelectedItemPosition()];
        weatherButton.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        resultText.setText("正在取得 " + city.name + " 的天氣資料…");

        executor.execute(() -> {
            try {
                String urlText = "https://api.open-meteo.com/v1/forecast?latitude="
                    + city.latitude + "&longitude=" + city.longitude
                    + "&current=temperature_2m,relative_humidity_2m,weather_code"
                    + "&timezone=Asia%2FTaipei";
                HttpURLConnection connection = (HttpURLConnection) new URL(urlText).openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int status = connection.getResponseCode();
                if (status != 200) throw new Exception("伺服器回應錯誤：" + status);

                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), "UTF-8"));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) response.append(line);
                reader.close();
                connection.disconnect();

                JSONObject current = new JSONObject(response.toString()).getJSONObject("current");
                double temperature = current.getDouble("temperature_2m");
                int humidity = current.getInt("relative_humidity_2m");
                int code = current.getInt("weather_code");
                String time = current.optString("time", "");
                String description = weatherDescription(code);

                String output = "目前天氣\\n" + city.name
                    + "\\n\\n氣溫：" + temperature + " °C"
                    + "\\n相對濕度：" + humidity + "%"
                    + "\\n天氣狀況：" + description
                    + "\\n\\n資料時間：" + time
                    + "\\n資料來源：Open-Meteo";

                runOnUiThread(() -> {
                    resultText.setText(output);
                    progressBar.setVisibility(View.GONE);
                    weatherButton.setEnabled(true);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    resultText.setText("無法取得天氣資料。\\n請確認網路連線後再試一次。\\n\\n原因：" + e.getMessage());
                    progressBar.setVisibility(View.GONE);
                    weatherButton.setEnabled(true);
                    Toast.makeText(this, "天氣查詢失敗", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private String weatherDescription(int code) {
        if (code == 0) return "晴朗";
        if (code == 1 || code == 2) return "大致晴朗／局部多雲";
        if (code == 3) return "陰天";
        if (code == 45 || code == 48) return "有霧";
        if (code >= 51 && code <= 57) return "毛毛雨";
        if (code >= 61 && code <= 67) return "下雨";
        if (code >= 71 && code <= 77) return "降雪";
        if (code >= 80 && code <= 82) return "陣雨";
        if (code == 85 || code == 86) return "陣雪";
        if (code >= 95) return "雷雨";
        return "天氣資訊";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    private static class City {
        final String name;
        final double latitude;
        final double longitude;

        City(String name, double latitude, double longitude) {
            this.name = name;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }
}
