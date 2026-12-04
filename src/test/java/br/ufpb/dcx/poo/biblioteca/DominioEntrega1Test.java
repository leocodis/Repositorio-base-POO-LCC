package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DominioEntrega1Test {
    private Biblioteca biblioteca;

    @BeforeEach
    void preparar() { biblioteca = Fabrica.novaBiblioteca(); }

    @Test
    void tituloInvalidoNaoDeixaResiduo() {
        for (String titulo : new String[]{null, "", "   "}) {
            assertThrows(DadosInvalidosException.class, () -> biblioteca.acervo()
                    .cadastrarItem("J1", titulo, "Mojang", "jogo", 2011));
            assertTrue(biblioteca.acervo().listarItens().isEmpty());
        }
    }

    @Test
    void tomboDuplicadoNaoAlteraOutroItem() throws BibliotecaException {
        biblioteca.acervo().cadastrarItem("J1", "Minecraft", "Mojang", "jogo", 2011);
        biblioteca.acervo().cadastrarItem("J2", "Portal", "Valve", "jogo", 2007);
        biblioteca.acervo().adicionarExemplar("J1", "T1");
        assertThrows(RecursoDuplicadoException.class,
                () -> biblioteca.acervo().adicionarExemplar("J2", "T1"));
        assertEquals(0, biblioteca.acervo().buscarItem("J2").totalDeExemplares());
        assertEquals(1, biblioteca.acervo().buscarItem("J1").exemplaresDisponiveis());
    }

    @Test
    void modificarListaRetornadaNaoAlteraAcervo() throws BibliotecaException {
        biblioteca.acervo().cadastrarItem("J1", "Minecraft", "Mojang", "jogo", 2011);
        biblioteca.acervo().adicionarExemplar("J1", "T1");
        biblioteca.acervo().listarItens().clear();
        biblioteca.acervo().listarExemplares("J1").clear();
        assertEquals(1, biblioteca.acervo().listarItens().size());
        assertEquals(1, biblioteca.acervo().listarExemplares("J1").size());
    }

    @Test
    void usuariosComMesmoNomeTemIdentidadesDistintas() throws BibliotecaException {
        biblioteca.usuarios().cadastrarUsuario("001", "Ana");
        biblioteca.usuarios().cadastrarUsuario("002", "Ana");
        assertEquals(2, biblioteca.usuarios().listarUsuarios().size());
        assertTrue(biblioteca.usuarios().buscarUsuario("001").ativo());
        assertEquals(0, biblioteca.usuarios().buscarUsuario("002").emprestimosAtivos());
        assertThrows(RecursoDuplicadoException.class,
                () -> biblioteca.usuarios().cadastrarUsuario("001", "Bruno"));
        assertEquals("Ana", biblioteca.usuarios().buscarUsuario("001").nome());
    }

    @Test
    void fabricaIsolaUsuariosEAcervo() throws BibliotecaException {
        biblioteca.usuarios().cadastrarUsuario("001", "Ana");
        biblioteca.acervo().cadastrarItem("J1", "Minecraft", "Mojang", "jogo", 2011);
        Biblioteca outra = Fabrica.novaBiblioteca();
        assertTrue(outra.usuarios().listarUsuarios().isEmpty());
        assertTrue(outra.acervo().listarItens().isEmpty());
    }

    @Test
    void buscaSemResultadoEOrdenacao() throws BibliotecaException {
        biblioteca.acervo().cadastrarItem("J1", "zebra", "A", "jogo", 2011);
        biblioteca.acervo().cadastrarItem("J2", "Abacate", "B", "jogo", 2011);
        List<ItemView> itens = biblioteca.acervo().listarItens();
        assertEquals("Abacate", itens.get(0).titulo());
        assertEquals("zebra", itens.get(1).titulo());
        assertEquals(1, biblioteca.acervo().buscarPorTitulo("ABACATE").size());
        assertTrue(biblioteca.acervo().buscarPorTitulo("inexistente").isEmpty());
        assertThrows(RecursoNaoEncontradoException.class,
                () -> biblioteca.acervo().buscarItem("J3"));
    }
}
