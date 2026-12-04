package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import org.junit.jupiter.api.*;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class EmprestimosEntrega2Test {
    private Biblioteca b;
    private static final LocalDate DATA = LocalDate.of(2026, 11, 2);
    @BeforeEach void preparar() throws BibliotecaException {
        b = Fabrica.novaBiblioteca();
        b.acervo().cadastrarItem("J1", "Zelda", "Nintendo", "Jogo", 2017);
        for (int i = 1; i <= 4; i++) b.acervo().adicionarExemplar("J1", "T" + i);
        b.usuarios().cadastrarUsuario("U1", "Ana");
        b.usuarios().cadastrarUsuario("U2", "Bruno");
    }
    @Test void emprestimoEDevolucaoAtualizamVisoes() throws BibliotecaException {
        String id = b.emprestimos().emprestar("T1", "U1", DATA);
        assertFalse(id.isBlank());
        EmprestimoView e = b.emprestimos().listarEmprestimosDoUsuario("U1").get(0);
        assertEquals(id, e.id());
        assertEquals(DATA, e.dataDoEmprestimo());
        assertEquals(DATA.plusDays(14), e.dataPrevistaDeDevolucao());
        assertNull(e.dataDaDevolucao());
        assertEquals(StatusEmprestimo.ATIVO, e.status());
        assertEquals(1, b.usuarios().buscarUsuario("U1").emprestimosAtivos());
        assertEquals(3, b.acervo().buscarItem("J1").exemplaresDisponiveis());
        assertEquals(StatusExemplar.EMPRESTADO, b.acervo().listarExemplares("J1").get(0).status());
        b.emprestimos().devolver("T1", DATA.plusDays(2));
        e = b.emprestimos().listarEmprestimosDoUsuario("U1").get(0);
        assertEquals(StatusEmprestimo.DEVOLVIDO, e.status());
        assertEquals(DATA.plusDays(2), e.dataDaDevolucao());
        assertEquals(0, b.usuarios().buscarUsuario("U1").emprestimosAtivos());
        assertEquals(4, b.acervo().buscarItem("J1").exemplaresDisponiveis());
    }
    @Test void limiteRecusaQuartoSemResiduos() throws BibliotecaException {
        for (int i = 1; i <= 3; i++) b.emprestimos().emprestar("T" + i, "U1", DATA);
        assertThrows(LimiteDeEmprestimosExcedidoException.class, () -> b.emprestimos().emprestar("T4", "U1", DATA));
        assertEquals(3, b.usuarios().buscarUsuario("U1").emprestimosAtivos());
        assertEquals(1, b.acervo().buscarItem("J1").exemplaresDisponiveis());
    }
    @Test void prazoAtrasoEHistorico() throws BibliotecaException {
        String primeiro = b.emprestimos().emprestar("T1", "U1", DATA);
        String segundo = b.emprestimos().emprestar("T2", "U1", DATA);
        assertNotEquals(primeiro, segundo);
        assertEquals(segundo, b.emprestimos().listarEmprestimosDoUsuario("U1").get(0).id());
        assertTrue(b.emprestimos().listarAtrasados(DATA.plusDays(14)).isEmpty());
        assertEquals(2, b.emprestimos().listarAtrasados(DATA.plusDays(15)).size());
        assertEquals(StatusEmprestimo.ATRASADO, b.emprestimos().listarAtrasados(DATA.plusDays(15)).get(0).status());
        assertEquals(StatusEmprestimo.ATIVO, b.emprestimos().listarEmprestimosDoUsuario("U1").get(0).status());
        b.emprestimos().devolver("T1", DATA.plusDays(15));
        assertEquals(1, b.emprestimos().listarAtrasados(DATA.plusDays(16)).size());
    }
    @Test void emprestarValidaAntesDeAlterar() throws BibliotecaException {
        assertThrows(DadosInvalidosException.class, () -> b.emprestimos().emprestar("X", " ", DATA));
        assertThrows(DadosInvalidosException.class, () -> b.emprestimos().emprestar("T1", "U1", null));
        assertThrows(RecursoNaoEncontradoException.class, () -> b.emprestimos().emprestar("X", "U1", DATA));
        assertThrows(RecursoNaoEncontradoException.class, () -> b.emprestimos().emprestar("T1", "X", DATA));
        b.emprestimos().emprestar("T1", "U1", DATA);
        b.usuarios().desativarUsuario("U2");
        assertThrows(UsuarioInativoException.class, () -> b.emprestimos().emprestar("T1", "U2", DATA));
        b.usuarios().reativarUsuario("U2");
        assertThrows(ExemplarIndisponivelException.class, () -> b.emprestimos().emprestar("T1", "U2", DATA));
        assertEquals(0, b.usuarios().buscarUsuario("U2").emprestimosAtivos());
    }
    @Test void devolucaoInvalidaNaoAlteraEstado() throws BibliotecaException {
        assertThrows(DadosInvalidosException.class, () -> b.emprestimos().devolver("T1", null));
        assertThrows(RecursoNaoEncontradoException.class, () -> b.emprestimos().devolver("X", DATA));
        assertThrows(OperacaoNaoPermitidaException.class, () -> b.emprestimos().devolver("T1", DATA));
        b.emprestimos().emprestar("T1", "U1", DATA);
        assertThrows(DadosInvalidosException.class, () -> b.emprestimos().devolver("T1", DATA.minusDays(1)));
        assertEquals(1, b.usuarios().buscarUsuario("U1").emprestimosAtivos());
    }
    @Test void situacaoDoUsuarioEIdempotente() throws BibliotecaException {
        assertThrows(DadosInvalidosException.class, () -> b.usuarios().desativarUsuario(" "));
        assertThrows(RecursoNaoEncontradoException.class, () -> b.usuarios().desativarUsuario("X"));
        assertThrows(DadosInvalidosException.class, () -> b.usuarios().reativarUsuario(null));
        assertThrows(RecursoNaoEncontradoException.class, () -> b.usuarios().reativarUsuario("X"));
        b.usuarios().desativarUsuario("U1"); b.usuarios().desativarUsuario("U1");
        assertFalse(b.usuarios().buscarUsuario("U1").ativo());
        b.usuarios().reativarUsuario("U1"); b.usuarios().reativarUsuario("U1");
        assertTrue(b.usuarios().buscarUsuario("U1").ativo());
        b.emprestimos().emprestar("T1", "U1", DATA);
        assertThrows(OperacaoNaoPermitidaException.class, () -> b.usuarios().desativarUsuario("U1"));
        assertTrue(b.usuarios().buscarUsuario("U1").ativo());
    }
    @Test void consultasValidamEntradasEOrdenamCategoria() throws BibliotecaException {
        b.acervo().cadastrarItem("J2", "animal crossing", "Nintendo", "jogo", 2020);
        assertEquals(List.of("J2", "J1"), b.acervo().buscarPorCategoria("JOGO").stream().map(ItemView::codigo).toList());
        assertTrue(b.acervo().buscarPorCategoria("Outra").isEmpty());
        assertThrows(DadosInvalidosException.class, () -> b.acervo().buscarPorCategoria(" "));
        assertThrows(DadosInvalidosException.class, () -> b.emprestimos().listarEmprestimosDoUsuario(null));
        assertThrows(RecursoNaoEncontradoException.class, () -> b.emprestimos().listarEmprestimosDoUsuario("X"));
        assertThrows(DadosInvalidosException.class, () -> b.emprestimos().listarAtrasados(null));
    }
}
