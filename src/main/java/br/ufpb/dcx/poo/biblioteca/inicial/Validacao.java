package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import java.util.*;

final class Validacao {
    private Validacao() { }
    static void data(java.time.LocalDate data) {
        if (data == null) throw new DadosInvalidosException("Data obrigatória.");
    }
    static void texto(String valor, String campo) {
        if (valor == null || valor.isBlank())
            throw new DadosInvalidosException(campo + " é obrigatório.");
    }
}
