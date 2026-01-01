package bussiness_logic;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class GestaoVendasImpl implements GestaoVendas {

    private final Map<String, String> utilizadores = new HashMap<>();

    // Dia corrente
    private List<Evento> currentDay = new ArrayList<>();

    // Dias anteriores
    private final Deque<List<Evento>> previousDays = new ArrayDeque<>();

    private final int maxDias;

    private final ReentrantLock currentLock = new ReentrantLock();

    private final ReentrantReadWriteLock previousLock = new ReentrantReadWriteLock();

    private final ReentrantReadWriteLock cacheLock = new ReentrantReadWriteLock();

    private final Condition consecutivasCondition = currentLock.newCondition();
    private final Map<String, Condition> productConditions = new HashMap<>();
    private boolean dayEnded = false;

    private Map<String, List<CacheEntry>> cache = new HashMap<>();
    private Map<String, ReentrantLock> cacheLocks = new HashMap<>();


    public GestaoVendasImpl(int maxDias) {
        this.maxDias = maxDias;
    }

    @Override
    public int autenticar(String username, String password) {
        currentLock.lock();
        try {
            String stored = utilizadores.get(username);
            if (stored == null) {
                utilizadores.put(username, password);
                return 0;
            } else {
                return stored.equals(password) ? 0 : -1;
            }
        } finally {
            currentLock.unlock();
        }
    }

    @Override
    public boolean adicionarVenda(String name, double price, int quantity) {
        currentLock.lock();
        try {
            currentDay.add(new Evento(name, price, quantity));
            getCondition(name).signalAll();
            consecutivasCondition.signalAll();
            return true;
        } finally {
            currentLock.unlock();
        }
    }

    // simula passagem de tempo
    public void novoDia() {
        currentLock.lock();
        previousLock.writeLock().lock();
        try {
            dayEnded = true;
            for (Condition c : productConditions.values()) {
                c.signalAll();
            }
            consecutivasCondition.signalAll();
            previousDays.addFirst(currentDay);
            if (previousDays.size() > maxDias) {
                previousDays.removeLast();
            }
            currentDay = new ArrayList<>();
            productConditions.clear();
            dayEnded = false;
        } finally {
            previousLock.writeLock().unlock();
            currentLock.unlock();
        }
    }

    @Override
    public int getQuantidadeVendas(String name, int lastDays) {
        int total = 0;
        try {
            Number result = checkCache("getQuantidadeVendas", name, lastDays);
            if(result.intValue() < 0){
                writeInCache("getQuantidadeVendas", name, lastDays, result);
                previousLock.readLock().lock();
                try {
                    for (List<Evento> dia : diasAnteriores(lastDays)) {
                        for (Evento e : dia) {
                            if (e.getProduto().equals(name)) {
                                total += e.getQuantidade();
                            }
                        }
                    }
                    return total;
                } finally {
                    previousLock.readLock().unlock();
                    writeResultInCache("getQuantidadeVendas", name, lastDays, total);
                }
            }
            else{
                return result.intValue();
            }
        } catch (Exception e) {
            return -1;
        }
    }

    @Override
    public double getVolumeVendas(String name, int lastDays) {
        double total = 0;
        try {
            Number result = checkCache("getVolumeVendas", name, lastDays);
            if(result.doubleValue() < 0){
                writeInCache("getVolumeVendas", name, lastDays, result);
                previousLock.readLock().lock();
                try {
                    for (List<Evento> dia : diasAnteriores(lastDays)) {
                        for (Evento e : dia) {
                            if (e.getProduto().equals(name)) {
                                total += e.getPreco() * e.getQuantidade();
                            }
                        }
                    }
                    return total;
                } finally {
                    previousLock.readLock().unlock();
                    writeResultInCache("getVolumeVendas", name, lastDays, total);
                }
            }
            else{
                return result.doubleValue();
            }
        } catch (Exception e) {
            return -1;
        }
    }

    @Override
    public double getPrecoMedioVenda(String name, int lastDays) {
        double total = 0;
        int unidades = 0;
        try {
            Number result = checkCache("getPrecoMedioVenda", name, lastDays);
            if(result.doubleValue() < 0){
                writeInCache("getPrecoMedioVenda", name, lastDays, result);
                previousLock.readLock().lock();
                try {
                    for (List<Evento> dia : diasAnteriores(lastDays)) {
                        for (Evento e : dia) {
                            if (e.getProduto().equals(name)) {
                                total += e.getPreco() * e.getQuantidade();
                                unidades += e.getQuantidade();
                            }
                        }
                    }
                    return unidades == 0 ? 0 : total / unidades;
                } finally {
                    previousLock.readLock().unlock();
                    writeResultInCache("getPrecoMedioVenda", name, lastDays, unidades == 0 ? 0 : total / unidades);
                }
            }
            else{
                return result.doubleValue();
            }
        } catch (Exception e) {
            return -1;
        }
    }

    @Override
    public double getPrecoMaximoVenda(String name, int lastDays) {
        double max = 0;
        try {
            Number result = checkCache("getPrecoMaximoVenda", name, lastDays);
            if(result.doubleValue() < 0){
                writeInCache("getPrecoMaximoVenda", name, lastDays, result);
                previousLock.readLock().lock();
                try {
                    for (List<Evento> dia : diasAnteriores(lastDays)) {
                        for (Evento e : dia) {
                            if (e.getProduto().equals(name)) {
                                max = Math.max(max, e.getPreco());
                            }
                        }
                    }
                    return max;
                } finally {
                    previousLock.readLock().unlock();
                    writeResultInCache("getPrecoMaximoVenda", name, lastDays, max);
                }
            }
            else{
                return result.doubleValue();
            }
        } catch (Exception e) {
            return -1;
        }
    }

    @Override
    public List<Evento> getEventosFiltrados(List<String> products, int lastDays) {
        previousLock.readLock().lock();
        try {
            Set<String> filtro = new HashSet<>(products);
            List<Evento> res = new ArrayList<>();

            for (List<Evento> dia : diasAnteriores(lastDays)) {
                for (Evento e : dia) {
                    if (filtro.contains(e.getProduto())) {
                        res.add(e);
                    }
                }
            }
            return res;
        } finally {
            previousLock.readLock().unlock();
        }
    }

    @Override
    public boolean vendasSimultaneas(String p1, String p2) {
        currentLock.lock();
        try {
            while (true) {
                boolean hasP1 = hasProductInCurrentDay(p1);
                boolean hasP2 = hasProductInCurrentDay(p2);
                if (hasP1 && hasP2) return true;
                if (dayEnded) return false;
                Condition cond = !hasP1 ? getCondition(p1) : getCondition(p2);
                cond.await();
            }
        } catch (InterruptedException e) {
            return false;
        } finally {
            currentLock.unlock();
        }
    }

    @Override
    public String vendasConsecutivas(int n) {
        currentLock.lock();
        try {
            while (true) {
                String prod = getConsecutiveProduct(n);
                if (prod != null || dayEnded) {
                    return prod;
                }
                consecutivasCondition.await();
            }
        } catch (InterruptedException e) {
            return null;
        } finally {
            currentLock.unlock();
        }
    }

    private boolean hasProductInCurrentDay(String p) {
        for (Evento e : currentDay) {
            if (e.getProduto().equals(p)) return true;
        }
        return false;
    }

    private Condition getCondition(String prod) {
        return productConditions.computeIfAbsent(prod, k -> currentLock.newCondition());
    }

    private String getConsecutiveProduct(int n) {
        if (currentDay.size() < n) return null;
        String prod = currentDay.get(currentDay.size() - n).getProduto();
        for (int i = currentDay.size() - n + 1; i < currentDay.size(); i++) {
            if (!currentDay.get(i).getProduto().equals(prod)) return null;
        }
        return prod;
    }

    private List<List<Evento>> diasAnteriores(int lastDays) {
        List<List<Evento>> res = new ArrayList<>();
        Iterator<List<Evento>> it = previousDays.iterator();
        int count = 0;
        while (it.hasNext() && count < lastDays) {
            res.add(it.next());
            count++;
        }
        return res;
    }

    private Number checkCache(String request, String name, int lastDays) throws InterruptedException {
        cacheLock.readLock().lock();
        try {
            List<CacheEntry> entries = cache.get(name);
            ReentrantLock listLock = cacheLocks.get(name);
            Number result = -2;
            if(entries != null) {
                listLock.lock();
                cacheLock.readLock().unlock();
                result = -1;
                CacheEntry aux = null;
                for (CacheEntry entry : entries) {
                    if (entry.getRequest().equals(request) && entry.getLastDays() == lastDays) {
                        result = entry.getResult();
                        aux = entry;
                        break;
                    }
                }
                if(aux != null && result == null) {
                    ReentrantLock entryLock = aux.getLock();
                    entryLock.lock();
                    listLock.unlock();
                    try {
                        while(result == null) {
                            aux.getCondition().await();
                            result = aux.getResult();
                        }
                        return result;
                    } finally {
                        entryLock.unlock();
                    }
                }
                else{
                    listLock.unlock();
                }
            }
            else {
                cacheLock.readLock().unlock();
            }
            return result;
        } finally {
        }
    }

    private void writeInCache(String request, String name, int lastDays, Number result) {
        cacheLock.writeLock().lock();
        if(result.equals(-2)){
            cache.put(name, new ArrayList<>());
            cacheLocks.put(name, new ReentrantLock());
        }
        List<CacheEntry> entries = cache.get(name);
        ReentrantLock listLock = cacheLocks.get(name);
        listLock.lock();
        cacheLock.writeLock().unlock();
        entries.add(new CacheEntry(null, request, lastDays));
        listLock.unlock();
    }

    private void writeResultInCache(String request, String name, int lastDays, Number result) {
        cacheLock.readLock().lock();
        try {
            List<CacheEntry> entries = cache.get(name);
            ReentrantLock listLock = cacheLocks.get(name);
            listLock.lock();
            cacheLock.readLock().unlock();
            for (CacheEntry entry : entries) {
                if (entry.getRequest().equals(request) && entry.getLastDays() == lastDays) {
                    ReentrantLock entryLock = entry.getLock();
                    entryLock.lock();
                    listLock.unlock();
                    try {
                        entry.setResult(result);
                        entry.getCondition().signalAll();
                    } finally {
                        entryLock.unlock();
                    }
                    return;
                }
            }
            listLock.unlock();
        } finally {
        }
    }
}