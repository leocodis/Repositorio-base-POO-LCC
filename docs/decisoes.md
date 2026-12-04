# Decisões de projeto — Entregas 2 e 3

## GRASP: especialista da informação na consulta de títulos

**Contexto.** O serviço de acervo comparava o título de uma visão já produzida, embora a entidade Item possua o título original. A busca também repetia o trabalho de listar todos os itens.

**Decisão.** Transferir a comparação de título para `Item.tituloContem` e centralizar a seleção e a ordenação das visões em `AcervoEmMemoria.selecionarItens`.

**Alternativa rejeitada.** Repetir filtragem e ordenação em cada operação de consulta.

**Consequência.** A entidade conhece a regra de comparação dos próprios dados; o serviço coordena as consultas, com menos duplicação e menor acoplamento à representação da visão. Os testes de caracterização verificam a preservação do comportamento anterior.

## GRASP: especialista da informação na consulta de exemplares

**Contexto.** O serviço de acervo percorria os exemplares de um item para produzir e ordenar suas visões.

**Decisão.** Transferir a montagem e ordenação das visões para `Item.listarVisoesDeExemplares`, mantendo no serviço apenas a localização do item e a delegação.

**Alternativa rejeitada.** Manter no serviço o conhecimento da coleção e da transformação de cada exemplar.

**Consequência.** A entidade que possui os exemplares responde pela consulta deles, aumentando sua coesão. A lista retornada continua independente da coleção interna. Os testes de caracterização verificam ordem, contagem e separação dos exemplares por item.

## Facade

**Contexto.** O contrato disponibiliza uma única entrada para o sistema.

**Decisão.** Manter `BibliotecaInicial` como implementação da fachada `Biblioteca`, obtida por `Fabrica.novaBiblioteca()`.

**Alternativa rejeitada.** Exigir que os clientes instanciem e conectem separadamente os serviços e conheçam o armazenamento interno.

**Consequência.** A interface de entrada mantém baixo acoplamento entre os clientes e as implementações; os serviços são reunidos por instância de biblioteca e a fábrica continua criando instâncias independentes.

## Fila de reservas: composição em vez de herança

**Contexto.** Cada item possui uma fila em ordem de chegada, com reservas que podem ter um exemplar separado. **Decisão.** FilaDeReservas contém uma lista privada e controla as operações de inclusão, cancelamento e destinação. **Alternativa rejeitada.** Herdar de ArrayList exporia operações que poderiam alterar a ordem sem respeitar a regra. **Consequência.** A fila centraliza o comportamento e preserva o histórico sem expor a coleção interna.

## Reservas de usuários desativados

**Contexto.** Um usuário inativo não pode retirar exemplares. **Decisão.** Cancelar suas reservas ativas após a desativação bem-sucedida e redistribuir exemplares separados às próximas reservas aguardando. **Alternativa rejeitada.** Manter reservas de usuários inativos poderia bloquear exemplares indefinidamente. **Consequência.** A fila continua útil e nenhuma reserva é alterada se a desativação for recusada por empréstimos ativos.

## Persistência separada do domínio

**Contexto.** O estado precisa sobreviver ao encerramento da aplicação, preservando identidades, histórico e vínculos.

**Decisão.** `PersistenciaBiblioteca` usa um arquivo binário versionado (`biblioteca.dat`) com campos explícitos, gravação temporária e reconstrução em serviços independentes. A fachada só substitui os serviços após leitura e validação completas. O diretório é consultado a cada operação pela propriedade `biblioteca.dados`, com padrão `dados`.

**Alternativa rejeitada.** Serializar automaticamente todo o grafo de objetos ou alterar diretamente os serviços em uso durante a leitura.

**Consequência.** O formato é independente da serialização Java e erros de leitura não destroem o estado anterior. Após carregar com sucesso, os clientes devem obter novamente os serviços pela fachada. O formato binário não é destinado à edição manual.

## Extensão autoral: cálculo de multas

**Contexto.** A extensão proposta calcula R$ 1,00 por dia de atraso sem modificar as regras contratuais.

**Decisão.** Usar uma calculadora independente que recebe `EmprestimoView` e data explícita e retorna `BigDecimal`. Contar somente dias posteriores ao vencimento, limitados pela devolução ou referência.

**Alternativa rejeitada.** Acoplar a cobrança à devolução ou bloquear usuários com multas.

**Consequência.** O cálculo é determinístico, não altera o estado e pode ser usado com qualquer biblioteca compatível. Não há registro financeiro nem pagamento nesta extensão.

## Entrega 3 — Empréstimos por categoria

**Contexto.** Contabilizar todo o histórico, reunindo categorias independentemente de caixa.

**Decisão.** Usar `map` com `Locale.ROOT` e `groupingBy` com `counting` sobre o histórico.

**Alternativa rejeitada.** Percorrer os empréstimos e atualizar manualmente um mapa de contadores.

**Consequência.** A agregação é declarativa, sem efeitos colaterais; categorias sem empréstimos não aparecem.

## Entrega 3 — Taxa de ocupação

**Contexto.** Contar emprestados em relação aos exemplares em circulação, incluindo reservados e excluindo baixados.

**Decisão.** Usar `flatMap`, `map`, `filter`, `mapToInt` e `average`, representando emprestado por 1 e os demais por 0; usar `orElse(0.0)`.

**Alternativa rejeitada.** Manter dois contadores mutáveis e dividir manualmente.

**Consequência.** A média representa a proporção desejada e o caso sem exemplares em circulação retorna zero.

## Entrega 3 — Ranking dos itens

**Contexto.** Ordenar itens com empréstimos históricos por frequência e título.

**Decisão.** Validar n, agregar com `groupingBy` e `counting`, ordenar as entradas por contagem decrescente e título sem distinguir caixa, limitar com `limit` e converter para visões. Código do item desempata títulos equivalentes.

**Alternativa rejeitada.** Ordenar uma lista manual de contadores ou manter ranking duplicado no estado.

**Consequência.** O resultado é calculado a partir do histórico atual, exclui itens sem empréstimos e retorna visões atuais.

## Entrega 3 — Usuários com atraso

**Contexto.** Consultar usuários com pelo menos um empréstimo ativo vencido, sem duplicatas.

**Decisão.** Validar a data e usar `filter` com `Emprestimo.estaAtrasadoEm`, `map`, `distinct`, `sorted` por matrícula e conversão para visão.

**Alternativa rejeitada.** Duplicar a regra de atraso no relatório ou preencher uma lista externa em `forEach`.

**Consequência.** A regra de atraso permanece na entidade, os usuários aparecem uma vez e o relatório não altera o domínio.

## Consolidação e revisão

**Contexto.** Os serviços reais substituíram os stubs das entregas anteriores. A documentação precisava acompanhar o código.

**Decisão.** Remover as duas implementações obsoletas sem referências no código Java, atualizar a fachada no UML e documentar as limitações. A demonstração própria usa somente o contrato e dados fictícios.

**Alternativa rejeitada.** Manter classes inativas que confundem a leitura ou copiar uma demonstração de outra equipe.

**Consequência.** Menos código morto e documentação coerente com a versão final. As devolutivas individuais do professor não foram disponibilizadas para esta revisão; a inspeção não equivale a uma confirmação de correção de todos os apontamentos específicos.
