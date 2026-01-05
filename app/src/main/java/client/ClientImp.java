package client;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import bussiness_logic.Evento;
import utility.BQueue;


// Nota: A ui ao chamar os metodo tem de criar uma nova thread
public class ClientImp {
    boolean autenticado = false;
    private Socket s;
    private GestaoInfoStub stub;


    public ClientImp() {
        try{
            s = new Socket("localhost",12345);

            DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
            DataInputStream dis = new DataInputStream(new BufferedInputStream(s.getInputStream()));
            
            Map<Integer, BQueue<byte[]>> requestsMap = new HashMap<>();
            ReentrantLock mapLock = new ReentrantLock();

            this.stub = new GestaoInfoStub(dos, requestsMap, mapLock);
            ClientReceiver receiver = new ClientReceiver(dis, requestsMap, mapLock);

            Thread tReceiver = new Thread(receiver);
            tReceiver.start();
        } catch (Exception e){
            e.getMessage();
            e.printStackTrace();
        }
            
    }

    public boolean adicionarVenda(String name, Double price, int quantity) {
        return stub.adicionarVenda(name, price, quantity);
    }

    public int autenticar(String username, String password) {
        return stub.autenticar(username, password);
    }

    public int getQuantidadeVendas(String name, int lastDays) {
        return stub.getQuantidadeVendas(name, lastDays);
    }

    public double getVolumeVendas(String name, int lastDays) {
        return stub.getVolumeVendas(name, lastDays);
    }

    public double getPrecoMedioVenda(String name, int lastDays) {
        return stub.getPrecoMedioVenda(name, lastDays);
    }

    public double getPrecoMaximoVenda(String name, int lastDays) {
        return stub.getPrecoMaximoVenda(name, lastDays);
    }

    public List<Evento> getEventosFiltrados(List<String> products, int lastDays) {
        return stub.getEventosFiltrados(products, lastDays);
    }

    public boolean vendasSimultaneas(String p1, String p2){
        return stub.vendasSimultaneas(p1, p2);
    }

    public String vendasConsecutivas(int n){
        return stub.vendasConsecutivas(n);
    }

    public void fecharCliente() {
        try {
            this.s.close();
        }
        catch (IOException e) {
            System.out.println("Wtf happened ???");
        }
    }
}