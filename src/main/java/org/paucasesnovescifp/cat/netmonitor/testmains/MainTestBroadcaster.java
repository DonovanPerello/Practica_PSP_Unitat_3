package org.paucasesnovescifp.cat.netmonitor.testmains;
import org.paucasesnovescifp.cat.netmonitor.server.ClientInfo;
import org.paucasesnovescifp.cat.netmonitor.server.ClientRegistry;
import org.paucasesnovescifp.cat.netmonitor.server.UdpBroadcaster;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
public class MainTestBroadcaster {

        public static void main(String[] args) {
            ClientRegistry registry = new ClientRegistry();
            UdpBroadcaster broadcaster = null;

            try (DatagramSocket receptorFictici = new DatagramSocket()) {
                // Evita quedar bloqueado si algo falla y no llega el paquete
                receptorFictici.setSoTimeout(3000);

                // 1. Arrancamos el broadcaster (puerto 6000)
                broadcaster = new UdpBroadcaster(registry);

                // 2. Registramos un cliente ficticio apuntando a nuestro receptor local
                InetAddress ipLocal = InetAddress.getByName("127.0.0.1");
                int portReceptor = receptorFictici.getLocalPort();
                ClientInfo clientFictici = new ClientInfo(ipLocal, portReceptor);

                registry.registrarClient(clientFictici);
                System.out.println("Clients registrats: " + registry.getTotalClients());
                System.out.println("Client fictici escoltant a 127.0.0.1:" + portReceptor);

                // 3. Enviamos la notificación UDP con el broadcaster
                broadcaster.enviarATots("TEST|Hola des de UdpBroadcaster!");
                System.out.println("Paquet enviat.");

                // 4. Recibimos el paquete para comprobar que ha salido y llegado bien
                byte[] buffer = new byte[1024];
                DatagramPacket paquetRebut = new DatagramPacket(buffer, buffer.length);
                receptorFictici.receive(paquetRebut);

                String missatgeRebut = new String(paquetRebut.getData(), 0, paquetRebut.getLength());
                System.out.println("Rebut de " + paquetRebut.getAddress() + ":" + paquetRebut.getPort()
                        + " -> " + missatgeRebut);

                // 5. Probamos la eliminación en el monitor
                registry.eliminarClient(clientFictici);
                System.out.println("Clients després d'eliminar: " + registry.getTotalClients());

            } catch (SocketTimeoutException e) {
                System.err.println("Temps esgotat: no s'ha rebut cap paquet UDP.");
            } catch (IOException e) {
                System.err.println("Error a la prova de la Fita 1: " + e.getMessage());
            } finally {
                if (broadcaster != null) {
                    broadcaster.tancarSocket();
                    System.out.println("Socket del broadcaster (port 6000) tancat.");
                }
            }
        }
    }
