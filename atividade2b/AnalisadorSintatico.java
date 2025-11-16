package atividade2b;

import java.io.PrintStream;
import java.text.Normalizer;
import java.util.*;

public class AnalisadorSintatico {

    private String pendente = null;
    private List<String> mensagens = new ArrayList<>();
    private List<Token> tokens = new ArrayList<>();
    private int tentativasInvalidas = 0;
    private final int MAX_TENTATIVAS = 3;

    static class Token {
        String texto;
        String categoria;

        Token(String t, String c) {
            texto = t;
            categoria = c;
        }
    }

    static {
        try {
            System.setOut(new PrintStream(System.out, true, "UTF-8"));
        } catch (Exception e) {
            System.err.println("Erro ao configurar UTF-8: " + e.getMessage());
        }
    }

    public boolean processar(String entrada) {
        mensagens.clear();
        tokens.clear();
        entrada = Normalizer.normalize(entrada.trim(), Normalizer.Form.NFC);

        if (pendente != null && !entrada.endsWith("?")) {
            tokenizarEClassificar(entrada);

            String categoriaResposta = classificarResposta(entrada);
            boolean respostaValida = false;

            String categoriaEsperada = pendente.equals("verbo") ? "VERBO"
                    : pendente.equals("sujeito") ? "SUJEITO"
                    : pendente.equals("autor") ? "SUJEITO"
                    : pendente.toUpperCase();

            if ("autor".equals(pendente)) {
                if (categoriaResposta.equals("SUJEITO") || categoriaResposta.equals("COMPLEMENTO")) {
                    respostaValida = true;
                }
            } else if (categoriaResposta.equals(categoriaEsperada)) {
                respostaValida = true;
            } else if (categoriaEsperada.equals("FORMATO") || categoriaEsperada.equals("TAMANHO")
                    || categoriaEsperada.equals("TITULO") || categoriaEsperada.equals("DATA")) {
                if (categoriaResposta.equals("COMPLEMENTO")) {
                    respostaValida = true;
                }
            }

            if (respostaValida) {
                mensagens.add("Resposta identificada para pergunta incompleta: " + pendente);
                mensagens.add("pergunta do tipo " + pendente + " reconhecida com sucesso");
                pendente = null;
                tentativasInvalidas = 0;

                imprimirMensagens();
                gerarURL();
                return true;
            } else {
                tentativasInvalidas++;
                if (tentativasInvalidas >= MAX_TENTATIVAS) {
                    mensagens.add("Puxa vida, você atingiu o número máximo de tentativas erradas, ai não dá! Encerrando 3...2...1");
                    imprimirMensagens();
                    System.exit(0);
                } else {
                    mensagens.add("Não entendi.");
                    mensagens.add("Por favor, tente novamente.");
                }
                imprimirMensagens();
                return false;
            }
        }

        tokenizarEClassificar(entrada);

        mensagens.add("Tokens classificados:");
        for (Token t : tokens) {
            mensagens.add("  " + t.texto + " : " + t.categoria);
        }

        boolean reconheceu = verificarEstrutura();

        if (!reconheceu) {
            tentativasInvalidas++;
            if (pendente == null && tentativasInvalidas >= MAX_TENTATIVAS) {
                mensagens.add("Número máximo de tentativas atingido. Encerrando em 3...2...1");
                imprimirMensagens();
                System.exit(0);
            }
        } else {
            tentativasInvalidas = 0;
        }

        imprimirMensagens();

        if (reconheceu) {
            gerarURL();
        }

        return reconheceu;
    }

    private void tokenizarEClassificar(String entrada) {
        tokens.clear();
        List<String> partes = new ArrayList<>();
        int i = 0;
        while (i < entrada.length()) {
            if (entrada.charAt(i) == '"') {
                int fimAspas = entrada.indexOf('"', i + 1);
                if (fimAspas == -1) fimAspas = entrada.length();
                partes.add(entrada.substring(i, fimAspas + 1));
                i = fimAspas + 1;
            } else if (".?!,".indexOf(entrada.charAt(i)) >= 0) {
                partes.add(String.valueOf(entrada.charAt(i)));
                i++;
            } else if (Character.isWhitespace(entrada.charAt(i))) {
                i++;
            } else {
                int start = i;
                while (i < entrada.length() && !Character.isWhitespace(entrada.charAt(i)) &&
                    entrada.charAt(i) != '"' && ".?!,".indexOf(entrada.charAt(i)) == -1) {
                    i++;
                }
                partes.add(entrada.substring(start, i));
            }
        }

        tokens.clear();
        for (int j = 0; j < partes.size(); j++) {
            String atual = partes.get(j);

            if (atual.matches("\\d+") && j + 1 < partes.size() && partes.get(j + 1).equalsIgnoreCase("MB")) {
                String combinado = atual + " " + partes.get(j + 1);
                tokens.add(new Token(combinado, "COMPLEMENTO"));
                j++;
                continue;
            }

            if (atual.isEmpty()) continue;
            String c = classificarToken(atual);
            tokens.add(new Token(atual, c));
        }
    }

    private String classificarToken(String token) {
        String t = token.toLowerCase(Locale.ROOT);
        t = Normalizer.normalize(t, Normalizer.Form.NFC);
        t = t.replace('í', 'i');

        Set<String> sujeito = new HashSet<>(Arrays.asList("autor", "documento", "documentos", "titulo", "título",
                "formato", "data", "livro", "livros", "texto", "tamanho"));
        Set<String> verbo = new HashSet<>(Arrays.asList("qual", "quem", "foi", "escreveu", "tem", "é", "está"));
        Set<String> artigo = new HashSet<>(Arrays.asList("o", "a", "os", "as"));
        Set<String> preposicao = new HashSet<>(Arrays.asList("de", "em", "com", "no", "na"));
        Set<String> pontuacao = new HashSet<>(Arrays.asList("?", ".", ",", "!"));
        Set<String> formatos = new HashSet<>(Arrays.asList("pdf", "docx", "txt", "html", "pptx", "csv"));

        if (pontuacao.contains(token)) return "PONTUACAO";
        if (artigo.contains(t)) return "ARTIGO";
        if (preposicao.contains(t)) return "PREPOSICAO";
        if (verbo.contains(t)) return "VERBO";
        if (sujeito.contains(t)) return "SUJEITO";
        if (formatos.contains(t)) return "COMPLEMENTO";
        if (t.matches("\\d{2}/\\d{2}/\\d{4}")) return "COMPLEMENTO";
        if (t.matches("\\d{4}")) return "COMPLEMENTO";
        if (t.startsWith("\"") && t.endsWith("\"")) return "COMPLEMENTO";

        return "IRRELEVANTE";
    }

    private String classificarResposta(String resposta) {
        String r = resposta.toLowerCase().trim();
        r = Normalizer.normalize(r, Normalizer.Form.NFC);

        if (r.startsWith("\"") && r.endsWith("\"")) return "COMPLEMENTO";
        if (!r.isEmpty()) return "COMPLEMENTO";
        return "IRRELEVANTE";
    }

    private boolean verificarEstrutura() {
        boolean temVerbo = false;
        boolean temSujeito = false;
        boolean temComplemento = false;

        int tokensRelevantes = 0;

        for (Token t : tokens) {
            if ("VERBO".equals(t.categoria)) temVerbo = true;
            if ("SUJEITO".equals(t.categoria)) temSujeito = true;
            if ("COMPLEMENTO".equals(t.categoria)) temComplemento = true;

            if (!t.categoria.equals("PONTUACAO")
                && !t.categoria.equals("ARTIGO")
                && !t.categoria.equals("PREPOSICAO")
                && !t.categoria.equals("IRRELEVANTE")) {
                tokensRelevantes++;
            }
        }

        if (tokensRelevantes == 0) {
            mensagens.add("Não entendi.");
            mensagens.add("Por favor, tente novamente.");
            return false;
        }

        boolean ehPergunta = false;
        for (Token t : tokens) {
            if ("PONTUACAO".equals(t.categoria) && t.texto.equals("?")) {
                ehPergunta = true;
                break;
            }
        }

        if (ehPergunta) {
            if (!temVerbo) {
                pendente = "verbo";
                mensagens.add("Pergunta incompleta: falta complementar o 'verbo'.");
                return false;
            }

            boolean perguntaAutor = false, perguntaFormato = false, perguntaTamanho = false, perguntaTitulo = false, perguntaData = false;

            for (Token t : tokens) {
                String texto = t.texto.toLowerCase();
                if ("autor".equals(texto) || "escreveu".equals(texto)) perguntaAutor = true;
                if ("formato".equals(texto)) perguntaFormato = true;
                if ("tamanho".equals(texto)) perguntaTamanho = true;
                if ("título".equals(texto) || "titulo".equals(texto)) perguntaTitulo = true;
                if ("data".equals(texto)) perguntaData = true;
            }

            if (perguntaAutor && !temComplemento) {
                pendente = "autor";
                mensagens.add("Pergunta incompleta: falta complementar o 'autor'.");
                mensagens.add("Qual autor você deseja saber?");
                return false;
            } else if (perguntaFormato && !temComplemento) {
                pendente = "formato";
                mensagens.add("Pergunta incompleta: falta complementar o 'formato'.");
                mensagens.add("Qual formato você deseja saber?");
                return false;
            } else if (perguntaTamanho && !temComplemento) {
                pendente = "tamanho";
                mensagens.add("Pergunta incompleta: falta complementar o 'tamanho'.");
                mensagens.add("Qual tamanho você deseja saber?");
                return false;
            } else if (perguntaTitulo && !temComplemento) {
                pendente = "título";
                mensagens.add("Pergunta incompleta: falta complementar o 'título'.");
                mensagens.add("Qual título você deseja saber?");
                return false;
            } else if (perguntaData && !temComplemento) {
                pendente = "data";
                mensagens.add("Pergunta incompleta: falta complementar a 'data'.");
                mensagens.add("Qual data você deseja saber?");
                return false;
            }
        } else {
            if (!temVerbo) {
                pendente = "verbo";
                mensagens.add("Resposta incompleta: falta complementar o 'verbo'.");
                return false;
            }
            if (!temSujeito) {
                pendente = "sujeito";
                mensagens.add("Resposta incompleta: falta complementar o 'sujeito'.");
                return false;
            }
            if (!temComplemento) {
                pendente = "complemento";
                mensagens.add("Resposta incompleta: falta complementar o 'complemento'.");
                return false;
            }
        }

        mensagens.add(ehPergunta ? "pergunta reconhecida com sucesso" : "resposta reconhecida com sucesso");
        pendente = null;
        return true;
    }

    public ConsultaEntrada extrairConsulta() {
        ConsultaEntrada info = new ConsultaEntrada();
        String sujeitoAtual = null;

        for (int i = 0; i < tokens.size(); i++) {
            Token t = tokens.get(i);

            if ("SUJEITO".equals(t.categoria)) {
                String texto = t.texto.toLowerCase().trim();
                if (texto.equals("livro") || texto.equals("livros")) {
                    sujeitoAtual = "titulo";  
                } else {
                    sujeitoAtual = texto;
                }
            }

            if ("COMPLEMENTO".equals(t.categoria)) {
                String valor = t.texto.replaceAll("\"", "").trim();

                if (sujeitoAtual != null) {
                    switch (sujeitoAtual) {
                        case "título":
                        case "titulo":
                            info.titulo = valor;
                            break;
                        case "autor":
                            info.autor = valor;
                            break;
                        case "formato":
                            info.formato = valor;
                            break;
                        case "data":
                            info.data = valor;
                            break;
                        case "tamanho":
                            info.tamanho = valor;
                            break;
                        case "documento":
                            if (valor.matches("\\d{2}/\\d{2}/\\d{4}")) {
                                info.data = valor;
                            } else if (valor.equalsIgnoreCase("pdf") || valor.equalsIgnoreCase("docx") ||
                                    valor.equalsIgnoreCase("txt") || valor.equalsIgnoreCase("html") ||
                                    valor.equalsIgnoreCase("pptx") || valor.equalsIgnoreCase("csv")) {
                                info.formato = valor;
                            } else {
                                info.titulo = valor;
                            }
                            break;
                    }
                } else {
                    if (valor.matches("\\d{2}/\\d{2}/\\d{4}")) {
                        info.data = valor;
                    } else if (valor.matches("\\d+")) {
                        info.tamanho = valor;
                    } else if (valor.equalsIgnoreCase("pdf") || valor.equalsIgnoreCase("docx") ||
                            valor.equalsIgnoreCase("txt") || valor.equalsIgnoreCase("html") ||
                            valor.equalsIgnoreCase("pptx") || valor.equalsIgnoreCase("csv")) {
                        info.formato = valor;
                    }
                }
            }
        }
        return info;
    }

    private void gerarURL() {
        ConsultaEntrada info = extrairConsulta();
        String url1 = GeradorURLL1.gerar(info);
        String url2 = GeradorURLL2.gerar(info);
        String url3 = GeradorURLL3.gerar(info);
        System.out.println("URL 1 gerada: " + url1);
        System.out.println("URL 2 gerada: " + url2);
        System.out.println("URL 3 gerada: " + url3);
    }

    private void imprimirMensagens() {
        for (String msg : mensagens) {
            System.out.println(msg);
        }
    }
}
