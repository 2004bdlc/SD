package utility;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class AInteger {
    private int n;
    private ReentrantLock l;
    private Condition c;

    public AInteger(int n) {
        this.n=n;
        this.l = new ReentrantLock();
        this.c = this.l.newCondition();
    }

    public int get() {
        this.l.lock();
        try {
            return this.n;
        }
        finally {
            this.l.unlock();
        }
    }

    public void increment() {
        this.l.lock();
        try {
            this.n++;
        }
        finally {
            this.l.unlock();
        }
    }

    public void decrementAndSignal() {
        this.l.lock();
        try {
            this.n--;
            this.c.signal();
        }
        finally {
            this.l.unlock();
        }
    }

    public void waitWhileEqualsAndIncr(int n) throws Exception{
                this.l.lock();
        try {
            while(this.n == n) {
                this.c.await();
            }
            this.n++;
        }
        finally {
            this.l.unlock();
        }
    }
}
