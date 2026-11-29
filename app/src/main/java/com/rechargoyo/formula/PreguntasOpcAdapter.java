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
 * Adaptador dinámico para el {@link RecyclerView} utilizado durante la creación de Cuestionarios Simples y Tres en Raya ({@link PregOpc}).
 * Permite capturar las opciones de respuesta de cada pregunta y serializar la estructura a JSON.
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
public class PreguntasOpcAdapter extends RecyclerView.Adapter<PreguntasOpcAdapter.ViewHolder> {

    /** Lista dinámica de preguntas de opción múltiple. */
    private final List<PreguntaOpc> preguntaOpcList;

    /**
     * Construye un adaptador para el editor de preguntas de opción múltiple.
     *
     * @param context         Contexto de la interfaz de usuario.
     * @param preguntaOpcList Lista dinámica de objetos {@link PreguntaOpc}.
     */
    public PreguntasOpcAdapter(Context context, List<PreguntaOpc> preguntaOpcList) {
        this.preguntaOpcList = preguntaOpcList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.layout_popc, parent, false);
        ViewHolder holder = new ViewHolder(view);

        // Un solo TextWatcher por campo, creado una vez. Escribe en el modelo
        // de la posición ACTUAL del holder, no de la que tenía cuando se creó.
        holder.pregOpc.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) preguntaOpcList.get(pos).setPregunta(s.toString());
            }
        });
        holder.resp1Opc.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) preguntaOpcList.get(pos).setRespuesta1(s.toString());
            }
        });
        holder.resp2Opc.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) preguntaOpcList.get(pos).setRespuesta2(s.toString());
            }
        });
        holder.resp3Opc.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) preguntaOpcList.get(pos).setRespuesta3(s.toString());
            }
        });
        holder.respCorrectOpc.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) preguntaOpcList.get(pos).setRespuestaCorrecta(s.toString());
            }
        });

        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PreguntaOpc pOpc = preguntaOpcList.get(position);
        holder.numPregOpc.setText("Pregunta " + (position + 1));
        holder.pregOpc.setText(pOpc.getPregunta());
        holder.resp1Opc.setText(pOpc.getRespuesta1());
        holder.resp2Opc.setText(pOpc.getRespuesta2());
        holder.resp3Opc.setText(pOpc.getRespuesta3());
        holder.respCorrectOpc.setText(pOpc.getRespuestaCorrecta());

        holder.exitOpc.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                preguntaOpcList.remove(pos);
                notifyItemRemoved(pos);
                notifyItemRangeChanged(pos, preguntaOpcList.size());
            }
        });
    }

    @Override
    public int getItemCount() {
        return preguntaOpcList.size();
    }

    /**
     * ViewHolder que administra los campos de entrada de la pregunta y sus 4 opciones de respuesta.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView numPregOpc;
        Button exitOpc;
        EditText pregOpc;
        EditText resp1Opc;
        EditText resp2Opc;
        EditText resp3Opc;
        EditText respCorrectOpc;

        ViewHolder(View view) {
            super(view);
            numPregOpc = view.findViewById(R.id.numPregOpc);
            exitOpc = view.findViewById(R.id.exitpopc);
            pregOpc = view.findViewById(R.id.pregopc);
            resp1Opc = view.findViewById(R.id.resp1opc);
            resp2Opc = view.findViewById(R.id.resp2opc);
            resp3Opc = view.findViewById(R.id.resp3opc);
            respCorrectOpc = view.findViewById(R.id.respcorrectopc);
        }
    }

    /**
     * Serializa la lista de preguntas de opción múltiple a formato JSON.
     * Usa JSONObject/JSONArray para que comillas, diagonales y saltos de
     * línea queden escapados. Las preguntas con el texto vacío se saltan
     * (antes se guardaba siempre el ítem vacío inicial).
     *
     * @return Cadena JSON formateada con las preguntas y respuestas.
     */
    public String post() {
        JSONArray arr = new JSONArray();
        for (PreguntaOpc p : preguntaOpcList) {
            if (p.getPregunta() == null || p.getPregunta().trim().isEmpty()) continue;
            try {
                JSONObject o = new JSONObject();
                o.put("preg", p.getPregunta());
                o.put("resp1", p.getRespuesta1());
                o.put("resp2", p.getRespuesta2());
                o.put("resp3", p.getRespuesta3());
                o.put("respcorrect", p.getRespuestaCorrecta());
                arr.put(o);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return arr.toString();
    }

    /**
     * Obtiene la lista de preguntas de opción múltiple.
     *
     * @return Lista de objetos {@link PreguntaOpc}.
     */
    public List<PreguntaOpc> getPreguntaOpc() {
        return preguntaOpcList;
    }
}
