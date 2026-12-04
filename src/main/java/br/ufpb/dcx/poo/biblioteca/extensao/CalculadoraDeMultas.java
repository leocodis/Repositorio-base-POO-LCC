package br.ufpb.dcx.poo.biblioteca.extensao;

import br.ufpb.dcx.poo.biblioteca.contrato.EmprestimoView;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Extensão autoral de consulta, sem alterar o estado da biblioteca. */
public final class CalculadoraDeMultas {
    private static final BigDecimal VALOR_DIARIO = new BigDecimal("1.00");

    public BigDecimal calcular(EmprestimoView emprestimo, LocalDate referencia) {
        if (emprestimo == null || referencia == null || emprestimo.dataDoEmprestimo() == null
                || emprestimo.dataPrevistaDeDevolucao() == null
                || referencia.isBefore(emprestimo.dataDoEmprestimo())) {
            throw new DadosInvalidosException("Empréstimo ou data de referência inválidos.");
        }
        LocalDate devolucao = emprestimo.dataDaDevolucao();
        LocalDate fim = devolucao != null && devolucao.isBefore(referencia) ? devolucao : referencia;
        long dias = Math.max(0, ChronoUnit.DAYS.between(emprestimo.dataPrevistaDeDevolucao(), fim));
        return VALOR_DIARIO.multiply(BigDecimal.valueOf(dias));
    }
}
