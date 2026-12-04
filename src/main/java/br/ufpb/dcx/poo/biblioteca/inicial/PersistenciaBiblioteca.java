package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/** Formato binário versionado, sem serialização automática de objetos. */
final class PersistenciaBiblioteca {
    record Estado(AcervoEmMemoria acervo, UsuariosEmMemoria usuarios, EmprestimosEmMemoria emprestimos) {
        static Estado vazio() {
            var a = new AcervoEmMemoria();
            var u = new UsuariosEmMemoria(a);
            return new Estado(a, u, new EmprestimosEmMemoria(a, u));
        }
    }
    private static Path arquivo() {
        return Path.of(System.getProperty("biblioteca.dados", "dados"), "biblioteca.dat");
    }
    static void salvar(AcervoEmMemoria a, UsuariosEmMemoria u, EmprestimosEmMemoria e) throws PersistenciaException {
        Path temporario = null;
        try {
            Path destino = arquivo().toAbsolutePath();
            Files.createDirectories(destino.getParent());
            temporario = Files.createTempFile(destino.getParent(), "biblioteca-", ".tmp");
            try (var out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(temporario)))) {
                out.writeUTF("BIBLIOTECA-1");
                out.writeInt(a.itens().size());
                for (Item i : a.itens()) {
                    out.writeUTF(i.getCodigo()); out.writeUTF(i.getTitulo()); out.writeUTF(i.getAutoria());
                    out.writeUTF(i.getCategoria()); out.writeInt(i.getAno());
                    out.writeInt(i.getExemplares().size());
                    for (Exemplar x : i.getExemplares()) {
                        out.writeUTF(x.getTombo()); out.writeUTF(x.getStatus().name());
                    }
                }
                out.writeInt(u.listarUsuarios().size());
                for (UsuarioView v : u.listarUsuarios()) {
                    out.writeUTF(v.matricula()); out.writeUTF(v.nome()); out.writeBoolean(v.ativo());
                }
                out.writeInt(e.historico().size());
                for (Emprestimo l : e.historico()) {
                    out.writeUTF(l.id()); out.writeUTF(l.exemplar().getTombo()); out.writeUTF(l.usuario().getMatricula());
                    out.writeUTF(l.data().toString()); out.writeUTF(l.devolucao() == null ? "" : l.devolucao().toString());
                }
                for (Item i : a.itens()) {
                    out.writeInt(i.reservas().todas().size());
                    for (Reserva r : i.reservas().todas()) {
                        out.writeUTF(r.id()); out.writeUTF(r.usuario().getMatricula()); out.writeUTF(r.data().toString());
                        out.writeUTF(r.situacao().name()); out.writeUTF(r.separado() == null ? "" : r.separado().getTombo());
                    }
                }
                out.writeUTF("FIM");
            }
            try { Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException ex) { Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException | RuntimeException ex) {
            if (temporario != null) {
                try { Files.deleteIfExists(temporario); }
                catch (IOException limpeza) { ex.addSuppressed(limpeza); }
            }
            throw falha(ex);
        }
    }
    static Estado carregar() throws PersistenciaException {
        Estado estado = Estado.vazio();
        try {
            Path origem = arquivo();
            if (Files.notExists(origem)) return estado;
            try (var in = new DataInputStream(new BufferedInputStream(Files.newInputStream(origem)))) {
                exigir(in.readUTF().equals("BIBLIOTECA-1"));
                ler(in, estado);
                exigir(in.readUTF().equals("FIM") && in.read() == -1);
            }
            return estado;
        } catch (IOException | BibliotecaException | RuntimeException ex) { throw falha(ex); }
    }
    private static void ler(DataInputStream in, Estado s) throws IOException, BibliotecaException {
        var status = new LinkedHashMap<Exemplar, StatusExemplar>();
        var ids = new HashSet<String>();
        for (int n = quantidade(in); n > 0; n--) {
            String codigo = in.readUTF();
            s.acervo.cadastrarItem(codigo, in.readUTF(), in.readUTF(), in.readUTF(), in.readInt());
            for (int m = quantidade(in); m > 0; m--) {
                String tombo = in.readUTF();
                s.acervo.adicionarExemplar(codigo, tombo);
                status.put(s.acervo.localizarExemplar(tombo), StatusExemplar.valueOf(in.readUTF()));
            }
        }
        for (int n = quantidade(in); n > 0; n--) {
            String matricula = in.readUTF();
            s.usuarios.cadastrarUsuario(matricula, in.readUTF());
            if (!in.readBoolean()) s.usuarios.localizar(matricula).desativar();
        }
        for (int n = quantidade(in); n > 0; n--) {
            String id = in.readUTF(); exigir(ids.add(id));
            Exemplar x = s.acervo.localizarExemplar(in.readUTF());
            Usuario u = s.usuarios.localizar(in.readUTF());
            Emprestimo l = new Emprestimo(id, x, u, LocalDate.parse(in.readUTF()));
            String devolucao = in.readUTF();
            if (!devolucao.isEmpty()) l.registrarDevolucao(LocalDate.parse(devolucao));
            else {
                exigir(u.isAtivo() && u.emprestimosAtivos() < EmprestimoService.LIMITE_DE_EMPRESTIMOS);
                exigir(x.getStatus() == StatusExemplar.DISPONIVEL && status.get(x) == StatusExemplar.EMPRESTADO);
                x.marcarEmprestado();
            }
            s.emprestimos.restaurar(l);
        }
        for (Item i : s.acervo.itens()) {
            for (int n = quantidade(in); n > 0; n--) {
                String id = in.readUTF(); exigir(ids.add(id));
                Usuario u = s.usuarios.localizar(in.readUTF());
                Reserva r = new Reserva(id, i, u, LocalDate.parse(in.readUTF()));
                Reserva.Situacao situacao = Reserva.Situacao.valueOf(in.readUTF());
                String tombo = in.readUTF();
                if (situacao == Reserva.Situacao.ATIVA) {
                    exigir(u.isAtivo() && !i.reservas().possuiAtiva(u));
                    if (!tombo.isEmpty()) {
                        Exemplar x = s.acervo.localizarExemplar(tombo);
                        exigir(x.getItem() == i && x.getStatus() == StatusExemplar.DISPONIVEL && status.get(x) == StatusExemplar.RESERVADO);
                        x.reservarPara(r);
                    }
                } else {
                    exigir(tombo.isEmpty());
                    if (situacao == Reserva.Situacao.ATENDIDA) r.atender(); else r.cancelar();
                }
                i.reservas().adicionar(r);
            }
        }
        for (var entrada : status.entrySet()) {
            Exemplar x = entrada.getKey();
            if (entrada.getValue() == StatusExemplar.INDISPONIVEL) x.baixar();
            exigir(x.getStatus() == entrada.getValue());
        }
    }
    private static int quantidade(DataInputStream in) throws IOException {
        int n = in.readInt(); exigir(n >= 0); return n;
    }
    private static void exigir(boolean condicao) throws IOException {
        if (!condicao) throw new IOException("Estado persistido inconsistente.");
    }
    private static PersistenciaException falha(Exception causa) {
        var erro = new PersistenciaException("Não foi possível acessar os dados da biblioteca: " + causa.getMessage());
        erro.initCause(causa); return erro;
    }
}
