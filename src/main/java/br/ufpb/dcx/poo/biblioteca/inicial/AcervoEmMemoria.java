package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import java.util.*;
import java.util.function.Predicate;

/** Serviço de acervo com índices por código e por tombo global. */
public class AcervoEmMemoria implements AcervoService {
    private final Map<String, Item> itens = new LinkedHashMap<>();
    private final Map<String, Exemplar> exemplares = new LinkedHashMap<>();

    /** Valida os dados e recusa códigos duplicados antes de inserir. */
    @Override public void cadastrarItem(String codigo, String titulo, String autoria, String categoria, int ano)
            throws RecursoDuplicadoException {
        Item item = new Item(codigo, titulo, autoria, categoria, ano);
        if (itens.containsKey(codigo)) throw new RecursoDuplicadoException("Código duplicado: " + codigo);
        itens.put(codigo, item);
    }
    Item localizar(String codigo) throws RecursoNaoEncontradoException {
        Validacao.texto(codigo, "Código");
        Item item = itens.get(codigo);
        if (item == null) throw new RecursoNaoEncontradoException("Item não encontrado: " + codigo);
        return item;
    }
    @Override public ItemView buscarItem(String codigo) throws RecursoNaoEncontradoException {
        return localizar(codigo).paraView();
    }
    @Override public List<ItemView> listarItens() {
        return selecionarItens(item -> true);
    }
    private List<ItemView> selecionarItens(Predicate<Item> criterio) {
        List<ItemView> resultado = new ArrayList<>();
        for (Item item : itens.values()) {
            if (criterio.test(item)) resultado.add(item.paraView());
        }
        resultado.sort(Comparator.comparing(ItemView::titulo, String.CASE_INSENSITIVE_ORDER));
        return resultado;
    }
    @Override public List<ItemView> buscarPorTitulo(String trecho) {
        Validacao.texto(trecho, "Trecho");
        return selecionarItens(item -> item.tituloContem(trecho));
    }
    @Override public List<ItemView> buscarPorCategoria(String categoria) {
        Validacao.texto(categoria, "Categoria");
        return selecionarItens(item -> item.getCategoria().equalsIgnoreCase(categoria));
    }
    /** Tombo único no acervo; o exemplar nasce disponível. */
    @Override public void adicionarExemplar(String codigoDoItem, String tombo)
            throws RecursoNaoEncontradoException, RecursoDuplicadoException {
        Validacao.texto(tombo, "Tombo");
        Item item = localizar(codigoDoItem);
        if (exemplares.containsKey(tombo)) throw new RecursoDuplicadoException("Tombo duplicado: " + tombo);
        Exemplar exemplar = new Exemplar(tombo, item);
        item.adicionarExemplar(exemplar);
        exemplares.put(tombo, exemplar);
    }
    @Override public List<ExemplarView> listarExemplares(String codigoDoItem) throws RecursoNaoEncontradoException {
        return localizar(codigoDoItem).listarVisoesDeExemplares();
    }
    @Override public void baixarExemplar(String tombo) throws RecursoNaoEncontradoException, OperacaoNaoPermitidaException {
        throw new UnsupportedOperationException("Entrega 2: implementar baixarExemplar");
    }
    Exemplar localizarExemplar(String tombo) throws RecursoNaoEncontradoException {
        Validacao.texto(tombo, "Tombo");
        Exemplar exemplar = exemplares.get(tombo);
        if (exemplar == null) throw new RecursoNaoEncontradoException("Tombo não encontrado: " + tombo);
        return exemplar;
    }
    List<Item> itens() { return List.copyOf(itens.values()); }
}
