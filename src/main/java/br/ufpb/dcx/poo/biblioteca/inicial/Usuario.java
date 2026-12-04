package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import java.util.*;

/** Usuário identificado por matrícula, sem listas paralelas. */
public final class Usuario {
    private final String matricula, nome;
    private boolean ativo = true;
    public Usuario(String matricula, String nome) {
        Validacao.texto(matricula, "Matrícula");
        Validacao.texto(nome, "Nome");
        this.matricula = matricula; this.nome = nome;
    }
    public String getMatricula() { return matricula; }
    public String getNome() { return nome; }
    public boolean isAtivo() { return ativo; }
    private final List<Emprestimo> emprestimos = new ArrayList<>();
    void registrarEmprestimo(Emprestimo emprestimo) { emprestimos.add(emprestimo); }
    int emprestimosAtivos() {
        int total = 0;
        for (Emprestimo emprestimo : emprestimos) if (emprestimo.estaAtivo()) total++;
        return total;
    }
    void desativar() throws OperacaoNaoPermitidaException {
        if (emprestimosAtivos() > 0) throw new OperacaoNaoPermitidaException("Usuário possui empréstimos ativos.");
        ativo = false;
    }
    void reativar() { ativo = true; }
    public UsuarioView paraView() { return new UsuarioView(matricula, nome, ativo, emprestimosAtivos()); }
}
