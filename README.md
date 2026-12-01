# AbilityJoias

Plugin para Paper 1.21.x com 10 joias, cada uma com uma habilidade passiva
(sempre ativa) e uma habilidade ativa (acionada com **clique direito
segurando uma espada**, enquanto a joia estiver equipada).

## Como compilar

Requisitos: **Java 21** e **Maven** instalados.

```bash
mvn clean package
```

O arquivo final estará em `target/AbilityJoias.jar`. Copie esse `.jar`
para a pasta `plugins/` do seu servidor Paper 1.21.x.

## Comandos

| Comando | Descrição | Permissão |
|---|---|---|
| `/joia menu` | Abre o menu para equipar/desequipar joias | qualquer jogador |
| `/joia give <jogador> <joia>` | Dá uma joia a um jogador | operador |

IDs das joias para o `/joia give`: `rubi`, `topazio`, `onix`, `ametista`,
`esmeralda`, `safira`, `gelo`, `citrino`, `obsidiana`, `diamante`.

Exemplo: `/joia give Notch rubi`

## Regras implementadas

- Apenas **1 joia equipada por vez** por jogador (equipar uma nova
  desequipa automaticamente a anterior, devolvendo-a ao inventário).
- A joia só pode ser obtida via `/joia give` (comando de operador).
- Ao **morrer**, a joia equipada é dropada no chão e o jogador fica sem
  joia equipada — quem pegar o item pode equipá-la pelo `/joia menu`.
- Habilidade ativa tem **cooldown individual por joia** (15 a 25s,
  configurado em `GemType.java`).
- Estado de joias equipadas é salvo em `plugins/AbilityJoias/data.yml`
  e recarregado ao reiniciar o servidor.

## Estrutura do código

```
com.joias.plugin
├── JewelsPlugin.java          # classe principal
├── gems/
│   ├── GemType.java           # definição das 10 joias
│   ├── GemItemFactory.java    # cria os itens físicos das joias
│   └── AbilityExecutor.java   # lógica de cada habilidade ativa
├── manager/
│   └── GemManager.java        # estado: equipadas, cooldowns, persistência
├── listeners/
│   ├── ActiveAbilityListener.java  # clique direito + espada
│   ├── PassiveTask.java            # passivas contínuas (tick 1s)
│   ├── PassiveEventListener.java   # passivas reativas a eventos
│   └── DeathListener.java          # drop da joia ao morrer
├── gui/
│   ├── GemGUI.java             # monta o menu
│   └── GemGUIListener.java     # trata cliques no menu
└── commands/
    └── JoiaCommand.java        # /joia give | /joia menu
```

## Personalização rápida

- **Dano, cura, duração de efeitos**: ajuste os valores dentro de
  `AbilityExecutor.java` (ex.: `target.damage(6.0, player)`).
- **Cooldowns**: altere o último parâmetro de cada joia em `GemType.java`.
- **Ícones dos itens**: altere o `Material` de cada joia em `GemType.java`.
