package bussiness_logic;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class CacheEntry {
    private Number result;
    private final ReentrantLock lock = new ReentrantLock();
    private Condition condition = lock.newCondition();

    public CacheEntry(Number result) {
        this.result = result;
    }

    public Number getResult() {
        return result;
    }

    public void setResult(Number result) {
        this.result = result;
    }

    public ReentrantLock getLock() {
        return lock;
    }

    public Condition getCondition() {
        return condition;
    }
}