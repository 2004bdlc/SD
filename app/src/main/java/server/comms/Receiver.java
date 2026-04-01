package server.comms;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.net.Socket;
import java.util.concurrent.locks.ReentrantLock;

import utility.BQueue;

public class Receiver implements Runnable {
    DataInputStream in;
    BQueue<Request> requests;
    BQueue<byte[]> to_sender;

    public Receiver(DataInputStream in, BQueue<Request> requests,BQueue<byte[]> b) throws Exception {
        this.in = in;
        this.requests = requests;
        this.to_sender = b;
    }

    public void run() {
        
        try {
            while(true) {
                if (true) {
                    int n_request = this.in.readInt();
                    System.out.println("Received a request");
                    int size_type = this.in.readInt();
                    byte[] type_bytes = this.in.readNBytes(size_type);
                    String type = new String(type_bytes);

                    int size = this.in.readInt();
                    byte[] info = this.in.readNBytes(size);
                    Request request = new Request(n_request, type, info,to_sender);
                    this.requests.add(request);
                    System.out.println("Request addded to buffer");
                }
            }
        }
        catch(Exception e) {
            System.out.println("Client closed");
        }
    }
}
