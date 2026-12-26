package org.paucasesnovescifp.cat.netmonitor.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;

public class UdpNotificationListener implements Runnable{
    private final DatagramSocket socketUdp;

    public UdpNotificationListener(DatagramSocket socketUdp){

        this.socketUdp = socketUdp;
    }

    @Override
    public void run() {
        byte[] buffer = new byte[1024];

        try {
            while (!socketUdp.isClosed()) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socketUdp.receive(packet);

                String mensaje = new String(packet.getData(), 0, packet.getLength());
                System.out.println("\n[ALERTA UDP] " + mensaje);
            }
        } catch (SocketException e) {
            if (!socketUdp.isClosed()) {
                System.err.println("Error al recibir notificación UDP: " + e.getMessage());
            } else {
                System.out.println("Escucha UDP cerrada correctamente.");
            }
        } catch (IOException e) {
            System.err.println("Error de E/S en UDP: " + e.getMessage());
        }
    }
}
