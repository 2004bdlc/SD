package server.comms;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;


import bussiness_logic.Evento;
import bussiness_logic.GestaoVendas;
import utility.AInteger;
import utility.Utilitys;

public class RequestHandle implements Runnable {
    GestaoVendas gestao;

    AInteger n_threads;

    Request request;
    
    public RequestHandle(GestaoVendas g,AInteger n,Request r) {
        this.gestao = g;
        this.n_threads = n;
        this.request= r;
    }

    
    public void run() {
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(this.request.args));
            System.out.println(this.request.type);
            switch (this.request.type) {
                case ("adicionarVenda"):
                    boolean r = this.gestao.adicionarVenda(Utilitys.readString(in),in.readDouble(),in.readInt());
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
                    int r2 = this.gestao.autenticar(Utilitys.readString(in),Utilitys.readString(in));
                    System.out.println("Before lock");
                    this.request.l_out.lock();
                    try {
                        System.out.println("Going to send result");
                        request.out.writeInt(request.number);
                        request.out.writeInt(4);
                        request.out.writeInt(r2);
                        request.out.flush();
                    }
                    finally {
                        this.request.l_out.unlock();
                    }
                    break;
                case ("getQuantidadesVendas") :
                    int r3 = this.gestao.getQuantidadeVendas(Utilitys.readString(in),in.readInt());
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
                    double r4 = this.gestao.getVolumeVendas(Utilitys.readString(in),in.readInt());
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
                case ("getPrecoMedioVenda") :
                    double r5 = this.gestao.getPrecoMedioVenda(Utilitys.readString(in),in.readInt());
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
                case ("getPrecoMaximoVenda") :
                    double r6 = this.gestao.getPrecoMaximoVenda(Utilitys.readString(in),in.readInt());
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
                        String s = Utilitys.readString(in);
                        prods.add(s);
                    }
                    List<Evento> r7 = this.gestao.getEventosFiltrados(prods,in.readInt());

                    this.request.l_out.lock();
                    try {
                        int size_bytes=0;
                        request.out.writeInt(request.number);
                        ByteArrayOutputStream aux_bytes = new ByteArrayOutputStream();
                        DataOutputStream aux_out = new DataOutputStream(aux_bytes);
                        for (Evento e : r7){
                            size_bytes += e.write(aux_out);
                        }
                        if (size_bytes != 0) {
                            request.out.writeInt(size_bytes+1+4);
                            request.out.writeBoolean(true);
                            request.out.writeInt(r7.size());
                            request.out.write(aux_bytes.toByteArray());
                        }
                        else {
                            request.out.writeInt(1);
                            request.out.writeBoolean(false);
                        }
                        request.out.flush();
                    }
                    finally {
                        this.request.l_out.unlock();
                    }
                    break;
                case("vendasConsecutivas") :
                    String produto = this.gestao.vendasConsecutivas(in.readInt());
                    this.request.l_out.lock();
                    try {
                        request.out.writeInt(request.number);
                        if (produto != null) {
                            request.out.writeInt(produto.length()+4+1);
                            request.out.writeBoolean(true);
                            request.out.writeInt(produto.length());
                            request.out.write(produto.getBytes());
                        }
                        else {
                            request.out.writeInt(1);
                            request.out.writeBoolean(false);
                        }
                        request.out.flush();
                    }finally {
                        this.request.l_out.unlock();
                    }
                    break;  
                
                case("vendasSimultaneas") :
                    boolean r8 = this.gestao.vendasSimultaneas(Utilitys.readString(in),Utilitys.readString(in));
                    this.request.l_out.lock();
                    try {
                        request.out.writeInt(request.number);
                        request.out.writeInt(1);
                        request.out.writeBoolean(r8);
                        request.out.flush();
                    }finally {
                        this.request.l_out.unlock();
                    }
                    break;  
                default:
                    System.out.println("Request n existe");
                    break;
            }

            this.n_threads.decrementAndSignal();
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }
}
