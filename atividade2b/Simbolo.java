package atividade2b;

public class Simbolo {
        private String tipo;    
    private String valor;   

    public Simbolo(String tipo, String valor) {
        this.tipo = tipo;
        this.valor = valor;
    }

    public String getTipo() {
        return tipo;
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return tipo + ": \"" + valor + "\"";
    }
}
