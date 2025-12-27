package bussiness_logic;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class GestaoInfoStub implements GestaoVendas {
    private final Socket s;
    private final DataOutputStream dos;
    private final DataInputStream dis;
    private final int id;

    private ClientReceiver cr;

    Lock ls = new ReentrantLock();
    //FIXME Falta adicionar a logica de threadPool e do receiver
    public GestaoInfoStub() throws IOException{
        this.id = 0;
        this.s = new Socket("localhost",12345);
        this.dos = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
        this.dis = new DataInputStream(new BufferedInputStream(s.getInputStream()));


    }

    @Override
    public void adicionarVenda(String name, Double price, int quantity){
        try{
            ls.lock();
            dos.writeInt(id++);
            String str = "adicionarVenda";
            dos.writeInt(str.length());
            dos.write(str.getBytes());
            dos.writeInt(name.length());
            dos.write(name.getBytes());
            dos.writeDouble(price);
            dos.writeInt(quantity);
            dos.flush();
        } finally{
            ls.unlock();
        }

            
        
    }

    @Override
    public int autenticar(String username, String password){

        try{
            ls.lock();
            dos.writeInt(id++);
            String str = "autenticar";
            dos.writeInt(str.length());
            dos.write(str.getBytes());
            dos.writeInt(username.length());
            dos.write(username.getBytes());
            dos.writeInt(password.length());
            dos.write(password.getBytes());
            dos.flush();            
            return dis.readInt();
        } finally{
            ls.unlock();
        }
        
        
    }

    @Override
    public int getQuantidadeVendas(String name, int lastDays){
        try{
            ls.lock();
            dos.writeInt(id++);
            String str = "getQuantidadeVendas";
            dos.writeInt(str.length());
            dos.write(str.getBytes());
            dos.writeInt(name.length());
            dos.write(name.getBytes());
            dos.writeInt(lastDays);
            dos.flush();            
            return dis.readInt();
        } finally{
            ls.unlock();
        }
        
    }

    @Override
    public double getVolumeVendas(String name, int lastDays){
        try{
            ls.lock();
            dos.writeInt(id++);
            String str = "getVolumeVendas";
            dos.writeInt(str.length());
            dos.write(str.getBytes());
            dos.writeInt(name.length());
            dos.write(name.getBytes());
            dos.writeInt(lastDays);
            dos.flush();            
            return dis.readDouble();
        } finally{
            ls.unlock();
        }
        
    }

    public double getPrecoMedioVenda(String name, int lastDays){
        try{
            ls.lock();
            dos.writeInt(id++);
            String str = "getPrecoMedioVenda";
            dos.writeInt(str.length());
            dos.write(str.getBytes());
            dos.writeInt(name.length());
            dos.write(name.getBytes());
            dos.writeInt(lastDays);
            dos.flush();            
            return dis.readDouble();
        } finally{
            ls.unlock();
        }
        
    }

    public double getPrecoMaximoVenda(String name, int lastDays){
        try{
            ls.lock();
            dos.writeInt(id++);
            String str = "getPrecoMaximoVenda";
            dos.writeInt(str.length());
            dos.write(str.getBytes());
            dos.writeInt(name.length());
            dos.write(name.getBytes());
            dos.writeInt(lastDays);
            dos.flush();            
        } finally{
            ls.unlock();
        }
        
        return dis.readDouble();
    }

    public List<Evento> getEventosFiltrados(List<String> products, int lastDays){

        List<Evento> eventos = new ArrayList<>();
        try {
            ls.lock();
            dos.writeInt(id++);
            String str = "getEventosFiltrados";
            dos.writeInt(str.length());
            dos.write(str.getBytes());
            dos.writeInt(products.size());
            for (String prod : products) {
                dos.write(prod.getBytes());
            }            
            dos.writeInt(lastDays);
            dos.flush();

            //TODO falta a parte de receber o evento

        } finally{
            ls.unlock();
        }
        return eventos;
    }

}
