package server.comms;

import java.io.DataOutputStream;

import utility.BQueue;

public class Sender implements Runnable {
    DataOutputStream out;
    BQueue<byte[]> bytes_to_send;


    public Sender(DataOutputStream out, BQueue<byte[]> b) {
        this.out = out;
        this.bytes_to_send = b;
    }

    public void run() {
        try {
            while(true) {
                byte[] send = this.bytes_to_send.get();
                this.out.write(send);
                this.out.flush();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
