package org.paucasesnovescifp.cat.netmonitor.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramSocket;
import java.net.Socket;
import java.util.Scanner;

public class TcpClient {

    private static final String HOST = "127.0.0.1";
    private static final int TCP_PORT = 5000;

    public static void main(String[] args) {
        try (Socket socketTcp = new Socket(HOST, TCP_PORT);
             DatagramSocket socketUdp = new DatagramSocket();
             BufferedReader entrada = new BufferedReader(new InputStreamReader(socketTcp.getInputStream()));
             PrintWriter sortida = new PrintWriter(socketTcp.getOutputStream(), true);
             Scanner teclat = new Scanner(System.in)) {

            sortida.println("UDPPORT " + socketUdp.getLocalPort());
            new Thread(new UdpNotificationListener(socketUdp)).start();

            boolean continuar = true;
            while (continuar) {
                System.out.println("\n1. TIME\n2. ECHO\n3. COUNT\n4. BYE\n5. SHUTDOWN");
                System.out.print("Opción: ");
                String opcio = teclat.nextLine().trim();

                switch (opcio) {
                    case "1" -> {
                        sortida.println("TIME");
                        continuar = leerRespuesta(entrada);
                    }
                    case "2" -> {
                        System.out.print("Texto: ");
                        sortida.println("ECHO " + teclat.nextLine());
                        continuar = leerRespuesta(entrada);
                    }
                    case "3" -> {
                        sortida.println("COUNT");
                        continuar = leerRespuesta(entrada);
                    }
                    case "4" -> {
                        sortida.println("BYE");
                        leerRespuesta(entrada);
                        continuar = false;
                    }
                    case "5" -> {
                        sortida.println("SHUTDOWN");
                        String respuesta = entrada.readLine();
                        if (respuesta == null) {
                            System.out.println("Servidor cerrado");
                            continuar = false;
                        } else {
                            System.out.println(respuesta);
                            if (!respuesta.startsWith("ERROR")) {
                                continuar = false;
                            }
                        }
                    }
                    default -> System.out.println("Opción inválida");
                }
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    private static boolean leerRespuesta(BufferedReader entrada) throws IOException {
        String respuesta = entrada.readLine();
        if (respuesta == null) {
            System.out.println("Servidor cerrado");
            return false;
        }
        System.out.println(respuesta);
        return true;
    }
}