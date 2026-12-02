package mx.uth.edu.app_gps_360.ws;

import mx.uth.edu.app_gps_360.dto.AccesoResponse;
import mx.uth.edu.app_gps_360.dto.CoordenadaResponse;
import mx.uth.edu.app_gps_360.dto.DetalleTrayectoResponse;
import mx.uth.edu.app_gps_360.dto.EliminarTrayectoResponse;
import mx.uth.edu.app_gps_360.dto.TrayectoResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface WebApiService {

    @GET("acceso.php")
    Call<AccesoResponse> validaAcceso(
            @Query("username") String username,
            @Query("password") String password);

    @GET("guardar_coordenadas.php")
    Call<CoordenadaResponse> guardarCoordenada(
            @Query("usuario") String usuario,
            @Query("trayecto") String trayecto,
            @Query("latitud") double latitud,
            @Query("longitud") double longitud
    );

    @GET("listar_trayectos.php")
    Call<TrayectoResponse> getTrayectos(
            @Query("usuario") String usuario
    );

    @GET("obtener_coordenadas.php")
    Call<DetalleTrayectoResponse> getCoordenadas(
            @Query("usuario") String usuario,
            @Query("trayecto") String trayecto
    );

    @GET("eliminar_trayecto.php")
    Call<EliminarTrayectoResponse> eliminarTrayecto(
            @Query("usuario") String usuario,
            @Query("trayecto") String trayecto
    );
}