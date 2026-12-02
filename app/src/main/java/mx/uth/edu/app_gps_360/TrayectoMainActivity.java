package mx.uth.edu.app_gps_360;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;

import mx.uth.edu.app_gps_360.dto.Coordenadas;
import mx.uth.edu.app_gps_360.dto.DetalleTrayectoResponse;
import mx.uth.edu.app_gps_360.ws.WebApiAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TrayectoMainActivity extends AppCompatActivity {

    private MapView mapa;
    private TextView tvResumen;
    private String usuario;
    private String trayecto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().setOsmdroidBasePath(getCacheDir());

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trayecto_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Datos que vienen de la lista
        usuario = getIntent().getStringExtra("usuario");
        trayecto = getIntent().getStringExtra("trayecto");
        if (usuario == null || usuario.trim().isEmpty()) usuario = "invitado";
        if (trayecto == null || trayecto.trim().isEmpty()) trayecto = "Sin nombre";

        TextView tvTitulo = findViewById(R.id.tvTitulo);
        tvTitulo.setText(trayecto);
        tvResumen = findViewById(R.id.tvResumen);
        tvResumen.setText("Cargando coordenadas...");

        mapa = findViewById(R.id.mapa);
        mapa.setTileSource(TileSourceFactory.MAPNIK);
        mapa.setMultiTouchControls(true);
        mapa.getController().setZoom(15.0);

        // Centro por defecto (Huejotzingo / zona UTH)
        mapa.getController().setCenter(new GeoPoint(19.1645, -98.4765));

        cargarCoordenadas();
    }

    private void cargarCoordenadas() {
        WebApiAdapter.getApiService()
                .getCoordenadas(usuario, trayecto)
                .enqueue(new Callback<DetalleTrayectoResponse>() {
                    @Override
                    public void onResponse(Call<DetalleTrayectoResponse> call,
                                           Response<DetalleTrayectoResponse> response) {
                        DetalleTrayectoResponse body = response.body();
                        if (response.isSuccessful() && body != null && body.isEncontrado()
                                && body.getCoordenadas() != null
                                && !body.getCoordenadas().isEmpty()) {
                            dibujarTrayecto(body.getCoordenadas());
                        } else {
                            tvResumen.setText("No se encontraron coordenadas para este trayecto");
                        }
                    }

                    @Override
                    public void onFailure(Call<DetalleTrayectoResponse> call, Throwable t) {
                        tvResumen.setText("Error: " + (t.getMessage() != null ? t.getMessage() : "sin conexión"));
                    }
                });
    }

    private void dibujarTrayecto(List<Coordenadas> coordenadas) {
        List<GeoPoint> puntos = new ArrayList<>();
        for (Coordenadas c : coordenadas) {
            puntos.add(new GeoPoint(c.getLatitud(), c.getLongitud()));
        }

        // Línea del trayecto
        Polyline linea = new Polyline(mapa);
        linea.setPoints(puntos);
        linea.getOutlinePaint().setColor(Color.parseColor("#1565C0"));
        linea.getOutlinePaint().setStrokeWidth(12f);
        mapa.getOverlays().add(linea);

        // Marcador INICIO
        GeoPoint inicio = puntos.get(0);
        Marker mInicio = new Marker(mapa);
        mInicio.setPosition(inicio);
        mInicio.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        mInicio.setTitle("Inicio");
        mInicio.setSnippet("Punto de partida");
        mapa.getOverlays().add(mInicio);

        // Marcador FIN
        GeoPoint fin = puntos.get(puntos.size() - 1);
        Marker mFin = new Marker(mapa);
        mFin.setPosition(fin);
        mFin.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        mFin.setTitle("Fin");
        mFin.setSnippet("Punto final");
        mapa.getOverlays().add(mFin);

        // Centrar mapa
        if (puntos.size() == 1) {
            mapa.getController().setZoom(16.0);
            mapa.getController().setCenter(inicio);
        } else {
            BoundingBox box = BoundingBox.fromGeoPoints(puntos);
            mapa.zoomToBoundingBox(box, true, 100);
        }

        tvResumen.setText("Puntos: " + puntos.size()
                + "  |  Inicio → Fin");

        mapa.invalidate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapa != null) mapa.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapa != null) mapa.onPause();
    }
}