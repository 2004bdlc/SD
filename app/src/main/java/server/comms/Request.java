package server.comms;

import utility.BQueue;

public class Request {
    int number;
    String type;
    byte[] args;

    BQueue<byte[]> to_sender;

    public Request(int n,String type,byte[] args,BQueue<byte[]> b) {
        this.number = n;
        this.type = type;
        this.args = args;
        this.to_sender=b;
    }
}
