package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CaracterizacaoEntrega2Test {
    private Biblioteca biblioteca;

    @BeforeEach
    void preparar() throws BibliotecaException {
        biblioteca = Fabrica.novaBiblioteca();
        biblioteca.acervo().cadastrarItem("J1", "zebra", "A", "Jogo", 2020);
        biblioteca.acervo().cadastrarItem("J2", "Abacate", "B", "jogo", 2021);
        biblioteca.acervo().adicionarExemplar("J1", "T2");
        biblioteca.acervo().adicionarExemplar("J1", "T1");
        biblioteca.usuarios().cadastrarUsuario("U1", "Ana");
    }

    @Test
    void buscaPorTituloPreservaOrdenacaoEIgnoraMaiusculas() {
        assertEquals(List.of("J2", "J1"), biblioteca.acervo().buscarPorTitulo("A")
                .stream().map(ItemView::codigo).toList());
    }

    @Test
    void itemConheceSeusExemplaresEOrdenaVisoes() throws BibliotecaException {
        assertEquals(List.of("T1", "T2"), biblioteca.acervo().listarExemplares("J1")
                .stream().map(ExemplarView::tombo).toList());
        ItemView item = biblioteca.acervo().buscarItem("J1");
        assertEquals(2, item.totalDeExemplares());
        assertEquals(2, item.exemplaresDisponiveis());
        assertTrue(biblioteca.acervo().listarExemplares("J2").isEmpty());
    }

    @Test
    void usuarioRecemCadastradoContinuaAtivoESemEmprestimos() throws BibliotecaException {
        UsuarioView usuario = biblioteca.usuarios().buscarUsuario("U1");
        assertTrue(usuario.ativo());
        assertEquals(0, usuario.emprestimosAtivos());
    }
}
