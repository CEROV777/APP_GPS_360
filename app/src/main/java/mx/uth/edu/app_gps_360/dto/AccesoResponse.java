package mx.uth.edu.app_gps_360.dto;

import com.google.gson.annotations.SerializedName;

public class AccesoResponse {
    private boolean acceso;
    private String message;

    @SerializedName("usuario")
    private UsuarioDto usuarioData;

    public boolean isAcceso() { return acceso; }
    public void setAcceso(boolean acceso) { this.acceso = acceso; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public UsuarioDto getUsuarioData() { return usuarioData; }
    public void setUsuarioData(UsuarioDto usuarioData) { this.usuarioData = usuarioData; }

    public String getUsername() {
        if (usuarioData != null && usuarioData.getUsername() != null) {
            return usuarioData.getUsername();
        }
        return "";
    }
}