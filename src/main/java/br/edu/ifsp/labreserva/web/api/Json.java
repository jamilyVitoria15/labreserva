package br.edu.ifsp.labreserva.web.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/** Gson configurado para as datas e horas do java.time (ISO-8601: 2026-12-15, 08:00). */
public final class Json {

    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class,
                    (JsonSerializer<LocalDate>) (v, t, c) -> new JsonPrimitive(v.toString()))
            .registerTypeAdapter(LocalDate.class,
                    (JsonDeserializer<LocalDate>) (j, t, c) -> lerData(j.getAsString()))
            .registerTypeAdapter(LocalTime.class,
                    (JsonSerializer<LocalTime>) (v, t, c) -> new JsonPrimitive(v.toString()))
            .registerTypeAdapter(LocalTime.class,
                    (JsonDeserializer<LocalTime>) (j, t, c) -> lerHora(j.getAsString()))
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonSerializer<LocalDateTime>) (v, t, c) -> new JsonPrimitive(v.toString()))
            .create();

    private Json() {
    }

    private static LocalDate lerData(String texto) {
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw new JsonParseException("Data inválida: use o formato AAAA-MM-DD.");
        }
    }

    private static LocalTime lerHora(String texto) {
        try {
            return LocalTime.parse(texto);
        } catch (DateTimeParseException e) {
            throw new JsonParseException("Hora inválida: use o formato HH:MM.");
        }
    }
}
