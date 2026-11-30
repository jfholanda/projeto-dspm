# Arquitetura do Revysa

## Fluxo de dados

A interface e o domínio são compartilhados entre Android e Desktop. As rotas coletam estados dos ViewModels; os casos de uso aplicam regras; o contrato de repositório fica no domínio. A implementação combina a API pública de materiais com o cache e o estado local persistidos.

```mermaid
flowchart TD
    UI[Compose UI e rotas] -->|eventos e collectAsStateWithLifecycle| VM[ViewModels multiplataforma]
    VM --> UC[Casos de uso]
    UC --> Repo[Interface StudyRepository no domínio]
    Repo -. implementação .-> Data[DataStoreStudyRepository]
    Data -->|GET somente leitura| Ktor[Ktor Client e DTO Supabase]
    Data -->|catálogo, snapshot e atualização| Store[DataStore Preferences]
    Ktor --> Supabase[(Supabase study_materials)]
    Platform[Factories expect/actual] --> Ktor
    Platform --> Store
    Koin[Koin commonMain] --> VM
    Koin --> Repo
```

O fluxo de catálogo inicia com `Loading`. O repositório lê o DataStore e exibe o catálogo encontrado como `Success(isStale = true)` enquanto tenta atualizar pela rede. Uma resposta válida substitui o catálogo e é salva com o instante da atualização. Se a requisição falhar, o cache continua disponível e marcado como desatualizado; sem cache, a tela exibe erro recuperável. `NoConnection` e `InvalidResponse` têm mensagens diferentes e oferecem retentativa.

## Camadas e responsabilidades

- `domain/model`: materiais, capítulos, progresso, cartões, notas e estados do catálogo. Não importa Compose, Ktor, DataStore ou Koin.
- `domain/repository`: contrato assíncrono `StudyRepository`, com `Flow` para estado e mutações `suspend`.
- `domain/usecase`: consulta do catálogo, validação de operações, progresso, revisão espaçada e regras de estudo.
- `data/remote`: cliente Ktor, DTOs serializáveis separados de `StudyMaterial` e conversão explícita. A consulta Supabase usa `expectSuccess = true`, `ignoreUnknownKeys = true` e filtra materiais publicados.
- `data/local`: repositório que combina rede e cache. O DataStore grava o catálogo, `StudySnapshot` e horário da última atualização. Falhas de gravação preservam a resposta e as alterações atuais em memória.
- `presentation`: ViewModels recebem casos de uso por Koin e publicam estado imutável em `StateFlow`. A UI trata `Loading`, `Error`, `Empty` e `Success` por `when` exaustivo.
- Rotas e telas: coletam o estado e encaminham eventos. No Android a coleta usa `collectAsStateWithLifecycle`; no Desktop a implementação de plataforma usa `collectAsState`, com um proprietário de lifecycle para ViewModels.

## Persistência e privacidade

O aplicativo espera um catálogo público somente para leitura, com RLS e política anônima limitada a `is_published = true`. O responsável informou que a tabela e o RLS foram criados no projeto Supabase; a política de leitura, a carga dos três materiais e a consulta REST ainda aguardam aplicação e validação autenticadas. O app não escreve no Supabase e não envia dados pessoais. Login e cadastro continuam como demonstração. Cartões, notas, progresso, respostas do quiz e materiais salvos ficam apenas no DataStore local.

O Android usa o diretório privado do aplicativo (`filesDir/datastore`). Desktop grava no diretório de dados do usuário (`~/.local/share/revysa`). A URL e chave pública do Supabase são lidas de `local.properties`, que é ignorado pelo Git; o `sdk.dir` desse arquivo deve ser preservado. A chave administrativa `service_role` nunca deve ser usada pelo cliente.

## Gerenciamento de estado

`StateFlow` foi escolhido para publicar um valor atual, observável e imutável a cada ViewModel, incluindo quando a UI é recriada ou volta ao primeiro plano. O escopo do ViewModel acompanha a tela; I/O é feito em corrotinas `suspend`. Estado efêmero de entrada e apresentação, como o texto digitado ou o item selecionado, pode permanecer na UI; validação e mutações de domínio devem passar pelo ViewModel e pelos casos de uso.

Na Sprint 1, o estado de interação era mantido em `remember` e os dados estavam em memória. Isso simplificava a demonstração, mas não dava estado observável fora da composição nem sobrevivia ao encerramento do processo. `StateFlow` e ViewModels tornam as regras testáveis com Turbine, enquanto DataStore resolve a persistência offline sem introduzir um banco relacional para o catálogo pequeno e de leitura predominante.

## Revisão espaçada

Cada cartão guarda `intervalDays` e `nextReviewAtEpochMillis`. Cartões novos começam sem intervalo agendado e estão disponíveis para revisão. Após a avaliação, o caso de uso usa o intervalo anterior (ou um dia na primeira avaliação) e aplica:

| Avaliação | Próximo intervalo |
| --- | --- |
| Errei | 1 dia |
| Difícil | intervalo × 1,5 |
| Acertei | intervalo × 2 |
| Fácil | intervalo × 3 |

Intervalos fracionários são mantidos. O relógio é uma dependência injetada para permitir testes determinísticos. A fila contém cartões cujo horário de revisão chegou; após a avaliação, o cartão sai da fila atual e recebe uma próxima data.

## Limites conhecidos

- A configuração local do Supabase ainda precisa ser preenchida e a consulta REST pública validada antes da demonstração online.
- Login e cadastro não autenticam usuários; os dados pessoais de estudo não são sincronizados entre dispositivos.
- Os testes automatizados usam `MockEngine` e um DataStore temporário; não dependem do backend ao vivo.
- A suíte Desktop verifica a UI compartilhada; não substitui a verificação manual em aparelho Android.
