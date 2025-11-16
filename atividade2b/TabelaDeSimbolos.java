package atividade2b;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class TabelaDeSimbolos {
   private final List<Entrada> entradas = new ArrayList();
   private final List<Entrada> entradasImutaveis;

   public TabelaDeSimbolos() {
      this.entradasImutaveis = Collections.unmodifiableList(this.entradas);
   }

   public void adicionarEntrada(Entrada var1) {
      Objects.requireNonNull(var1, "Entrada não pode ser nula");
      if (!this.contem(var1)) {
         this.entradas.add(var1);
      }

   }

   public boolean contem(Entrada var1) {
      return this.entradas.stream().anyMatch((var1x) -> {
         return var1x.equals(var1);
      });
   }

   public List<Entrada> getEntradas() {
      return this.entradasImutaveis;
   }

   public void exibir() {
      System.out.println("\n---- Tabela de Símbolos ----");
      List var10000 = this.entradas;
      PrintStream var10001 = System.out;
      Objects.requireNonNull(var10001);
      var10000.forEach(var10001::println);
      System.out.println("----------------------------\n");
   }

   public void limpar() {
      this.entradas.clear();
   }
}
