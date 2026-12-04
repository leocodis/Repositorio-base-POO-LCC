package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.*;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.*;
import java.util.*;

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
        List<ItemView> resultado = new ArrayList<>();
        for (Item item : itens.values()) resultado.add(item.paraView());
        resultado.sort(Comparator.comparing(ItemView::titulo, String.CASE_INSENSITIVE_ORDER));
        return resultado;
    }
    @Override public List<ItemView> buscarPorTitulo(String trecho) {
        Validacao.texto(trecho, "Trecho");
        List<ItemView> resultado = new ArrayList<>();
        for (ItemView item : listarItens())
            if (item.titulo().toLowerCase(Locale.ROOT).contains(trecho.toLowerCase(Locale.ROOT))) resultado.add(item);
        return resultado;
    }
    @Override public List<ItemView> buscarPorCategoria(String categoria) {
        throw new UnsupportedOperationException("Entrega 2: implementar buscarPorCategoria");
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
        List<ExemplarView> resultado = new ArrayList<>();
        for (Exemplar e : localizar(codigoDoItem).getExemplares()) resultado.add(e.paraView());
        resultado.sort(Comparator.comparing(ExemplarView::tombo));
        return resultado;
    }
    @Override public void baixarExemplar(String tombo) throws RecursoNaoEncontradoException, OperacaoNaoPermitidaException {
        throw new UnsupportedOperationException("Entrega 2: implementar baixarExemplar");
    }
    List<Item> itens() { return List.copyOf(itens.values()); }
}
