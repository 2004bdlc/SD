package server.comms;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import bussiness_logic.GestaoVendas;
import utility.BQueue;

public class Server implements Runnable{
    ServerSocket ss;
    ServerThreadPool thread_pool;
    BQueue<Request> requests;

    public Server(GestaoVendas gestao) throws Exception {
        ss = new ServerSocket(12345);
        requests = new BQueue<>();
        thread_pool = new ServerThreadPool(1,requests,gestao);
    }

    public void run(){
        
        try {
            System.out.println("Server Starting");
            Thread pool = new Thread(thread_pool);
            pool.start();
            while(true) {
                Socket s = this.ss.accept();
                BQueue<byte[]> res = new BQueue<>();
                System.out.println("Received a new client");
                Thread t = new Thread(new Receiver(new DataInputStream(new BufferedInputStream(s.getInputStream())), requests,res));
                Thread t2 = new Thread(new Sender(new DataOutputStream(new BufferedOutputStream(s.getOutputStream())),res));
                t.start();
                t2.start();

            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
