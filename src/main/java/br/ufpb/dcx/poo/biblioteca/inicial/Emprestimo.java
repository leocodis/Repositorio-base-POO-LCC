package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import java.time.LocalDate;
import java.util.*;

/** Entidade responsável pelas datas e pelo ciclo de vida do empréstimo. */
public final class Emprestimo {
    private final String id;
    private final Exemplar exemplar;
    private final Usuario usuario;
    private final LocalDate data, prevista;
    private LocalDate devolucao;

    Emprestimo(String id, Exemplar exemplar, Usuario usuario, LocalDate data) {
        Validacao.texto(id, "Id");
        Validacao.data(data);
        if (exemplar == null || usuario == null) throw new DadosInvalidosException("Vínculos obrigatórios.");
        this.id = id;
        this.exemplar = exemplar;
        this.usuario = usuario;
        this.data = data;
        this.prevista = data.plusDays(EmprestimoService.PRAZO_EM_DIAS);
    }
    String id() { return id; }
    Exemplar exemplar() { return exemplar; }
    Usuario usuario() { return usuario; }
    LocalDate data() { return data; }
    LocalDate prevista() { return prevista; }
    LocalDate devolucao() { return devolucao; }
    boolean estaAtivo() { return devolucao == null; }
    boolean estaAtrasadoEm(LocalDate referencia) {
        return estaAtivo() && referencia.isAfter(prevista);
    }
    void registrarDevolucao(LocalDate referencia) throws OperacaoNaoPermitidaException {
        Validacao.data(referencia);
        if (!estaAtivo()) throw new OperacaoNaoPermitidaException("Empréstimo já devolvido.");
        if (referencia.isBefore(data)) throw new DadosInvalidosException("Devolução anterior ao empréstimo.");
        devolucao = referencia;
    }
    EmprestimoView paraView(boolean atrasado) {
        StatusEmprestimo status = atrasado ? StatusEmprestimo.ATRASADO :
                (estaAtivo() ? StatusEmprestimo.ATIVO : StatusEmprestimo.DEVOLVIDO);
        return new EmprestimoView(id, exemplar.getTombo(), usuario.getMatricula(), data, prevista, devolucao, status);
    }
}
