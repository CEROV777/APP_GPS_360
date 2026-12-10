package mx.uth.edu.app_gps_360;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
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
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TrayectoActivity extends AppCompatActivity {
    private EditText etTrayecto;
    private Button btnCaptura;
    private Button btnPausar;
    private TextView tvEstado;
    private TextView tvUltmimaCoordenada;
    private TextView tvDistancia;
    private Chronometer cronometro;

    private boolean capturando = false;
    private boolean pausado = false;
    private long tiempoDetenido = 0L;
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

    // El servicio avisa cada vez que llega un punto; la pantalla solo pinta los datos.
    private final BroadcastReceiver receptorActualizacion = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null) return;
            double latitud = intent.getDoubleExtra(CapturaService.EXTRA_LATITUD, 0.0);
            double longitud = intent.getDoubleExtra(CapturaService.EXTRA_LONGITUD, 0.0);
            double distancia = intent.getDoubleExtra(CapturaService.EXTRA_DISTANCIA, 0.0);
            puntosEnviados = intent.getIntExtra(CapturaService.EXTRA_PUNTOS, puntosEnviados);
            tvUltmimaCoordenada.setText(String.format(Locale.US, "Última: %.7f, %.7f",
                    latitud, longitud));
            if (distancia < 1000.0) {
                tvDistancia.setText(String.format(Locale.US, "%.0f m", distancia));
            } else {
                tvDistancia.setText(String.format(Locale.US, "%.2f km", distancia / 1000.0));
            }
            if (capturando && !pausado) {
                tvEstado.setText("Capturando... puntos enviados: " + puntosEnviados);
            }
        }
    };

    private void validarYComenzar() {
        trayecto = etTrayecto.getText().toString().trim();
        if (trayecto.isEmpty()) {
            etTrayecto.setError("Escribe el nombre del trayecto");
            return;
        }
        // Ubicación y notificaciones (notificaciones solo en Android 13 o más).
        List<String> permisos = new ArrayList<>();
        permisos.add(Manifest.permission.ACCESS_FINE_LOCATION);
        permisos.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permisos.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        boolean ubicacionOk =
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED
                        || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED;
        if (ubicacionOk) {
            iniciarCaptura();
        } else {
            permisosLauncher.launch(permisos.toArray(new String[0]));
        }
    }

    private void iniciarCaptura() {
        Intent intent = new Intent(this, CapturaService.class);
        intent.putExtra(CapturaService.EXTRA_USUARIO, usuario);
        intent.putExtra(CapturaService.EXTRA_TRAYECTO, trayecto);
        ContextCompat.startForegroundService(this, intent);

        capturando = true;
        pausado = false;
        tiempoDetenido = 0L;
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
        Intent intent = new Intent(this, CapturaService.class);
        stopService(intent);

        capturando = false;
        pausado = false;
        tiempoDetenido = 0L;
        etTrayecto.setEnabled(true);
        btnCaptura.setText("Iniciar captura");
        btnPausar.setVisibility(View.GONE);
        tvEstado.setText("Captura detenida. Puntos enviados: " + puntosEnviados);

        cronometro.stop();

        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private void alternarPausaCaptura() {
        if (!capturando) {
            return;
        }
        if (!pausado) {
            Intent intent = new Intent(this, CapturaService.class);
            intent.setAction(CapturaService.ACCION_PAUSAR);
            startService(intent);

            tiempoDetenido = SystemClock.elapsedRealtime() - cronometro.getBase();
            cronometro.stop();
            pausado = true;
            btnPausar.setText("Reanudar");
            tvEstado.setText("Captura en pausa. Puntos enviados: " + puntosEnviados);
        } else {
            Intent intent = new Intent(this, CapturaService.class);
            intent.setAction(CapturaService.ACCION_REANUDAR);
            startService(intent);

            cronometro.setBase(SystemClock.elapsedRealtime() - tiempoDetenido);
            cronometro.start();
            pausado = false;
            btnPausar.setText("Pausar");
            tvEstado.setText("Captura reanudada... puntos enviados: " + puntosEnviados);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(receptorActualizacion);
        } catch (IllegalArgumentException ignored) {
            // No estaba registrado.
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

        // Escucha los avisos del servicio (cada punto que llega).
        IntentFilter filtro = new IntentFilter(CapturaService.ACCION_ACTUALIZACION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receptorActualizacion, filtro, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(receptorActualizacion, filtro);
        }

        // Si el servicio ya está corriendo (volviste a la pantalla), muestra su estado.
        if (CapturaService.enEjecucion) {
            capturando = true;
            pausado = CapturaService.pausadoActual;
            trayecto = CapturaService.trayectoActual;
            puntosEnviados = CapturaService.puntosActuales;
            if (pausado) {
                tiempoDetenido = SystemClock.elapsedRealtime() - CapturaService.inicioMs;
            }
            etTrayecto.setText(trayecto);
            etTrayecto.setEnabled(false);
            btnCaptura.setText("Detener Captura");
            btnPausar.setVisibility(View.VISIBLE);
            btnPausar.setText(pausado ? "Reanudar" : "Pausar");
            tvEstado.setText(pausado
                    ? "Captura en pausa. Puntos enviados: " + puntosEnviados
                    : "Capturando... puntos enviados: " + puntosEnviados);
            if (CapturaService.ultimaLatitud != 0.0 || CapturaService.ultimaLongitud != 0.0) {
                tvUltmimaCoordenada.setText(String.format(Locale.US, "Última: %.7f, %.7f",
                        CapturaService.ultimaLatitud, CapturaService.ultimaLongitud));
            }
            double d = CapturaService.distanciaActual;
            if (d < 1000.0) {
                tvDistancia.setText(String.format(Locale.US, "%.0f m", d));
            } else {
                tvDistancia.setText(String.format(Locale.US, "%.2f km", d / 1000.0));
            }
            cronometro.setBase(CapturaService.inicioMs);
            if (!pausado) {
                cronometro.start();
            }
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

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