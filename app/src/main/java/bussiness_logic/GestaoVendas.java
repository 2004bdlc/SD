package bussiness_logic;
import java.util.List;

public interface GestaoVendas {

    boolean adicionarVenda(String name, double price, int quantity);

    int autenticar(String username, String password);

    int getQuantidadeVendas(String name, int lastDays);

    double getVolumeVendas(String name, int lastDays);

    double getPrecoMedioVenda(String name, int lastDays);

    double getPrecoMaximoVenda(String name, int lastDays);

    List<Evento> getEventosFiltrados(List<String> products, int lastDays);

    boolean vendasSimultaneas(String p1, String p2);

    String vendasConsecutivas(int n);
}