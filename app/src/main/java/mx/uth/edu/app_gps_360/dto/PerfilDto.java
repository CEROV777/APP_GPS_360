package mx.uth.edu.app_gps_360.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PerfilDto implements Serializable {
    private int id_perfil;
    private String nombre;
    private List<ModuloDto> modulos = new ArrayList<>();

    public int getId_perfil() { return id_perfil; }
    public void setId_perfil(int id_perfil) { this.id_perfil = id_perfil; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public List<ModuloDto> getModulos() { return modulos; }
    public void setModulos(List<ModuloDto> modulos) { this.modulos = modulos; }
}