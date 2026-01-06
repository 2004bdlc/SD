package user_interface;

import client.ClientImp;

public class AgregacaoThread implements Runnable {
    ClientImp batata;
    String produto;
    int last_days;
    String request;

    public AgregacaoThread(ClientImp batata, String p,int d,String r) {
        this.batata = batata;
        this.produto = p;
        this.last_days = d;
        this.request = r;
    }

    public void run() {
        switch (request) {
            case ("QuantidadeVendas"):
                int quantidade = this.batata.getQuantidadeVendas(produto, last_days);
                System.out.println("Quantidade: " + quantidade);
                break;
            case("VolumeVendas"):
                double volume = batata.getVolumeVendas(produto, last_days);
                System.out.println("Volume: " + volume);
                break;
            case("PrecoMedio"):
                double precoMedio = batata.getPrecoMedioVenda(produto, last_days);
                System.out.println("Preço médio: " + precoMedio);
                break;
            case("PrecoMaximo"):
                double precoMax = batata.getPrecoMaximoVenda(produto, last_days);
                System.out.println("Preço máximo: " + precoMax);
                break;
            default:
                System.out.println("Erro!!");
                break;
        }
    }
}
