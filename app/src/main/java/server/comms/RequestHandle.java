package server.comms;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import javax.swing.text.StyledEditorKit.BoldAction;

import bussiness_logic.Evento;
import bussiness_logic.GestaoVendas;
import utility.AInteger;

public class RequestHandle implements Runnable {
    GestaoVendas gestao;

    AInteger n_threads;

    Request request;
    
    public RequestHandle(GestaoVendas g,AInteger n,Request r) {
        this.gestao = g;
        this.n_threads = n;
        this.request= r;
    }

    private String readString(DataInputStream in) throws Exception{
        int size = in.readInt();
        byte[] bytes = in.readNBytes(size);
        return new String(bytes);
    }

    
    public void run() {
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(this.request.args));
            switch (this.request.type) {
                case ("adicionarVenda"):
                    boolean r = this.gestao.adicionarVenda(this.readString(in),in.readDouble(),in.readInt());
                    this.request.l_out.lock();
                    try {
                        request.out.writeInt(request.number);
                        request.out.writeInt(1);
                        request.out.writeBoolean(r);
                        request.out.flush();
                    }finally {
                        this.request.l_out.unlock();
                    }
                    break;  
                case ("autenticar") :
                    int r2 = this.gestao.autenticar(this.readString(in),this.readString(in));
                    this.request.l_out.lock();
                    try {
                        request.out.writeInt(request.number);
                        request.out.writeInt(4);
                        request.out.writeInt(r2);
                        request.out.flush();
                    }
                    finally {
                        this.request.l_out.lock();
                    }
                    break;
                case ("getQuantidadesVendas") :
                    int r3 = this.gestao.getQuantidadeVendas(this.readString(in),in.readInt());
                    this.request.l_out.lock();
                    try {
                        request.out.writeInt(request.number);
                        request.out.writeInt(4);
                        request.out.writeInt(r3);
                        request.out.flush();
                    }
                    finally {
                        this.request.l_out.unlock();
                    }
                    break;
                case ("getVolumeVendas") :
                    double r4 = this.gestao.getVolumeVendas(this.readString(in),in.readInt());
                    this.request.l_out.lock();
                    try {
                        request.out.writeInt(request.number);
                        request.out.writeInt(8);
                        request.out.writeDouble(r4);
                        request.out.flush();
                    }
                    finally {
                        this.request.l_out.unlock();
                    }
                    break;
                case ("getPreçoMedioVenda") :
                    double r5 = this.gestao.getPrecoMedioVenda(this.readString(in),in.readInt());
                    this.request.l_out.lock();
                    try {
                        request.out.writeInt(request.number);
                        request.out.writeInt(8);
                        request.out.writeDouble(r5);
                        request.out.flush();
                    }
                    finally {
                        this.request.l_out.unlock();
                    }
                    break;
                case ("getPreçoMaximoVenda") :
                    double r6 = this.gestao.getPrecoMaximoVenda(this.readString(in),in.readInt());
                    this.request.l_out.lock();
                    try {
                        request.out.writeInt(request.number);
                        request.out.writeInt(8);
                        request.out.writeDouble(r6);
                        request.out.flush();
                    }
                    finally {
                        this.request.l_out.unlock();
                    }
                    break;
                case ("getEventosFiltrados") :
                    List<String> prods = new ArrayList<>();
                    int size = in.readInt();
                    for (int i = 0;i < size;i++ ) {
                        String s = this.readString(in);
                        prods.add(s);
                    }
                    List<Evento> r7 = this.gestao.getEventosFiltrados(prods,in.readInt());
                    this.request.l_out.lock();
                    try {
                        request.out.writeInt(request.number);
                        request.out.writeInt(8);
                        request.out.writeInt(r7.size());
                        for (Evento e : r7){
                            //TODO e.write(request.out); 
                        }
                        request.out.flush();
                    }
                    finally {
                        this.request.l_out.unlock();
                    }
                    break;
                default:
                    break;
            }

            this.n_threads.decrementAndSignal();
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }
}
