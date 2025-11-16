package atividade2b;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class GeradorURLL1 {
    public static String gerar(ConsultaEntrada info) {
        StringBuilder sb = new StringBuilder("https://catalogobiblioteca.ufmg.br/pesquisa_avancada?");
        boolean primeiro = true;

        if (info.titulo != null) {
            sb.append("for=TITULO&q=").append(encode(info.titulo));
            primeiro = false;
        }
        if (info.autor != null) {
            if (!primeiro) sb.append("&condition=AND&for2=AUTOR&q2=");
            else sb.append("for2=AUTOR&q2=");
            sb.append(encode(info.autor));
            primeiro = false;
        }
        if (info.formato != null) {
            if (!primeiro) sb.append("&condition=AND&for3=ASSUNTO&q3=");
            else sb.append("for3=ASSUNTO&q3=");
            sb.append(encode(info.formato));
            primeiro = false;
        }
        if (info.data != null) {
            if (!primeiro) sb.append("&condition=AND&for4=DATA&q4=");
            else sb.append("for4=DATA&q4=");
            sb.append(encode(extrairAno(info.data)));
            primeiro = false;
        }
        sb.append("&keyword_type=P");
        return sb.toString();
    }

    private static String encode(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8);
    }
    
    private static String extrairAno(String data) {
        if (data != null && data.length() >= 4) {
            return data.substring(data.length() - 4);
        }
        return "2000"; 
    }
}
