package mx.uth.edu.app_gps_360;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import mx.uth.edu.app_gps_360.dto.UsuarioDto;

public class MainActivity2 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Recupera el usuario enviado desde el login
        UsuarioDto usuario = (UsuarioDto) getIntent().getSerializableExtra("param_usuario");

        if (usuario != null) {
            ((TextView) findViewById(R.id.txtUsername)).setText("Username: " + usuario.getUsername());
            ((TextView) findViewById(R.id.txtNombre)).setText("Nombre: " + usuario.getNombre());
            ((TextView) findViewById(R.id.txtApellido)).setText("Apellido paterno: " + usuario.getApellidoPaterno());
            ((TextView) findViewById(R.id.txtEmail)).setText("Correo: " + usuario.getCorreoElectronico());
            ((TextView) findViewById(R.id.txtPerfil)).setText("Id de perfil: " + usuario.getIdPerfil());
        }

        com.google.android.material.button.MaterialButton btnContinuarMenu = findViewById(R.id.btnContinuarMenu);
        btnContinuarMenu.setOnClickListener(v -> {
            Intent intentMenu = new Intent(MainActivity2.this, MenuPrincipalActivity.class);
            intentMenu.putExtra("usuario", usuario); // Envía el usuario recibido del Login
            startActivity(intentMenu);
        });

    }
}