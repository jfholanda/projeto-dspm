# Revysa

Aplicativo de estudo ativo: leitura estruturada, destaques, notas, flashcards, quiz e acompanhamento de progresso.

Projeto individual de **João Felipe de Holanda**, Coorte B.

## Sprint 1 — fechamento em 20/10/2026

A interface compartilhada inclui Home, biblioteca pessoal/explorar com busca, disciplinas, materiais, capítulos, leitor, destaques/notas, criação e revisão de cartões, quiz, progresso, perfil e superfícies de login/cadastro.

As telas recebem estados e callbacks; os adaptadores de rota controlam os dados em memória e as ações. Há previews com dados fixos das 13 superfícies, incluindo estados vazios e erros. Os formulários configuram teclado e ações IME de acordo com o campo.

A navegação usa Navigation Compose com rotas tipadas, argumentos, grafo aninhado e deep links. O tema Material 3 oferece sistema/claro/escuro. A classe da janela é obtida por `currentWindowAdaptiveInfo().windowSizeClass`. Em janelas menores que 840 dp há navegação inferior; em janelas maiores, navegação lateral.

Na etapa de interface, os dados eram demonstrativos e ficavam em memória; login/cadastro validavam apenas a interface. A rubrica atual da Sprint 2 final exige substituir os dados demonstrativos por dados do backend e acrescentar persistência local offline. A autenticação e sincronização completa não são requisitos explícitos dessa rubrica.

## Sprint 2 — entrega final (30/11/2026)

O ajuste do professor definiu a Sprint 2 como entrega final do semestre, com prazo em **30/11/2026, 23h59**. A implementação desta branch usa ViewModels multiplataforma, `StateFlow`, Ktor Client para o catálogo Supabase e DataStore para o catálogo em cache e o progresso local. Login e cadastro são demonstrações; nenhum dado pessoal é enviado ao backend. O [plano de adequação](docs/planejamento-sprint-2-final.md) mantém os critérios, as evidências e as pendências da entrega. A arquitetura está em [docs/arquitetura.md](docs/arquitetura.md).

O catálogo remoto é somente leitura e deve retornar materiais publicados. A configuração Supabase fica em `local.properties`, fora do Git. O APK será anexado à [Release da Sprint 2](https://github.com/jfholanda/projeto-dspm/releases/tag/sprint-2-final-2026-11-30). **Vídeo de cinco minutos:** link a inserir após publicação não listada no YouTube.

## Executar

Pré-requisitos: **JDK 17**, Android SDK e acesso à internet para as dependências. O wrapper fornece Gradle 9.7.1. O projeto usa Kotlin 2.4.10, Compose Multiplatform 1.12.0 e AGP 9.3.3. Com o JDK, SDK, configuração local e primeira compilação, o roteiro abaixo leva menos de 15 minutos em uma máquina com dependências já disponíveis.

Instalar os pacotes Android e apontar `ANDROID_HOME` para o SDK (ou definir `sdk.dir` em `local.properties`, não versionado):

```bash
sdkmanager 'platforms;android-37.0' 'build-tools;36.0.0'
```

Em `local.properties` (arquivo ignorado pelo Git), preserve o `sdk.dir` existente e acrescente as duas propriedades abaixo, usando a Project URL e a chave pública anon/publishable do Supabase:

```properties
supabase.url=https://<project-ref>.supabase.co
supabase.anonKey=<public-anon-key>
```

O aplicativo usa a chave pública apenas no cliente. No SQL Editor do projeto Supabase, execute [`supabase/setup.sql`](supabase/setup.sql) para ativar RLS, limitar a leitura anônima a linhas com `is_published = true` e inserir/atualizar os materiais de demonstração. O script inclui os livros [Dive into Deep Learning](https://pt.d2l.ai/) e [Introdução à Ciência de Dados](https://jodavid.github.io/book_introducao_ds/index.html) como metadados, ordem de capítulos e URLs oficiais. O texto completo não é copiado para o Supabase: o leitor busca apenas o capítulo aberto e guarda esse capítulo no cache local para leituras seguintes. O app não precisa de escrita pública; não configure uma chave `service_role` nele. Sem conexão, o app usa o catálogo salvo e indica que está desatualizado; capítulos ainda não visitados precisam de conexão.

Para compilar a Release pelo GitHub Actions, configure também as variáveis de repositório `SUPABASE_URL` e `SUPABASE_ANON_KEY` em **Settings → Secrets and variables → Actions → Variables**. O workflow grava essas variáveis apenas no `local.properties` temporário do runner e falha se estiverem ausentes.

Executar Desktop:

```bash
./gradlew :composeApp:run
```

Gerar APK Android e JAR Desktop:

```bash
./gradlew assembleDebug desktopJar
```

O APK está em `composeApp/build/outputs/apk/debug/composeApp-debug.apk`. Para instalar em aparelho/emulador conectado:

```bash
adb install -r composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

## Testar

```bash
./gradlew ktlintCheck detekt
./gradlew allTests
```

Em Linux sem servidor gráfico, usar `xvfb-run -a ./gradlew allTests`. O CI executa `ktlintCheck`, `detekt`, `allTests`, `assembleDebug` e `desktopJar`, instalando as bibliotecas nativas necessárias aos testes Desktop. A suíte verifica ViewModels com Turbine, UI compartilhada, mapeamento HTTP e comportamento do cache; a validação manual no Android ainda deve cobrir execução online e em modo avião.

Relatório local de testes: `composeApp/build/reports/tests/desktopTest/index.html`. Capturas dos dois temas e larguras: `composeApp/build/reports/sprint-1/`. Para produzir o APK: `./gradlew assembleDebug`; o workflow de Release anexa o APK compilado do commit marcado.

## Capturas da interface compartilhada

[Celular claro](docs/imagens/sprint-1/celular-claro.png) · [Celular escuro](docs/imagens/sprint-1/celular-escuro.png) · [Desktop claro](docs/imagens/sprint-1/desktop-claro.png) · [Desktop escuro](docs/imagens/sprint-1/desktop-escuro.png).

Validação registrada para o fechamento da Sprint 1: `ktlintCheck`, `detekt`, `allTests`, APK e JAR concluídos no PR #44. A suíte preserva os testes de UI anteriores e cobre IME, retorno da busca, texto multilinha e limites de largura, além de previews e validação/contraste. Os resultados da implementação final estão sendo publicados no PR da Sprint 2.

## Demonstrar deep link

Android, com o aplicativo instalado:

```bash
adb shell am start -W -a android.intent.action.VIEW \
  -d 'revysa://material/design-software' br.ufrn.revysa
```

Desktop:

```bash
./gradlew :composeApp:run --args='revysa://material/design-software'
```

Materiais demonstrativos: `machine-learning`, `design-software`, `redes`, `dive-into-deep-learning` e `introducao-ciencia-dados`. Um ID inexistente mostra uma tela de recuperação.

## Vídeo e acessibilidade

[Guia do emulador Windows e previews](docs/emulador-windows-sprint-1.md). O Pixel 7/API 36 já está preparado, com TalkBack instalado. Isso não significa que a passagem humana com leitor de tela foi concluída.

**Vídeo de cinco minutos:** link pendente de publicação. A gravação deve mostrar o catálogo online, os estados de carregamento/sucesso/erro/vazio, o cache em modo avião, a arquitetura e os testes com CI verde. Seguir o [roteiro da Sprint 2](docs/roteiro-sprint-2.md) e inserir aqui o link não listado do YouTube após a publicação.

A implementação inclui rótulos, papéis, estados selecionados, áreas mínimas de 48 dp e testes de contraste. A passagem com leitor de tela e escala de fontes está em [acessibilidade-sprint-1.md](docs/acessibilidade-sprint-1.md), com os itens ainda não verificados explicitamente indicados.

## Estrutura

```text
composeApp/src/commonMain/   UI, ViewModels, domínio, Ktor e repositório/cache
composeApp/src/commonTest/   testes de ViewModel, rede, domínio e contraste
composeApp/src/desktopTest/  testes de interface compartilhada e DataStore
composeApp/src/androidMain/  Activity, Manifest, Ktor/OkHttp e DataStore Android
composeApp/src/desktopMain/  janela, Ktor/CIO e DataStore Desktop
config/detekt.yml            regras de análise Kotlin/Compose
.github/workflows/ci.yml     qualidade, testes e builds
```

## Documentação

- [Plano e auditoria de aderência da Sprint 2 final](docs/planejamento-sprint-2-final.md)
- [Registro da etapa arquitetural integrada](docs/planejamento-sprint-2.md)
- [Planejamento e checklist da Sprint 1](docs/planejamento-sprint-1.md)
- [Implementação, testes e limites da Sprint 1](docs/sprint-1.md)
- [Roteiro de demonstração](docs/roteiro-sprint-1.md)
- [Acessibilidade](docs/acessibilidade-sprint-1.md)
- [Emulador Windows](docs/emulador-windows-sprint-1.md)
- [Proposta do produto](docs/proposta.md)
- [PRD](PRD.md)
- [Registro de uso de IA](docs/uso-de-ia.md)
- [Planejamento da Sprint 0](docs/planejamento-sprint-0.md)
- [Backlog da Sprint 0](docs/backlog-sprint-0.md)
