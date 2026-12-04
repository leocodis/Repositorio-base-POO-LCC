package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.ReservaView;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import java.time.LocalDate;

/** Reserva com identidade própria e vínculo opcional com exemplar separado. */
public final class Reserva {
    enum Situacao { ATIVA, ATENDIDA, CANCELADA }
    private final String id;
    private final Item item;
    private final Usuario usuario;
    private final LocalDate data;
    private Situacao situacao = Situacao.ATIVA;
    private Exemplar separado;

    Reserva(String id, Item item, Usuario usuario, LocalDate data) {
        Validacao.texto(id, "Id");
        Validacao.data(data);
        if (item == null || usuario == null) throw new DadosInvalidosException("Vínculos obrigatórios.");
        this.id = id; this.item = item; this.usuario = usuario; this.data = data;
    }
    String id() { return id; }
    Item item() { return item; }
    Usuario usuario() { return usuario; }
    LocalDate data() { return data; }
    Situacao situacao() { return situacao; }
    Exemplar separado() { return separado; }
    boolean ativa() { return situacao == Situacao.ATIVA; }
    boolean aguardando() { return ativa() && separado == null; }
    void separar(Exemplar exemplar) { separado = exemplar; }
    void voltarAEsperar() { separado = null; }
    void atender() { situacao = Situacao.ATENDIDA; separado = null; }
    void cancelar() { situacao = Situacao.CANCELADA; separado = null; }
    ReservaView paraView(int posicao) {
        return new ReservaView(id, item.getCodigo(), usuario.getMatricula(), data, posicao);
    }
}
