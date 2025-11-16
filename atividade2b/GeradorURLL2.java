package atividade2b;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class GeradorURLL2 {
    public static String gerar(ConsultaEntrada info) {
        StringBuilder sb = new StringBuilder(
            "https://ieeexplore.ieee.org/search/searchresult.jsp?action=search&newsearch=true&matchBoolean=true&queryText="
        );
        boolean primeiro = true;

        if (info.autor != null) {
            sb.append("%28%22Authors%22%3A").append(encode(info.autor)).append("%29");
            primeiro = false;
        }

        if (info.titulo != null) {
            if (!primeiro) {
                sb.append("+AND+");
            }
            sb.append("%28%22Document+Title%22%3A").append(encode(info.titulo)).append("%29");
            primeiro = false;
        }

        if (info.formato != null) {
            if (!primeiro) {
                sb.append("+AND+");
            }
            sb.append("%28%22Fulltext%22%3A").append(encode(info.formato)).append("%29");
        }

        sb.append("&ranges=");
        if (info.data != null) {
            sb.append(extrairAno(info.data)).append("_2025_Year");
        } else {
            sb.append("2000_2025_Year");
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
