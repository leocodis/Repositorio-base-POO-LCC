package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import java.time.LocalDate;
import java.util.*;

/** Coordena empréstimos; cada entidade protege as regras dos próprios dados. */
public final class EmprestimosEmMemoria implements EmprestimoService {
    private final AcervoEmMemoria acervo;
    private final UsuariosEmMemoria usuarios;
    private final List<Emprestimo> historico = new ArrayList<>();

    EmprestimosEmMemoria(AcervoEmMemoria acervo, UsuariosEmMemoria usuarios) {
        this.acervo = acervo;
        this.usuarios = usuarios;
    }
    @Override
    public String emprestar(String tombo, String matricula, LocalDate data)
            throws RecursoNaoEncontradoException, ExemplarIndisponivelException,
            UsuarioInativoException, LimiteDeEmprestimosExcedidoException {
        Validacao.texto(tombo, "Tombo");
        Validacao.texto(matricula, "Matrícula");
        Validacao.data(data);
        Exemplar exemplar = acervo.localizarExemplar(tombo);
        Usuario usuario = usuarios.localizar(matricula);
        if (!usuario.isAtivo()) throw new UsuarioInativoException("Usuário inativo.");
        if (!exemplar.podeSerEmprestadoPara(usuario)) throw new ExemplarIndisponivelException("Exemplar indisponível.");
        if (usuario.emprestimosAtivos() >= LIMITE_DE_EMPRESTIMOS)
            throw new LimiteDeEmprestimosExcedidoException("Limite de empréstimos atingido.");
        Emprestimo emprestimo = new Emprestimo("E-" + UUID.randomUUID(), exemplar, usuario, data);
        historico.add(emprestimo);
        usuario.registrarEmprestimo(emprestimo);
        exemplar.marcarEmprestado();
        return emprestimo.id();
    }
    @Override
    public void devolver(String tombo, LocalDate data)
            throws RecursoNaoEncontradoException, OperacaoNaoPermitidaException {
        Validacao.texto(tombo, "Tombo");
        Validacao.data(data);
        Exemplar exemplar = acervo.localizarExemplar(tombo);
        for (Emprestimo emprestimo : historico) {
            if (emprestimo.exemplar() == exemplar && emprestimo.estaAtivo()) {
                emprestimo.registrarDevolucao(data);
                exemplar.liberar();
                return;
            }
        }
        throw new OperacaoNaoPermitidaException("Exemplar sem empréstimo ativo.");
    }
    @Override
    public List<EmprestimoView> listarEmprestimosDoUsuario(String matricula) throws RecursoNaoEncontradoException {
        Usuario usuario = usuarios.localizar(matricula);
        List<EmprestimoView> resultado = new ArrayList<>();
        for (int i = historico.size() - 1; i >= 0; i--) {
            Emprestimo emprestimo = historico.get(i);
            if (emprestimo.usuario() == usuario) resultado.add(emprestimo.paraView(false));
        }
        resultado.sort(Comparator.comparing(EmprestimoView::dataDoEmprestimo).reversed());
        return resultado;
    }
    @Override
    public List<EmprestimoView> listarAtrasados(LocalDate data) {
        Validacao.data(data);
        List<EmprestimoView> resultado = new ArrayList<>();
        for (Emprestimo emprestimo : historico)
            if (emprestimo.estaAtrasadoEm(data)) resultado.add(emprestimo.paraView(true));
        resultado.sort(Comparator.comparing(EmprestimoView::dataPrevistaDeDevolucao));
        return resultado;
    }
    List<Emprestimo> historico() { return List.copyOf(historico); }
    @Override public String reservar(String codigoDoItem, String matricula, LocalDate data)
            throws RecursoNaoEncontradoException, OperacaoNaoPermitidaException {
        throw new UnsupportedOperationException("Reservas: próximo bloco da Entrega 2");
    }
    @Override public List<ReservaView> listarReservas(String codigoDoItem) throws RecursoNaoEncontradoException {
        throw new UnsupportedOperationException("Reservas: próximo bloco da Entrega 2");
    }
    @Override public void cancelarReserva(String idDaReserva) throws RecursoNaoEncontradoException {
        throw new UnsupportedOperationException("Reservas: próximo bloco da Entrega 2");
    }
}
