package bussiness_logic;

import java.io.DataOutputStream;
import java.io.Serializable;

public class Evento implements Serializable {
    private final String produto;
    private final double preco;
    private final int quantidade;

    public Evento(String produto, double preco, int quantidade) {
        this.produto = produto;
        this.preco = preco;
        this.quantidade = quantidade;
    }

    public String getProduto() {
        return produto;
    }

    public double getPreco() {
        return preco;
    }

    public int getQuantidade() {
        return quantidade;
    }


    public int write(DataOutputStream out) throws Exception {
        out.writeInt(produto.length());
        out.write(produto.getBytes());
        out.writeDouble(preco);
        out.writeInt(quantidade);
        return 16+produto.length();
    }
}