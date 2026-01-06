package server.comms;


import bussiness_logic.GestaoVendas;
import utility.AInteger;
import utility.BQueue;

public class ServerThreadPool implements Runnable {
    int max_threads;

    AInteger n_threads;

    BQueue<Request> requests;
    GestaoVendas gestao;

    public ServerThreadPool(int threads_max,BQueue<Request> requests, GestaoVendas g) {
        this.max_threads = threads_max;
        n_threads= new AInteger(0);
        this.requests = requests;
        this.gestao = g;
    }

    public void run() {
        try {
            while (true) {
                Request r = this.requests.get();
                System.out.println("Pool got a request");
                this.n_threads.waitWhileEqualsAndIncr(max_threads);
                Thread t = new Thread(new RequestHandle(gestao, n_threads, r));
                t.start();
                System.out.println("A RequestHandler created and received a request");
            }
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }

}
