package mx.uth.edu.app_gps_360.dto;

import com.google.gson.annotations.SerializedName;

public class Coordenadas {

    @SerializedName(value = "latitud", alternate = {"latitude"})
    private double latitud;

    @SerializedName(value = "longitud", alternate = {"longitude"})
    private double longitud;

    @SerializedName(value = "registrado_en", alternate = {"fecha_registro"})
    private String fecha_registro;

    public double getLatitud() {
        return latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public String getFecha_registro() {
        return fecha_registro;
    }
}



