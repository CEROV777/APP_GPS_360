package mx.uth.edu.app_gps_360;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import mx.uth.edu.app_gps_360.dto.CoordenadaResponse;
import mx.uth.edu.app_gps_360.ws.WebApiAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CapturaService extends Service {

    public static final String EXTRA_USUARIO = "usuario";
    public static final String EXTRA_TRAYECTO = "trayecto";

    public static final String ACCION_PAUSAR = "mx.uth.edu.app_gps_360.PAUSAR";
    public static final String ACCION_REANUDAR = "mx.uth.edu.app_gps_360.REANUDAR";

    // Aviso que el servicio manda a la pantalla cada vez que llega un punto.
    public static final String ACCION_ACTUALIZACION = "mx.uth.edu.app_gps_360.ACTUALIZACION_CAPTURA";
    public static final String EXTRA_LATITUD = "latitud";
    public static final String EXTRA_LONGITUD = "longitud";
    public static final String EXTRA_DISTANCIA = "distancia";
    public static final String EXTRA_PUNTOS = "puntos";

    // La pantalla lee estos datos para saber si ya hay una captura en curso.
    public static boolean enEjecucion = false;
    public static boolean pausadoActual = false;
    public static String trayectoActual = "";
    public static long inicioMs = 0L;
    public static int puntosActuales = 0;
    public static double distanciaActual = 0.0;
    public static double ultimaLatitud = 0.0;
    public static double ultimaLongitud = 0.0;

    private static final long INTERVALO_MS = 10000; // igual que en TrayectoActivity
    private static final String CANAL_ID = "canal_captura";
    private static final int NOTIFICACION_ID = 1;

    private NotificationManager manager;
    private FusedLocationProviderClient clienteUbicacion;
    private LocationCallback locationCallback;
    private LocationRequest locationRequest;

    private String usuario = "invitado";
    private String trayecto = "";
    private int puntosEnviados = 0;
    private double distanciaTotalMetros = 0.0;
    private Location ubicacionAnterior = null;
    private boolean capturando = false;
    private boolean pausado = false;
    private long pausaInicioMs = 0L;

    @Override
    public void onCreate() {
        super.onCreate();
        manager = getSystemService(NotificationManager.class);
        crearCanal();

        clienteUbicacion = LocationServices.getFusedLocationProviderClient(this);
        locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY,
                INTERVALO_MS).setMinUpdateIntervalMillis(INTERVALO_MS / 2).build();
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location ubicacion = locationResult.getLastLocation();
                if (ubicacion != null) {
                    actualizarDistancia(ubicacion);
                    avisarPantalla(ubicacion.getLatitude(), ubicacion.getLongitude());
                    enviarCoordenada(ubicacion.getLatitude(), ubicacion.getLongitude());
                }
            }
        };
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACCION_PAUSAR.equals(intent.getAction())) {
            if (!capturando) {
                stopSelf();
                return START_NOT_STICKY;
            }
            pausarCaptura();
            return START_STICKY;
        }
        if (intent != null && ACCION_REANUDAR.equals(intent.getAction())) {
            if (!capturando) {
                stopSelf();
                return START_NOT_STICKY;
            }
            reanudarCaptura();
            return START_STICKY;
        }
        if (intent != null) {
            String u = intent.getStringExtra(EXTRA_USUARIO);
            String t = intent.getStringExtra(EXTRA_TRAYECTO);
            if (u != null && !u.trim().isEmpty()) usuario = u;
            if (t != null && !t.trim().isEmpty()) trayecto = t;
        }
        // Si Android reinicia el servicio sin datos, no hay trayecto que capturar.
        if (trayecto == null || trayecto.trim().isEmpty()) {
            stopSelf();
            return START_NOT_STICKY;
        }

        // Convierte el servicio en "primer plano" mostrando la notificación.
        // Debe llamarse en los primeros segundos o Android cierra la app.
        startForeground(NOTIFICACION_ID, crearNotificacion(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);

        if (!capturando) {
            capturando = true;
            pausado = false;
            pausadoActual = false;
            enEjecucion = true;
            trayectoActual = trayecto;
            inicioMs = SystemClock.elapsedRealtime();
            pausaInicioMs = 0L;
            puntosEnviados = 0;
            puntosActuales = 0;
            distanciaTotalMetros = 0.0;
            distanciaActual = 0.0;
            ultimaLatitud = 0.0;
            ultimaLongitud = 0.0;
            ubicacionAnterior = null;
            iniciarCaptura();
        }
        return START_STICKY; // si Android lo cierra, intenta reiniciarlo
    }

    private void iniciarCaptura() {
        // Sin permiso de ubicación no se pide nada: la pantalla ya lo validó antes,
        // pero este chequeo evita el SecurityException si algo cambió.
        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            Log.d("CAPTURA", "Sin permiso de ubicación, no se inicia la captura");
            stopSelf();
            return;
        }
        clienteUbicacion.requestLocationUpdates(locationRequest, locationCallback,
                Looper.getMainLooper());
    }

    private void pausarCaptura() {
        if (!capturando || pausado) return;
        if (clienteUbicacion != null && locationCallback != null) {
            clienteUbicacion.removeLocationUpdates(locationCallback);
        }
        ubicacionAnterior = null;
        pausaInicioMs = SystemClock.elapsedRealtime();
        pausado = true;
        pausadoActual = true;
        manager.notify(NOTIFICACION_ID, crearNotificacion());
    }

    private void reanudarCaptura() {
        if (!capturando || !pausado) return;
        if (pausaInicioMs != 0L) {
            inicioMs += (SystemClock.elapsedRealtime() - pausaInicioMs);
            pausaInicioMs = 0L;
        }
        pausado = false;
        pausadoActual = false;
        iniciarCaptura();
        manager.notify(NOTIFICACION_ID, crearNotificacion());
    }

    private void actualizarDistancia(Location ubicacionActual) {
        if (ubicacionAnterior != null) {
            float tramo = ubicacionAnterior.distanceTo(ubicacionActual);
            if (tramo >= 1.0f) {
                distanciaTotalMetros += tramo;
            }
        }
        ubicacionAnterior = ubicacionActual;
        distanciaActual = distanciaTotalMetros;
        ultimaLatitud = ubicacionActual.getLatitude();
        ultimaLongitud = ubicacionActual.getLongitude();
    }

    private void avisarPantalla(double latitud, double longitud) {
        Intent aviso = new Intent(ACCION_ACTUALIZACION);
        aviso.setPackage(getPackageName());
        aviso.putExtra(EXTRA_LATITUD, latitud);
        aviso.putExtra(EXTRA_LONGITUD, longitud);
        aviso.putExtra(EXTRA_DISTANCIA, distanciaTotalMetros);
        aviso.putExtra(EXTRA_PUNTOS, puntosEnviados);
        sendBroadcast(aviso);
    }

    private void enviarCoordenada(double latitud, double longitud) {
        WebApiAdapter.getApiService()
                .guardarCoordenada(usuario, trayecto, latitud, longitud)
                .enqueue(new Callback<CoordenadaResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<CoordenadaResponse> call,
                                           @NonNull Response<CoordenadaResponse> response) {
                        CoordenadaResponse body = response.body();
                        if (response.isSuccessful() && body != null && body.isGuardado()) {
                            puntosEnviados++;
                            puntosActuales = puntosEnviados;
                            manager.notify(NOTIFICACION_ID, crearNotificacion());
                            avisarPantalla(latitud, longitud);
                            Log.d("CAPTURA", "Punto enviado: " + puntosEnviados);
                        } else {
                            Log.d("CAPTURA", "El servidor respondió con error ("
                                    + response.code() + ")");
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<CoordenadaResponse> call,
                                          @NonNull Throwable t) {
                        Log.d("CAPTURA", "Sin conexión, se reintentará con la siguiente");
                    }
                });
    }

    @Override
    public void onDestroy() {
        if (clienteUbicacion != null && locationCallback != null) {
            clienteUbicacion.removeLocationUpdates(locationCallback); // detener bien
        }
        capturando = false;
        pausado = false;
        pausaInicioMs = 0L;
        enEjecucion = false;
        pausadoActual = false;
        trayectoActual = "";
        puntosActuales = 0;
        distanciaActual = 0.0;
        ultimaLatitud = 0.0;
        ultimaLongitud = 0.0;
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void crearCanal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CANAL_ID, "Captura GPS", NotificationManager.IMPORTANCE_LOW);
            canal.setDescription("Muestra el trayecto y los puntos enviados");
            manager.createNotificationChannel(canal);
        }
    }

    private Notification crearNotificacion() {
        // Al tocar la notificación, se abre la pantalla de captura.
        Intent abrir = new Intent(this, TrayectoActivity.class);
        PendingIntent pendiente = PendingIntent.getActivity(
                this, 0, abrir, PendingIntent.FLAG_IMMUTABLE);

        String texto = trayecto + " · " + puntosEnviados + " puntos enviados";
        if (pausado) {
            texto += " · En pausa";
        }
        return new NotificationCompat.Builder(this, CANAL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("GPS 360 · Capturando")
                .setContentText(texto)
                .setContentIntent(pendiente)
                .setOngoing(true)       // no se puede deslizar para quitarla
                .setOnlyAlertOnce(true) // no suena cada vez que se actualiza
                .build();
    }
}