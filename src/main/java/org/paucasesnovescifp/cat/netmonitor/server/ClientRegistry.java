package org.paucasesnovescifp.cat.netmonitor.server;

import java.util.ArrayList;
import java.util.List;

public class ClientRegistry {

    private List<ClientInfo> listaRegistroClientes = new ArrayList<>();


    public synchronized void registrarClient( ClientInfo info){

        listaRegistroClientes.add(info);

    }

    public synchronized void eliminarClient ( ClientInfo info){
        listaRegistroClientes.remove(info);
    }

    public synchronized int getTotalClients(){
        return listaRegistroClientes.size();
    }
    public synchronized List<ClientInfo> obtenirCopiaClients(){

        return new ArrayList<>(listaRegistroClientes);
    }


}
