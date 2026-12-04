package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** Consultas de leitura sobre o acervo e o histórico da biblioteca. */
public final class RelatoriosEmMemoria implements RelatorioService {
    private final AcervoEmMemoria acervo;
    private final EmprestimosEmMemoria emprestimos;

    RelatoriosEmMemoria(AcervoEmMemoria acervo, EmprestimosEmMemoria emprestimos) {
        this.acervo = acervo;
        this.emprestimos = emprestimos;
    }

    @Override
    public Map<String, Long> emprestimosPorCategoria() {
        return emprestimos.historico().stream()
                .map(e -> e.exemplar().getItem().getCategoria().toLowerCase(Locale.ROOT))
                .collect(Collectors.groupingBy(categoria -> categoria, Collectors.counting()));
    }

    @Override
    public double taxaDeOcupacaoDoAcervo() {
        return acervo.itens().stream()
                .flatMap(item -> item.getExemplares().stream())
                .map(Exemplar::getStatus)
                .filter(status -> status != StatusExemplar.INDISPONIVEL)
                .mapToInt(status -> status == StatusExemplar.EMPRESTADO ? 1 : 0)
                .average()
                .orElse(0.0);
    }

    @Override
    public List<ItemView> itensMaisEmprestados(int n) {
        if (n <= 0) throw new DadosInvalidosException("Limite deve ser positivo.");
        Map<Item, Long> contagens = emprestimos.historico().stream()
                .collect(Collectors.groupingBy(e -> e.exemplar().getItem(), Collectors.counting()));
        Comparator<Map.Entry<Item, Long>> ordem = Map.Entry.<Item, Long>comparingByValue()
                .reversed()
                .thenComparing(e -> e.getKey().getTitulo(), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(e -> e.getKey().getCodigo());
        return contagens.entrySet().stream()
                .sorted(ordem)
                .limit(n)
                .map(Map.Entry::getKey)
                .map(Item::paraView)
                .toList();
    }

    @Override
    public List<UsuarioView> usuariosComAtraso(LocalDate data) {
        Validacao.data(data);
        return emprestimos.historico().stream()
                .filter(e -> e.estaAtrasadoEm(data))
                .map(Emprestimo::usuario)
                .distinct()
                .sorted(Comparator.comparing(Usuario::getMatricula))
                .map(Usuario::paraView)
                .toList();
    }

    @Override
    public int importarItensEmLote(Path arquivo) {
        throw new UnsupportedOperationException("Importação em lote fora do escopo da Entrega 3.");
    }
}
