package atividade2b;

import java.text.Normalizer;
import java.util.*;

public class Entrada {
    private final String tipo;
    private final String campo;
    private final String texto;
    private final String valorNormalizado;

    public Entrada(String tipo, String campo, String texto) {
        this.tipo = Objects.requireNonNull(tipo, "Tipo não pode ser nulo");
        this.campo = Objects.requireNonNull(campo, "Campo não pode ser nulo");
        this.texto = Objects.requireNonNull(texto, "Texto não pode ser nulo");
        this.valorNormalizado = normalizarTexto(texto);
    }

    private String normalizarTexto(String texto) {
        return Normalizer.normalize(texto.toLowerCase(), Normalizer.Form.NFD)
                       .replaceAll("[\\p{InCombiningDiacriticalMarks}]", "")
                       .replaceAll("[^a-z0-9]", "");
    }

    public String getTipo() { return tipo; }
    public String getCampo() { return campo; }
    public String getTexto() { return texto; }
    public String getValorNormalizado() { return valorNormalizado; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Entrada entrada = (Entrada) o;
        return valorNormalizado.equals(entrada.valorNormalizado) &&
               tipo.equals(entrada.tipo) &&
               campo.equals(entrada.campo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tipo, campo, valorNormalizado);
    }

    @Override
    public String toString() {
        return String.format("Tipo: %-10s | Campo: %-15s | Texto: \"%s\"", tipo, campo, texto);
    }
}