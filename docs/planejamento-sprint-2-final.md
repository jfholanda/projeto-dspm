# Plano de adequação — Sprint 2 (entrega final)

**Referência:** repositório oficial DIM0524, atualizado em 18/11/2026. A Sprint 2 é a entrega final do semestre; prazo publicado: **30/11/2026, 23h59**. Este plano substitui os antigos planos locais de Sprint 3 e Entrega Final.

Fontes: [guia da Sprint 2](https://github.com/fmarquesfilho/sistemas-moveis-2026-2/blob/main/docs/SPRINT-2.md), [tarefas](https://github.com/fmarquesfilho/sistemas-moveis-2026-2/blob/main/docs/SPRINT-2-TAREFAS.md), [rubricas](https://github.com/fmarquesfilho/sistemas-moveis-2026-2/blob/main/docs/RUBRICAS.md) e [cronograma](https://github.com/fmarquesfilho/sistemas-moveis-2026-2/blob/main/docs/CRONOGRAMA.md).

## Aderência atual

Auditoria estática da `main` em 19/11/2026. “Parcial” significa que há implementação relacionada, mas falta cobrir o requisito completo ou demonstrar sua evidência final.

| Critério oficial | Peso | Situação | Evidência e lacuna |
|---|---:|---|---|
| Estado e arquitetura | 25% | Implementado; CI da PR verde | `StudyViewModel`, `LibraryViewModel` e `AuthViewModel` cobrem os fluxos de dados, revisão, quiz e formulários; Koin injeta as dependências em `commonMain`. O domínio não importa Compose nem infraestrutura. Android coleta com `collectAsStateWithLifecycle`; Desktop usa o coletor correspondente à plataforma. |
| Estados de interface | 15% | Implementado no código | `UiState` e `CatalogState` distinguem carregamento, erro, vazio e sucesso; as rotas usam `when` exaustivo e oferecem retentativa. `NO_CONNECTION` e `INVALID_RESPONSE` geram mensagens distintas. |
| Dados reais e erro de rede | 25% | Backend provisionado; consulta REST validada; verificação Android online pendente | Ktor Client, DTO separado, mapeamento, permissão `INTERNET` e testes `MockEngine` passaram no CI. O responsável confirmou RLS e policy `SELECT` para `anon` somente quando `is_published = true`, carregou os três materiais e validou localmente a consulta REST anônima com HTTP 200: `design-software`, `machine-learning` e `redes`. `local.properties` está configurado localmente e ignorado pelo Git. Falta confirmar a consulta pelo app Android. |
| Persistência local | 10% | Implementado; verificação Android pendente | DataStore guarda catálogo, snapshot e horário de atualização. O cache reaparece como desatualizado; sem cache há erro recuperável. Testes cobrem reabertura, modo sem rede e falha de gravação. |
| Testes | 15% | CI da PR e `main` verdes | A suíte tem mais de cinco testes de ViewModel com Turbine e mais de cinco testes de interface, além de MockEngine e DataStore. `desktopTest` concluiu 54 testes localmente. O CI da PR #49 e o CI acionado em `main` passaram `ktlintCheck`, `detekt`, `allTests`, `assembleDebug` e `desktopJar`; a issue [#48](https://github.com/jfholanda/projeto-dspm/issues/48) foi fechada com esses resultados. |
| App e documentação | 10% | Release publicada; verificação Android manual pendente | README e `docs/arquitetura.md` cobrem backend, cache e execução. A [Release da Sprint 2](https://github.com/jfholanda/projeto-dspm/releases/tag/sprint-2-final-2026-11-30) contém `composeApp-debug.apk`; a segunda tentativa do workflow concluiu a compilação e publicação. Falta percorrer manualmente o app Android online/offline. |
| Comunicação | componente separado | Pendente | O vídeo de 5 minutos não foi publicado/confirmado. Preparar demonstração real, escolhas técnicas e participação do integrante na *daily meeting* de 23 ou 25/11. |
| Atividade no repositório | componente separado | Parcial | Os [PRs #49](https://github.com/jfholanda/projeto-dspm/pull/49), [#50](https://github.com/jfholanda/projeto-dspm/pull/50), [#51](https://github.com/jfholanda/projeto-dspm/pull/51) e [#52](https://github.com/jfholanda/projeto-dspm/pull/52) foram integrados em `main`; issues #21–26, #45 e #48 estão fechadas. A consulta REST de #46 foi validada localmente; #46 ainda aguarda conferência Android online, #47 aguarda verificação Android offline e #27 aguarda vídeo e passagem manual no Android. |

O status acima foi atualizado em 30/11/2026. O workspace não possui o Android SDK no caminho apontado por `sdk.dir`; as PRs #49, #51 e os respectivos CIs em `main` confirmaram `assembleDebug`, testes e análise estática no GitHub Actions. A primeira tentativa do workflow de Release falhou por falta das variáveis de Actions; após o responsável cadastrá-las, a [segunda tentativa concluiu com sucesso](https://github.com/jfholanda/projeto-dspm/actions/runs/46459766925) e publicou o APK na [Release da Sprint 2](https://github.com/jfholanda/projeto-dspm/releases/tag/sprint-2-final-2026-11-30). `local.properties` contém a Project URL e a chave pública `anon`, preserva `sdk.dir` e permanece ignorado pelo Git. O responsável validou localmente a consulta REST anônima: HTTP 200 e os três materiais publicados retornados. A conferência no app Android e o vídeo ainda estão pendentes.

## Cartões e PR

As tarefas oficiais T2–T11 estão associadas às issues já existentes e às novas issues atribuídas ao responsável individual:

| Tarefa | Issue(s) |
|---|---|
| T2–T3 — ViewModels e estados selados | [#23](https://github.com/jfholanda/projeto-dspm/issues/23) |
| T4 — camadas e Koin | [#21](https://github.com/jfholanda/projeto-dspm/issues/21), [#22](https://github.com/jfholanda/projeto-dspm/issues/22), [#24](https://github.com/jfholanda/projeto-dspm/issues/24) |
| T5 — Ktor e catálogo Supabase | [#46](https://github.com/jfholanda/projeto-dspm/issues/46) |
| T6 — falhas de rede | [#45](https://github.com/jfholanda/projeto-dspm/issues/45) |
| T7 — DataStore/offline | [#47](https://github.com/jfholanda/projeto-dspm/issues/47) |
| T8 — testes de ViewModel | [#25](https://github.com/jfholanda/projeto-dspm/issues/25) |
| T9 — testes de UI e CI | [#48](https://github.com/jfholanda/projeto-dspm/issues/48) |
| T10 — documentação, APK e evidências | [#26](https://github.com/jfholanda/projeto-dspm/issues/26), [#27](https://github.com/jfholanda/projeto-dspm/issues/27) |
| T11 — vídeo | [#27](https://github.com/jfholanda/projeto-dspm/issues/27) |

Os [PRs #49](https://github.com/jfholanda/projeto-dspm/pull/49), [#50](https://github.com/jfholanda/projeto-dspm/pull/50), [#51](https://github.com/jfholanda/projeto-dspm/pull/51) e [#52](https://github.com/jfholanda/projeto-dspm/pull/52) foram integrados; #21–26, #45 e #48 estão fechadas. A consulta REST da #46 foi validada (HTTP 200, três registros); #46 permanece aberta para conferência online pelo app Android, #47 para validação offline Android e #27 para vídeo e passagem manual Android.

## Plano de trabalho até a entrega

| Ordem | Tarefa | Pronto quando |
|---|---|---|
| F2-01 | Migrar estado de tela para ViewModels | Fluxos com dados expõem estado imutável por `StateFlow`; eventos relevantes chegam como funções dos ViewModels; `@Composable` não contém decisões de negócio. As telas tratam loading, erro, vazio e sucesso com `when` exaustivo. |
| F2-02 | Integrar o backend escolhido com Ktor | Ktor Client e kotlinx.serialization configurados; DTOs separados dos modelos de domínio; repositório remoto aponta para Supabase; configuração por plataforma e permissão Android `INTERNET` presentes; dados reais aparecem no app. |
| F2-03 | Modelar erros recuperáveis de rede | Falha de conexão e resposta inválida/status HTTP geram falhas nomeadas e estados distintos na interface; existe ação de tentar novamente; testes do repositório usam `MockEngine`. |
| F2-04 | Persistir conteúdo e dados do usuário | Escolher DataStore, Room ou SQLDelight; gravar respostas recebidas e alterações do usuário; após fechar e reabrir sem rede, mostrar o último conteúdo disponível e indicar que pode estar desatualizado. |
| F2-05 | Fechar cobertura automatizada no CI | Pelo menos 5 testes de ViewModel com Turbine e dublês e 5 testes de interface; cobrir caminho feliz, vazio, erro/retentativa, formulário, navegação e estado vazio/erro; `desktopTest`/`allTests`, análise estática e builds verdes no CI. Acrescentar testes de repositório/cache para sustentar F2-02 a F2-04. |
| F2-06 | Preparar pacote e documentação final | Fluxos do MVP sem crash na plataforma-alvo; `docs/arquitetura.md` atualizado com rede e persistência; README permite executar em menos de 15 min e explica a configuração do backend; APK de debug anexado a uma Release. |
| F2-07 | Preparar comunicação e rastreabilidade | Publicar vídeo de cerca de 5 minutos, com demonstração real de estados, modo sem rede, arquitetura e testes; linkar no README; revisar cartões do Project e evidências para a *daily meeting*. |

## Práticas destacadas nas aulas

Aplicar estas práticas ao implementar as tarefas acima. Elas vêm da [leitura da Sprint 2](https://github.com/fmarquesfilho/sistemas-moveis-2026-2/blob/main/leituras/moveis-s2.md) e dos [passos 11–16 do exemplo](https://github.com/fmarquesfilho/sistemas-moveis-2026-2/blob/main/exemplos/tarefas-compose/PASSOS.md):

- Coletar o `StateFlow` com `collectAsStateWithLifecycle()` e manter estado imutável, com o `MutableStateFlow` privado ao ViewModel.
- Fazer I/O de rede e disco em funções `suspend`, dentro do escopo do ViewModel; deixar o cancelamento propagar e traduzir exceções conhecidas para falhas do domínio.
- Usar falhas nomeadas para falta de conexão e resposta inválida. Em falha de gravação, preservar os dados atuais na tela e mostrar um aviso recuperável.
- Compor o repositório remoto com um cache persistente: salvar respostas bem-sucedidas; sem rede, usar o último valor guardado e sinalizar que está desatualizado; sem cache, apresentar o erro de conexão.
- Configurar endereço/base URL e diretório de dados por plataforma, conceder `INTERNET` no Android e não habilitar HTTP sem TLS para o backend de produção.
- Além dos testes exigidos de ViewModel e UI, os testes adicionados exercitam o repositório remoto com Ktor `MockEngine`, o cache sem rede e a montagem do módulo Koin.

Não é necessário copiar exatamente as versões de bibliotecas do exemplo do professor. Deve-se manter compatibilidade com o catálogo atual e acrescentar os artefatos necessários (Lifecycle Compose/ViewModel, Ktor e o mecanismo de persistência escolhido).

## Priorização e limites

1. Fechar a fatia funcional exigida: backend real, erros recuperáveis e cache persistente offline.
2. Corrigir lacunas de ViewModel/estados, completar testes e manter o CI verde.
3. Finalizar README, Release e vídeo.

Autenticação no app, fila de sincronização de escrita, resolução de conflitos, sincronização entre dispositivos, notificações, câmera/galeria, APK assinado de produção, flavors, relatório de cobertura, OWASP e vídeo de 10 minutos eram itens de planos anteriores ou extensões. **Não são critérios explícitos da rubrica atual da Sprint 2** e ficam fora do caminho crítico, a menos que sejam necessários para o backend escolhido ou decididos como extra depois dos requisitos oficiais. RLS continua necessária para expor somente os materiais publicados em leitura anônima, sem escrita pública.

O backend declarado na proposta é Supabase. A rubrica exige usar o backend escolhido na Sprint 0, mas não exige autenticação no app. A implementação não deve incluir credenciais administrativas no cliente; definir a configuração pública necessária e as políticas do serviço antes de conectar dados pessoais.
