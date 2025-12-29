package bussiness_logic;

import java.util.*;
import java.util.concurrent.locks.*;

public interface GestaoVendas {
    void adicionarVenda(String name, Double price, int quantity);

    int autenticar(String username, String password);

    int getQuantidadeVendas(String name, int lastDays);

    double getVolumeVendas(String name, int lastDays);

    double getPrecoMedioVenda(String name, int lastDays);

    double getPrecoMaximoVenda(String name, int lastDays);

    List<Evento> getEventosFiltrados(List<String> products, int lastDays);

    boolean vendasSimultaneas(String p1, String p2);

    String vendasConsecutivas(int n);
}

public class GestaoVendasImpl implements GestaoVendas {

    private final Map<String, String> utilizadores = new HashMap<>();

    // Dia corrente
    private List<Evento> currentDay = new ArrayList<>();

    // Dias anteriores
    private final Deque<List<Evento>> previousDays = new ArrayDeque<>();

    private final int maxDias;

    private final ReentrantLock currentLock = new ReentrantLock();

    private final ReentrantReadWriteLock previousLock = new ReentrantReadWriteLock();

    private final Condition consecutivasCondition = currentLock.newCondition();
    private final Map<String, Condition> productConditions = new HashMap<>();
    private boolean dayEnded = false;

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
    public void adicionarVenda(String name, Double price, int quantity) {
        currentLock.lock();
        try {
            currentDay.add(new Evento(name, price, quantity));
            getCondition(name).signalAll();
            consecutivasCondition.signalAll();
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
        previousLock.readLock().lock();
        try {
            int total = 0;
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
        }
    }

    @Override
    public double getVolumeVendas(String name, int lastDays) {
        previousLock.readLock().lock();
        try {
            double total = 0;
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
        }
    }

    @Override
    public double getPrecoMedioVenda(String name, int lastDays) {
        previousLock.readLock().lock();
        try {
            double total = 0;
            int unidades = 0;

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
        }
    }

    @Override
    public double getPrecoMaximoVenda(String name, int lastDays) {
        previousLock.readLock().lock();
        try {
            double max = 0;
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
}
