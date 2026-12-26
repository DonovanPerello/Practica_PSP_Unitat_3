package org.paucasesnovescifp.cat.netmonitor.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;

public class UdpBroadcaster {

    private DatagramSocket socketUdp;

    private ClientRegistry referenciaClientes;

    public UdpBroadcaster( ClientRegistry referenciaClientes) throws SocketException{


        this.socketUdp = new DatagramSocket(6000);
        this.referenciaClientes = referenciaClientes;
    }

    public synchronized void enviarATots(String mensaje){
        if (this.socketUdp == null || this.socketUdp.isClosed()) {
            return;
        }

        ClientRegistry rC = this.referenciaClientes;

        byte[] mensajeEnByte = mensaje.getBytes();

        if (this.socketUdp == null || this.socketUdp.isClosed()) return;

        for( ClientInfo cI : rC.obtenirCopiaClients() ){

            DatagramPacket paquet = new DatagramPacket(mensajeEnByte, mensajeEnByte.length ,cI.getIp(),cI.getPortUDP());
            try {
                socketUdp.send(paquet);
            } catch (IOException e){
                e.printStackTrace();
            }
        }

    }

    public synchronized void tancarSocket(){
        if(this.socketUdp != null && !this.socketUdp.isClosed()){
            socketUdp.close();
        }
    }
}
