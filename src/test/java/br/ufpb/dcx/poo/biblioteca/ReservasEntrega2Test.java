package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import org.junit.jupiter.api.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class ReservasEntrega2Test {
    private Biblioteca b;
    private static final LocalDate DATA = LocalDate.of(2026, 11, 2);
    @BeforeEach void preparar() throws BibliotecaException {
        b = Fabrica.novaBiblioteca();
        b.acervo().cadastrarItem("J1", "Zelda", "Nintendo", "Jogo", 2017);
        b.acervo().adicionarExemplar("J1", "T1");
        b.usuarios().cadastrarUsuario("U1", "Ana");
        b.usuarios().cadastrarUsuario("U2", "Bruno");
        b.usuarios().cadastrarUsuario("U3", "Carla");
    }
    private StatusExemplar status() throws BibliotecaException {
        return b.acervo().listarExemplares("J1").get(0).status();
    }
    @Test void cicloCompletoRespeitaFilaEUsuario() throws BibliotecaException {
        b.emprestimos().emprestar("T1", "U1", DATA);
        String r1 = b.emprestimos().reservar("J1", "U2", DATA);
        String r2 = b.emprestimos().reservar("J1", "U3", DATA.minusDays(1));
        assertNotEquals(r1, r2);
        assertFalse(r1.isBlank());
        assertEquals(2, b.emprestimos().listarReservas("J1").get(1).posicaoNaFila());
        assertEquals(DATA, b.emprestimos().listarReservas("J1").get(0).dataDaReserva());
        b.emprestimos().devolver("T1", DATA);
        assertEquals(StatusExemplar.RESERVADO, status());
        assertThrows(ExemplarIndisponivelException.class, () -> b.emprestimos().emprestar("T1", "U3", DATA));
        assertEquals(2, b.emprestimos().listarReservas("J1").size());
        b.emprestimos().emprestar("T1", "U2", DATA);
        assertEquals(r2, b.emprestimos().listarReservas("J1").get(0).id());
        assertEquals(1, b.emprestimos().listarReservas("J1").get(0).posicaoNaFila());
        assertThrows(RecursoNaoEncontradoException.class, () -> b.emprestimos().cancelarReserva(r1));
        b.emprestimos().devolver("T1", DATA);
        b.emprestimos().cancelarReserva(r2);
        assertEquals(StatusExemplar.DISPONIVEL, status());
        assertTrue(b.emprestimos().listarReservas("J1").isEmpty());
        assertThrows(RecursoNaoEncontradoException.class, () -> b.emprestimos().cancelarReserva(r2));
    }
    @Test void cancelarReservaSeparadaTransfereExemplar() throws BibliotecaException {
        b.emprestimos().emprestar("T1", "U1", DATA);
        String r = b.emprestimos().reservar("J1", "U2", DATA);
        b.emprestimos().reservar("J1", "U3", DATA);
        b.emprestimos().devolver("T1", DATA);
        b.emprestimos().cancelarReserva(r);
        assertEquals(StatusExemplar.RESERVADO, status());
        assertThrows(ExemplarIndisponivelException.class, () -> b.emprestimos().emprestar("T1", "U2", DATA));
        b.emprestimos().emprestar("T1", "U3", DATA);
        assertTrue(b.emprestimos().listarReservas("J1").isEmpty());
    }
    @Test void baixaDeReservadoMantemReservaNaFila() throws BibliotecaException {
        b.emprestimos().emprestar("T1", "U1", DATA);
        String r = b.emprestimos().reservar("J1", "U2", DATA);
        b.emprestimos().devolver("T1", DATA);
        b.acervo().baixarExemplar("T1");
        assertEquals(StatusExemplar.INDISPONIVEL, status());
        assertEquals(1, b.acervo().buscarItem("J1").totalDeExemplares());
        assertEquals(0, b.acervo().buscarItem("J1").exemplaresDisponiveis());
        assertEquals(r, b.emprestimos().listarReservas("J1").get(0).id());
        b.acervo().adicionarExemplar("J1", "T2");
        b.emprestimos().emprestar("T2", "U3", DATA);
        b.emprestimos().devolver("T2", DATA);
        assertEquals(StatusExemplar.RESERVADO, b.acervo().listarExemplares("J1").get(1).status());
        b.emprestimos().emprestar("T2", "U2", DATA);
        assertTrue(b.emprestimos().listarReservas("J1").isEmpty());
    }
    @Test void desativarCancelaReservasETransfereExemplar() throws BibliotecaException {
        b.emprestimos().emprestar("T1", "U1", DATA);
        b.emprestimos().reservar("J1", "U2", DATA);
        b.emprestimos().reservar("J1", "U3", DATA);
        b.emprestimos().devolver("T1", DATA);
        b.usuarios().desativarUsuario("U2");
        assertFalse(b.usuarios().buscarUsuario("U2").ativo());
        assertEquals("U3", b.emprestimos().listarReservas("J1").get(0).matricula());
        b.emprestimos().emprestar("T1", "U3", DATA);
    }
    @Test void reservaRecusaDisponivelDuplicidadeEInativo() throws BibliotecaException {
        assertThrows(OperacaoNaoPermitidaException.class, () -> b.emprestimos().reservar("J1", "U2", DATA));
        b.usuarios().desativarUsuario("U2");
        assertThrows(UsuarioInativoException.class, () -> b.emprestimos().reservar("J1", "U2", DATA));
        b.emprestimos().emprestar("T1", "U1", DATA);
        b.emprestimos().reservar("J1", "U3", DATA);
        assertThrows(OperacaoNaoPermitidaException.class, () -> b.emprestimos().reservar("J1", "U3", DATA));
        assertEquals(1, b.emprestimos().listarReservas("J1").size());
    }
    @Test void entradasInvalidasERecursosAusentes() throws BibliotecaException {
        assertThrows(DadosInvalidosException.class, () -> b.emprestimos().reservar("J1", " ", DATA));
        assertThrows(DadosInvalidosException.class, () -> b.emprestimos().reservar("J1", "U2", null));
        assertThrows(RecursoNaoEncontradoException.class, () -> b.emprestimos().reservar("X", "U2", DATA));
        assertThrows(RecursoNaoEncontradoException.class, () -> b.emprestimos().reservar("J1", "X", DATA));
        assertThrows(DadosInvalidosException.class, () -> b.emprestimos().listarReservas(null));
        assertThrows(RecursoNaoEncontradoException.class, () -> b.emprestimos().listarReservas("X"));
        assertThrows(DadosInvalidosException.class, () -> b.emprestimos().cancelarReserva(" "));
        assertThrows(RecursoNaoEncontradoException.class, () -> b.emprestimos().cancelarReserva("X"));
        assertThrows(DadosInvalidosException.class, () -> b.acervo().baixarExemplar(null));
        assertThrows(RecursoNaoEncontradoException.class, () -> b.acervo().baixarExemplar("X"));
        assertEquals(StatusExemplar.DISPONIVEL, status());
    }
    @Test void baixaRecusaEmprestadoEJaBaixado() throws BibliotecaException {
        b.emprestimos().emprestar("T1", "U1", DATA);
        assertThrows(OperacaoNaoPermitidaException.class, () -> b.acervo().baixarExemplar("T1"));
        assertEquals(StatusExemplar.EMPRESTADO, status());
        b.emprestimos().devolver("T1", DATA);
        b.acervo().baixarExemplar("T1");
        assertThrows(OperacaoNaoPermitidaException.class, () -> b.acervo().baixarExemplar("T1"));
        assertEquals(StatusExemplar.INDISPONIVEL, status());
    }
    @Test void itemSemExemplarAceitaReservaENovoExemplarEntraDisponivel() throws BibliotecaException {
        b.acervo().cadastrarItem("J2", "Mario", "Nintendo", "Jogo", 2017);
        b.emprestimos().reservar("J2", "U2", DATA);
        b.acervo().adicionarExemplar("J2", "T2");
        assertEquals(StatusExemplar.DISPONIVEL, b.acervo().listarExemplares("J2").get(0).status());
        b.emprestimos().emprestar("T2", "U3", DATA);
        assertEquals(1, b.emprestimos().listarReservas("J2").size());
    }
}
