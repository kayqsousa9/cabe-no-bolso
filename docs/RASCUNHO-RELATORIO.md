# Cabe no bolso — Planejador de despesas compartilhadas

**Autor:** Kayque Sousa Dos Santos – 2415503
**Repositório:** [link do GitHub]
**Objetivo:** desenvolver uma aplicação Java com interface Swing para planejar despesas compartilhadas de um passeio, calculando quanto cada participante gastará e se os valores respeitam seu orçamento.

> ⚠️ Rascunho para a equipe revisar e reescrever com as próprias palavras. Troquem os [colchetes], incluam o cenário próprio da equipe e as capturas de tela. O professor exige que a equipe entenda e conduza o projeto.

## 1 Apresentação

**Problema:** em passeios em grupo, algumas despesas são divididas entre todos e outras só entre parte do grupo; umas têm valor fixo (transporte) e outras são cobradas por pessoa (ingresso). Fazer essas contas à mão gera erros e dificulta saber quem vai estourar o orçamento.
**Público:** estudantes e grupos de amigos que organizam passeios com orçamento limitado.
**Escopo:** um planejamento por vez; cadastro de participantes e despesas, rateio, resumo, salvamento em arquivo e simulador de alternativas (extra).
**Cenário da equipe:** [descrever o passeio fictício da equipe, ex.: ida à Praia de Cumbuco com 5 pessoas].

## 2 Modelagem e organização

**Figura 1 – Diagrama de classes UML.** [Inserir imagem gerada a partir de docs/diagrama-classes.md]

**Responsabilidades:**
- `Planejamento`: raiz do modelo; guarda participantes e despesas, valida e calcula totais.
- `Participante`: código único, nome e orçamento (atributos privados; alteração só pelo planejamento, com validação).
- `Despesa` (abstrata): descrição, valor, participantes; método abstrato `calcularRateio()`.
- `DespesaFixa` / `DespesaPorPessoa`: sobrescrevem `calcularRateio()`.
- `Persistencia` (interface) / `ArquivoPersistencia`: salvar e carregar.
- `PlanejamentoController`: ponte entre as telas e o modelo.
- Pacote `view`: `JanelaPrincipal` com abas Participantes, Despesas, Resumo e Simulador.

**Relações:** composição Planejamento–Participante e Planejamento–Despesa (1 para 0..\*); agregação Despesa–Participante (0..\* para 1..\*); herança Despesa → subclasses; realização Persistencia → ArquivoPersistencia.

**MVC – caminho de uma ação:** o usuário clica em *Incluir* na aba Despesas → `DespesasPanel` envia texto e participantes marcados para `PlanejamentoController.incluirDespesa()` → o controlador converte o valor para centavos e chama `Planejamento.adicionarDespesa()` → o modelo valida e cria `DespesaFixa` ou `DespesaPorPessoa` → se der certo, o controlador notifica os ouvintes e todas as abas se atualizam; se der erro, uma `ValidacaoException` volta até a tela e aparece numa mensagem.

## 3 Implementação

- **Funcionalidades:** as cinco obrigatórias (participantes, despesas, rateio, resumo, persistência) e o simulador.
- **Cálculos:** valores em centavos (`long`). Rateio fixo: `base = valor / n` e `resto = valor % n`; os `resto` primeiros participantes, em ordem crescente de código, recebem +1 centavo. Por pessoa: cada selecionado paga o valor unitário. O total individual soma `getContribuicao()` de todas as despesas (quem não participa contribui zero).
- **Validações:** orçamento ≥ 0; despesa > 0; campos vazios, códigos duplicados, participantes repetidos ou inexistentes e textos não numéricos são recusados com mensagem, sem alterar o estado. Exclusão de participante com despesas vinculadas é bloqueada.
- **Coleções:** `TreeMap<Integer, Participante>` (código único e ordem crescente); `ArrayList<Despesa>` (ordem de cadastro, acesso por índice); `LinkedHashMap<Integer, Long>` no rateio.
- **Persistência:** serialização do `Planejamento` com `serialVersionUID` em todas as classes de dados; *try-with-resources*; arquivo temporário para não corromper o anterior; mensagens para arquivo ausente, inválido ou de versão incompatível.

## 4 Testes e resultados

**Tabela 1 – Caso principal: valores obtidos pela aplicação (iguais aos esperados)**

| Pessoa | Transporte | Almoço | Atividade | Sobremesa | Total | Situação |
|---|---|---|---|---|---|---|
| Ana | 30,00 | 20,00 | 15,00 | 10,00 | 75,00 | Excede em R$ 5,00 |
| Bruno | 30,00 | 20,00 | 0,00 | 10,00 | 60,00 | Dentro (igual ao limite) |
| Carla | 30,00 | 20,00 | 15,00 | 10,00 | 75,00 | Excede em R$ 5,00 |

Custo total: R$ 210,00. **Figura 2** – [captura da aba Resumo].

**Tabela 2 – Testes adicionais** (executados em `TestesReferencia`; 66 verificações, 0 falhas)

| Cenário | Entrada | Esperado | Obtido | Evidência |
|---|---|---|---|---|
| Centavos no rateio | Fixa R$ 100,00 para códigos 1, 2, 3 | 33,34 / 33,33 / 33,33; soma 100,00 | Igual | saida-testes.txt |
| Entrada inválida | sem participantes; valor −5; valor 0; descrição vazia; código duplicado | Recusar com mensagem, sem alterar | Recusado; 4 despesas e R$ 210,00 mantidos | saida-testes.txt, Fig. 3 |
| Alteração de orçamento | Ana → R$ 80,00 | Custo 75,00, dentro | Igual | saida-testes.txt |
| Exclusão de despesa | Remover atividade recreativa | R$ 60,00 cada; total R$ 180,00 | Igual | saida-testes.txt |
| Salvar e reiniciar | Salvar caso principal, reabrir | Mesmos dados, sem duplicar | 3 participantes, 4 despesas, R$ 210,00 | saida-testes.txt |
| Problema no arquivo | Arquivo ausente / texto qualquer | Mensagem; planejamento em uso mantido | Igual | saida-testes.txt |
| Simulador | Transporte e almoço essenciais; atividade prior. 3; sobremesa prior. 1 | Retirar sobremesa; 65 / 50 / 65; total 180 | Igual | Fig. 4 |
| Simulador sem solução | Orçamento de Ana R$ 40,00 | Sem solução; essenciais R$ 50,00 (excede 10,00) | Igual | saida-testes.txt |
| [Cenário da equipe] | [...] | [...] | [...] | [...] |

## 5 Avaliação e melhorias

- **Decisões de POO:** encapsulamento (atributos privados; `alterar()` com visibilidade de pacote, só o `Planejamento` muda participantes); herança e polimorfismo no rateio; interface de persistência usada pelo controlador.
- **Dificuldades e correções:** [relatar o que a equipe enfrentou, ex.: valores em `double` geravam 33,333…, o que levou à troca por centavos; a edição de despesa precisava validar antes de substituir].
- **Comparação com o caso de referência:** sem divergências nos valores da seção 4.
- **Limitações:** um planejamento por vez; arquivo binário (não legível por humanos); nomes de despesa podem se repetir.
- **Melhorias:** exportar o resumo em PDF/CSV; desfazer operações; testes com JUnit; suporte a pagamentos já feitos (quem deve a quem).
- **Simulador:** força bruta em 2ⁿ combinações (n ≤ 10 → até 1024), garantindo o ótimo; mostra antes/depois sem alterar o original.

**Contribuição:** Kayque Sousa Dos Santos – implementação, integração, validação e documentação.

## Referências

DEITEL, Paul; DEITEL, Harvey. **Java: como programar**. 10. ed. São Paulo: Pearson, 2017.
ORACLE. **Java Platform, Standard Edition 17 API Specification**. Disponível em: https://docs.oracle.com/en/java/javase/17/docs/api/. Acesso em: [data].
ORACLE. **Creating a GUI With Swing (The Java Tutorials)**. Disponível em: https://docs.oracle.com/javase/tutorial/uiswing/. Acesso em: [data].
[Material da disciplina N685 – Programação Orientada a Objetos.]
[Ferramenta de IA utilizada como apoio na geração de código, conforme permitido no enunciado.]
