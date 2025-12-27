package server.comms;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import javax.swing.text.StyledEditorKit.BoldAction;

import components.GestaoVendas;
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
                    request.out.writeInt(request.number);
                    request.out.writeInt(1);
                    request.out.writeBoolean(r);
                    break;
                case ("autenticar") :
                    int r2 = this.gestao.autenticar(this.readString(in),this.readString(in));
                    request.out.writeInt(request.number);
                    request.out.writeInt(4);
                    request.out.writeInt(r2);
                    break;
                case ("getQuantidadesVendas") :
                    int r3 = this.gestao.getQuantidadeVendas(this.readString(in),in.readInt());
                    request.out.writeInt(request.number);
                    request.out.writeInt(4);
                    request.out.writeInt(r3);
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
