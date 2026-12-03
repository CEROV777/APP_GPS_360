package mx.uth.edu.app_gps_360.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import mx.uth.edu.app_gps_360.R;
import mx.uth.edu.app_gps_360.dto.Trayecto;

public class TrayectoAdapter extends RecyclerView.Adapter<TrayectoAdapter.TrayectoViewHolder> {

    public interface OnTrayectoClickListener {
        void onTrayectoClick(Trayecto trayecto);
        void onEliminarClick(Trayecto trayecto, int position);
    }

    private final List<Trayecto> trayectos;
    private final OnTrayectoClickListener listener;

    public TrayectoAdapter(List<Trayecto> trayectos, OnTrayectoClickListener listener) {
        this.trayectos = trayectos;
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
    public TrayectoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trayecto, parent, false);
        return new TrayectoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull TrayectoViewHolder holder, int position) {
        Trayecto t = trayectos.get(position);
        holder.tvNombre.setText(t.getNombre());

        String detalle = t.getPuntos() + " punto(s)";

        if (t.getCreado_en() != null && !t.getCreado_en().trim().isEmpty()) {
            detalle += "  •  " + formatearFecha(t.getCreado_en());
        }

        holder.tvDetalle.setText(detalle);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTrayectoClick(t);
            }
        });

        holder.btnEliminar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEliminarClick(t, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return trayectos != null ? trayectos.size() : 0;
    }

    public void removeItem(int position) {
        if (position >= 0 && position < trayectos.size()) {
            trayectos.remove(position);
            notifyItemRemoved(position);
        }
    }

    private String formatearFecha(String fechaRaw) {
        if (fechaRaw == null || fechaRaw.trim().isEmpty()) {
            return "Sin fecha";
        }

        try {
            java.text.SimpleDateFormat entrada =
                    new java.text.SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss",
                            java.util.Locale.getDefault());

            java.text.SimpleDateFormat salida =
                    new java.text.SimpleDateFormat(
                            "dd MMM yyyy · hh:mm a",
                            new java.util.Locale("es", "MX"));

            java.util.Date fecha = entrada.parse(fechaRaw);

            return (fecha != null) ? salida.format(fecha) : fechaRaw;

        } catch (Exception e) {
            return fechaRaw;
        }
    }
}