# Roteiro do vídeo — Sprint 2 final (5 minutos)

Gravar a tela do app em execução e a própria apresentação. O projeto é individual, então João apresenta a contribuição. Inserir o link público não listado no README depois de publicar.

| Tempo | Cena | Fala sugerida |
|---|---|---|
| 0:00–0:30 | Tela inicial e objetivo | “O Revysa organiza materiais de estudo e registra leitura, notas, flashcards, quiz e progresso. Nesta entrega conectei o catálogo ao Supabase e mantive o estudo utilizável sem rede.” |
| 0:30–2:00 | Catálogo e navegação | Mostrar catálogo carregando e materiais publicados, busca, material, capítulo, destaque/nota, criação de cartão e quiz. Mostrar uma busca vazia e o botão de tentar novamente quando ocorrer uma falha recuperável. |
| 2:00–3:00 | Cache offline | Abrir o catálogo online, ativar modo avião e reabrir o app. Mostrar o conteúdo marcado como salvo/desatualizado e registrar uma nota ou leitura, se o fluxo Android estiver validado. Para demonstrar erro sem cache, usar uma instalação limpa em modo avião. |
| 3:00–4:00 | Arquitetura | Mostrar o diagrama de `docs/arquitetura.md`; acompanhar UI → ViewModel → casos de uso → contrato do repositório → Ktor/Supabase e DataStore. Explicar que o domínio não depende dessas bibliotecas. |
| 4:00–5:00 | Testes e CI | Mostrar a execução dos testes Desktop, incluindo ViewModel/Turbine, `MockEngine`, DataStore e UI. Abrir o workflow com `ktlintCheck`, `detekt`, `allTests`, `assembleDebug` e `desktopJar`; mencionar limitações ainda abertas com clareza. |

## Checklist antes de gravar

- [ ] Preencher `local.properties` com URL e chave pública; confirmar que a consulta retorna os três materiais.
- [ ] Validar no Android catálogo online, cache após reabertura em modo avião e estado de erro sem cache.
- [ ] Deixar no aparelho dados demonstráveis, mas sem exibir dados pessoais.
- [ ] Fechar notificações e telas com credenciais; não mostrar `local.properties` ou painel de configurações.
- [ ] Incluir no README a URL não listada do YouTube e confirmar que abre sem pedir acesso.
