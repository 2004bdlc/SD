package server.utility;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BQueue<T> {
    ReentrantLock l;
    Condition cond;
    Queue<T> info;

    public BQueue() {
        this.info = new LinkedList<>();
        this.l = new ReentrantLock();
        this.cond = this.l.newCondition();
    }

    public void add (T element) {
        this.l.lock();
        try {
            
        } catch(Exception e){

        }
    };
}

