package doan.cuoiky.webmvc.config;

import com.google.gson.GsonBuilder;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

public class APIClient {

    private static Retrofit retrofit = null;

    /** Địa chỉ backend, đổi bằng biến môi trường BACKEND_BASE_URL (dùng khi chạy Docker) */
    private static String baseUrl() {
        String url = System.getenv().getOrDefault("BACKEND_BASE_URL", "http://localhost:8888/");
        return url.endsWith("/") ? url : url + "/";
    }

    public static Retrofit getClient() {
        if (retrofit == null) {

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)

                    .connectTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(120, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .callTimeout(180, TimeUnit.SECONDS)

                    .retryOnConnectionFailure(true)

                    .protocols(Arrays.asList(Protocol.HTTP_1_1))

                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl())
                    .addConverterFactory(
                            GsonConverterFactory.create(
                                    new GsonBuilder().setDateFormat("dd/MM/yyyy").create()
                            )
                    )
                    .client(client)
                    .build();
        }
        return retrofit;
    }
}
