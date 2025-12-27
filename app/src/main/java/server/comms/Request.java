package server.comms;

import java.io.DataInputStream;
import java.io.DataOutputStream;

public class Request {
    int number;
    String type;
    byte[] args;
    DataOutputStream out;

    public Request(int n,String type,byte[] args,DataOutputStream out) {
        this.number = n;
        this.type = type;
        this.args = args;
        this.out = out;
    }
}
