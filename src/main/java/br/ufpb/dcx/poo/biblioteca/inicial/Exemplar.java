package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import java.util.*;

/** Cópia física de um item, identificada por um tombo imutável. */
public final class Exemplar {
    private final String tombo;
    private final Item item;
    private StatusExemplar status = StatusExemplar.DISPONIVEL;

    public Exemplar(String tombo, Item item) {
        Validacao.texto(tombo, "Tombo");
        if (item == null) throw new DadosInvalidosException("Item obrigatório.");
        this.tombo = tombo; this.item = item;
    }
    public String getTombo() { return tombo; }
    public Item getItem() { return item; }
    public StatusExemplar getStatus() { return status; }
    boolean podeSerEmprestadoPara(Usuario usuario) { return status == StatusExemplar.DISPONIVEL; }
    void marcarEmprestado() { status = StatusExemplar.EMPRESTADO; }
    void liberar() { status = StatusExemplar.DISPONIVEL; }
    public ExemplarView paraView() { return new ExemplarView(tombo, item.getCodigo(), status); }
}
