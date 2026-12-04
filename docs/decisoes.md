# Decisões de projeto — Entrega 2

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
