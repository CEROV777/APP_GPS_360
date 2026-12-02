package mx.uth.edu.app_gps_360.dto;

import java.util.List;

public class TrayectoResponse {
    private boolean encontrado;
    private int total;
    private List<Trayecto> trayectos;   // ← antes decía "trayecto"

    public boolean isEncontrado() {
        return encontrado;
    }

    public void setEncontrado(boolean encontrado) {
        this.encontrado = encontrado;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public List<Trayecto> getTrayecto() {
        return trayectos;
    }

    public void setTrayecto(List<Trayecto> trayectos) {
        this.trayectos = trayectos;
    }
}


