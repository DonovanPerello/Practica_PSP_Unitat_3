package org.paucasesnovescifp.cat.netmonitor.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;
import java.time.LocalTime;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final ClientRegistry registry;
    private final UdpBroadcaster broadcaster;
    private final TcpServer server;

    public ClientHandler(Socket socket, ClientRegistry registry, UdpBroadcaster broadcaster, TcpServer server) {
        this.socket = socket;
        this.registry = registry;
        this.broadcaster = broadcaster;
        this.server = server;
    }

    @Override
    public void run() {
        ClientInfo info = null;
        String ip = socket.getInetAddress().getHostAddress();

        try (Socket s = this.socket;
             BufferedReader entrada = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter sortida = new PrintWriter(s.getOutputStream(), true)) {

            String handshake = entrada.readLine();
            if (handshake == null || !handshake.toUpperCase().startsWith("UDPPORT ")) {
                sortida.println("ERROR Handshake inválido");
                return;
            }

            int portUdp;
            try {
                portUdp = Integer.parseInt(handshake.substring(8).trim());
                if (portUdp < 1 || portUdp > 65535) {
                    sortida.println("ERROR Puerto inválido");
                    return;
                }
            } catch (NumberFormatException e) {
                sortida.println("ERROR Puerto inválido");
                return;
            }

            info = new ClientInfo(s.getInetAddress(), portUdp);
            registry.registrarClient(info);
            System.out.println("Conectado: " + ip);

            broadcaster.enviarATots("NEW_CLIENT|" + ip + " se ha conectado");
            broadcaster.enviarATots("TOTAL Actualmente hay " + registry.getTotalClients() + " clientes conectados");

            String linia;
            while ((linia = entrada.readLine()) != null) {
                String[] parts = linia.trim().split(" ", 2);
                String comanda = parts[0].toUpperCase();

                switch (comanda) {
                    case "TIME" -> sortida.println(LocalTime.now());
                    case "ECHO" -> {
                        if (parts.length < 2 || parts[1].isBlank()) {
                            sortida.println("ERROR Falta texto");
                        } else {
                            sortida.println("OK");
                            broadcaster.enviarATots("MSG|" + ip + ": " + parts[1]);
                        }
                    }
                    case "COUNT" -> sortida.println("CLIENTS|" + registry.getTotalClients());
                    case "BYE" -> {
                        sortida.println("BYE");
                        return;
                    }
                    case "SHUTDOWN" -> {
                        if (s.getInetAddress().isLoopbackAddress()) {
                            sortida.println("SERVER_DOWN|El servidor se apaga");
                            broadcaster.enviarATots("SERVER_DOWN|El servidor se apaga");
                            server.aturar();
                            return;
                        } else {
                            sortida.println("ERROR Permiso denegado");
                        }
                    }
                    default -> sortida.println("ERROR Comando desconocido");
                }
            }
        } catch (SocketException e) {
            if (server.isActiu()) {
                System.out.println("Desconectado: " + ip);
            }
        } catch (IOException e) {
            if (server.isActiu()) {
                System.err.println(e.getMessage());
            }
        } finally {
            if (info != null) {
                registry.eliminarClient(info);
                if (server.isActiu()) {
                    broadcaster.enviarATots("CLIENT_LEFT|" + ip + " se ha desconectado");
                    broadcaster.enviarATots("TOTAL Actualmente hay " + registry.getTotalClients() + " clientes conectados");
                }
            }
            server.eliminarSocket(socket);
        }
    }
}