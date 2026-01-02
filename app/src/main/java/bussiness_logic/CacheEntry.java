package bussiness_logic;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class CacheEntry {
    private Number result;
    private final String product;
    private final String request;
    private final int lastDays;
    private final ReentrantLock lock = new ReentrantLock();
    private Condition condition = lock.newCondition();

    public CacheEntry(Number result, String request,String product, int lastDays) {
        this.result = result;
        this.product = product;
        this.request = request;
        this.lastDays = lastDays;
    }

    public Number getResult() {
        return result;
    }
    public String getRequest() {
        return request;
    }
    public int getLastDays() {
        return lastDays;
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