package br.ufpb.dcx.poo.biblioteca;

import br.ufpb.dcx.poo.biblioteca.contrato.Biblioteca;
import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.UsuarioView;
import java.time.LocalDate;
import java.util.Locale;

/** Demonstração própria do acervo de jogos, sem acesso aos arquivos de dados. */
public final class DemoRelatorios {
    private DemoRelatorios() { }

    public static void main(String[] args) throws br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException {
        Biblioteca biblioteca = Fabrica.novaBiblioteca();
        var acervo = biblioteca.acervo();
        var usuarios = biblioteca.usuarios();
        var emprestimos = biblioteca.emprestimos();
        LocalDate inicio = LocalDate.of(2026, 11, 1);
        LocalDate consulta = inicio.plusDays(20);

        acervo.cadastrarItem("J1", "Hades", "Supergiant Games", "Videogame", 2020);
        acervo.cadastrarItem("J2", "Celeste", "Maddy Makes Games", "videogame", 2018);
        acervo.cadastrarItem("J3", "Azul", "Michael Kiesling", "Tabuleiro", 2017);
        acervo.adicionarExemplar("J1", "T1");
        acervo.adicionarExemplar("J1", "T2");
        acervo.adicionarExemplar("J2", "T3");
        acervo.adicionarExemplar("J3", "T4");
        usuarios.cadastrarUsuario("U1", "Ana");
        usuarios.cadastrarUsuario("U2", "Bruno");

        emprestimos.emprestar("T1", "U1", inicio);
        emprestimos.devolver("T1", inicio.plusDays(3));
        emprestimos.emprestar("T1", "U2", inicio.plusDays(4));
        emprestimos.emprestar("T3", "U1", inicio.plusDays(10));
        emprestimos.emprestar("T4", "U1", inicio.plusDays(11));

        var relatorios = biblioteca.relatorios();
        System.out.println("=== Acervo de jogos: demonstracao dos relatorios ===");
        System.out.println("Data de referencia: " + consulta);
        System.out.println("\n1. Emprestimos por categoria:");
        relatorios.emprestimosPorCategoria().entrySet().stream()
                .sorted(java.util.Map.Entry.comparingByKey())
                .forEachOrdered(e -> System.out.println(e.getKey() + ": " + e.getValue()));
        System.out.printf(Locale.ROOT, "\n2. Taxa de ocupacao: %.1f%%%n",
                relatorios.taxaDeOcupacaoDoAcervo() * 100);
        System.out.println("\n3. Itens mais emprestados:");
        for (ItemView item : relatorios.itensMaisEmprestados(3)) {
            System.out.println(item.codigo() + " - " + item.titulo());
        }
        System.out.println("\n4. Usuarios com atraso:");
        for (UsuarioView usuario : relatorios.usuariosComAtraso(consulta)) {
            System.out.println(usuario.matricula() + " - " + usuario.nome());
        }
    }
}
