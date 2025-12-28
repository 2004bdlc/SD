package client;

import java.io.DataInputStream;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import utility.BQueue;

public class ClientReceiver implements Runnable {
    private DataInputStream in;
    private Map<Integer, BQueue<byte[]>> pendingRequests;
    private ReentrantLock mapLock;

    public ClientReceiver(DataInputStream in, Map<Integer, BQueue<byte[]>> map, ReentrantLock mapLock) {
        this.in = in;
        this.pendingRequests = map;
        this.mapLock = mapLock;
    }

    @Override
    public void run() {
        try {
            while (true) {
                int reqId = in.readInt();
                int size = in.readInt();
                byte[] data = new byte[size];
                if (size > 0) {
                    in.readFully(data);
                }

                mapLock.lock();
                try {
                    BQueue<byte[]> queue = pendingRequests.get(reqId);
                    if (queue != null) {
                        queue.add(data);
                    }
                } finally {
                    mapLock.unlock();
                }
            }
        } catch (Exception e) {
            System.out.println("ClientReceiver terminou: " + e.getMessage());
        }
    }
}