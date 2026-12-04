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
- `inicial/`: entidades `Item`, `Exemplar`, `Usuario`, `Emprestimo` e `Reserva`, fila de reservas por composição, serviços em memória, fachada `BibliotecaInicial` e `PersistenciaBiblioteca`. Relatórios ficam para a Entrega 3.
- `extensao/`: cálculo de multas por atraso.
- [Decisões de projeto](docs/decisoes.md): GRASP, Facade, composição e persistência.
- `src/test/java/`: testes JUnit 5, incluindo regressão e casos-limite.
- `docs/modelo.puml` e `docs/modelo.png`: modelo do domínio da Entrega 2.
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

## Situação da Entrega 2

Implementados cadastro, consultas, baixa de exemplares, ativação e desativação de usuários, empréstimos com prazo de 14 dias e limite de três ativos, devoluções, reservas FIFO, persistência e cálculo de multas. Os relatórios ficam para a Entrega 3. Não há interface gráfica nem concorrência nesta entrega.

Para demonstrar o funcionamento pelos testes, execute `mvn -B test -Dtest=EmprestimosEntrega2Test,ReservasEntrega2Test,PersistenciaEntrega2Test,MultasEntrega2Test`.

## Uso de IA

Consulte [DECLARACAO-DE-USO-DE-IA.md](DECLARACAO-DE-USO-DE-IA.md).

## Equipe

| Nome | Matrícula   | GitHub |
|---|-------------|---|
| Leonardo da Costa Alexandria | 20220055569 | leocodis |
