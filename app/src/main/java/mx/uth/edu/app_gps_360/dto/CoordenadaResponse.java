package mx.uth.edu.app_gps_360.dto;

import com.google.gson.annotations.SerializedName;

public class CoordenadaResponse {

    private boolean guardado;
    private String mensaje;

    @SerializedName("trayecto_id")
    private String trayectoId;

    public boolean isGuardado() {
        return guardado;
    }


    public String getTrayectoId() {
        return trayectoId;
    }

}
