package atividade2b;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class EntradaDetalhada extends Entrada {
    private final List<Token> tokens;
    private final List<Token> tokensImutaveis;

    public EntradaDetalhada(String tipo, String regra, String valor, List<Token> tokens) {
        super(tipo, regra, valor);
        this.tokens = Objects.requireNonNull(tokens, "Lista de tokens não pode ser nula");
        this.tokensImutaveis = Collections.unmodifiableList(this.tokens);
    }

    public List<Token> getTokens() {
        return tokensImutaveis;
    }

    public boolean contemToken(Token.Tipo tipo) {
        return tokens.stream().anyMatch(t -> t.getTipo() == tipo);
    }

    public boolean contemToken(String palavra) {
        String palavraNormalizada = normalizar(palavra);
        return tokens.stream()
                   .anyMatch(t -> normalizar(t.getPalavra()).equals(palavraNormalizada));
    }

    public int quantidadeTokensPorTipo(Token.Tipo tipo) {
        return (int) tokens.stream()
        .filter(t -> t.getTipo() == tipo)
        .count();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        sb.append("\nTokens associados (").append(tokens.size()).append("):\n");
        
        tokens.forEach(token -> 
            sb.append("  - ").append(token).append("\n")
        );
        
        return sb.toString();
    }

    public String toResumo() {
        return String.format("%s [%d tokens]", super.toString(), tokens.size());
    }

    protected String normalizar(String texto) {
        return super.getValorNormalizado(); 
    }
}