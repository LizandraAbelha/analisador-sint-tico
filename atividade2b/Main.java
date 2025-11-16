package atividade2b;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        AnalisadorSintatico analisador = new AnalisadorSintatico();

        System.out.println("Bem vindo ao analisador léxico!!");
        System.out.println("Digite uma frase ou 'sair' para encerrar:");

        while (true) {
            System.out.print("> ");
            String linha = scanner.nextLine().trim();

            if (linha.equalsIgnoreCase("sair")) {
                System.out.println("Tchauzinho! Encerrando em 3...2...1");
                break;
            }

            if (linha.isEmpty()) {
                System.out.println("Entrada vazia ignorada.");
                continue;
            }

            analisador.processar(linha);
            System.out.println();
        }

        scanner.close();
    }
}
