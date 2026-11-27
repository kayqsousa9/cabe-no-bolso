# Diagrama de classes (UML)

Cole o bloco abaixo em https://mermaid.live para exportar como PNG e usar no relatório.
O GitHub também renderiza este bloco automaticamente.

```mermaid
classDiagram
    direction LR

    class Planejamento {
        -String nome
        -Map~Integer,Participante~ participantes
        -List~Despesa~ despesas
        -boolean marcadoParaRevisao
        +adicionarParticipante(int, String, long) Participante
        +alterarParticipante(int, String, long) void
        +removerParticipante(int) void
        +buscarParticipante(int) Participante
        +adicionarDespesa(TipoDespesa, String, long, List~Integer~) Despesa
        +editarDespesa(int, TipoDespesa, String, long, List~Integer~) void
        +removerDespesa(int) void
        +totalIndividual(int) long
        +custoTotal() long
        +excedente(int) long
        +algumExcedeOrcamento() boolean
    }

    class Participante {
        -int codigo
        -String nome
        -long orcamentoCentavos
        +getCodigo() int
        +getNome() String
        +getOrcamentoCentavos() long
        ~alterar(String, long) void
        +compareTo(Participante) int
    }

    class Despesa {
        <<abstract>>
        -String descricao
        -long valorCentavos
        -List~Participante~ participantes
        -boolean essencial
        -int prioridade
        +calcularRateio()* Map~Integer,Long~
        +getTipo()* String
        +getCustoTotal() long
        +getContribuicao(int) long
        +envolve(Participante) boolean
        +setClassificacao(boolean, int) void
    }

    class DespesaFixa {
        +calcularRateio() Map~Integer,Long~
        +getTipo() String
    }

    class DespesaPorPessoa {
        +calcularRateio() Map~Integer,Long~
        +getTipo() String
    }

    class TipoDespesa {
        <<enumeration>>
        FIXA
        POR_PESSOA
        +criar(String, long, List~Participante~) Despesa
    }

    class Persistencia {
        <<interface>>
        +salvar(Planejamento, File) void
        +carregar(File) Planejamento
    }

    class ArquivoPersistencia {
        +salvar(Planejamento, File) void
        +carregar(File) Planejamento
    }

    class PlanejamentoController {
        -Planejamento planejamento
        -Persistencia persistencia
        -SimuladorAlternativas simulador
        -List~Ouvinte~ ouvintes
        +cadastrarParticipante(String, String, String) void
        +incluirDespesa(TipoDespesa, String, String, List~Integer~) void
        +editarDespesa(int, TipoDespesa, String, String, List~Integer~) void
        +excluirDespesa(int) void
        +salvar(File) void
        +carregar(File) void
        +simular() ResultadoSimulacao
    }

    class JanelaPrincipal
    class ParticipantesPanel
    class DespesasPanel
    class ResumoPanel
    class SimuladorPanel

    class SimuladorAlternativas {
        +simular(Planejamento) ResultadoSimulacao
    }
    class ResultadoSimulacao

    Planejamento "1" *-- "0..*" Participante : possui
    Planejamento "1" *-- "0..*" Despesa : possui
    Despesa "0..*" o-- "1..*" Participante : envolve
    Despesa <|-- DespesaFixa
    Despesa <|-- DespesaPorPessoa
    TipoDespesa ..> Despesa : cria
    Persistencia <|.. ArquivoPersistencia
    PlanejamentoController --> "1" Planejamento
    PlanejamentoController --> "1" Persistencia
    PlanejamentoController --> "1" SimuladorAlternativas
    SimuladorAlternativas ..> ResultadoSimulacao
    JanelaPrincipal *-- ParticipantesPanel
    JanelaPrincipal *-- DespesasPanel
    JanelaPrincipal *-- ResumoPanel
    JanelaPrincipal *-- SimuladorPanel
    JanelaPrincipal --> PlanejamentoController
    ParticipantesPanel --> PlanejamentoController
    DespesasPanel --> PlanejamentoController
    ResumoPanel --> PlanejamentoController
    SimuladorPanel --> PlanejamentoController
```

## Justificativa das relações

- **Planejamento ◆— Participante / Despesa (composição, 1 para 0..\*)**: participantes e despesas só existem dentro de um planejamento; ao criar um novo planejamento, os anteriores são descartados.
- **Despesa ◇— Participante (agregação, 0..\* para 1..\*)**: a despesa referencia participantes que pertencem ao planejamento. Toda despesa tem pelo menos 1 participante; um participante pode estar em várias despesas. Por isso não se pode excluir participante com despesas vinculadas.
- **Despesa ← DespesaFixa / DespesaPorPessoa (herança)**: `calcularRateio()` é abstrato e cada subclasse o sobrescreve. `Planejamento.totalIndividual()` percorre `List<Despesa>` sem saber o tipo concreto (polimorfismo).
- **Persistencia ⇠ ArquivoPersistencia (realização)**: o controlador depende só da interface; trocar serialização por JSON/CSV não exige mudar o controlador.
- **MVC**: as telas (view) só chamam o controlador; o controlador converte texto e chama o modelo; o modelo valida e calcula. O padrão Observer (`Ouvinte`) faz as abas se atualizarem após cada operação.
