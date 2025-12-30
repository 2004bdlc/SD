package server.comms;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.locks.ReentrantLock;

import utility.BQueue;

public class Receiver implements Runnable {
    Socket s;   
    DataInputStream in;
    DataOutputStream out;
    BQueue<Request> requests;
    ReentrantLock l_out;

    public Receiver(Socket s, BQueue<Request> requests) throws Exception {
        this.s = s;
        this.in = new DataInputStream(new BufferedInputStream(s.getInputStream()));
        this.out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
        this.requests = requests;
        this.l_out = new ReentrantLock();
    }

    public void run() {
        
        try {
            while(true) {
                boolean r = this.in.readBoolean();
                if (r) {
                    int n_request = this.in.readInt();

                    int size_type = this.in.readInt();
                    byte[] type_bytes = this.in.readNBytes(size_type);
                    String type = new String(type_bytes);

                    int size = this.in.readInt();
                    byte[] info = this.in.readNBytes(size);
                    Request request = new Request(n_request, type, info, this.out,this.l_out);
                    this.requests.add(request);
                }
            }
        }
        catch(Exception e) {
            if (e instanceof EOFException) System.out.println("End of File happened");
            if (e instanceof IOException) System.out.println("Client closed");
        }
    }
}
