package mx.uth.edu.app_gps_360;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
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
    private EditText etBuscarTrayecto;

    private TrayectoAdapter adapter;

    private String usuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_trayectos);

        rvTrayectos = findViewById(R.id.rvTrayectos);
        progress = findViewById(R.id.progress);
        tvMensaje = findViewById(R.id.tvMensaje);
        tvContadorTotal = findViewById(R.id.tvContadorTotal);
        etBuscarTrayecto = findViewById(R.id.etBuscarTrayecto);

        rvTrayectos.setLayoutManager(new LinearLayoutManager(this));

        rvTrayectos.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        );

        usuario = getIntent().getStringExtra("usuario");

        if (usuario == null || usuario.trim().isEmpty()) {
            usuario = "invitado";
        }

        // Buscador en tiempo real
        etBuscarTrayecto.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {

                if (adapter != null) {

                    adapter.filtrar(s.toString());

                    actualizarVistaBusqueda(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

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

                            adapter = new TrayectoAdapter(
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

                                            confirmarEliminacion(trayecto, position);
                                        }
                                    }
                            );

                            rvTrayectos.setAdapter(adapter);

                            actualizarContador();

                            adapter.filtrar(etBuscarTrayecto.getText().toString());

                            actualizarVistaBusqueda(
                                    etBuscarTrayecto.getText().toString()
                            );

                        } else {

                            tvContadorTotal.setText(
                                    "Total: 0 trayectos registrados"
                            );

                            mostrarMensaje(
                                    "Aún no tienes trayectos registrados"
                            );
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

    // Confirmar eliminación del trayecto
    private void confirmarEliminacion(Trayecto trayecto, int position) {

        new AlertDialog.Builder(this)

                .setTitle("Eliminar trayecto")

                .setMessage(
                        "¿Seguro que quieres eliminar \""
                                + trayecto.getNombre()
                                + "\"?\nNo se borrará de la base de datos, solo dejará de mostrarse."
                )

                .setPositiveButton("Eliminar", (dialog, which) -> {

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

                                        if (adapter != null) {

                                            adapter.removeItem(position);

                                            actualizarContador();

                                            actualizarVistaBusqueda(
                                                    etBuscarTrayecto.getText().toString()
                                            );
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

    // Actualizar contador de trayectos
    private void actualizarContador() {

        if (adapter != null) {

            tvContadorTotal.setText(
                    "Total: " + adapter.getTotalCount()
                            + " trayectos registrados"
            );
        }
    }

    // Actualizar la vista dependiendo del resultado de búsqueda
    private void actualizarVistaBusqueda(String texto) {

        if (adapter == null) {
            return;
        }

        if (adapter.getTotalCount() == 0) {

            mostrarMensaje("Aún no tienes trayectos registrados");

        } else if (adapter.getItemCount() == 0) {

            mostrarMensaje("No se encontraron trayectos con ese nombre");

        } else {

            tvMensaje.setVisibility(View.GONE);
            rvTrayectos.setVisibility(View.VISIBLE);
        }
    }

    private void mostrarMensaje(String texto) {

        tvMensaje.setText(texto);
        tvMensaje.setVisibility(View.VISIBLE);
        rvTrayectos.setVisibility(View.GONE);
    }

    // Abrir el trayecto seleccionado
    private void abrirTrayecto(Trayecto trayecto) {

        Intent i = new Intent(this, TrayectoMainActivity.class);

        i.putExtra("usuario", usuario);
        i.putExtra("trayecto", trayecto.getNombre());

        startActivity(i);
    }
}