package server.comms;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.List;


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
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream write_bytes = new DataOutputStream(bytes);

            System.out.println(this.request.type);
            
            switch (this.request.type) {
                case ("adicionarVenda"):
                    boolean r = this.gestao.adicionarVenda(Utilitys.readString(in),in.readDouble(),in.readInt());

                    write_bytes.writeInt(request.number);
                    write_bytes.writeInt(1);
                    write_bytes.writeBoolean(r);
                    break;  
                case ("autenticar") :
                    int r2 = this.gestao.autenticar(Utilitys.readString(in),Utilitys.readString(in));

                    System.out.println("Going to send result");
                    write_bytes.writeInt(request.number);
                    write_bytes.writeInt(4);
                    write_bytes.writeInt(r2);
                    break;
                case ("getQuantidadesVendas") :
                    int r3 = this.gestao.getQuantidadeVendas(Utilitys.readString(in),in.readInt());

                    write_bytes.writeInt(request.number);
                    write_bytes.writeInt(4);
                    write_bytes.writeInt(r3);

                    break;
                case ("getVolumeVendas") :
                    double r4 = this.gestao.getVolumeVendas(Utilitys.readString(in),in.readInt());
                    write_bytes.writeInt(request.number);
                    write_bytes.writeInt(8);
                    write_bytes.writeDouble(r4);
                    break;
                case ("getPrecoMedioVenda") :
                    double r5 = this.gestao.getPrecoMedioVenda(Utilitys.readString(in),in.readInt());
                    write_bytes.writeInt(request.number);
                    write_bytes.writeInt(8);
                    write_bytes.writeDouble(r5);
                    break;
                case ("getPrecoMaximoVenda") :
                    double r6 = this.gestao.getPrecoMaximoVenda(Utilitys.readString(in),in.readInt());
                    write_bytes.writeInt(request.number);
                    write_bytes.writeInt(8);
                    write_bytes.writeDouble(r6);
                    break;

                case ("getEventosFiltrados") :
                    List<String> prods = new ArrayList<>();
                    int size = in.readInt();
                    for (int i = 0;i < size;i++ ) {
                        String s = Utilitys.readString(in);
                        prods.add(s);
                    }
                    List<Evento> r7 = this.gestao.getEventosFiltrados(prods,in.readInt());

                    int size_bytes=0;
                    write_bytes.writeInt(request.number);
                    ByteArrayOutputStream aux_bytes = new ByteArrayOutputStream();
                    DataOutputStream aux_out = new DataOutputStream(aux_bytes);
                    for (Evento e : r7){
                        size_bytes += e.write(aux_out);
                    }
                    if (size_bytes != 0) {
                        write_bytes.writeInt(size_bytes+1+4);
                        write_bytes.writeBoolean(true);
                        write_bytes.writeInt(r7.size());
                        write_bytes.write(aux_bytes.toByteArray());
                    }
                    else {
                        write_bytes.writeInt(1);
                        write_bytes.writeBoolean(false);
                    }
                    
                    break;
                case("vendasConsecutivas") :
                    String produto = this.gestao.vendasConsecutivas(in.readInt());
                        if (produto != null) {
                            write_bytes.writeInt(produto.length()+4+1);
                            write_bytes.writeBoolean(true);
                            write_bytes.writeInt(produto.length());
                            write_bytes.write(produto.getBytes());
                        }
                        else {
                            write_bytes.writeInt(1);
                            write_bytes.writeBoolean(false);
                        }
                    break;  
                
                case("vendasSimultaneas") :
                    boolean r8 = this.gestao.vendasSimultaneas(Utilitys.readString(in),Utilitys.readString(in));
                    write_bytes.writeInt(request.number);
                    write_bytes.writeInt(1);
                    write_bytes.writeBoolean(r8);
                    break;  
                default:
                    System.out.println("Request n existe");
                    break;
            }
            this.request.to_sender.add(bytes.toByteArray());

            this.n_threads.decrementAndSignal();
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }
}
