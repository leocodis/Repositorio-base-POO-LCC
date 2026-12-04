package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RelatoriosEntrega3Test {
    private static final LocalDate DATA = LocalDate.of(2026, 11, 2);
    private Biblioteca b;

    @BeforeEach void preparar() throws Exception {
        b = Fabrica.novaBiblioteca();
        b.acervo().cadastrarItem("J1", "Zelda", "Nintendo", "Jogo", 2017);
        b.acervo().cadastrarItem("J2", "animal crossing", "Nintendo", "jogo", 2020);
        b.acervo().cadastrarItem("J3", "Portal", "Valve", "Puzzle", 2007);
        b.acervo().adicionarExemplar("J1", "T1");
        b.acervo().adicionarExemplar("J1", "T2");
        b.acervo().adicionarExemplar("J2", "T3");
        b.acervo().adicionarExemplar("J3", "T4");
        b.usuarios().cadastrarUsuario("U2", "Bruno");
        b.usuarios().cadastrarUsuario("U1", "Ana");
        b.usuarios().cadastrarUsuario("U3", "Carla");
    }

    @Test void bibliotecaVaziaTemRelatoriosVazios() {
        RelatorioService r = Fabrica.novaBiblioteca().relatorios();
        assertAll(() -> assertEquals(Map.of(), r.emprestimosPorCategoria()),
                () -> assertEquals(0.0, r.taxaDeOcupacaoDoAcervo(), 1e-9),
                () -> assertTrue(r.itensMaisEmprestados(3).isEmpty()),
                () -> assertTrue(r.usuariosComAtraso(DATA).isEmpty()));
    }

    @Test void categoriasUnificamCaixaEIncluemHistorico() throws Exception {
        b.emprestimos().emprestar("T1", "U1", DATA);
        b.emprestimos().devolver("T1", DATA.plusDays(1));
        b.emprestimos().emprestar("T3", "U2", DATA);
        assertEquals(Map.of("jogo", 2L), b.relatorios().emprestimosPorCategoria());
        b.emprestimos().emprestar("T4", "U3", DATA);
        assertEquals(Map.of("jogo", 2L, "puzzle", 1L), b.relatorios().emprestimosPorCategoria());
    }

    @Test void categoriaSemHistoricoNaoAparece() {
        assertEquals(Map.of(), b.relatorios().emprestimosPorCategoria());
    }

    @Test void ocupacaoExcluiBaixadoMasIncluiReservado() throws Exception {
        b.emprestimos().emprestar("T3", "U1", DATA);
        b.emprestimos().reservar("J2", "U2", DATA);
        b.emprestimos().devolver("T3", DATA.plusDays(1));
        b.acervo().baixarExemplar("T4");
        b.emprestimos().emprestar("T1", "U1", DATA);
        assertEquals(1.0 / 3.0, b.relatorios().taxaDeOcupacaoDoAcervo(), 1e-9);
    }

    @Test void todosBaixadosNaoCausamDivisaoPorZero() throws Exception {
        for (String tombo : List.of("T1", "T2", "T3", "T4")) {
            b.acervo().baixarExemplar(tombo);
        }
        assertEquals(0.0, b.relatorios().taxaDeOcupacaoDoAcervo(), 1e-9);
    }

    @Test void ocupacaoTotalValeUm() throws Exception {
        b.emprestimos().emprestar("T1", "U1", DATA);
        b.emprestimos().emprestar("T2", "U1", DATA);
        b.emprestimos().emprestar("T3", "U2", DATA);
        b.emprestimos().emprestar("T4", "U2", DATA);
        assertEquals(1.0, b.relatorios().taxaDeOcupacaoDoAcervo(), 1e-9);
    }

    @ParameterizedTest(name = "Limite {0} invalido no ranking")
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void rankingRejeitaLimitesInvalidos(int n) {
        assertThrows(DadosInvalidosException.class, () -> b.relatorios().itensMaisEmprestados(n));
    }

    @ParameterizedTest(name = "Ranking com limite {0} retorna {1} itens")
    @CsvSource({"1,1", "2,2", "10,2"})
    void rankingDesempataPorTituloSemDistinguirCaixa(int n, int quantidade) throws Exception {
        b.emprestimos().emprestar("T1", "U1", DATA);
        b.emprestimos().devolver("T1", DATA.plusDays(1));
        b.emprestimos().emprestar("T3", "U2", DATA);
        List<ItemView> itens = b.relatorios().itensMaisEmprestados(n);
        assertEquals(List.of("J2", "J1").subList(0, quantidade),
                itens.stream().map(ItemView::codigo).toList());
        assertEquals(b.acervo().buscarItem("J2"), itens.get(0));
    }

    @Test void rankingPriorizaQuantidadeAntesDoTitulo() throws Exception {
        b.emprestimos().emprestar("T1", "U1", DATA);
        b.emprestimos().devolver("T1", DATA.plusDays(1));
        b.emprestimos().emprestar("T1", "U2", DATA.plusDays(2));
        b.emprestimos().emprestar("T3", "U3", DATA);
        assertEquals(List.of("J1", "J2"), b.relatorios().itensMaisEmprestados(10)
                .stream().map(ItemView::codigo).toList());
    }

    @ParameterizedTest(name = "Consulta no dia {0} apos emprestimo: {1} usuarios em atraso")
    @CsvSource({"13,0", "14,0", "15,1"})
    void atrasoComecaAposVencimento(int dias, int quantidade) throws Exception {
        b.emprestimos().emprestar("T1", "U1", DATA);
        assertEquals(quantidade, b.relatorios().usuariosComAtraso(DATA.plusDays(dias)).size());
    }

    @Test void atrasadosSemDuplicatasOrdenadosEComVisoesAtuais() throws Exception {
        b.emprestimos().emprestar("T3", "U2", DATA);
        b.emprestimos().emprestar("T1", "U1", DATA);
        b.emprestimos().emprestar("T2", "U1", DATA);
        b.emprestimos().emprestar("T4", "U3", DATA);
        b.emprestimos().devolver("T4", DATA.plusDays(15));
        assertEquals(List.of(b.usuarios().buscarUsuario("U1"), b.usuarios().buscarUsuario("U2")),
                b.relatorios().usuariosComAtraso(DATA.plusDays(16)));
    }

    @Test void atrasoRejeitaDataNula() {
        assertThrows(DadosInvalidosException.class, () -> b.relatorios().usuariosComAtraso(null));
    }

    @Test void consultasNaoAlteramEstado() throws Exception {
        b.emprestimos().emprestar("T1", "U1", DATA);
        var itens = b.acervo().listarItens();
        var exemplares = b.acervo().listarExemplares("J1");
        var usuarios = b.usuarios().listarUsuarios();
        var historico = b.emprestimos().listarEmprestimosDoUsuario("U1");
        b.relatorios().emprestimosPorCategoria();
        b.relatorios().taxaDeOcupacaoDoAcervo();
        b.relatorios().itensMaisEmprestados(3);
        b.relatorios().usuariosComAtraso(DATA.plusDays(15));
        assertEquals(itens, b.acervo().listarItens());
        assertEquals(exemplares, b.acervo().listarExemplares("J1"));
        assertEquals(usuarios, b.usuarios().listarUsuarios());
        assertEquals(historico, b.emprestimos().listarEmprestimosDoUsuario("U1"));
    }

    @Test void relatoriosConsultamEstadoCarregado(@TempDir Path pasta) throws Exception {
        String anterior = System.getProperty("biblioteca.dados");
        try {
            System.setProperty("biblioteca.dados", pasta.toString());
            b.emprestimos().emprestar("T1", "U1", DATA);
            b.salvar();
            Biblioteca nova = Fabrica.novaBiblioteca();
            nova.carregar();
            RelatorioService r = nova.relatorios();
            assertEquals(Map.of("jogo", 1L), r.emprestimosPorCategoria());
            assertEquals(0.25, r.taxaDeOcupacaoDoAcervo(), 1e-9);
            assertEquals(List.of(nova.acervo().buscarItem("J1")), r.itensMaisEmprestados(2));
            assertEquals(List.of(nova.usuarios().buscarUsuario("U1")), r.usuariosComAtraso(DATA.plusDays(15)));
        } finally {
            if (anterior == null) System.clearProperty("biblioteca.dados");
            else System.setProperty("biblioteca.dados", anterior);
        }
    }
}
