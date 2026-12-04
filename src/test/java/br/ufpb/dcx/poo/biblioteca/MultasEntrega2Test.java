package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import br.ufpb.dcx.poo.biblioteca.extensao.CalculadoraDeMultas;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class MultasEntrega2Test {
    private Biblioteca b;
    private final CalculadoraDeMultas multas = new CalculadoraDeMultas();
    private static final LocalDate DATA = LocalDate.of(2026, 11, 1);
    @BeforeEach void preparar() throws BibliotecaException {
        b = Fabrica.novaBiblioteca();
        b.acervo().cadastrarItem("J1", "Zelda", "Nintendo", "Jogo", 2017);
        b.acervo().adicionarExemplar("J1", "T1");
        b.usuarios().cadastrarUsuario("U1", "Ana");
        b.emprestimos().emprestar("T1", "U1", DATA);
    }
    private EmprestimoView emprestimo() throws BibliotecaException {
        return b.emprestimos().listarEmprestimosDoUsuario("U1").get(0);
    }
    @Test void semMultaAntesOuNoVencimento() throws BibliotecaException {
        assertEquals(new BigDecimal("0.00"), multas.calcular(emprestimo(), DATA.plusDays(13)));
        assertEquals(new BigDecimal("0.00"), multas.calcular(emprestimo(), DATA.plusDays(14)));
    }
    @Test void multaPorDiasDeAtrasoSemAlterarEstado() throws BibliotecaException {
        EmprestimoView antes = emprestimo();
        assertEquals(new BigDecimal("1.00"), multas.calcular(antes, DATA.plusDays(15)));
        assertEquals(new BigDecimal("5.00"), multas.calcular(antes, DATA.plusDays(19)));
        assertEquals(antes, emprestimo());
    }
    @Test void devolucaoInterrompeContagem() throws BibliotecaException {
        b.emprestimos().devolver("T1", DATA.plusDays(17));
        assertEquals(new BigDecimal("3.00"), multas.calcular(emprestimo(), DATA.plusDays(30)));
        assertEquals(new BigDecimal("1.00"), multas.calcular(emprestimo(), DATA.plusDays(15)));
    }
    @Test void devolucaoAntecipadaNaoGeraMulta() throws BibliotecaException {
        b.emprestimos().devolver("T1", DATA.plusDays(3));
        assertEquals(new BigDecimal("0.00"), multas.calcular(emprestimo(), DATA.plusDays(30)));
    }
    @Test void rejeitaDadosInvalidos() throws BibliotecaException {
        EmprestimoView e = emprestimo();
        assertThrows(DadosInvalidosException.class, () -> multas.calcular(null, DATA));
        assertThrows(DadosInvalidosException.class, () -> multas.calcular(e, null));
        assertThrows(DadosInvalidosException.class, () -> multas.calcular(e, DATA.minusDays(1)));
    }
}
