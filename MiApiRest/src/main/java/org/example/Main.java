package org.example;
import com.sun.net.httpserver.HttpServer;
import org.example.controllers.UsuariosHandler;

import java.io.IOException;
import java.net.InetSocketAddress;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Endpoints
        server.createContext("/usuarios", new UsuariosHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("Servidor iniciado en http://localhost:8080");



    }
}