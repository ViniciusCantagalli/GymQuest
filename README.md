# 🏋️ GymQuest

Aplicativo Android desenvolvido para a disciplina **AC322A – Programação Mobile**.

## Objetivo do aplicativo

Muita gente começa a treinar e desiste em poucas semanas por falta de constância. O **GymQuest** transforma a rotina de exercícios e hábitos saudáveis em um **jogo de missões**: o usuário tem missões semanais (ir à academia 4 vezes, correr 10 km, beber água, dormir bem, perder peso de forma saudável…), registra o progresso de cada uma e, ao concluí-las, ganha **XP**, sobe de **nível** e desbloqueia **conquistas**.

O app não monta treinos nem dietas: ele acompanha **metas e constância**, com recompensas para manter a motivação. O progresso fica salvo no celular, então nada se perde ao fechar o app.

## Telas

Toda a interface é feita em **Jetpack Compose** (sem layouts XML), em uma única `Activity`.

| Tela | O que faz |
|---|---|
| **Missões** (inicial) | Nível e barra de XP do jogador + lista de missões (`LazyColumn`) com progresso, recompensa e badges de dificuldade/categoria |
| **Detalhe da missão** | Descrição, progresso com botões **+** e **−**, recompensa, prazo e dica (opcional). Ao concluir, soma o XP e abre uma comemoração com o XP ganho, o novo nível (se subiu) e as conquistas desbloqueadas |
| **Perfil** | Avatar, nível, estatísticas (sequência, missões concluídas, XP total), as últimas conquistas e a opção de restaurar os dados iniciais |
| **Conquistas** | Lista de todas as conquistas (`LazyColumn`), com filtro Todas / Desbloqueadas / Bloqueadas. Tocar em uma conquista mostra como desbloqueá-la |

Fluxo de navegação: `Missões → Detalhe` (o ID da missão vai como argumento da rota) e `Missões → Perfil → Conquistas`.

## Pré-requisitos

- [Android Studio](https://developer.android.com/studio) atualizado, com o **Android SDK 37** instalado.
- Um emulador ou celular com **Android 13 (API 33) ou superior**.
- Conexão com a internet na primeira compilação (para o Gradle baixar as dependências).

## Como compilar e executar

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
./gradlew testDebugUnitTest    # roda os testes das regras do jogo e da serialização
```

O projeto **não usa chaves de API, senhas nem qualquer outra credencial**: não é preciso criar `secrets.properties` nem configurar nada além dos passos acima.

## Bibliotecas utilizadas

| Biblioteca | Para que é usada |
|---|---|
| Jetpack Compose (`ui`, `material3`, `ui-tooling-preview`) | Toda a interface do app e os `@Preview` das telas |
| `androidx.activity-compose` | `setContent { }` na `MainActivity` e `enableEdgeToEdge` |
| `androidx.navigation3` (`runtime` e `ui`) | Navegação entre as telas com **Navigation 3** (`NavDisplay`, rotas e back stack) |
| `androidx.lifecycle-viewmodel-compose` | `ViewModel` que guarda o estado das telas (`viewModel()`) |
| `androidx.lifecycle-runtime-compose` | `collectAsStateWithLifecycle()` para observar o `StateFlow` do `ViewModel` |
| `kotlinx-serialization-json` | Converter os dados do jogo de/para JSON (ler os dados iniciais e salvar o progresso) |
| `androidx.core-ktx` | Funções Kotlin utilitárias do Android |
| `junit` | Testes unitários das regras de progresso, XP, nível, conquistas e da serialização |

## Arquitetura e estrutura do código

```
app/src/main/
├── assets/dados_iniciais.json   # missões e conquistas iniciais (JSON)
└── java/com/viniciuscantagalli/gymquest/
    ├── MainActivity.kt          # a única Activity: só chama o GymQuestApp()
    ├── model/                   # data classes imutáveis e regras do jogo (Missao, Jogador, Conquista, RegrasDoJogo)
    ├── data/                    # RepositorioGymQuest: lê e salva o JSON com coroutines
    └── ui/
        ├── Navegacao.kt         # rotas e NavDisplay (Navigation 3)
        ├── GymQuestViewModel.kt # estado das telas e ações do usuário
        ├── GymQuestUiState.kt   # estados: Carregando, Erro, Sucesso
        ├── Componentes.kt       # componentes reutilizáveis (cards, badges, barra de XP, telas de carregando/erro/vazio)
        ├── theme/               # cores e tema do app
        ├── missoes/  detalhe/  perfil/  conquistas/   # uma pasta por tela
```

O fluxo de dados é sempre o mesmo: a tela mostra o `uiState` do `ViewModel` → o usuário toca em um botão → a tela chama uma função do `ViewModel` → o `ViewModel` cria um novo estado (as `data class` são imutáveis) e salva o progresso em segundo plano → a tela é redesenhada sozinha.

## Requisitos da avaliação final (Jetpack Compose)

| Item | Como foi atendido |
|---|---|
| Pelo menos três telas conectadas, tudo em Compose, sem XML | 4 telas em Compose (Missões, Detalhe, Perfil, Conquistas); a pasta `res/layout` não existe mais |
| Lista com `LazyRow` ou `LazyColumn` | `LazyColumn` nas telas de Missões e de Conquistas |
| `ViewModel` gerenciando o estado e as ações | `GymQuestViewModel` com `StateFlow`: carregar, avançar/voltar progresso, fechar comemoração, restaurar dados |
| Operação assíncrona com coroutines | `RepositorioGymQuest` lê e salva o JSON com funções `suspend` em `Dispatchers.IO`, chamadas pelo `viewModelScope.launch` |
| Feedback para cada estado | **Carregando** (indicador + texto), **erro** (mensagem + "Tentar de novo" e "Restaurar dados iniciais"), **sucesso** (conteúdo), **lista vazia** (mensagem nas listas de missões e conquistas) e aviso se não for possível salvar |
| Navigation 3 em uma única `Activity` | `MainActivity` + `NavDisplay` com rotas `@Serializable` (`RotaMissoes`, `RotaDetalhe(missaoId)`, `RotaPerfil`, `RotaConquistas`) |
| Valores opcionais (`String?`, `Int?`) | `Missao.dica: String?` (card só aparece se existir), `Conquista.dataDesbloqueio: String?` (null = bloqueada), `Comemoracao.novoNivel: Int?` (null = não subiu de nível), `buscarMissao()` retorna `Missao?` (ID inexistente mostra "Missão não encontrada") |
| `kotlinx.serialization` | Desserializa `dados_iniciais.json` e o progresso salvo; serializa o progresso a cada mudança (`progresso.json`); as rotas da navegação também são `@Serializable` |
| Dados sensíveis fora do GitHub | O app não usa nenhuma chave, senha ou credencial |
| Dados sensíveis fora do Logcat | O app não escreve nada no Logcat (nenhum `Log`/`println`) |

> A versão da Etapa 1 (Android Views com XML) continua no histórico do Git, no commit `2032234`.
