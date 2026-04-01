package bussiness_logic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;


public class CacheSerie {
    int max_cap;
    int cap_atual;
    Map<Integer,List<Evento>> series;
    Map<Integer,Integer> em_uso;
    Map<Integer,Integer> frequency;

    ReentrantLock l = new ReentrantLock();


    public CacheSerie (int max_cap) {
        this.max_cap = max_cap;
        this.cap_atual = 0;
        this.series = new HashMap<>();
        this.em_uso = new HashMap<>();
        this.frequency = new HashMap<>();
    }

    public List<Evento> getFromCache(int day) {
        List<Evento> r = this.series.get(day);
        if (r != null) {
            int aux = this.em_uso.get(day);
            this.em_uso.put(day,aux++);

            aux = this.frequency.get(day);
            this.frequency.put(day,aux++);
        }
        return r;
    }

    public void addToCache(int day,List<Evento> l) {
        if (cap_atual < max_cap) {
            this.series.put(day, l);
            this.em_uso.put(day, 1);
            this.frequency.put(day,1);
            this.cap_atual++;
        }
        else {
            List<Integer> aux = new ArrayList<>();
            for (Map.Entry<Integer,Integer> r : this.em_uso.entrySet()) {
                if (r.getValue() == 0) {
                    aux.add(r.getKey());
                }
            }

            if (aux.size() > 0) {
                aux.sort( (a,b) -> Integer.compare(this.frequency.get(a),this.frequency.get(b)));
                int r = aux.get(0);
                this.series.remove(r);
                this.em_uso.remove(r);
                this.frequency.remove(r);
                this.series.put(day,l);
                this.em_uso.put(day, 1);
                this.frequency.put(day,1);
            }



        }
    }

    public void libertarUso(int last_days) {
        for (int r = 1; r <= last_days; r++) {
            Integer aux = this.em_uso.get(r);
            if (aux != null) this.em_uso.put(r, aux.intValue()-1);
        }
    }

    public ReentrantLock getLock() {
        return this.l;
    }

    public void clear() {
        this.cap_atual = 0;
        this.series.clear();
        this.em_uso.clear();
        this.frequency.clear();
    }


    public void libertarUsoDiaEspec(int day) {
        Integer aux = this.em_uso.get(day);
        if (aux != null) this.em_uso.put(day, aux.intValue()-1);
    }
}
