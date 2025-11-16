package atividade2b;

public class Token {

    public enum Tipo {
            SUJEITO,
            VERBO,
            COMPLEMENTO,
            IRRELEVANTE
        }

        private final String palavra;
        private final Tipo tipo;

        public Token(String palavra, Tipo tipo) {
            this.palavra = palavra;
            this.tipo = tipo;
        }

        public String getPalavra() {
            return palavra;
        }

        public Tipo getTipo() {
            return tipo;
        }

        @Override
        public String toString() {
            return palavra + " : " + tipo;
        }
    }

