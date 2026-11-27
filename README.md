# Cabe no bolso — Planejador de despesas compartilhadas

Aplicação Java Swing para planejar despesas de um passeio em grupo: cadastra participantes e orçamentos, despesas fixas ou por pessoa, faz o rateio com precisão de centavos, mostra quem estourou o orçamento e salva/recupera o planejamento em arquivo. Inclui o **simulador de alternativas** (objetivo extra).

**Disciplina:** N685 – Programação Orientada a Objetos
**Autor:** Kayque Sousa Dos Santos (matrícula 2415503)

## Requisitos

- **JDK 17 ou superior** (testado com OpenJDK 21). Nenhuma dependência externa.

## Organização das pastas

```
src/cabenobolso/
  Main.java                 ponto de entrada (monta o MVC)
  model/                    MODELO: Planejamento, Participante, Despesa (abstrata),
                            DespesaFixa, DespesaPorPessoa, TipoDespesa, ValidacaoException
  controller/               CONTROLADOR: PlanejamentoController
  view/                     VISÃO (Swing): JanelaPrincipal e abas
  persistence/              Persistencia (interface), ArquivoPersistencia (serialização)
  simulator/                SimuladorAlternativas, ResultadoSimulacao (objetivo extra)
  util/                     Dinheiro (conversão e formatação em centavos)
test/cabenobolso/
  TestesReferencia.java     testes automatizados dos casos do enunciado
  GerarExemplo.java         gera dados/passeio-turma.cnb
dados/passeio-turma.cnb     arquivo de exemplo com o caso de referência
docs/                       diagrama UML, prints e evidências
```

## Compilar e executar

Linux/macOS:
```bash
javac --release 17 -encoding UTF-8 -d out $(find src test -name "*.java")
java -cp out cabenobolso.Main
```

Windows (PowerShell):
```powershell
javac --release 17 -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src,test).FullName
java -cp out cabenobolso.Main
```

No IntelliJ/Eclipse/NetBeans: marque `src` e `test` como pastas de código-fonte e execute `cabenobolso.Main`.

## Como usar

1. **Participantes**: informe código, nome e orçamento → *Cadastrar*. Selecione na tabela para alterar ou excluir.
2. **Despesas**: descrição, tipo (Fixa / Por pessoa), valor e marque os participantes → *Incluir*. Selecione uma linha para editar ou excluir.
3. **Resumo**: valor de cada pessoa em cada despesa, total individual, orçamento, situação e custo total.
4. **Arquivo → Salvar / Abrir**: grava e recupera o planejamento (`.cnb`). Para ver o caso de referência, abra `dados/passeio-turma.cnb`.
5. **Simulador (extra)**: na aba Despesas, marque cada despesa como essencial ou opcional com prioridade → *Aplicar à selecionada*; depois clique em *Simular alternativas*.

## Reproduzir os testes

```bash
java -cp out cabenobolso.TestesReferencia
```
Saída esperada no final: `Resultado: 66 aprovados, 0 reprovados.` (ver `docs/saida-testes.txt`).

Casos cobertos: caso principal da seção 4, centavos no rateio (R$ 100,00 / 3), entradas inválidas sem alterar o estado, alteração de orçamento, exclusão de despesa, exclusão de participante vinculado, salvar e reiniciar, arquivo ausente/inválido preservando o planejamento em uso, simulador (com e sem solução).

Para gerar novamente o arquivo de exemplo: `java -cp out cabenobolso.GerarExemplo`.

## Decisões principais

- **Dinheiro em centavos (`long`)**: evita os erros de arredondamento de `double`. No rateio fixo, os centavos restantes vão um a um para os participantes de menor código.
- **Coleções**: `TreeMap<Integer, Participante>` (código único, busca rápida e ordem crescente de código, exigida pelo rateio); `ArrayList<Despesa>` (ordem de cadastro e acesso por índice para editar/excluir); `Map<Integer, Long>` para o rateio.
- **Validação antes de alterar**: cada operação monta e valida o novo objeto antes de mexer no estado; se der erro, nada muda.
- **Persistência**: serialização do objeto `Planejamento` inteiro (um único grafo), então os vínculos despesa↔participante voltam como as mesmas instâncias, sem duplicar. Gravação em arquivo temporário + `move` para não corromper o arquivo anterior. Fluxos fechados com *try-with-resources*.
- **Simulador**: força bruta sobre as 2ⁿ combinações de opcionais (n ≤ 10 → no máximo 1024), garantindo a maior soma de prioridades dentro de todos os orçamentos. Não altera o planejamento original.
