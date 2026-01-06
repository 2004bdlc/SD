package bussiness_logic;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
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

    public Evento (DataInput in) throws IOException {
        int size_produto = in.readInt();
        byte[] aux = new byte[size_produto];
        in.readFully(aux);
        this.produto = new String(aux);
        this.preco = in.readDouble();
        this.quantidade = in.readInt();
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


    public int write(DataOutput out) throws IOException {
        out.writeInt(produto.length());
        out.write(produto.getBytes());
        out.writeDouble(preco);
        out.writeInt(quantidade);
        return 16+produto.length();
    }

    @Override
    public String toString() {
        return "Produto: " + produto + "; Preco: " + this.preco + "; Quantidade: " + this.quantidade;
    }
}