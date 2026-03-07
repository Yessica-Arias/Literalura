package com.alura.literatura.service;

import com.alura.literatura.model.DatosRespuesta;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ConvierteDatos {
    ObjectMapper objectMapper = new ObjectMapper();
    public <T> T obtenerDatos(String json, Class<T> clase) {
        try {
            return objectMapper.readValue(json,clase);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
