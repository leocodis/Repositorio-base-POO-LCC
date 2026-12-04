package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class PersistenciaEntrega2Test {
    @TempDir Path pasta;
    private String anterior;
    private Biblioteca b;
    private final LocalDate data = LocalDate.of(2026, 11, 2);
    @BeforeEach void preparar() throws BibliotecaException {
        anterior = System.getProperty("biblioteca.dados");
        System.setProperty("biblioteca.dados", pasta.toString());
        b = Fabrica.novaBiblioteca();
        b.acervo().cadastrarItem("J1", "Zelda", "Nintendo", "Jogo", 2017);
        b.acervo().adicionarExemplar("J1", "T1");
        b.usuarios().cadastrarUsuario("U1", "Ana");
        b.usuarios().cadastrarUsuario("U2", "Bruno");
        b.usuarios().cadastrarUsuario("U3", "Carla");
    }
    @AfterEach void limpar() {
        if (anterior == null) System.clearProperty("biblioteca.dados");
        else System.setProperty("biblioteca.dados", anterior);
    }
    @Test void preservaHistoricoFilaEExemplares() throws BibliotecaException {
        b.emprestimos().emprestar("T1", "U1", data);
        String r1 = b.emprestimos().reservar("J1", "U2", data);
        String r2 = b.emprestimos().reservar("J1", "U3", data.minusDays(1));
        b.emprestimos().devolver("T1", data.plusDays(1));
        b.acervo().adicionarExemplar("J1", "T2");
        b.acervo().adicionarExemplar("J1", "T3");
        b.acervo().baixarExemplar("T3");
        b.emprestimos().emprestar("T2", "U1", data);
        b.salvar();
        Biblioteca nova = Fabrica.novaBiblioteca();
        assertTrue(nova.acervo().listarItens().isEmpty());
        nova.carregar();
        assertEquals(b.acervo().listarItens(), nova.acervo().listarItens());
        assertEquals(b.acervo().listarExemplares("J1"), nova.acervo().listarExemplares("J1"));
        assertEquals(b.usuarios().listarUsuarios(), nova.usuarios().listarUsuarios());
        assertEquals(b.emprestimos().listarEmprestimosDoUsuario("U1"), nova.emprestimos().listarEmprestimosDoUsuario("U1"));
        assertEquals(b.emprestimos().listarReservas("J1"), nova.emprestimos().listarReservas("J1"));
        nova.emprestimos().cancelarReserva(r1);
        assertEquals(r2, nova.emprestimos().listarReservas("J1").get(0).id());
        nova.emprestimos().emprestar("T1", "U3", data.plusDays(2));
        assertEquals(1, nova.usuarios().buscarUsuario("U3").emprestimosAtivos());
    }
    @Test void preservaUsuarioInativo() throws BibliotecaException {
        b.usuarios().desativarUsuario("U1"); b.salvar();
        Biblioteca nova = Fabrica.novaBiblioteca(); nova.carregar();
        assertFalse(nova.usuarios().buscarUsuario("U1").ativo());
    }
    @Test void arquivoAusenteCarregaEstadoVazio() throws BibliotecaException {
        b.carregar();
        assertTrue(b.acervo().listarItens().isEmpty());
        assertTrue(b.usuarios().listarUsuarios().isEmpty());
    }
    @Test void arquivoCorrompidoNaoAlteraEstado() throws Exception {
        b.salvar();
        Path arquivo = pasta.resolve("biblioteca.dat");
        byte[] bytes = Files.readAllBytes(arquivo);
        Files.write(arquivo, java.util.Arrays.copyOf(bytes, bytes.length - 2));
        assertThrows(PersistenciaException.class, b::carregar);
        assertEquals(1, b.acervo().listarItens().size());
        assertEquals(3, b.usuarios().listarUsuarios().size());
    }
    @Test void criaDiretorioEPreservaArquivoDeExemplo() throws Exception {
        Path sub = pasta.resolve("sub");
        System.setProperty("biblioteca.dados", sub.toString());
        b.salvar();
        assertTrue(Files.isRegularFile(sub.resolve("biblioteca.dat")));
        Path exemplo = sub.resolve("itens-exemplo.csv");
        Files.writeString(exemplo, "exemplo"); b.salvar();
        assertEquals("exemplo", Files.readString(exemplo));
    }
    @Test void falhaDeEscritaTemCausa() throws Exception {
        Path arquivo = pasta.resolve("bloqueio"); Files.writeString(arquivo, "x");
        System.setProperty("biblioteca.dados", arquivo.toString());
        assertNotNull(assertThrows(PersistenciaException.class, b::salvar).getCause());
    }
}
