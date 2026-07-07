package org.example.controllers;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.models.Usuario;
import org.example.services.UsuarioService;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class UsuariosHandler implements HttpHandler {

    private final UsuarioService service = new UsuarioService();
    private final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String response = "";

        if (method.equalsIgnoreCase("GET")) {
            String path = exchange.getRequestURI().getPath(); // /usuarios o /usuarios/{id}
            String[] parts = path.split("/");

            if (parts.length == 2) {
                // /usuarios → listar todos
                response = gson.toJson(service.listar());
            } else if (parts.length >= 3) {
                // /usuarios/{id}
                try {
                    int id = Integer.parseInt(parts[2]);
                    Usuario usuario = service.obtenerPorId(id);
                    if (usuario != null) {
                        response = gson.toJson(usuario);
                    } else {
                        response = gson.toJson("Usuario no encontrado con id: " + id);
                    }
                } catch (NumberFormatException e) {
                    response = gson.toJson("Formato de id inválido");
                }
            }
        } else if (method.equalsIgnoreCase("POST")) {
            // Crear usuario
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Usuario nuevo = gson.fromJson(body, Usuario.class);
            service.agregar(nuevo);
            response = gson.toJson(nuevo);

        } else if (method.equalsIgnoreCase("PUT")) {
            // Actualizar usuario
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Usuario actualizado = gson.fromJson(body, Usuario.class);
            service.actualizar(actualizado);
            response = gson.toJson("Usuario actualizado: " + actualizado.getId());

        } else if (method.equalsIgnoreCase("DELETE")) {
            // Eliminar usuario
            String path = exchange.getRequestURI().getPath(); // /usuarios/{id}
            String[] parts = path.split("/");
            if (parts.length >= 3) {
                try {
                    int id = Integer.parseInt(parts[2]);
                    service.eliminar(id);
                    response = gson.toJson("Usuario eliminado con id: " + id);
                } catch (NumberFormatException e) {
                    response = gson.toJson("Formato de id inválido");
                }
            } else {
                response = gson.toJson("Debe especificar un id para eliminar");
            }
        }

        // Respuesta común
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, response.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes());
        }
    }
}
