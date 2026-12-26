package org.paucasesnovescifp.cat.netmonitor.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TcpServer {

    private static final int PORT = 5000;

    private final ClientRegistry registry = new ClientRegistry();
    private final UdpBroadcaster broadcaster;
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final List<Socket> sockets = new ArrayList<>();

    private volatile ServerSocket serverSocket;
    private volatile boolean actiu = true;

    public TcpServer() throws IOException {
        this.broadcaster = new UdpBroadcaster(registry);
    }

    public void iniciar() {
        try (ServerSocket servidor = new ServerSocket(PORT)) {
            this.serverSocket = servidor;
            System.out.println("Servidor en puerto " + PORT);

            while (actiu) {
                try {
                    Socket client = servidor.accept();
                    synchronized (this) {
                        if (!actiu) {
                            client.close();
                            break;
                        }
                        sockets.add(client);
                    }
                    pool.execute(new ClientHandler(client, registry, broadcaster, this));
                } catch (SocketException e) {
                    if (actiu) {
                        System.err.println(e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        } finally {
            pool.shutdown();
            broadcaster.tancarSocket();
            System.out.println("Servidor detenido");
        }
    }

    public boolean isActiu() {
        return actiu;
    }

    public synchronized void eliminarSocket(Socket socket) {
        sockets.remove(socket);
    }

    public synchronized void aturar() {
        if (!actiu) {
            return;
        }
        actiu = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        for (Socket s : sockets) {
            try {
                if (!s.isClosed()) {
                    s.close();
                }
            } catch (IOException ignored) {
            }
        }
        pool.shutdown();
    }

    public static void main(String[] args) {
        try {
            new TcpServer().iniciar();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}