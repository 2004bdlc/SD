package utility;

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

    public boolean add(T element) {
        this.l.lock();
        try {
            this.info.add(element);
            if (this.info.size() == 1) this.cond.signalAll();
            this.l.unlock();
            return true;
        }
        catch (Exception e) {
            return false;
        }
    };

    public T get() throws InterruptedException{
        this.l.lock();
        try {
            T elem = this.info.poll();
            while (elem == null) {
                this.cond.await();
                elem = this.info.poll();
            }
            return elem;
        }
        finally {
            this.l.unlock();
        }
    } 

    public int size() {
        this.l.lock();
        try {
            return this.info.size();
        }
        finally{
            this.l.unlock();
        }
    }
}

