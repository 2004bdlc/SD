package client;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import bussiness_logic.Evento;
import bussiness_logic.GestaoVendas;
import utility.BQueue;
import utility.Utilitys;

public class GestaoInfoStub implements GestaoVendas {
    private final DataOutputStream dos;
    private int id;

    private Map<Integer, BQueue<byte[]>> replies;
    private ReentrantLock mapLock; //para o map
    private ReentrantLock writeLock; //para a thread


    Lock ls = new ReentrantLock();
    
    public GestaoInfoStub(DataOutputStream dos, Map<Integer, BQueue<byte[]>> map, ReentrantLock mapLock) throws IOException{
        this.id = 0;
        this.dos = dos;
        this.replies = map;
        this.mapLock = mapLock;
        this.writeLock = new ReentrantLock();


    }

    private byte[] sendAndReceive(String type, byte[] args) throws IOException, InterruptedException {
        int requestID;
        BQueue<byte[]> myQueue = new BQueue<>();

        
        mapLock.lock();
        try {
            requestID = ++this.id;
            replies.put(requestID, myQueue);
        } finally {
            mapLock.unlock();
        }

        
        writeLock.lock();
        try {
            dos.writeInt(requestID);
            
            byte[] typeBytes = type.getBytes();
            dos.writeInt(typeBytes.length);
            dos.write(typeBytes);
            
            dos.writeInt(args.length);
            dos.write(args);
            dos.flush();
        } finally {
            writeLock.unlock();
        }

        return myQueue.get(); 
    }

    //isto depois vai para um utils
    private void writeString(DataOutputStream dos, String s) throws IOException {
        byte[] b = s.getBytes();
        dos.writeInt(b.length);
        dos.write(b);
    }

    //isto depois vai para um utils
    // private String readStringInternal(DataInputStream in) throws IOException {
    //     int size = in.readInt();
    //     byte[] b = new byte[size];
    //     in.readFully(b);
    //     return new String(b);
    // }

    @Override
    public boolean adicionarVenda(String name, double price, int quantity){
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream argsOut = new DataOutputStream(baos);
            writeString(argsOut, name);
            argsOut.writeDouble(price);
            argsOut.writeInt(quantity);
            argsOut.flush();

            byte[] response = sendAndReceive("adicionarVenda", baos.toByteArray());

            DataInputStream resIn = new DataInputStream(new ByteArrayInputStream(response));
            return resIn.readBoolean();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public int autenticar(String username, String password){
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream argsOut = new DataOutputStream(baos);
            writeString(argsOut, username);
            writeString(argsOut, password);
            argsOut.flush();

            byte[] response = sendAndReceive("autenticar", baos.toByteArray());

            DataInputStream resIn = new DataInputStream(new ByteArrayInputStream(response));
            return resIn.readInt();
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    @Override
    public int getQuantidadeVendas(String name, int lastDays){
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream argsOut = new DataOutputStream(baos);
            writeString(argsOut, name);
            argsOut.writeInt(lastDays);
            argsOut.flush();

            byte[] response = sendAndReceive("getQuantidadesVendas", baos.toByteArray());

            DataInputStream resIn = new DataInputStream(new ByteArrayInputStream(response));
            return resIn.readInt();
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    @Override
    public double getVolumeVendas(String name, int lastDays){
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream argsOut = new DataOutputStream(baos);
            
            writeString(argsOut, name);
            argsOut.writeInt(lastDays);
            argsOut.flush();

            byte[] response = sendAndReceive("getVolumeVendas", baos.toByteArray());

            DataInputStream resIn = new DataInputStream(new ByteArrayInputStream(response));
            return resIn.readDouble();

        } catch (Exception e) {
            e.printStackTrace();
            return -1.0;
        }
    }

    public double getPrecoMedioVenda(String name, int lastDays){
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream argsOut = new DataOutputStream(baos);
            
            writeString(argsOut, name);
            argsOut.writeInt(lastDays);
            argsOut.flush();

            byte[] response = sendAndReceive("getPrecoMedioVenda", baos.toByteArray());

            DataInputStream resIn = new DataInputStream(new ByteArrayInputStream(response));
            return resIn.readDouble();

        } catch (Exception e) {
            e.printStackTrace();
            return -1.0;
        }
        
    }

    public double getPrecoMaximoVenda(String name, int lastDays){
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream argsOut = new DataOutputStream(baos);
            
            writeString(argsOut, name);
            argsOut.writeInt(lastDays);
            argsOut.flush();

            byte[] response = sendAndReceive("getPrecoMaximoVenda", baos.toByteArray());

            DataInputStream resIn = new DataInputStream(new ByteArrayInputStream(response));
            return resIn.readDouble();

        } catch (Exception e) {
            e.printStackTrace();
            return -1.0;
        }
        
    }

    public List<Evento> getEventosFiltrados(List<String> products, int lastDays){

        List<Evento> eventos = new java.util.ArrayList<>();
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream argsOut = new DataOutputStream(baos);

            argsOut.writeInt(products.size());
            for (String prod : products) {
                writeString(argsOut, prod);
            }
            argsOut.writeInt(lastDays);
            argsOut.flush();

            byte[] response = sendAndReceive("getEventosFiltrados", baos.toByteArray());

            DataInputStream resIn = new DataInputStream(new ByteArrayInputStream(response));
            
            boolean r = resIn.readBoolean();
            
            if (!r) return new ArrayList<>();
            int numEventos = resIn.readInt();
            
            for (int i = 0; i < numEventos; i++) {
                String nomeProd = Utilitys.readString(resIn); 
                double preco = resIn.readDouble();
                int qtd = resIn.readInt();
                
                Evento e = new Evento(nomeProd, preco, qtd);
                eventos.add(e);
            
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return eventos;
    }

    public boolean vendasSimultaneas(String p1, String p2){
            
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream argsOut = new DataOutputStream(baos);

            writeString(argsOut, p1);
            writeString(argsOut, p2);
            argsOut.flush();

            byte[] response = sendAndReceive("vendasSimultaneas", baos.toByteArray());

            DataInputStream resIn = new DataInputStream(new ByteArrayInputStream(response));

            return resIn.readBoolean();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
            
        
    }

    public String vendasConsecutivas(int n){
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream argsOut = new DataOutputStream(baos);

            argsOut.writeInt(n);
            argsOut.flush();

            byte[] response = sendAndReceive("vendasConsecutivas", baos.toByteArray());

            DataInputStream resIn = new DataInputStream(new ByteArrayInputStream(response));

            String p = null;
            Boolean r = resIn.readBoolean();
            if (r) {
                p = Utilitys.readString(resIn);
            }
            return p;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }


    }

    

}
