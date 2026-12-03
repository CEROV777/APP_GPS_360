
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
    }
}
