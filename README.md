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
- `inicial/`: entidades `Item`, `Exemplar`, `Usuario`, `Emprestimo` e `Reserva`, fila de reservas por composição, serviços em memória, fachada `BibliotecaInicial` e `PersistenciaBiblioteca`. Relatórios implementados em `RelatoriosEmMemoria`.
- `extensao/`: cálculo de multas por atraso.
- [Decisões de projeto](docs/decisoes.md): GRASP, Facade, composição, persistência e Streams.
- `src/test/java/`: testes JUnit 5, incluindo regressão e casos-limite.
- `docs/modelo.puml` e `docs/modelo.png`: modelo do domínio da Entrega 3.
- `dados/`: dados de exemplo e arquivo local `biblioteca.dat`.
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

## Persistência

Use `biblioteca.salvar()` e `biblioteca.carregar()` explicitamente. O arquivo binário versionado `biblioteca.dat` fica em `dados/`, relativo ao diretório de execução. É possível mudar o diretório com `System.setProperty("biblioteca.dados", "outra-pasta")`. A fábrica não carrega dados automaticamente. Após carregar, obtenha novamente os serviços pela fachada. Arquivo ausente resulta em estado vazio; arquivo corrompido lança `PersistenciaException` e preserva o estado anterior. O CSV de exemplo não é alterado e os arquivos gerados são ignorados pelo Git.

## Situação final — Entrega 3

As operações das Entregas 1 e 2 continuam disponíveis. Os quatro relatórios são consultas sem alterações de estado: empréstimos por categoria, taxa de ocupação, ranking de itens e usuários com atraso.

## Demonstração dos relatórios

`DemoRelatorios` é uma demonstração própria do acervo de jogos, desenvolvida com apoio de IA sobre nossa implementação. O arquivo oficial mencionado no enunciado não foi localizado no material disponível. Não foi incorporado código de outra equipe.

No IntelliJ, abra `src/main/java/br/ufpb/dcx/poo/biblioteca/DemoRelatorios.java` e execute o método `main`. Alternativamente, com JDK 21 e Maven no PATH, na raiz do projeto:

```bash
mvn -B compile
java -cp target/classes br.ufpb.dcx.poo.biblioteca.DemoRelatorios
```

A demonstração usa uma biblioteca vazia, dados fictícios e datas fixas, sem acessar arquivos persistidos. Exibe três empréstimos de videogame e um de tabuleiro, ocupação de 75%, ranking Hades, Azul e Celeste, e usuário em atraso Bruno.

## Testes da Entrega 3

Os testes dos relatórios foram registrados antes da implementação (`f42b684`). A execução RED apresentou 79 testes, 5 falhas e 15 erros pela ausência dos relatórios; após a implementação (`0e878bc`), os 79 passaram. A classe `RelatoriosEntrega3Test` inclui três métodos parametrizados, fronteiras de vencimento e de limite do ranking, acervo inteiramente baixado, persistência e consultas sem efeitos colaterais.

## Limitações conhecidas

- Não há interface Swing, concorrência ou importação em lote; esta última mantém `UnsupportedOperationException` conforme o escopo da Entrega 3.
- A persistência é local, em arquivo binário, com operações explícitas e sem suporte a edição simultânea por processos diferentes. Após carregar, obtenha novamente os serviços pela fachada.
- A extensão calcula multas, mas não registra pagamentos nem bloqueia usuários.
- O projeto foi desenvolvido individualmente, sem revisão por outro integrante. A aceitação do repositório pessoal e do trabalho individual depende do professor.

## Uso de IA

Consulte [DECLARACAO-DE-USO-DE-IA.md](DECLARACAO-DE-USO-DE-IA.md).

## Equipe

| Nome | Matrícula   | GitHub |
|---|-------------|---|
| Leonardo da Costa Alexandria | 20220055569 | leocodis |
