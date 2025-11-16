package atividade2b;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class GeradorURLL3 {
    public static String gerar(ConsultaEntrada info) {
        StringBuilder sb = new StringBuilder("https://dl.acm.org/action/doSearch?fillQuickSearch=false&target=advanced&expand=dl");
        sb.append("&AllField=");

        boolean primeiro = true;

        if (info.autor != null) {
            sb.append("ContribAuthor%3A%28").append(encode(info.autor)).append("%29");
            primeiro = false;
        }

        if (info.titulo != null) {
            if (!primeiro) {
                sb.append("+AND+");
            }
            sb.append("Title%3A%28").append(encode(info.titulo)).append("%29");
            primeiro = false;
        }

        if (info.formato != null) {
            if (!primeiro) {
                sb.append("+AND+");
            }
            sb.append("Fulltext%3A%28").append(encode(info.formato)).append("%29");
        }

        if (info.data != null) {
            sb.append("&AfterYear=").append(extrairAno(info.data)).append("&BeforeYear=2025");
        } else {
            sb.append("&AfterYear=2000&BeforeYear=2025");
        }

        return sb.toString();
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static String extrairAno(String data) {
        if (data != null && data.length() >= 4) {
            return data.substring(data.length() - 4);
        }
        return "2000";
    }
}
