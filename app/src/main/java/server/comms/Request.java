package server.comms;

import java.io.DataOutputStream;
import java.util.concurrent.locks.ReentrantLock;

public class Request {
    int number;
    String type;
    byte[] args;
    DataOutputStream out;
    ReentrantLock l_out;

    public Request(int n,String type,byte[] args,DataOutputStream out, ReentrantLock l) {
        this.number = n;
        this.type = type;
        this.args = args;
        this.out = out;
        this.l_out = l;
    }
}
