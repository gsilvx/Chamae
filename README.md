# Chamaê — Sistema de Gerenciamento de Filas e Atendimentos

<p align="center">
  <strong>Sua vez, sem complicação.</strong>
</p>

## Sobre o projeto

O **Chamaê** é um sistema desktop desenvolvido como Projeto Integrador da faculdade, com o objetivo de facilitar a organização e o gerenciamento de filas de atendimento presencial.

A aplicação controla a emissão de senhas, acompanha as pessoas aguardando atendimento, gerencia atendentes e serviços, organiza a fila por ordem de chegada ou por prioridade e mostra a chamada num painel para a TV.

O projeto tem como cenário inicial clínicas, consultórios e estabelecimentos de saúde, mas pode ser adaptado para outros segmentos que trabalham com atendimento presencial.

## Objetivo

Desenvolver uma aplicação desktop capaz de centralizar o gerenciamento de filas e atendimentos, tornando o processo mais organizado e eficiente.

O sistema busca solucionar problemas comuns, como:
- Falta de organização na ordem de atendimento.
- Dificuldade para controlar filas prioritárias.
- Falta de acompanhamento dos atendimentos.
- Distribuição desigual entre atendentes.
- Ausência de indicadores sobre o desempenho das filas.

## Funcionalidades

### 1. Emissão de senhas
- Emissão de senha com nome do cliente e serviço.
- Atendimento prioritário para idoso, gestante, PcD ou lactante.
- Registro do horário de chegada.
- Mensagem com a senha, a posição na fila e uma espera estimada.

### 2. Controle da fila
- Senhas aguardando, organizadas por ordem de chegada (FIFO) ou por prioridade.
- Chamada da próxima senha para um atendente livre.
- Lista dos atendimentos em andamento, com finalização.
- Cancelamento de uma senha que ainda está aguardando.

### 3. Atendentes
- Cadastro, edição e exclusão de atendentes.
- Cada atendente tem um guichê, que não se repete.
- Controle de disponibilidade (livre ou em atendimento).

### 4. Serviços
- Cadastro, edição e exclusão dos tipos de atendimento.
- Associação dos serviços às senhas emitidas.

### 5. Indicadores
- Quantidade de atendimentos concluídos.
- Tempo médio de espera e duração média dos atendimentos.
- Taxa de conclusão.
- Atendimentos por serviço.
- Espera média dos normais e dos prioritários.

### 6. Painel de chamada
- Janela separada, pensada para a TV, desenhada com Graphics2D.
- Mostra a senha atual, o guichê, o atendente, as 3 últimas chamadas e um relógio.
- Atualiza sozinha a cada segundo.

## Tecnologias utilizadas

| Tecnologia | Aplicação |
|---|---|
| Java | Linguagem principal |
| Java Swing | Telas (JFrame Form montados no NetBeans) |
| Graphics2D | Desenho do painel de chamada |
| Arquivos CSV | Armazenamento dos dados (`src/data`) |
| POO, MVC e DAO | Organização do código em camadas |

## Diagrama UML

O diagrama abaixo mostra as classes do modelo e dos serviços, com seus atributos, métodos e relacionamentos.

```mermaid
classDiagram
    class SistemaFila {
        -Fila fila
        -ISenha senhaDAO
        -int contadorSenha
        +SistemaFila(ISenha)
        +emitirSenha(Cliente, Servico, Prioridade) Senha
        +chamarProximo() Senha
        +devolverSenha(Senha) void
        +cancelarSenha(String) void
        +getFila() Fila
        -gerarNumeroSenha(Prioridade) String
    }

    class Fila {
        -List~Senha~ senhas
        -ModoFila modo
        +Fila()
        +adicionarSenha(Senha) void
        +removerSenha(Senha) void
        +chamarProxima() Senha
        +ordenarFIFO() void
        +ordenarPorPrioridade() void
        +getSenhas() List~Senha~
        +getModo() ModoFila
        +setModo(ModoFila) void
        +estaVazia() boolean
        +tamanho() int
    }

    class Senha {
        -String numero
        -LocalDateTime horarioChegada
        -Prioridade prioridade
        -StatusSenha status
        -Cliente cliente
        -Servico servico
        +Senha(String, Prioridade, Cliente, Servico)
        +getNumero() String
        +getHorarioChegada() LocalDateTime
        +getPrioridade() Prioridade
        +getStatus() StatusSenha
        +getCliente() Cliente
        +getServico() Servico
        +alterarStatus(StatusSenha) void
        +toString() String
    }

    class Cliente {
        -int id
        -String nome
        +Cliente(String)
        +getId() int
        +setId(int) void
        +getNome() String
        +setNome(String) void
        +toString() String
    }

    class Servico {
        -int id
        -String nome
        -String descricao
        +Servico(String, String)
        +getId() int
        +setId(int) void
        +getNome() String
        +getDescricao() String
        +editarServico(String, String) void
        -validarTextoCsv(String) void
        +toString() String
    }

    class Atendente {
        -int id
        -String nome
        -int guiche
        -StatusAtendente statusAtendente
        +Atendente(String, int)
        +getId() int
        +getNome() String
        +getGuiche() int
        +setGuiche(int) void
        +getStatusAtendente() StatusAtendente
        +iniciarAtendimento(Senha) Atendimento
        +finalizarAtendimento(Atendimento) void
    }

    class Atendimento {
        -int id
        -int idAtendente
        -Senha senha
        -LocalDateTime inicio
        -LocalDateTime fim
        -long duracao
        +Atendimento(int, Senha)
        +getId() int
        +getIdAtendente() int
        +getSenha() Senha
        +getInicio() LocalDateTime
        +getFim() LocalDateTime
        +iniciar() void
        +finalizar() void
        +calcularDuracao() long
    }

    class Indicadores {
        +calcularTempoMedioEspera(List~Atendimento~) double
        +calcularDuracaoMedia(List~Atendimento~) double
        +contarAtendimentos(List~Atendimento~) int
        +calcularTaxaConclusao(List~Senha~) double
        +contarAtendimentosPorServico(List~Atendimento~) Map
        +calcularTempoMedioEsperaPorPrioridade(List~Atendimento~, Prioridade) Double
    }

    class Prioridade {
        <<enumeration>>
        NORMAL
        PRIORITARIO
    }

    class StatusSenha {
        <<enumeration>>
        AGUARDANDO
        EM_ATENDIMENTO
        CONCLUIDA
        CANCELADA
    }

    class StatusAtendente {
        <<enumeration>>
        DISPONIVEL
        EM_ATENDIMENTO
    }

    class ModoFila {
        <<enumeration>>
        FIFO
        PRIORIDADE
    }

    SistemaFila *-- "1" Fila
    SistemaFila ..> Senha : cria
    Fila o-- "0..*" Senha
    Fila --> ModoFila
    Senha --> "1" Cliente
    Senha --> "1" Servico
    Senha --> Prioridade
    Senha --> StatusSenha
    Atendente --> StatusAtendente
    Atendente ..> Atendimento : cria
    Atendimento --> "1" Senha
    Indicadores ..> Atendimento
    Indicadores ..> Senha
```

Além do modelo, o código tem mais três camadas:
- **Controllers** (`Controller/`): `SenhaController`, `AtendenteController`, `AtendimentoController`, `ServicoController` e `IndicadoresController`. As telas só conversam com eles.
- **DTOs** (`dto/`): objetos simples com os dados que os controllers devolvem para as telas.
- **DAOs** (`persistence/`): leem e gravam os arquivos CSV, cada um com sua interface (`ICliente`, `ISenha`, `IAtendente`, `IAtendimento`, `IServico`).

## Lógica de funcionamento

O Chamaê tem duas formas de organizar a fila, e a tela da Fila troca entre elas.

### FIFO (First In, First Out)

O primeiro cliente que chega é o primeiro a ser chamado, respeitando a ordem de chegada.

### Atendimento por prioridade

Os prioritários são chamados antes dos normais. Dentro de cada grupo, vale a ordem de chegada.

### Regras de negócio

1. O cliente é prioritário se for idoso, gestante, PcD ou lactante.
2. A numeração usa um contador só: N001, P002, N003… (N para normal, P para prioritário).
3. Só dá para chamar a próxima senha se houver atendente livre e senha aguardando.
4. Finalizar deixa a senha como concluída e o atendente livre.
5. Cancelar vale para uma senha que ainda está aguardando.
6. Cada atendente tem um guichê, que não se repete.
7. Não dá para excluir um atendente em atendimento ou que já tem atendimentos, nem um serviço que já tem senha emitida.
8. Espera = hora da chamada − hora da chegada. Duração = hora do fim − hora da chamada.
9. Taxa de conclusão = concluídas ÷ (concluídas + canceladas).

## Disciplinas integradas

O projeto busca integrar conhecimentos de diferentes disciplinas do semestre:

| Disciplina | Aplicação no projeto |
|---|---|
| Programação Orientada a Objetos | Criação de classes, objetos, métodos e relacionamentos. |
| Circuitos Digitais | Aplicação de lógica booleana nas regras de prioridade. |
| Fundamentos Matemáticos | Cálculo de médias, porcentagens e tempos de atendimento. |
| Sistemas Operacionais | Estudo de escalonamento e organização de tarefas. |

## Estrutura do projeto

```text
Chamae/
│
└── src/
    ├── Main.java
    │
    ├── Controller/
    │   ├── AtendenteController.java
    │   ├── AtendimentoController.java
    │   ├── IndicadoresController.java
    │   ├── SenhaController.java
    │   └── ServicoController.java
    │
    ├── service/
    │   ├── SistemaFila.java
    │   └── Indicadores.java
    │
    ├── model/
    │   ├── Atendente.java
    │   ├── Atendimento.java
    │   ├── Cliente.java
    │   ├── Fila.java
    │   ├── Senha.java
    │   └── Servico.java
    │
    ├── enums/
    │   ├── ModoFila.java
    │   ├── Prioridade.java
    │   ├── StatusAtendente.java
    │   └── StatusSenha.java
    │
    ├── dto/
    │   ├── AtendenteDTO.java
    │   ├── AtendimentoDTO.java
    │   ├── IndicadoresDTO.java
    │   ├── SenhaDTO.java
    │   └── ServicoDTO.java
    │
    ├── persistence/
    │   ├── AtendenteDAO.java, AtendimentoDAO.java, ClienteDAO.java,
    │   │   SenhaDAO.java, ServicoDAO.java
    │   └── IAtendente.java, IAtendimento.java, ICliente.java,
    │       ISenha.java, IServico.java
    │
    ├── visual/
    │   ├── TelaPrincipal.java
    │   ├── TelaEmitirSenha.java
    │   ├── TelaFila.java
    │   ├── TelaCadastroAtendentes.java
    │   ├── TelaCadastroServicos.java
    │   ├── TelaIndicadores.java
    │   └── PainelChamada.java
    │
    └── data/
        └── atendentes.csv, atendimentos.csv, clientes.csv,
            senhas.csv, servicos.csv
```

## Como executar

1. Abrir a pasta do projeto no NetBeans.
2. Rodar o projeto (a classe principal é `Main`).
3. Os dados ficam em `src/data`. O projeto já vem com dois serviços de exemplo (Consulta e Exame) e os outros arquivos vazios.

Os caminhos dos arquivos são relativos à pasta do projeto, por isso o sistema deve ser executado pelo NetBeans, a partir dela.

## Público-alvo

O sistema tem como cenário inicial clínicas, consultórios e laboratórios de pequeno e médio porte.

Entretanto, sua estrutura pode ser adaptada para outros estabelecimentos que precisam organizar filas e atendimentos presenciais.

## Limites do projeto

- A aplicação é desktop.
- Não depende de totens, sensores ou equipamentos físicos.
- Não tem como objetivo substituir prontuários eletrônicos ou sistemas médicos.
- Os dados usados nas demonstrações são fictícios.
- A espera estimada é informativa, não garantia de horário.

## Status do projeto

**Concluído — Projeto Integrador**

A primeira versão do Chamaê está pronta para a apresentação.

## Equipe de desenvolvimento

Projeto desenvolvido por estudantes do segundo semestre, como parte das atividades do Projeto Integrador.

- **Instituição:** [Senai Fatesg]
- **Curso:** [Engenharia de Software]
- **Integrantes:** [Gabriel Vinhal, Guilherme Ferreira, João Gabriel e Rafael Santos]

---

<p align="center">
   <strong>Chamaê</strong><br>
  Sua vez, sem complicação.
</p>
