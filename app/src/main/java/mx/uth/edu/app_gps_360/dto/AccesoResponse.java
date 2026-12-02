package mx.uth.edu.app_gps_360.dto;

public class AccesoResponse extends UsuarioDto {
    private boolean acceso;

    public boolean isAcceso() { return acceso; }
    public void setAcceso(boolean acceso) { this.acceso = acceso; }
}
