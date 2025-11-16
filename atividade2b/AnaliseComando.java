package atividade2b;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AnaliseComando {
    public enum TipoToken {
        SUJEITO, VERBO, COMPLEMENTO, ARTIGO, PREPOSICAO, PONTUACAO, IRRELEVANTE
    }

    private final Map<String, TipoToken> tabelaSimbolosBase = new HashMap<>();
    private final Map<String, TipoToken> tabelaSimbolosAnotada = new HashMap<>();
    private final Set<Character> delimitadores = new HashSet<>(Arrays.asList(' ', '.', ',', '?', '!'));

    public AnaliseComando() {
        inicializarTabelaSimbolos();
    }

    private void inicializarTabelaSimbolos() {
        adicionarEntradas(TipoToken.SUJEITO, "autor", "livro", "documento", "título", "formato", "data", "tamanho");
        
        adicionarEntradas(TipoToken.VERBO, "é", "foi", "está", "são", "qual", "quem", "onde", "quando");
        
        adicionarEntradas(TipoToken.ARTIGO, "o", "a", "os", "as", "um", "uma", "uns", "umas");
        
        adicionarEntradas(TipoToken.PREPOSICAO, "de", "do", "da", "em", "no", "na", "por", "para", "com", "sem", "sobre");
  
        adicionarEntradas(TipoToken.PONTUACAO, "?", ".", ",", "!");

        adicionarEntradas(TipoToken.IRRELEVANTE, "e", "ou", "mas", "porém", "então");
    }

    private void adicionarEntradas(TipoToken tipo, String... palavras) {
        for (String palavra : palavras) {
            tabelaSimbolosBase.put(normalizarPalavra(palavra), tipo);
        }
    }

    public TipoToken classificarToken(String token) {
        String tokenNormalizado = normalizarPalavra(token);
 
        if (token.startsWith("\"") && token.endsWith("\"")) {
            return TipoToken.COMPLEMENTO;
        }
        
        return tabelaSimbolosBase.getOrDefault(tokenNormalizado, TipoToken.COMPLEMENTO);
    }

    public Resultado analisarComando(String comando, Regra regra) {
        tabelaSimbolosAnotada.clear();
        List<String> tokensEntrada = tokenizarComando(comando);

        List<String> tokensFaltando = new ArrayList<>();
        List<String> tokensExtras = new ArrayList<>();

        for (String esperado : regra.tokensEsperados) {
            if (!contemTokenSimilar(tokensEntrada, esperado)) {
                tokensFaltando.add(esperado);
            }
        }

        for (String token : tokensEntrada) {
            if (!contemTokenSimilar(regra.tokensEsperados, token) && 
                classificarToken(token) != TipoToken.IRRELEVANTE) {
                tokensExtras.add(token);
            }
        }

        for (String token : tokensEntrada) {
            TipoToken tipo = classificarToken(token);
            tabelaSimbolosAnotada.put(token, tipo);
        }

        return new Resultado(tokensFaltando, tokensExtras, new HashMap<>(tabelaSimbolosAnotada));
    }

    private List<String> tokenizarComando(String comando) {
        List<String> tokens = new ArrayList<>();
        StringBuilder tokenAtual = new StringBuilder();
        
        for (int i = 0; i < comando.length(); i++) {
            char c = comando.charAt(i);
            
            if (delimitadores.contains(c)) {
                if (tokenAtual.length() > 0) {
                    tokens.add(tokenAtual.toString());
                    tokenAtual.setLength(0);
                }
                if (c != ' ') {
                    tokens.add(String.valueOf(c));
                }
            } else {
                tokenAtual.append(c);
            }
        }
        
        if (tokenAtual.length() > 0) {
            tokens.add(tokenAtual.toString());
        }
        
        return tokens;
    }

    private boolean contemTokenSimilar(List<String> lista, String token) {
        String tokenNormalizado = normalizarPalavra(token);
        return lista.stream()
                   .anyMatch(t -> normalizarPalavra(t).equals(tokenNormalizado));
    }

    private String normalizarPalavra(String palavra) {
        return Normalizer.normalize(palavra.toLowerCase(), Normalizer.Form.NFD)
                       .replaceAll("[\\p{InCombiningDiacriticalMarks}]", "")
                       .replaceAll("[^a-z0-9]", "");
    }

    public static class Resultado {
        public final List<String> tokensFaltando;
        public final List<String> tokensExtras;
        public final Map<String, TipoToken> tabelaAnotada;

        public Resultado(List<String> faltando, List<String> extras, Map<String, TipoToken> tabela) {
            this.tokensFaltando = new ArrayList<>(faltando);
            this.tokensExtras = new ArrayList<>(extras);
            this.tabelaAnotada = new HashMap<>(tabela);
        }

        public boolean isValido() {
            return tokensFaltando.isEmpty();
        }
    }
}