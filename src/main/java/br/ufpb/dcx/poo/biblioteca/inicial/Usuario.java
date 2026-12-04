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
    public UsuarioView paraView() { return new UsuarioView(matricula, nome, ativo, 0); }
}
