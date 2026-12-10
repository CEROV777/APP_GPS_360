package mx.uth.edu.app_gps_360;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MenuPrincipalActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_principal);

        // Saludo dinámico con el nombre del usuario
        TextView tvBienvenidaUsuario = findViewById(R.id.tvBienvenidaUsuario);
        String usuarioActivo = getIntent().getStringExtra("usuario");

        if (usuarioActivo != null && !usuarioActivo.trim().isEmpty()) {
            tvBienvenidaUsuario.setText("Hola, " + usuarioActivo + " 👋");
        } else {
            tvBienvenidaUsuario.setText("Hola, Explorador 👋");
        }

        // Obtener las tarjetas del menú
        com.google.android.material.card.MaterialCardView cardCapturar =
                findViewById(R.id.cardCapturar);

        com.google.android.material.card.MaterialCardView cardLista =
                findViewById(R.id.cardLista);

        com.google.android.material.card.MaterialCardView cardContador =
                findViewById(R.id.cardContador);

        // Botón cerrar sesión
        com.google.android.material.button.MaterialButton btnCerrarSesion =
                findViewById(R.id.btnCerrarSesion);

        btnCerrarSesion.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(MenuPrincipalActivity.this)
                    .setTitle("Cerrar sesión")
                    .setMessage("¿Estás seguro de que deseas salir de tu cuenta en GPS 360?")
                    .setPositiveButton("Sí, salir", (dialog, which) -> {
                        Intent intent = new Intent(MenuPrincipalActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        // Obtener el usuario activo
        String usuario = getIntent().getStringExtra("usuario");

        // Evento para capturar un nuevo trayecto
        cardCapturar.setOnClickListener(v -> {
            Intent i = new Intent(
                    MenuPrincipalActivity.this,
                    TrayectoActivity.class
            );

            i.putExtra("usuario", usuario);
            startActivity(i);
        });

        // Evento para consultar el historial de trayectos
        cardLista.setOnClickListener(v -> {
            Intent i = new Intent(
                    MenuPrincipalActivity.this,
                    ListaTrayectosActivity.class
            );

            i.putExtra("usuario", usuario);
            startActivity(i);
        });

        // Evento para abrir la práctica del contador
        if (cardContador != null) {
            cardContador.setOnClickListener(v -> {
                Intent i = new Intent(
                        MenuPrincipalActivity.this,
                        ContadorActivity.class
                );
                startActivity(i);
            });
        }
    }
}