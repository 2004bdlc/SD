package user_interface;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import bussiness_logic.Evento;
import client.ClientImp;

public class UserInterface {

    private ClientImp batataUI;
    private Scanner scanner;
    private boolean autenticado = false;

    public UserInterface() {
        this.batataUI = new ClientImp();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("batataUI");

        while (!autenticado) {
            menuAutenticacao();
        }

        boolean running = true;
        while (running) {
            System.out.println("\n===== Menu Principal =====");
            System.out.println("1. Adicionar venda");
            System.out.println("2. Consultar agregações");
            System.out.println("3. Filtrar eventos");
            System.out.println("4. Notificações de ocorrências");
            System.out.println("5. Sair");
            System.out.print("Escolha uma opção: ");

            String input = scanner.nextLine();
            int opcao;

            try {
                opcao = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Opção inválida, tente novamente.");
                continue;
            }

            switch (opcao) {
                case 1:
                    menuAdicionarVenda();
                    break;
                case 2:
                    menuAgregacoes();
                    break;
                case 3:
                    menuFiltrarEventos();
                    break;
                case 4:
                    menuNotificacoes();
                    break;
                case 5:
                    System.out.println("Saindo...");
                    running = false;
                    this.batataUI.fecharCliente();
                    break;
                default:
                   System.out.println("Opção inválida.");
            }
        }

        scanner.close();
    }


    private void menuAutenticacao() {
        System.out.print("Username: ");
        String username = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        int resultado = batataUI.autenticar(username, password);

        if (resultado == 0) {
            System.out.println("Autenticação bem-sucedida!");
            autenticado = true;
        } else {
            System.out.println("Credenciais inválidas. Tente novamente.");
        }
    }

    private void menuAdicionarVenda() {
        System.out.print("Nome do produto: ");
        String produto = scanner.nextLine();

        System.out.print("Preço: ");
        double preco = Double.parseDouble(scanner.nextLine());

        System.out.print("Quantidade: ");
        int quantidade = Integer.parseInt(scanner.nextLine());

        boolean sucesso = batataUI.adicionarVenda(produto, preco, quantidade);

        if (sucesso) {
            System.out.println("Venda adicionada com sucesso!");
        } else {
            System.out.println("Falha ao adicionar venda.");
        }
    }

    private void menuAgregacoes() {
        System.out.print("Nome do produto: ");
        String produto = scanner.nextLine();

        System.out.print("Últimos dias: ");
        int dias = Integer.parseInt(scanner.nextLine());

        Thread t1 = new Thread(new AgregacaoThread(batataUI, produto, dias, "QuantidadeVendas"));
        Thread t2 = new Thread(new AgregacaoThread(batataUI, produto, dias, "VolumeVendas"));
        Thread t3 = new Thread(new AgregacaoThread(batataUI, produto, dias, "PrecoMedio"));
        Thread t4 = new Thread(new AgregacaoThread(batataUI, produto, dias, "PrecoMaximo"));

        System.out.println("\nAgregações:");
        t1.start();
        t2.start();
        t3.start();
        t4.start();
        try {
            t1.join();
            t2.join();
            t3.join();
            t4.join();
        }
        catch (InterruptedException e) {
            System.out.println("Erro nas Threads T_T");
        }


    }

    private void menuFiltrarEventos() {
        System.out.print("Produtos (separados por vírgula): ");
        String inputProdutos = scanner.nextLine();
        List<String> produtos = Arrays.asList(inputProdutos.split(",\\s*"));

        System.out.print("Últimos dias: ");
        int dias = Integer.parseInt(scanner.nextLine());

        List<Evento> eventos = batataUI.getEventosFiltrados(produtos, dias);

        System.out.println("\nEventos filtrados:");
        if (eventos.size() == 0) System.out.println("N ha nada T_T");
        for (Evento e : eventos) {
            System.out.println(e);
        }
    }

    private void menuNotificacoes() {
        System.out.println("1. Vendas simultâneas de dois produtos");
        System.out.println("2. Vendas consecutivas de um produto");
        System.out.print("Escolha uma opção: ");

        String escolha = scanner.nextLine();
        Runnable r;
        Thread t;
        switch (escolha) {
            case "1":
                System.out.print("Produto 1: ");
                String p1 = scanner.nextLine();

                System.out.print("Produto 2: ");
                String p2 = scanner.nextLine();

                r = (() -> {
                    boolean resultado = batataUI.vendasSimultaneas(p1, p2);
                    System.out.println("\nNotificação de Venda Simultanea dos produtos " + p1 + " e " + p2 + ": "+ resultado);
                });

                t = new Thread(r);
                t.start();
                break;

            case "2":
                System.out.print("Número de vendas consecutivas: ");
                int n = Integer.parseInt(scanner.nextLine());
                r = (() -> {
                    String res = batataUI.vendasConsecutivas(n);
                    if (res == null) System.out.println("\nNotificação de Venda Consecutiva:null");
                    else System.out.println("\nNotificação de Venda Consecutiva: " + res);
                });

                t = new Thread(r);
                t.start();
                break;

            default:
                System.out.println("Opção inválida.");
        }
    }
}
