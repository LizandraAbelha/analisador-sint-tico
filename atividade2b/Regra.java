package atividade2b;

import java.util.List;

public class Regra {
        String nome;
    List<String> tokensEsperados;

    public Regra(String nome, List<String> tokensEsperados) {
        this.nome = nome;
        this.tokensEsperados = tokensEsperados;
    }
}
