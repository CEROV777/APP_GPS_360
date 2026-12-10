package mx.uth.edu.app_gps_360;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import mx.uth.edu.app_gps_360.dto.AccesoResponse;
import mx.uth.edu.app_gps_360.ws.WebApiAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements Callback<AccesoResponse> {

    public EditText valorUser;
    public EditText valorPassword;
    private ProgressBar progressLogin;
    private Button btnEntrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        valorUser = findViewById(R.id.valorUser);
        valorPassword = findViewById(R.id.valorPassword);

        progressLogin = findViewById(R.id.progressLogin);
        btnEntrar = findViewById(R.id.btnLogin);
    }

    public void validaAcceso(View v) {
        String u = valorUser.getText().toString().trim();
        String p = valorPassword.getText().toString().trim();

        if (u.isEmpty() || p.isEmpty()) {
            if (u.isEmpty()) valorUser.setError("Escribe tu usuario");
            if (p.isEmpty()) valorPassword.setError("Escribe tu contraseña");
            Toast.makeText(this, "Los campos no pueden estar vacíos", Toast.LENGTH_SHORT).show();
            return;
        }

        progressLogin.setVisibility(View.VISIBLE);
        btnEntrar.setEnabled(false);

        Call<AccesoResponse> call = WebApiAdapter.getApiService().validaAcceso(u, p);
        call.enqueue(this);
    }

    @Override
    public void onResponse(Call<AccesoResponse> call, Response<AccesoResponse> response) {
        progressLogin.setVisibility(View.GONE);
        btnEntrar.setEnabled(true);

        if (response.isSuccessful() && response.body() != null) {
            AccesoResponse respuesta = response.body();

            if (respuesta.isAcceso()) {
                Intent i = new Intent(this, MenuPrincipalActivity.class);
                i.putExtra("usuario", respuesta.getUsername());
                startActivity(i);
                finish();
            } else {
                Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "Error servidor (" + response.code() + "): " + response.message(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onFailure(Call<AccesoResponse> call, Throwable t) {
        progressLogin.setVisibility(View.GONE);
        btnEntrar.setEnabled(true);

        Toast.makeText(this, "Error de red: " + t.getLocalizedMessage(), Toast.LENGTH_LONG).show();
    }
}