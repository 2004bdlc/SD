package server.comms;

import java.net.ServerSocket;
import java.net.Socket;

import bussiness_logic.GestaoVendas;
import utility.BQueue;

public class Server {
    ServerSocket ss;
    ServerThreadPool thread_pool;
    BQueue<Request> requests;

    public Server() throws Exception {
        ss = new ServerSocket(12345);
        requests = new BQueue<>();
        thread_pool = new ServerThreadPool(20,requests, new GestaoVendasImpl());
    }

    public void start(int D,int S) throws Exception{
        
        Thread pool = new Thread(thread_pool);
        pool.start();
        while(true) {
            Socket s = this.ss.accept();

            Thread t = new Thread(new Receiver(s, requests));

        }
    }
}
