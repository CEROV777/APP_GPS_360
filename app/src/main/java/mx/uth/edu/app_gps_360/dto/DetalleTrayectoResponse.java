package mx.uth.edu.app_gps_360.dto;


import java.util.List;

public class DetalleTrayectoResponse {

    private  boolean encontrado;
    private String mensaje;
    List<Coordenadas> coordenadas;

    public String getMensaje() {
        return mensaje;
    }

    public List<Coordenadas> getCoordenadas() {
        return coordenadas;
    }

    public boolean isEncontrado() {
        return encontrado;
    }
}
