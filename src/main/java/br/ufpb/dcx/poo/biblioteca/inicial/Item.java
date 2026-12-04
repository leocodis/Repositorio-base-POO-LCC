package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import java.util.*;

/** Item com identidade imutável e controle dos próprios exemplares. */
public final class Item {
    private final String codigo, titulo, autoria, categoria;
    private final int ano;
    private final List<Exemplar> exemplares = new ArrayList<>();
    private final FilaDeReservas reservas = new FilaDeReservas();
    FilaDeReservas reservas() { return reservas; }

    public Item(String codigo, String titulo, String autoria, String categoria, int ano) {
        Validacao.texto(codigo, "Código");
        Validacao.texto(titulo, "Título");
        Validacao.texto(autoria, "Autoria");
        Validacao.texto(categoria, "Categoria");
        if (ano <= 0) throw new DadosInvalidosException("Ano inválido.");
        this.codigo = codigo; this.titulo = titulo; this.autoria = autoria;
        this.categoria = categoria; this.ano = ano;
    }
    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public String getAutoria() { return autoria; }
    public String getCategoria() { return categoria; }
    public int getAno() { return ano; }
    public List<Exemplar> getExemplares() { return List.copyOf(exemplares); }
    void adicionarExemplar(Exemplar exemplar) {
        if (exemplar == null || exemplar.getItem() != this)
            throw new DadosInvalidosException("Exemplar não pertence ao item.");
        exemplares.add(exemplar);
    }
    public int exemplaresDisponiveis() {
        int total = 0;
        for (Exemplar e : exemplares)
            if (e.getStatus() == StatusExemplar.DISPONIVEL) total++;
        return total;
    }
    boolean tituloContem(String trecho) {
        return titulo.toLowerCase(Locale.ROOT).contains(trecho.toLowerCase(Locale.ROOT));
    }
    List<ExemplarView> listarVisoesDeExemplares() {
        List<ExemplarView> resultado = new ArrayList<>();
        for (Exemplar exemplar : exemplares) resultado.add(exemplar.paraView());
        resultado.sort(Comparator.comparing(ExemplarView::tombo));
        return resultado;
    }
    public ItemView paraView() {
        return new ItemView(codigo, titulo, autoria, categoria, ano,
                exemplares.size(), exemplaresDisponiveis());
    }
}
