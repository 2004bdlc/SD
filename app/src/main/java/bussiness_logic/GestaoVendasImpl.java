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

    //TODO acrescentar
    private ReentrantReadWriteLock global_Lock = new ReentrantReadWriteLock(); // para poder fazer um novoDia quando n houver operaçoes a serem feitas 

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
    private final Persistent previousDaysinDisk = new Persistent("../../file.txt");


    // Cache dos Resultados
    private final ReentrantLock cacheLock = new ReentrantLock();
    private Map<String,CacheEntry> cache = new HashMap<>();


    public GestaoVendasImpl(int maxDias, int maxDiasinCache) {
        this.maxDias = maxDias;
        this.previousDaysinCache = new CacheSerie(maxDiasinCache);
        this.day = this.previousDaysinDisk.totalDays()+1;
        System.out.println("Numero de dias: " + this.day);
    }

    @Override
    public int autenticar(String username, String password) {
        currentLock.lock();
        try {
            System.out.println("Checking User");
            String stored = utilizadores.get(username);
            if (stored == null) {
                utilizadores.put(username, password);
                System.out.println("Returning");
                return 0;
            } else {
                System.out.println("Returning");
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
        global_Lock.writeLock().lock();
        currentLock.lock();
        try {
            this.day++;

            this.previousDaysinDisk.writeSerieInFile(currentDay);;
            this.previousDaysinCache.clear();
            this.cache.clear();


            currentDay = new ArrayList<>();
            
            for (Condition c : productConditions.values()) {
                c.signalAll();
            }

            productConditions.clear();

            consecutivasCondition.signalAll();


        } finally {
            global_Lock.writeLock().unlock();
            currentLock.unlock();
        }
    }

    @Override
    public int getQuantidadeVendas(String name, int lastDays) {
        int total = 0;
        if (lastDays > maxDias) return -1;
        if (lastDays > day-1) lastDays = day-1;
        global_Lock.readLock().lock();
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
            e.printStackTrace();
            return -1;
        } finally {
            global_Lock.readLock().unlock();
        }
    }

    @Override
    public double getVolumeVendas(String name, int lastDays) {
        double total = 0;
        if (lastDays > maxDias) return -1;
        if (lastDays > day-1) lastDays = day-1;
        global_Lock.readLock().lock();
        try {
            Number result = checkCache("getVolumeVendas", name, lastDays);
        
            if(result.doubleValue() < 0){
                List<List<Evento>> aux = diasAnteriores(lastDays);
                for (List<Evento> dia : aux) {
                    for (Evento e : dia) {
                        if (e.getProduto().equals(name)) {
                            total += e.getPreco() * e.getQuantidade();
                        }
                    }
                }
                writeResultInCacheEntry("getVolumeVendas", name, lastDays, total);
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
            e.printStackTrace();
            return -1;
        } finally {
            global_Lock.readLock().unlock();
        }
    }

    @Override
    public double getPrecoMedioVenda(String name, int lastDays) {
        double total = 0;
        int unidades = 0;
        if (lastDays > maxDias) return -1;
        if (lastDays > day-1) lastDays = day-1;
        global_Lock.readLock().lock();
        try {
            Number result = checkCache("getPrecoMedioVenda", name, lastDays);
        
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
                writeResultInCacheEntry("getPrecoMedioVenda", name, lastDays, unidades == 0 ? 0 : total / unidades);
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
            e.printStackTrace();
            return -1;
        } finally {
            global_Lock.readLock().unlock();
        }
    }

    @Override
    public double getPrecoMaximoVenda(String name, int lastDays) {
        double max = 0;
        if (lastDays > maxDias) return -1;
        if (lastDays > day-1) lastDays = day-1;
        global_Lock.readLock().lock();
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
                writeResultInCacheEntry("getPrecoMaximoVenda", name, lastDays,max);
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
            e.printStackTrace();
            return -1;
        } finally {
            global_Lock.readLock().unlock();
        }
    }

    @Override
    public List<Evento> getEventosFiltrados(List<String> products, int lastDay) {

        if (lastDay > maxDias) return new ArrayList<>();
        if (lastDay > day-1) lastDay = day-1;
        global_Lock.readLock().lock();
        try {
            List<Evento> dia;
            this.previousDaysinCache.getLock().lock();
            try {
                dia =this.previousDaysinCache.getFromCache(lastDay);
                if (dia == null) {
                    dia = this.previousDaysinDisk.readSerieInFile(lastDay);
                    this.previousDaysinCache.addToCache(lastDay,dia);
                } 
            }
            finally {
                this.previousDaysinCache.getLock().unlock();
            }
        
            Set<String> filtro = new HashSet<>(products);
            List<Evento> res = new ArrayList<>();

            for (Evento e : dia) {
                if (filtro.contains(e.getProduto())) {
                    res.add(e);
                }
            }

            this.previousDaysinCache.getLock().lock();
            try {
                this.previousDaysinCache.libertarUsoDiaEspec(lastDay);
            }
            finally {
                this.previousDaysinCache.getLock().unlock();
            }
            return res;
        }
        finally {
            global_Lock.readLock().lock();
        }
    }

    @Override
    public boolean vendasSimultaneas(String p1, String p2) {
        currentLock.lock();
        System.out.println("Vendas Simultaneas");
        try {
            int aux = this.day;
            while (true) {
                boolean hasP1 = hasProductInCurrentDay(p1);
                boolean hasP2 = hasProductInCurrentDay(p2);
                if (hasP1 && hasP2) return true;
                if (aux < this.day) return false;
                Condition cond = !hasP1 ? getCondition(p1) : getCondition(p2);
                System.out.println("Dormi");
                cond.await();
                System.out.println("Acordei");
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
                System.out.println("Consecutivas Dormi");
                consecutivasCondition.await();
                System.out.println("Consecutivas Acordei");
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
                    System.out.println("N encontrei serie em cache T_T");
                    
                    this.previousDaysinCache.getLock().unlock();
                    serie = this.previousDaysinDisk.readSerieInFile(i);
                    this.previousDaysinCache.getLock().lock();

                    this.previousDaysinCache.addToCache(i, serie);
                } 
                else {
                    System.out.println("Encontrei a serie em cache ^_^");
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
                cache.put(request+name+lastDays,new CacheEntry(null));
                System.out.println("N encontrei na cache por isso eu vou calcular");
                return -1;
            }
        }
        finally {
            cacheLock.unlock();
        }

        try {
            Number r = entry.getResult();
            while (r == null) {
                System.out.println("Encontrei uma reserva vou esperar o calculo");
                entry.getCondition().await();
                r = entry.getResult();
            }
            System.out.println("Encontrei na cache");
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