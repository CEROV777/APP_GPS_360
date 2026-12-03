package mx.uth.edu.app_gps_360;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.Locale;

import mx.uth.edu.app_gps_360.dto.CoordenadaResponse;
import mx.uth.edu.app_gps_360.ws.WebApiAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TrayectoActivity extends AppCompatActivity {
    private static final long INTERVALO_MS = 10000;
    private EditText etTrayecto;
    private Button btnCaptura;
    private Button btnPausar;
    private TextView tvEstado;
    private TextView tvUltmimaCoordenada;
    private TextView tvDistancia;
    private Chronometer cronometro;

    private FusedLocationProviderClient clienteUbicacion;
    private LocationCallback locationCallback;

    private LocationRequest locationRequest;
    private boolean capturando = false;
    private boolean pausado = false;
    private long tiempoDetenido = 0L;
    private double distanciaTotalMetros = 0.0;
    private Location ubicacionAnterior = null;
    private int puntosEnviados = 0;
    private String usuario;
    private String trayecto;

    private final ActivityResultLauncher<String[]> permisosLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    resultado -> {
                        Boolean fineAccess = resultado.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                        Boolean coarseAccess = resultado.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                        if (Boolean.TRUE.equals(fineAccess) || Boolean.TRUE.equals(coarseAccess)) {
                            iniciarCaptura();
                        } else {
                            Toast.makeText(this,
                                    "Se necesita el permiso de ubicación",
                                    Toast.LENGTH_LONG).show();
                        }
                    });

    private void validarYComenzar() {
        trayecto = etTrayecto.getText().toString().trim();
        if (trayecto.isEmpty()) {
            etTrayecto.setError("Escribe el nombre del trayecto");
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            iniciarCaptura();
        } else {
            permisosLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    @SuppressLint("MissingPermission") // El permiso se valida en validarYComenzar()
    private void iniciarCaptura() {
        if (clienteUbicacion != null && locationRequest != null && locationCallback != null) {
            clienteUbicacion.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
        }

        capturando = true;
        pausado = false;
        tiempoDetenido = 0L;
        distanciaTotalMetros = 0.0;
        ubicacionAnterior = null;
        puntosEnviados = 0;
        etTrayecto.setEnabled(false);
        btnCaptura.setText("Detener Captura");
        btnPausar.setText("Pausar");
        btnPausar.setVisibility(View.VISIBLE);
        tvDistancia.setText("0 m");
        tvEstado.setText("Capturando... esperando la primera coordenada");

        cronometro.setBase(SystemClock.elapsedRealtime());
        cronometro.start();

        // Mantiene la pantalla encendida para que la captura no se interrumpa
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private void detenerCaptura() {
        if (clienteUbicacion != null && locationCallback != null) {
            clienteUbicacion.removeLocationUpdates(locationCallback);
        }

        capturando = false;
        pausado = false;
        tiempoDetenido = 0L;
        ubicacionAnterior = null;
        etTrayecto.setEnabled(true);
        btnCaptura.setText("Iniciar captura");
        btnPausar.setVisibility(View.GONE);
        tvEstado.setText("Captura detenida. Puntos enviados: " + puntosEnviados);

        cronometro.stop();

        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @SuppressLint("MissingPermission")
    private void alternarPausaCaptura() {
        if (!capturando) {
            return;
        }
        if (!pausado) {
            if (clienteUbicacion != null && locationCallback != null) {
                clienteUbicacion.removeLocationUpdates(locationCallback);
            }
            tiempoDetenido = SystemClock.elapsedRealtime() - cronometro.getBase();
            cronometro.stop();
            ubicacionAnterior = null;
            pausado = true;
            btnPausar.setText("Reanudar");
            tvEstado.setText("Captura en pausa. Puntos enviados: " + puntosEnviados);
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                if (clienteUbicacion != null && locationRequest != null && locationCallback != null) {
                    clienteUbicacion.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
                }
            }
            cronometro.setBase(SystemClock.elapsedRealtime() - tiempoDetenido);
            cronometro.start();
            pausado = false;
            btnPausar.setText("Pausar");
            tvEstado.setText("Captura reanudada... puntos enviados: " + puntosEnviados);
        }
    }

    private void actualizarDistancia(Location ubicacionActual) {
        if (ubicacionAnterior != null) {
            float tramo = ubicacionAnterior.distanceTo(ubicacionActual);
            if (tramo >= 1.0f) {
                distanciaTotalMetros += tramo;
            }
        }
        ubicacionAnterior = ubicacionActual;

        if (distanciaTotalMetros < 1000.0) {
            tvDistancia.setText(String.format(Locale.US, "%.0f m", distanciaTotalMetros));
        } else {
            tvDistancia.setText(String.format(Locale.US, "%.2f km", distanciaTotalMetros / 1000.0));
        }
    }

    private void enviarCoordenada(double latitud, double longitud) {
        tvUltmimaCoordenada.setText(String.format(Locale.US, "Última: %.7f, %.7f",
                latitud, longitud));
        WebApiAdapter.getApiService()
                .guardarCoordenada(usuario, trayecto, latitud, longitud)
                .enqueue(new Callback<CoordenadaResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<CoordenadaResponse> call,
                                           @NonNull Response<CoordenadaResponse> response) {
                        CoordenadaResponse body = response.body();
                        if (response.isSuccessful() && body != null && body.isGuardado()) {
                            puntosEnviados++;
                            tvEstado.setText("Capturando... puntos enviados: " + puntosEnviados);
                        } else {
                            tvEstado.setText("El servidor respondió con error (" + response.code() + ")");
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<CoordenadaResponse> call, @NonNull Throwable t) {
                        tvEstado.setText("Sin conexión, se reintentará con la siguiente coordenada");
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (capturando && clienteUbicacion != null && locationCallback != null) {
            clienteUbicacion.removeLocationUpdates(locationCallback);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trayecto);
        etTrayecto = findViewById(R.id.etTrayecto);
        btnCaptura = findViewById(R.id.btnCaptura);
        btnPausar = findViewById(R.id.btnPausar);
        tvEstado = findViewById(R.id.tvEstado);
        tvUltmimaCoordenada = findViewById(R.id.tvUltimaCoordenada);
        tvDistancia = findViewById(R.id.tvDistancia);
        cronometro = findViewById(R.id.cronometro);

        usuario = getIntent().getStringExtra("usuario");
        if (usuario == null) {
            usuario = "invitado";
        }

        clienteUbicacion = LocationServices.getFusedLocationProviderClient(this);
        locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY,
                INTERVALO_MS).setMinUpdateIntervalMillis(INTERVALO_MS / 2).build();
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location ubicacion = locationResult.getLastLocation();
                if (ubicacion != null) {
                    actualizarDistancia(ubicacion);
                    enviarCoordenada(
                            ubicacion.getLatitude(),
                            ubicacion.getLongitude()
                    );
                }
            }
        };

        btnCaptura.setOnClickListener(v -> {
            if (capturando) {
                detenerCaptura();
            } else {
                validarYComenzar();
            }
        });

        btnPausar.setOnClickListener(v -> alternarPausaCaptura());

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
}