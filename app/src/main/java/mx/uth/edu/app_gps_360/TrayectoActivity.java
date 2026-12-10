package mx.uth.edu.app_gps_360;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class TrayectoActivity extends AppCompatActivity {

    private EditText etTrayecto;
    private Button btnCaptura;
    private TextView tvEstado;
    private Chronometer cronometro;

    private boolean capturando = false;
    private String usuario;
    private String trayecto;

    // Launcher para pedir ubicación y notificaciones al mismo tiempo
    private final ActivityResultLauncher<String[]> permisosLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    resultado -> {
                        boolean fine = Boolean.TRUE.equals(resultado.get(Manifest.permission.ACCESS_FINE_LOCATION));
                        boolean coarse = Boolean.TRUE.equals(resultado.get(Manifest.permission.ACCESS_COARSE_LOCATION));

                        if (fine || coarse) {
                            iniciarServicioCaptura();
                        } else {
                            Toast.makeText(this,
                                    "Se requiere permiso de ubicación para registrar el trayecto",
                                    Toast.LENGTH_LONG).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trayecto);

        etTrayecto = findViewById(R.id.etTrayecto);
        btnCaptura = findViewById(R.id.btnCaptura);
        tvEstado = findViewById(R.id.tvEstado);
        cronometro = findViewById(R.id.cronometro);

        usuario = getIntent().getStringExtra("usuario");
        if (usuario == null || usuario.isEmpty()) {
            usuario = "invitado";
        }

        btnCaptura.setOnClickListener(v -> {
            if (capturando) {
                detenerServicioCaptura();
            } else {
                validarYComenzar();
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (capturando) {
                    Toast.makeText(TrayectoActivity.this,
                            "Detén la captura antes de salir", Toast.LENGTH_SHORT).show();
                } else {
                    finish();
                }
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void validarYComenzar() {
        trayecto = etTrayecto.getText().toString().trim();
        if (trayecto.isEmpty()) {
            etTrayecto.setError("Escribe el nombre del trayecto");
            return;
        }

        List<String> permisosFaltantes = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permisosFaltantes.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permisosFaltantes.add(Manifest.permission.POST_NOTIFICATIONS);
        }

        if (permisosFaltantes.isEmpty()) {
            iniciarServicioCaptura();
        } else {
            permisosLauncher.launch(permisosFaltantes.toArray(new String[0]));
        }
    }

    private void iniciarServicioCaptura() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "El permiso de ubicación debe estar concedido antes de iniciar", Toast.LENGTH_LONG).show();
            return;
        }


        Intent intent = new Intent(this, CapturaService.class);
        intent.putExtra("usuario", usuario);
        intent.putExtra("trayecto", trayecto);

        ContextCompat.startForegroundService(this, intent);

        capturando = true;
        etTrayecto.setEnabled(false);
        btnCaptura.setText("Detener Captura");
        tvEstado.setText("Capturando en segundo plano...");

        cronometro.setBase(SystemClock.elapsedRealtime());
        cronometro.start();

        Toast.makeText(this, "Captura en segundo plano iniciada", Toast.LENGTH_SHORT).show();
    }

    private void detenerSe

    vicioCaptura() {
        Intent intent = new Intent(this, CapturaService.class);
        stopService(intent);

        capturando = false;
        etTrayecto.setEnabled(true);
        btnCaptura.setText("Iniciar Captura");
        tvEstado.setText("Captura finalizada");

        cronometro.stop();

        Toast.makeText(this, "Captura detenida", Toast.LENGTH_SHORT).show();
    }
}