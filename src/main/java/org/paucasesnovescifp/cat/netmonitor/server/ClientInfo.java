package org.paucasesnovescifp.cat.netmonitor.server;

import java.net.InetAddress;

public class ClientInfo {

    private InetAddress ip;

    private int portUDP;

    public ClientInfo(InetAddress ip, int portUDP) {
        this.ip = ip;
        this.portUDP = portUDP;
    }

    public InetAddress getIp() {
        return ip;
    }

    public int getPortUDP() {
        return portUDP;
    }


}
