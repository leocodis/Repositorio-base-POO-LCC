package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import org.junit.jupiter.api.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class AuditoriaEntrega2Test {
    private Biblioteca b;
    private static final LocalDate DATA = LocalDate.of(2026, 11, 2);
    @BeforeEach void preparar() throws BibliotecaException {
        b = Fabrica.novaBiblioteca();
        b.acervo().cadastrarItem("J", "Jogo", "Autor", "Tabuleiro", 2020);
        for (int i = 1; i <= 4; i++) {
            b.acervo().adicionarExemplar("J", "T" + i);
            b.usuarios().cadastrarUsuario("U" + i, "Usuario " + i);
        }
    }
    @Test void indisponibilidadeTemPrioridadeSobreLimite() throws BibliotecaException {
        for (int i = 1; i <= 3; i++) b.emprestimos().emprestar("T" + i, "U1", DATA);
        b.acervo().baixarExemplar("T4");
        assertThrows(ExemplarIndisponivelException.class, () -> b.emprestimos().emprestar("T4", "U1", DATA));
        assertEquals(3, b.usuarios().buscarUsuario("U1").emprestimosAtivos());
        assertEquals(StatusExemplar.INDISPONIVEL, b.acervo().listarExemplares("J").get(3).status());
    }
    @Test void atrasoNaoBloqueiaOutroEmprestimo() throws BibliotecaException {
        b.emprestimos().emprestar("T1", "U1", DATA);
        b.emprestimos().emprestar("T2", "U1", DATA.plusDays(15));
        assertEquals(2, b.usuarios().buscarUsuario("U1").emprestimosAtivos());
        assertEquals(1, b.emprestimos().listarAtrasados(DATA.plusDays(15)).size());
    }
    @Test void filaComDoisExemplaresSeparados() throws BibliotecaException {
        b.emprestimos().emprestar("T1", "U1", DATA);
        b.emprestimos().emprestar("T2", "U1", DATA);
        b.acervo().baixarExemplar("T3");
        b.acervo().baixarExemplar("T4");
        String r2 = b.emprestimos().reservar("J", "U2", DATA);
        String r3 = b.emprestimos().reservar("J", "U3", DATA);
        String r4 = b.emprestimos().reservar("J", "U4", DATA);
        b.emprestimos().devolver("T1", DATA);
        b.emprestimos().devolver("T2", DATA);
        b.emprestimos().cancelarReserva(r2);
        assertThrows(RecursoNaoEncontradoException.class, () -> b.emprestimos().cancelarReserva(r2));
        assertEquals(r3, b.emprestimos().listarReservas("J").get(0).id());
        assertEquals(r4, b.emprestimos().listarReservas("J").get(1).id());
        assertThrows(ExemplarIndisponivelException.class, () -> b.emprestimos().emprestar("T1", "U3", DATA));
        b.emprestimos().emprestar("T1", "U4", DATA);
        b.emprestimos().emprestar("T2", "U3", DATA);
        assertThrows(RecursoNaoEncontradoException.class, () -> b.emprestimos().cancelarReserva(r3));
        assertTrue(b.emprestimos().listarReservas("J").isEmpty());
    }
    @Test void cancelarUltimaReservaLiberaExemplar() throws BibliotecaException {
        b.emprestimos().emprestar("T1", "U1", DATA);
        for (int i = 2; i <= 4; i++) b.acervo().baixarExemplar("T" + i);
        String r = b.emprestimos().reservar("J", "U2", DATA);
        b.emprestimos().devolver("T1", DATA);
        b.emprestimos().cancelarReserva(r);
        assertEquals(StatusExemplar.DISPONIVEL, b.acervo().listarExemplares("J").get(0).status());
        assertTrue(b.emprestimos().listarReservas("J").isEmpty());
    }
}
