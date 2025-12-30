package user_interface;

import java.util.Scanner;

public class UserInterface {
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            System.out.println("\n===== Menu Principal =====");
            System.out.println("1. Registo / Autenticação");
            System.out.println("2. Adicionar venda");
            System.out.println("3. Consultar agregações");
            System.out.println("4. Filtrar eventos");
            System.out.println("5. Notificações de ocorrências");
            System.out.println("6. Sair");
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
                    menuAutenticacao();
                    break;
                case 2:
                    menuAdicionarVenda();
                    break;
                case 3:
                    menuAgregacoes();
                    break;
                case 4:
                    menuFiltrarEventos();
                    break;
                case 5:
                    menuNotificacoes();
                    break;
                case 6:
                    System.out.println("Saindo...");
                    running = false;
                    break;
                default:
                    System.out.println("Opção inválida, tente novamente.");
            }
        }

        scanner.close();
    }

    private static void menuAutenticacao() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        System.out.println("Autenticação simulada para " + username);
    }

    private static void menuAdicionarVenda() {
        System.out.print("Nome do produto: ");
        String produto = scanner.nextLine();
        System.out.print("Preço: ");
        String preco = scanner.nextLine();
        System.out.print("Quantidade: ");
        String quantidade = scanner.nextLine();
        System.out.println("Venda simulada: " + quantidade + "x " + produto + " a " + preco);
    }

    private static void menuAgregacoes() {
        System.out.print("Nome do produto: ");
        String produto = scanner.nextLine();
        System.out.print("Últimos dias: ");
        String dias = scanner.nextLine();
        System.out.println("Agregações simuladas para " + produto + " nos últimos " + dias + " dias");
    }

    private static void menuFiltrarEventos() {
        System.out.print("Produtos (separados por vírgula): ");
        String produtos = scanner.nextLine();
        System.out.print("Últimos dias: ");
        String dias = scanner.nextLine();
        System.out.println("Filtragem simulada para produtos: " + produtos + " nos últimos " + dias + " dias");
    }

    private static void menuNotificacoes() {
        System.out.println("1. Vendas simultâneas de dois produtos");
        System.out.println("2. Vendas consecutivas de um produto");
        System.out.print("Escolha uma opção: ");
        String escolha = scanner.nextLine();
        System.out.println("Notificação simulada para opção " + escolha);
    }
}
