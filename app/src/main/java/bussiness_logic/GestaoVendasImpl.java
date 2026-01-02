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

    private final int maxDias;
    private int day;

    // Dia corrente
    private List<Evento> currentDay = new ArrayList<>();
    private final ReentrantLock currentLock = new ReentrantLock();
    private final Condition consecutivasCondition = currentLock.newCondition();
    private final Map<String, Condition> productConditions = new HashMap<>();

    // Dias anteriores
    private final CacheSerie previousDaysinCache;
    private final Persistent previousDaysinDisk = new Persistent("file");


    // Cache dos Resultados
    private final ReentrantLock cacheLock = new ReentrantLock();
    private Map<String,CacheEntry> cache = new HashMap<>();


    public GestaoVendasImpl(int maxDias, int maxDiasinCache) {
        this.maxDias = maxDias;
        this.previousDaysinCache = new CacheSerie(maxDiasinCache);
        this.day = this.previousDaysinDisk.totalDays()+1;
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
        this.previousDaysinCache.getLock().lock();
        this.cacheLock.lock();
        try {
            this.day++;
            
            for (Condition c : productConditions.values()) {
                c.signalAll();
            }

            consecutivasCondition.signalAll();

            this.previousDaysinDisk.writeSerieInFile(currentDay);;
            this.previousDaysinCache.clear();
            this.cache.clear();


            currentDay = new ArrayList<>();
            productConditions.clear();
            


        } finally {
            currentLock.unlock();
            previousDaysinCache.getLock().unlock();
            cacheLock.unlock();
        }
    }

    @Override
    public int getQuantidadeVendas(String name, int lastDays) {
        int total = 0;
        try {
            Number result = checkCache("getQuantidadeVendas", name, lastDays);
        
            if(result.intValue() < 0){
                List<List<Evento>> aux = diasAnteriores(lastDays);
                for (List<Evento> dia : aux) {
                    for (Evento e : dia) {
                        if (e.getProduto().equals(name)) {
                            total += e.getQuantidade();
                        }
                    }
                }
                writeResultInCacheEntry("getQuantidadeVendas", name, lastDays, total);
                this.previousDaysinCache.getLock().lock();
                try {
                    this.previousDaysinCache.libertarUso(lastDays);
                }
                finally {
                    this.previousDaysinCache.getLock().unlock();
                }
                return total;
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
            Number result = checkCache("getQuantidadeVendas", name, lastDays);
        
            if(result.doubleValue() < 0){
                List<List<Evento>> aux = diasAnteriores(lastDays);
                for (List<Evento> dia : aux) {
                    for (Evento e : dia) {
                        if (e.getProduto().equals(name)) {
                            total += e.getPreco() * e.getQuantidade();
                        }
                    }
                }
                writeResultInCacheEntry("getQuantidadeVendas", name, lastDays, total);
                this.previousDaysinCache.getLock().lock();
                try {
                    this.previousDaysinCache.libertarUso(lastDays);
                }
                finally {
                    this.previousDaysinCache.getLock().unlock();
                }
                return total;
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
            Number result = checkCache("getQuantidadeVendas", name, lastDays);
        
            if(result.doubleValue() < 0){
                List<List<Evento>> aux = diasAnteriores(lastDays);
                for (List<Evento> dia : aux) {
                    for (Evento e : dia) {
                        if (e.getProduto().equals(name)) {
                            total += e.getPreco() * e.getQuantidade();
                            unidades += e.getQuantidade();
                        }
                    }
                }
                writeResultInCacheEntry("getQuantidadeVendas", name, lastDays, unidades == 0 ? 0 : total / unidades);
                this.previousDaysinCache.getLock().lock();
                try {
                    this.previousDaysinCache.libertarUso(lastDays);
                }
                finally {
                    this.previousDaysinCache.getLock().unlock();
                }
                return unidades == 0 ? 0 : total / unidades;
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
                List<List<Evento>> aux = diasAnteriores(lastDays);
                for (List<Evento> dia : aux) {
                    for (Evento e : dia) {
                        if (e.getProduto().equals(name)) {
                            max = Math.max(max, e.getPreco());
                        }
                    }
                }
                writeResultInCacheEntry("getQuantidadeVendas", name, lastDays,max);
                this.previousDaysinCache.getLock().lock();
                try {
                    this.previousDaysinCache.libertarUso(lastDays);
                }
                finally {
                    this.previousDaysinCache.getLock().unlock();
                }
                return max;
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
        List<List<Evento>> aux = diasAnteriores(lastDays);
        
        Set<String> filtro = new HashSet<>(products);
        List<Evento> res = new ArrayList<>();

        for (List<Evento> dia : aux) {
            for (Evento e : dia) {
                if (filtro.contains(e.getProduto())) {
                    res.add(e);
                }
            }
        }
        this.previousDaysinCache.getLock().lock();
        try {
            this.previousDaysinCache.libertarUso(lastDays);
        }
        finally {
            this.previousDaysinCache.getLock().unlock();
        }
        return res;
    }

    @Override
    public boolean vendasSimultaneas(String p1, String p2) {
        currentLock.lock();
        try {
            int aux = this.day;
            while (true) {
                boolean hasP1 = hasProductInCurrentDay(p1);
                boolean hasP2 = hasProductInCurrentDay(p2);
                if (hasP1 && hasP2) return true;
                if (aux < this.day) return false;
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
            int aux = this.day;
            while (true) {
                
                String prod = getConsecutiveProduct(n);
                if (prod != null || aux < this.day) {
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

        this.previousDaysinCache.getLock().lock();
        try {
            for (int i = 1; i <= lastDays; i++) {
                List<Evento> serie = this.previousDaysinCache.getFromCache(i);
                if (serie == null) {
                    serie = this.previousDaysinDisk.readSerieInFile(i);
                    this.previousDaysinCache.addToCache(i, serie);
                } 
                res.add(serie);
            }
            return res;
        }
        finally {
            this.previousDaysinCache.getLock().unlock();
        }
    }

    private Number checkCache(String request, String name, int lastDays) throws InterruptedException {
        cacheLock.lock();
        CacheEntry entry = null;
        try {
            entry = cache.get(request+name+lastDays);
            if (entry != null) {
                entry.getLock().lock();
            }
            else {
                cache.put(request+name+lastDays,new CacheEntry(null, request, name, lastDays));
                return -1;
            }
        }
        finally {
            cacheLock.unlock();
        }

        try {
            Number r = entry.getResult();
            while (r == null) {
                entry.getCondition().await();
                r = entry.getResult();
            }
            return r;
        }
        finally {
            entry.getLock().unlock();
        }
        
    }

    private void writeResultInCacheEntry(String request, String name, int lastDays, Number result) {
       cacheLock.lock();
        CacheEntry entry = null;
        try {
            entry = cache.get(request+name+lastDays);
            if (entry != null) {
                entry.getLock().lock();
            }
            else {
                return;
            }
        }
        finally {
            cacheLock.unlock();
        }

        try {
            entry.setResult(result);
            entry.getCondition().signalAll();
        }
        finally {
            entry.getLock().unlock();
        }
    }
}