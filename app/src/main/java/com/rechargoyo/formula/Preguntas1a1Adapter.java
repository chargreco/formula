package com.rechargoyo.formula;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

/**
 * Adaptador dinámico para el {@link RecyclerView} utilizado durante la creación de juegos tipo
 * Relacionar Columnas y Memorama ({@link Preg1a1}).
 * Permite agregar, editar y eliminar ítems dinámicamente y construir el payload JSON a enviar al servidor.
 *
 * CORREGIDO (29 nov 2026) — causa del bug "al agregar una pregunta se borran las anteriores":
 * antes se agregaba un TextWatcher NUEVO en cada onBindViewHolder sin quitar los anteriores.
 * Al agregar una pregunta (notifyDataSetChanged) o hacer scroll, el RecyclerView recicla los
 * ViewHolder y los watchers viejos seguían vivos apuntando al objeto de OTRA posición: cada
 * tecla o cada setText() escribía en la pregunta equivocada o la vaciaba. Ahora cada EditText
 * tiene UN SOLO TextWatcher, creado una vez en onCreateViewHolder, que escribe en el modelo
 * según holder.getAdapterPosition() en el momento del evento.
 * También se corrigió el botón de eliminar (usaba la posición capturada en el bind, que quedaba
 * vieja al agregar/quitar ítems) y post() ahora usa JSONObject/JSONArray, que escapa comillas
 * y saltos de línea: antes se concatenaba texto a mano y una comilla en la pregunta rompía
 * el JSON guardado en la base de datos.
 *
 * @author Eduardo
 * @version 1.1
 */
public class Preguntas1a1Adapter extends RecyclerView.Adapter<Preguntas1a1Adapter.ViewHolder> {

    /** Lista actual de pares de pregunta y respuesta. */
    private final List<Pregunta1a1> pregunta1a1List;

    /** Contexto de la aplicación. */
    private Context context;

    /**
     * Construye un nuevo adaptador para el editor de preguntas 1 a 1.
     *
     * @param context         Contexto de la interfaz.
     * @param pregunta1a1List Lista dinámica de objetos {@link Pregunta1a1}.
     */
    public Preguntas1a1Adapter(Context context, List<Pregunta1a1> pregunta1a1List) {
        this.pregunta1a1List = pregunta1a1List;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_p1a1, parent, false);
        ViewHolder holder = new ViewHolder(view);

        // Un solo TextWatcher por campo, creado una vez. Escribe en el modelo
        // de la posición ACTUAL del holder, no de la que tenía cuando se creó.
        holder.preg1a1.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) pregunta1a1List.get(pos).setQust(s.toString());
            }
        });
        holder.resp1a1.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) pregunta1a1List.get(pos).setAsw(s.toString());
            }
        });

        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pregunta1a1 p1a1 = pregunta1a1List.get(position);

        holder.numPreg1a1.setText("Pregunta " + (position + 1));
        holder.preg1a1.setText(p1a1.getQust());
        holder.resp1a1.setText(p1a1.getAsw());

        // Eliminar elemento de la lista al presionar el botón de descarte
        holder.exitp1a1.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                pregunta1a1List.remove(pos);
                notifyItemRemoved(pos);
                notifyItemRangeChanged(pos, pregunta1a1List.size());
            }
        });
    }

    @Override
    public int getItemCount() {
        return pregunta1a1List.size();
    }

    /**
     * ViewHolder para el ítem editable de pregunta 1 a 1.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView numPreg1a1;
        Button exitp1a1;
        EditText preg1a1;
        EditText resp1a1;

        ViewHolder(View view) {
            super(view);
            numPreg1a1 = view.findViewById(R.id.numPreg1a1);
            exitp1a1 = view.findViewById(R.id.exitp1a1);
            preg1a1 = view.findViewById(R.id.preg1a1);
            resp1a1 = view.findViewById(R.id.resp1a1);
        }
    }

    /**
     * Serializa la lista actual de preguntas 1 a 1 a un formato en cadena JSON apto para ser enviado al servidor PHP.
     * Usa JSONObject/JSONArray para que comillas, diagonales y saltos de línea queden escapados.
     * Las parejas con la pregunta vacía se saltan (antes se guardaba siempre el ítem vacío inicial).
     *
     * @return Cadena formateada en JSON (ej. {@code [{"preg":"...","resp":"..."},...]}).
     */
    public String post() {
        JSONArray arr = new JSONArray();
        for (Pregunta1a1 p1a1 : pregunta1a1List) {
            if (p1a1.getQust() == null || p1a1.getQust().trim().isEmpty()) continue;
            try {
                JSONObject o = new JSONObject();
                o.put("preg", p1a1.getQust());
                o.put("resp", p1a1.getAsw());
                arr.put(o);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return arr.toString();
    }

    /**
     * Obtiene la lista de preguntas actual.
     *
     * @return Lista de objetos {@link Pregunta1a1}.
     */
    public List<Pregunta1a1> getPregunta1a1() {
        return pregunta1a1List;
    }
}
