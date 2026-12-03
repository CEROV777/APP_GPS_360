package mx.uth.edu.app_gps_360.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import mx.uth.edu.app_gps_360.R;
import mx.uth.edu.app_gps_360.dto.Trayecto;

public class TrayectoAdapter extends RecyclerView.Adapter<TrayectoAdapter.TrayectoViewHolder> {

    public interface OnTrayectoClickListener {
        void onTrayectoClick(Trayecto trayecto);

        void onEliminarClick(Trayecto trayecto, int position);
    }

    // Lista completa de trayectos
    private final List<Trayecto> listaCompleta;

    // Lista que se muestra después de aplicar el filtro
    private final List<Trayecto> trayectos;

    private final OnTrayectoClickListener listener;

    public TrayectoAdapter(List<Trayecto> trayectos,
                           OnTrayectoClickListener listener) {

        this.listaCompleta = new ArrayList<>(trayectos);
        this.trayectos = new ArrayList<>(trayectos);
        this.listener = listener;
    }

    static class TrayectoViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombre;
        TextView tvDetalle;
        ImageButton btnEliminar;

        TrayectoViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvDetalle = itemView.findViewById(R.id.tvDetalle);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }

    @NonNull
    @Override
    public TrayectoViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trayecto, parent, false);

        return new TrayectoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(
            @NonNull TrayectoViewHolder holder,
            int position) {

        Trayecto t = trayectos.get(position);

        holder.tvNombre.setText(t.getNombre());

        String detalle = t.getPuntos() + " punto(s)";

        if (t.getCreado_en() != null
                && !t.getCreado_en().trim().isEmpty()) {

            detalle += "  •  " + formatearFecha(t.getCreado_en());
        }

        holder.tvDetalle.setText(detalle);

        holder.itemView.setOnClickListener(v -> {

            if (listener != null) {
                listener.onTrayectoClick(t);
            }
        });

        holder.btnEliminar.setOnClickListener(v -> {

            int posicionActual = holder.getAdapterPosition();

            if (listener != null
                    && posicionActual != RecyclerView.NO_POSITION) {

                listener.onEliminarClick(t, posicionActual);
            }
        });
    }

    @Override
    public int getItemCount() {
        return trayectos.size();
    }

    // Filtrar trayectos por nombre
    public void filtrar(String texto) {

        trayectos.clear();

        if (texto == null || texto.trim().isEmpty()) {

            trayectos.addAll(listaCompleta);

        } else {

            String busqueda = texto.toLowerCase(Locale.getDefault()).trim();

            for (Trayecto t : listaCompleta) {

                if (t.getNombre() != null
                        && t.getNombre()
                        .toLowerCase(Locale.getDefault())
                        .contains(busqueda)) {

                    trayectos.add(t);
                }
            }
        }

        notifyDataSetChanged();
    }

    // Obtener el total de trayectos registrados
    public int getTotalCount() {
        return listaCompleta.size();
    }

    // Eliminar de ambas listas para que no reaparezca al limpiar el buscador
    public void removeItem(int position) {

        if (position >= 0 && position < trayectos.size()) {

            Trayecto eliminado = trayectos.remove(position);

            listaCompleta.remove(eliminado);

            notifyItemRemoved(position);
        }
    }

    // Formatear fecha
    private String formatearFecha(String fechaRaw) {

        if (fechaRaw == null || fechaRaw.trim().isEmpty()) {
            return "Sin fecha";
        }

        try {

            java.text.SimpleDateFormat entrada =
                    new java.text.SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss",
                            Locale.getDefault()
                    );

            java.text.SimpleDateFormat salida =
                    new java.text.SimpleDateFormat(
                            "dd MMM yyyy · hh:mm a",
                            new Locale("es", "MX")
                    );

            java.util.Date fecha = entrada.parse(fechaRaw);

            return (fecha != null) ? salida.format(fecha) : fechaRaw;

        } catch (Exception e) {

            return fechaRaw;
        }
    }
}