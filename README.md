# Sistema de Gestão de Acervo de Jogos

Projeto incremental de Programação Orientada a Objetos — DCX/CCAE/UFPB.

## Como executar

Requisitos: JDK 21 e Maven (ou Maven integrado ao IntelliJ IDEA). Abra o projeto pelo `pom.xml` e execute:

```bash
mvn -B verify
```

O resultado esperado é `BUILD SUCCESS`, sem falhas, erros ou testes ignorados. Para executar apenas os testes, use `mvn -B test`.

## Mapa do projeto

- `src/main/java/br/ufpb/dcx/poo/biblioteca/contrato/`: interfaces, visões, enums e exceções congelados.
- `Fabrica.java`: cria uma biblioteca nova e independente.
- `inicial/`: entidades `Item`, `Exemplar` e `Usuario`, serviços em memória, validação compartilhada e fachada `BibliotecaInicial`. Contém também os serviços ainda não implementados das próximas entregas.
- `src/test/java/`: testes JUnit 5, incluindo regressão e casos-limite.
- `docs/modelo.puml` e `docs/modelo.png`: modelo do domínio da Entrega 1.
- `dados/`: dados de exemplo; persistência será implementada na Entrega 2.
- `.github/workflows/`: integração contínua.

## Justificativa das coleções

- `LinkedHashMap<String, Item>`: código como chave, com busca direta e checagem de duplicidade, sem percorrer todos os itens.
- `LinkedHashMap<String, Exemplar>`: tombo como chave global, permitindo verificar a unicidade entre itens distintos.
- `LinkedHashMap<String, Usuario>`: matrícula como chave, reunindo os dados do usuário em um único objeto, sem listas paralelas.
- `ArrayList<Exemplar>`: associação entre um item e seus exemplares. A lista interna não é exposta; `List.copyOf` protege sua estrutura. Consultas públicas retornam novas listas de visões, ordenadas conforme o contrato.

As identidades são imutáveis. Os construtores validam os dados antes da inserção, e o item calcula sua própria quantidade de exemplares disponíveis.

## Relato do defeito oculto

O método `localizar()` comparava códigos de itens com `==`, que verifica identidade de referência em vez de conteúdo de String. O teste `buscarCodigoComReferenciaDiferente` usa `new String("J1")` para reproduzir o cenário. O teste foi registrado no commit `4c40a05`, seguido da correção no commit `50c0bba`, substituindo a comparação por `equals`. Na refatoração posterior, a consulta passou a usar a chave String de um mapa. O teste de regressão permanece na suíte.

## Nossa extensão autoral

Acervo de jogos físicos, incluindo jogos de videogame e de tabuleiro. A extensão autoral `CalculadoraDeMultas`, no pacote `br.ufpb.dcx.poo.biblioteca.extensao`, calcula R$ 1,00 por dia de atraso a partir de uma visão de empréstimo. Não altera o contrato, não bloqueia novos empréstimos e não registra cobranças ou pagamentos.

Exemplo de uso (com uma instância `biblioteca` e uma matrícula cadastrada):

```java
var calculadora = new br.ufpb.dcx.poo.biblioteca.extensao.CalculadoraDeMultas();
for (var emprestimo : biblioteca.emprestimos().listarEmprestimosDoUsuario(matricula)) {
    System.out.println(calculadora.calcular(emprestimo, java.time.LocalDate.of(2026, 12, 4)));
}
```

O vencimento não gera multa; a contagem começa no dia seguinte e termina na devolução ou na data de referência, o que ocorrer primeiro. O resultado é `BigDecimal`, em reais. Os testes estão em `MultasEntrega2Test`.

## Situação da Entrega 1

Cadastro, busca, listagem, adição de exemplares e cadastro de usuários implementados. Empréstimos, reservas, persistência e relatórios ainda não implementados.

## Uso de IA

Consulte [DECLARACAO-DE-USO-DE-IA.md](DECLARACAO-DE-USO-DE-IA.md).

## Equipe

| Nome | Matrícula   | GitHub |
|---|-------------|---|
| Leonardo da Costa Alexandria | 20220055569 | leocodis |
