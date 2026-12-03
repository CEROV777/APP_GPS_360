
package mx.uth.edu.app_gps_360;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MenuPrincipalActivity extends AppCompatActivity {

    private ListView listaTrayectos;
    private String[] elementos;
    private String usuario;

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

        // Obtener el usuario para enviarlo a las siguientes actividades
        usuario = getIntent().getStringExtra("usuario");

        if (usuario == null || usuario.trim().isEmpty()) {
            usuario = "invitado";
        }

        // Obtener el ListView
        listaTrayectos = findViewById(R.id.lista_menu);

        // Opciones del menú
        elementos = new String[]{
                "Capturar Trayectos",
                "Lista de Trayectos"
        };

        // Crear el adaptador
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                elementos
        );

        listaTrayectos.setAdapter(adaptador);

        // Configurar los eventos de clic
        listaTrayectos.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(
                    AdapterView<?> adapterView,
                    View view,
                    int i,
                    long l) {

                Intent ii = null;

                switch (i) {
                    case 0:
                        ii = new Intent(
                                MenuPrincipalActivity.this,
                                TrayectoActivity.class
                        );
                        break;

                    case 1:
                        ii = new Intent(
                                MenuPrincipalActivity.this,
                                ListaTrayectosActivity.class
                        );
                        break;
                }

                if (ii != null) {
                    ii.putExtra("usuario", usuario);
                    startActivity(ii);
                }
            }
        });
    }
}
