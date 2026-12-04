package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import java.util.*;

/** Cópia física de um item, identificada por um tombo imutável. */
public final class Exemplar {
    private final String tombo;
    private final Item item;
    private StatusExemplar status = StatusExemplar.DISPONIVEL;
    private Reserva reserva;

    public Exemplar(String tombo, Item item) {
        Validacao.texto(tombo, "Tombo");
        if (item == null) throw new DadosInvalidosException("Item obrigatório.");
        this.tombo = tombo; this.item = item;
    }
    public String getTombo() { return tombo; }
    public Item getItem() { return item; }
    public StatusExemplar getStatus() { return status; }
    boolean podeSerEmprestadoPara(Usuario usuario) {
        return status == StatusExemplar.DISPONIVEL ||
                (status == StatusExemplar.RESERVADO && reserva != null && reserva.usuario() == usuario);
    }
    void marcarEmprestado() {
        if (reserva != null) reserva.atender();
        reserva = null;
        status = StatusExemplar.EMPRESTADO;
    }
    void liberar() { reserva = null; status = StatusExemplar.DISPONIVEL; }
    void reservarPara(Reserva destino) {
        reserva = destino;
        destino.separar(this);
        status = StatusExemplar.RESERVADO;
    }
    void baixar() throws OperacaoNaoPermitidaException {
        if (status == StatusExemplar.EMPRESTADO || status == StatusExemplar.INDISPONIVEL)
            throw new OperacaoNaoPermitidaException("Exemplar não pode ser baixado.");
        if (reserva != null) reserva.voltarAEsperar();
        reserva = null;
        status = StatusExemplar.INDISPONIVEL;
    }
    public ExemplarView paraView() { return new ExemplarView(tombo, item.getCodigo(), status); }
}
