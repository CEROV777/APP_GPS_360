package mx.uth.edu.app_gps_360;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import mx.uth.edu.app_gps_360.adapters.TrayectoAdapter;
import mx.uth.edu.app_gps_360.dto.EliminarTrayectoResponse;
import mx.uth.edu.app_gps_360.dto.Trayecto;
import mx.uth.edu.app_gps_360.dto.TrayectoResponse;
import mx.uth.edu.app_gps_360.ws.WebApiAdapter;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ListaTrayectosActivity extends AppCompatActivity {

    private RecyclerView rvTrayectos;
    private ProgressBar progress;
    private TextView tvMensaje;
    private TextView tvContadorTotal;
    private String usuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_trayectos);

        rvTrayectos = findViewById(R.id.rvTrayectos);
        progress = findViewById(R.id.progress);
        tvMensaje = findViewById(R.id.tvMensaje);
        tvContadorTotal = findViewById(R.id.tvContadorTotal);

        rvTrayectos.setLayoutManager(new LinearLayoutManager(this));
        rvTrayectos.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        usuario = getIntent().getStringExtra("usuario");

        if (usuario == null || usuario.trim().isEmpty()) {
            usuario = "invitado";
        }

        cargarTrayectos();
    }

    private void cargarTrayectos() {

        progress.setVisibility(View.VISIBLE);
        tvMensaje.setVisibility(View.GONE);
        rvTrayectos.setVisibility(View.GONE);

        WebApiAdapter.getApiService()
                .getTrayectos(usuario)
                .enqueue(new Callback<TrayectoResponse>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<TrayectoResponse> call,
                            @NonNull Response<TrayectoResponse> response) {

                        progress.setVisibility(View.GONE);

                        TrayectoResponse body = response.body();

                        if (response.isSuccessful()
                                && body != null
                                && body.isEncontrado()
                                && body.getTrayecto() != null
                                && !body.getTrayecto().isEmpty()) {

                            List<Trayecto> lista = body.getTrayecto();

                            // Actualizar contador total de trayectos
                            tvContadorTotal.setText(
                                    "Total: " + lista.size()
                                            + " trayectos registrados"
                            );

                            rvTrayectos.setVisibility(View.VISIBLE);

                            rvTrayectos.setAdapter(new TrayectoAdapter(
                                    lista,
                                    new TrayectoAdapter.OnTrayectoClickListener() {

                                        @Override
                                        public void onTrayectoClick(Trayecto trayecto) {
                                            abrirTrayecto(trayecto);
                                        }

                                        @Override
                                        public void onEliminarClick(
                                                Trayecto trayecto,
                                                int position) {

                                            new AlertDialog.Builder(
                                                    ListaTrayectosActivity.this)

                                                    .setTitle("Eliminar trayecto")

                                                    .setMessage(
                                                            "¿Seguro que quieres eliminar \""
                                                                    + trayecto.getNombre()
                                                                    + "\"?\nNo se borrará de la base de datos, solo dejará de mostrarse."
                                                    )

                                                    .setPositiveButton(
                                                            "Eliminar",
                                                            (dialog, which) -> {

                                                                progress.setVisibility(View.VISIBLE);

                                                                WebApiAdapter.getApiService()
                                                                        .eliminarTrayecto(
                                                                                usuario,
                                                                                trayecto.getNombre()
                                                                        )
                                                                        .enqueue(new Callback<EliminarTrayectoResponse>() {

                                                                            @Override
                                                                            public void onResponse(
                                                                                    @NonNull Call<EliminarTrayectoResponse> call,
                                                                                    @NonNull Response<EliminarTrayectoResponse> response) {

                                                                                progress.setVisibility(View.GONE);

                                                                                EliminarTrayectoResponse body = response.body();

                                                                                if (response.isSuccessful()
                                                                                        && body != null
                                                                                        && body.isEliminado()) {

                                                                                    TrayectoAdapter adapter =
                                                                                            (TrayectoAdapter) rvTrayectos.getAdapter();

                                                                                    if (adapter != null) {

                                                                                        adapter.removeItem(position);

                                                                                        // Actualizar contador después de eliminar
                                                                                        tvContadorTotal.setText(
                                                                                                "Total: " + adapter.getItemCount()
                                                                                                        + " trayectos registrados"
                                                                                        );

                                                                                        if (adapter.getItemCount() == 0) {
                                                                                            mostrarMensaje(
                                                                                                    "Aún no tienes trayectos registrados"
                                                                                            );
                                                                                        }
                                                                                    }

                                                                                    Toast.makeText(
                                                                                            ListaTrayectosActivity.this,
                                                                                            "Trayecto eliminado",
                                                                                            Toast.LENGTH_SHORT
                                                                                    ).show();

                                                                                } else {

                                                                                    String msg = (body != null)
                                                                                            ? body.getMensaje()
                                                                                            : "No se pudo eliminar";

                                                                                    Toast.makeText(
                                                                                            ListaTrayectosActivity.this,
                                                                                            msg,
                                                                                            Toast.LENGTH_SHORT
                                                                                    ).show();
                                                                                }
                                                                            }

                                                                            @Override
                                                                            public void onFailure(
                                                                                    @NonNull Call<EliminarTrayectoResponse> call,
                                                                                    @NonNull Throwable t) {

                                                                                progress.setVisibility(View.GONE);

                                                                                Toast.makeText(
                                                                                        ListaTrayectosActivity.this,
                                                                                        "Error de red: " + t.getMessage(),
                                                                                        Toast.LENGTH_SHORT
                                                                                ).show();
                                                                            }
                                                                        });
                                                            })

                                                    .setNegativeButton("Cancelar", null)
                                                    .show();
                                        }
                                    }
                            ));

                        } else {

                            // No hay trayectos registrados
                            tvContadorTotal.setText(
                                    "Total: 0 trayectos registrados"
                            );

                            mostrarMensaje("Aún no tienes trayectos registrados");
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<TrayectoResponse> call,
                            @NonNull Throwable t) {

                        progress.setVisibility(View.GONE);

                        String error = t.getMessage() != null
                                ? t.getMessage()
                                : "Error desconocido";

                        mostrarMensaje("Error: " + error);
                        t.printStackTrace();
                    }
                });
    }

    private void mostrarMensaje(String texto) {

        tvMensaje.setText(texto);
        tvMensaje.setVisibility(View.VISIBLE);
        rvTrayectos.setVisibility(View.GONE);
    }

    private void abrirTrayecto(Trayecto trayecto) {

        Intent i = new Intent(this, TrayectoMainActivity.class);

        i.putExtra("usuario", usuario);
        i.putExtra("trayecto", trayecto.getNombre());

        startActivity(i);
    }
}