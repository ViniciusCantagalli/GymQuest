# 🏋️ GymQuest

Aplicativo Android desenvolvido para a disciplina **AC322A – Programação Mobile**.

## Objetivo do aplicativo

Muita gente começa a treinar e desiste em poucas semanas por falta de constância. O **GymQuest** transforma a rotina de exercícios e hábitos saudáveis em um **jogo de missões**: o usuário tem missões semanais (ir à academia 4 vezes, correr 10 km, beber água, dormir bem, perder peso de forma saudável…), registra o progresso de cada uma e, ao concluí-las, ganha **XP**, sobe de **nível** e desbloqueia **conquistas**.

O app não monta treinos nem dietas: ele acompanha **metas e constância**, com recompensas para manter a motivação.

## Telas

| Tela | O que faz |
|---|---|
| **Missões** (inicial) | Nível e barra de XP do jogador + lista de missões (`RecyclerView`) com progresso, recompensa e badges de dificuldade/categoria |
| **Detalhe da missão** | Descrição, progresso com botões **+** e **−**, recompensa, prazo e dica (opcional). Ao concluir, soma o XP e abre uma comemoração com o XP ganho, o novo nível (se subiu) e as conquistas desbloqueadas |
| **Perfil** | Avatar, nível, estatísticas (sequência, missões concluídas, XP total) e as últimas conquistas |
| **Conquistas** | Lista de todas as conquistas em um `Fragment`, com filtro Todas / Desbloqueadas / Bloqueadas. Tocar em uma conquista mostra como desbloqueá-la. Algumas são desbloqueadas durante o uso (ex.: concluir a missão Rumo à meta desbloqueia "Meta batida") |

Fluxo de navegação: `Missões → Detalhe` (o ID da missão é passado pela `Intent`) e `Missões → Perfil → Conquistas`.

## Como rodar o projeto localmente

**Pré-requisitos:** [Android Studio](https://developer.android.com/studio) atualizado (com o Android SDK 37 instalado) e um emulador ou celular com **Android 13 (API 33) ou superior**.

1. Clone o repositório:
   ```bash
   git clone https://github.com/ViniciusCantagalli/GymQuest.git
   ```
2. No Android Studio, vá em **File → Open** e selecione a pasta `GymQuest`.
3. Aguarde o **Gradle Sync** terminar (na primeira vez ele baixa as dependências).
4. Selecione um emulador ou celular e clique em **Run ▶**.

Também é possível compilar pelo terminal:
```bash
./gradlew assembleDebug        # gera o APK em app/build/outputs/apk/debug/
./gradlew testDebugUnitTest    # roda os testes das regras do jogo
```

O projeto **não usa chaves de API nem senhas**: não é preciso configurar nenhum arquivo `.env`.

## Bibliotecas utilizadas

Todas são bibliotecas oficiais do Android (Jetpack) ou do Google:

| Biblioteca | Para que é usada |
|---|---|
| `androidx.appcompat` | Base das `Activity`s (`AppCompatActivity`) com compatibilidade entre versões do Android |
| `androidx.core-ktx` | Funções Kotlin utilitárias (`isVisible`, `ContextCompat`, `WindowInsetsCompat`) |
| `androidx.activity-ktx` | `enableEdgeToEdge`, para desenhar o app atrás das barras do sistema |
| `androidx.fragment-ktx` | `Fragment` da tela de Conquistas e a função `commit { }` para adicioná-lo |
| `androidx.recyclerview` | Listas de missões e de conquistas |
| `com.google.android.material` | Componentes Material 3: `MaterialToolbar`, `MaterialButton`, `Chip`, `LinearProgressIndicator`, `Snackbar` |
| `junit` | Testes unitários das regras de progresso, XP e nível |

## Estrutura do código

```
app/src/main/java/com/viniciuscantagalli/gymquest/
├── model/          # data classes imutáveis e regras do jogo (Missao, Jogador, Conquista)
├── data/           # DadosMock: dados simulados (sem API ou banco nesta etapa)
└── ui/
    ├── Componentes.kt   # funções que preenchem os componentes XML reutilizáveis
    ├── missoes/         # tela inicial + adapter da lista
    ├── detalhe/         # detalhe da missão
    ├── perfil/          # perfil do jogador
    └── conquistas/      # Activity + Fragment + adapter das conquistas
```

Os modelos e as regras (`model/`) ficam separados das telas (`ui/`), para que possam ser reaproveitados na Etapa 2 (Jetpack Compose).

## Requisitos da Etapa 1 (Parcial)

| Requisito | Como foi atendido |
|---|---|
| Duas telas em Android Views com XML | 4 telas com `LinearLayout`, `FrameLayout`, `ScrollView`, `RecyclerView`, `TextView`, `MaterialButton`, `LinearProgressIndicator` |
| Navegação por `Intent` explícita com passagem de dados | `MissoesActivity → DetalheMissaoActivity` com o extra `missao_id` |
| ViewBinding e interação que atualiza a interface | Botões **+** e **−** atualizam progresso, porcentagem, barra, badges e XP; filtros de conquistas |
| Modelos imutáveis (`data class`) e valores opcionais | `Missao.avancar()`/`voltar()` retornam cópias (`copy`) ou `null`; `dica: String?` e `dataDesbloqueio: String?`; ID ausente na `Intent` é tratado |
| Dados simulados (mocks) | `DadosMock` |
| *Opcional:* apenas ViewBinding | Nenhum `findViewById` no projeto |
| *Opcional:* componentes XML reutilizáveis | `componente_badge.xml` e `item_conquista.xml` (inflados no código, com eventos de toque) e `componente_barra_xp.xml` (via `<include>`) |
| *Opcional:* interface em `Fragment` com ciclo de vida e ViewBinding | `ConquistasFragment`: binding criado em `onCreateView` e liberado em `onDestroyView`; filtro salvo em `onSaveInstanceState` e mantido ao girar a tela |

> Nesta etapa os dados ficam apenas em memória: ao fechar o app, o progresso volta ao estado inicial. A persistência local faz parte da Etapa 2.
