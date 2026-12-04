package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import java.util.*;

/** Serviço de usuários, indexados por matrícula. */
public class UsuariosEmMemoria implements UsuarioService {
    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();
    private final AcervoEmMemoria acervo;
    UsuariosEmMemoria(AcervoEmMemoria acervo) { this.acervo = acervo; }
    /** Valida os dados e recusa matrículas duplicadas. */
    @Override public void cadastrarUsuario(String matricula, String nome) throws RecursoDuplicadoException {
        Usuario usuario = new Usuario(matricula, nome);
        if (usuarios.containsKey(matricula)) throw new RecursoDuplicadoException("Matrícula duplicada: " + matricula);
        usuarios.put(matricula, usuario);
    }
    Usuario localizar(String matricula) throws RecursoNaoEncontradoException {
        Validacao.texto(matricula, "Matrícula");
        Usuario usuario = usuarios.get(matricula);
        if (usuario == null) throw new RecursoNaoEncontradoException("Usuário não encontrado: " + matricula);
        return usuario;
    }
    @Override public UsuarioView buscarUsuario(String matricula) throws RecursoNaoEncontradoException {
        return localizar(matricula).paraView();
    }
    @Override public List<UsuarioView> listarUsuarios() {
        List<UsuarioView> resultado = new ArrayList<>();
        for (Usuario usuario : usuarios.values()) resultado.add(usuario.paraView());
        resultado.sort(Comparator.comparing(UsuarioView::nome, String.CASE_INSENSITIVE_ORDER));
        return resultado;
    }
    @Override public void desativarUsuario(String matricula) throws RecursoNaoEncontradoException, OperacaoNaoPermitidaException {
        Usuario usuario = localizar(matricula);
        usuario.desativar();
        for (Item item : acervo.itens()) item.reservas().cancelarDoUsuario(usuario);
    }
    @Override public void reativarUsuario(String matricula) throws RecursoNaoEncontradoException {
        localizar(matricula).reativar();
    }
}
