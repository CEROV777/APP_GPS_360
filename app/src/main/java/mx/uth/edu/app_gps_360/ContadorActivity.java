package mx.uth.edu.app_gps_360;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ContadorActivity extends AppCompatActivity {

    private final ActivityResultLauncher<String> permisoNotificaciones =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    concedido -> {
                        if (!concedido) {
                            Toast.makeText(this,
                                    "Sin permiso, el contador funciona pero no verás la notificación",
                                    Toast.LENGTH_LONG).show();
                        }
                        iniciarServicio();
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contador);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnIniciar = findViewById(R.id.btnIniciar);
        Button btnDetener = findViewById(R.id.btnDetener);

        btnIniciar.setOnClickListener(v -> pedirPermisoEIniciar());
        btnDetener.setOnClickListener(v -> detenerServicio());
    }

    private void pedirPermisoEIniciar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            iniciarServicio();
        }
    }

    private void iniciarServicio() {
        Intent intent = new Intent(this, ContadorService.class);
        ContextCompat.startForegroundService(this, intent);
        Toast.makeText(this, "Contador iniciado", Toast.LENGTH_SHORT).show();
    }

    private void detenerServicio() {
        stopService(new Intent(this, ContadorService.class));
        Toast.makeText(this, "Contador detenido", Toast.LENGTH_SHORT).show();
    }
}