package mx.uth.edu.app_gps_360.dto;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class UsuarioDto implements Serializable {
    @SerializedName("user")
    private String username;

    private String nombre;

    @SerializedName("apaterno")
    private String apellidoPaterno;

    @SerializedName("amaterno")
    private String apellidoMaterno;

    @SerializedName("email")
    private String correoElectronico;

    @SerializedName("id_perfil")
    private int idPerfil;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidoPaterno() { return apellidoPaterno; }
    public void setApellidoPaterno(String apellidoPaterno) { this.apellidoPaterno = apellidoPaterno; }

    public String getApellidoMaterno() { return apellidoMaterno; }
    public void setApellidoMaterno(String apellidoMaterno) { this.apellidoMaterno = apellidoMaterno; }

    public String getCorreoElectronico() { return correoElectronico; }
    public void setCorreoElectronico(String correoElectronico) { this.correoElectronico = correoElectronico; }

    public int getIdPerfil() { return idPerfil; }
    public void setIdPerfil(int idPerfil) { this.idPerfil = idPerfil; }
}