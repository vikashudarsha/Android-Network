package com.vu.androidnetwork.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.vu.androidnetwork.R;
import com.vu.androidnetwork.client.RetrofitClient;
import com.vu.androidnetwork.model.User;
import com.vu.androidnetwork.service.UserService;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private Button httpUrlBtn, requestBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        this.httpUrlBtn = findViewById(R.id.httpUrlBtn);
        httpUrlBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
             requestUserData();
            }
        });
        this.requestBtn = findViewById(R.id.requestBtn);
        requestBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
              getAllUserData();
            }
        });
    }
    /// Retrofit
    private void getAllUserData(){
        /// Timing resources use(automatically close venv)
        try (ExecutorService service = Executors.newSingleThreadExecutor()){
           UserService userService = RetrofitClient.getInstance().create(UserService.class);
            Call<List<User>> call = userService.getAllUsers();
            call.enqueue(new Callback<List<User>>() {
                @Override
                public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                    if (response.isSuccessful()){
                        List<User> users = response.body();
                        if (users != null){
                            for (User user : users){
                                Log.d(MainActivity.class.getSimpleName(), "Name: "+ user.getName());
                                Log.d(MainActivity.class.getSimpleName(), "Email: "+user.getEmail());

                            }
                        }
                    }

                }

                @Override
                public void onFailure(Call<List<User>> call, Throwable t) {
                    Log.e(MainActivity.class.getSimpleName(), "RETROFIT_FAILURE: "+t.getMessage());

                }
            });
        }
    }
    /// HttpURLConnection
    private static final  int SUCCESS_CODE = 200;
    private  void requestUserData(){
        try(ExecutorService executorService = Executors.newSingleThreadExecutor()) {
            executorService.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        URL url = new URL("https://jsonplaceholder.typicode.com/users/1");
                        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                        connection.setRequestMethod("GET");
                        connection.setConnectTimeout(10000);
                        connection.setReadTimeout(10000);
                        int responseCode = connection.getResponseCode();
                        if (responseCode == SUCCESS_CODE){
                            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                            StringBuilder sb = new StringBuilder();
                            String line;
                            while ((line = bufferedReader.readLine()) !=null){
                                sb.append(line);
                            }
                            Log.d(MainActivity.class.getSimpleName(), "responseCode:" + sb.toString());
                            JSONObject jsonObject = new JSONObject(sb.toString());
                            String name = jsonObject.getString("name");
                            Log.d(MainActivity.class.getSimpleName(), "Name: " +name);
                        }


                    } catch (IOException | JSONException e) {
                        throw new RuntimeException(e);
                    }

                }
            });
        }
    }
}