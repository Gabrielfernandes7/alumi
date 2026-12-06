---
name: alumi-android-design
description: Design e revisão de UI/UX para o Alumi (leitor EPUB Android em Kotlin + Jetpack Compose + Material 3). Use ao criar ou alterar telas, componentes, temas, navegação, configurações, estados vazios/erro/carregamento, layouts adaptativos (telefone, tablet, foldable), safe area, edge-to-edge, insets, tipografia, cores, acessibilidade e movimento. Também use para pedidos como "revise esta tela", "melhore a UX", "está ok para TalkBack?", "safe area", "tela de configurações".
---

# Alumi — design e boas práticas de UI/UX Android

Esta skill complementa o `AGENTS.md` da raiz. Em caso de conflito, o `AGENTS.md` prevalece. Ela não substitui as skills de arquitetura e Compose em `.claude/skills/`.

## 1. Princípio

O Alumi é uma biblioteca silenciosa iluminada por uma luminária. A interface deve desaparecer durante a leitura. Antes de qualquer decisão visual, pergunte: isto ajuda a pessoa a ler com conforto ou disputa atenção com o texto?

Proibido introduzir: gamificação, metas, sequências, badges, barras de progresso, anúncios, recomendações, recursos sociais, contas ou login.

## 2. Safe area, insets e edge-to-edge

- Use edge-to-edge em todas as telas. Não force cor de barra de status ou de navegação por tela; defina-as no tema e alinhe ícones claros/escuros ao tema ativo.
- Nunca fixe padding em dp para barras do sistema. Aplique insets com `WindowInsets.safeDrawing`, `systemBars`, `displayCutout` ou `navigationBars` conforme o caso, pelo `Modifier.windowInsetsPadding` ou pelo `Scaffold` com `contentWindowInsets`.
- Conteúdo de leitura pode ir até a borda; controles (barra superior, FAB, botões de ação) respeitam insets.
- Em modo imersivo de leitura, oculte barras do sistema, mas restaure-as ao toque ou ao sair. Nunca deixe a pessoa presa sem saída visível.
- Teste rotação, recortes (cutout), navegação por gestos e por três botões.
- Teclado: use `imePadding()` ou `WindowInsets.ime` em campos de texto (busca, nomes em configurações). Nunca cubra o campo ativo.

## 3. Layouts adaptativos

- Não use dimensões fixas para estruturar telas. Use `WindowSizeClass` (compact, medium, expanded) e, quando relevante, `FoldingFeature` / `WindowInfoTracker` para dobras e postura.
- Telefone: lista de biblioteca em coluna; FAB de importação no canto inferior direito, acima dos insets.
- Tablet e expanded: grade de capas com colunas derivadas da largura disponível; leitura com largura máxima de linha confortável (aprox. 60–75 caracteres) e margens que crescem com a tela.
- Foldable: não colocar controles críticos sobre a dobra; em modo tabletop, considerar o painel de controles na metade inferior.
- Orientação: todo layout deve funcionar em retrato e paisagem sem corte.

## 4. Tipografia e fonte dinâmica

- Literata ou Lora para texto de leitura; Inter para interface. Declare em `Typography` do tema, não inline.
- Respeite a escala de fonte do sistema (`fontScale`). Não use `sp` com limites que cortam texto; prefira alturas mínimas (`heightIn`) a `height` fixo.
- Teste em `fontScale = 2.0` e com negrito de texto ativado. Nenhum texto pode ficar cortado ou sobreposto.
- Linha de corpo com entrelinhamento generoso (aprox. 1.5). Evite justificado forçado.

## 5. Cor e temas

- Paleta base: fundo `#FFF8EE`, superfície `#FFF4DC`, primária `#E5A623`, secundária `#F4D58D`, acento `#5C4328`, texto `#2F2F2F`.
- Prepare claro, escuro e sépia. Sépia é um tema de leitura, não só um filtro.
- Contraste mínimo: texto normal 4.5:1, texto grande e ícones 3:1. Verifique a primária `#E5A623` sobre fundo claro; ela serve para realce e não para texto corrido.
- Nunca comunique estado só por cor. Combine com ícone ou texto.
- Não use cor de marca em grandes áreas de leitura.

## 6. Componentes

- Prefira sempre os componentes `Alumi*` (`AlumiButton`, `AlumiCard`, `AlumiSurface`, `AlumiScaffold`, `AlumiTopBar`, `AlumiBookCard`, `AlumiDialog`). Não importe componentes Material diretamente em features.
- Alvo de toque mínimo de 48dp, inclusive para ícones.
- Um item de lista inteiro é clicável, não só o ícone ou o texto.
- Ações destrutivas (remover livro) pedem confirmação em `AlumiDialog` com verbo explícito ("Remover livro"), não "OK".

## 7. Estados de tela

Toda tela deve tratar explicitamente:

- **Vazio:** mensagem calma, uma ação. Biblioteca: marca Alumi, "No books yet", "Import your first EPUB to begin reading.", FAB de importação.
- **Carregando:** indicador discreto, sem layout pulando. Prefira placeholder com a forma final ao spinner central.
- **Erro:** texto explicando o que aconteceu e o que fazer (por exemplo, "Este arquivo não é um EPUB válido." + "Escolher outro arquivo"). Nunca mensagem técnica crua.
- **Sucesso:** confirmação curta ou silenciosa. Não celebre.

## 8. Navegação e configurações

- Padrão: uma pilha de navegação simples. Biblioteca → leitor; configurações e sobre são destinos de primeiro nível acessíveis pela barra superior.
- Voltar do sistema e o botão "voltar" da barra devem fazer o mesmo.
- Configurações de leitura (tema, fonte, tamanho, brilho, margens, modo de leitura) devem:
  - abrir em painel inferior ou tela própria, sem sair do livro;
  - aplicar mudanças ao vivo, com pré-visualização do texto;
  - ter valores padrão sensatos e um "Restaurar padrões";
  - persistir via DataStore, sem botão "Salvar";
  - agrupar por assunto (Aparência, Texto, Página), com rótulos claros;
  - ser operáveis por TalkBack com descrição do valor atual ("Tamanho da fonte: 18").
- Brilho: padrão é seguir o sistema; controle próprio é opcional e deve ser reversível.

## 9. Movimento

- Transições curtas (150–300ms), com easing padrão do Material. Nada que compita com a leitura.
- Respeite "Remover animações" do sistema: use `Settings.Global.ANIMATOR_DURATION_SCALE` ou o equivalente Compose para reduzir ou zerar animações.
- Não anime o texto durante a leitura.

## 10. Acessibilidade

- Todo elemento interativo tem `contentDescription` ou rótulo útil. Ícones decorativos têm `contentDescription = null`.
- Use `Modifier.semantics` para agrupar elementos (um cartão de livro lido como um item: título, autor, "toque para abrir").
- Ordem de foco de TalkBack segue a ordem visual.
- Suporte a teclado e controle externo quando aplicável: navegação por Tab, ação com Enter.
- Não dependa de gestos complexos. Todo gesto (deslizar para trocar página) tem alternativa por botão.
- Teste com TalkBack ligado; teste com fonte grande e contraste alto.

## 11. Checklist de revisão

Ao revisar uma tela, percorra:

1. Insets: a tela funciona com barras, recorte, teclado e gestos?
2. Adaptação: funciona em telefone compacto, tablet, paisagem e dobra?
3. Estados: vazio, carregando, erro e sucesso estão tratados?
4. Texto: escala 2.0 e negrito não cortam nada? A largura de linha está confortável?
5. Cor: contraste atende aos mínimos e nenhum estado depende só de cor?
6. Componentes: usa `Alumi*` e tokens, sem Material direto nas features?
7. Alvos: tudo com 48dp no mínimo?
8. TalkBack: rótulos, agrupamento e ordem de foco estão corretos?
9. Movimento: curto, sutil, respeita redução de animação?
10. Silêncio: a tela não adicionou nada que disputa atenção com a leitura?

Responda listando cada falha pelo número do item, com o arquivo e a linha, e a correção proposta.

## 12. Validação

Build e testes locais não provam design. Diga explicitamente o que foi verificado:

- Build e teste local: `GRADLE_USER_HOME="$PWD/.gradle-local" ./gradlew --no-daemon assembleDebug test`.
- Verificação visual: captura de tela ou preview Compose, em claro, escuro e sépia.
- Validação em aparelho real, TalkBack e telas adaptativas: só conta como concluída com evidência correspondente. Sem ela, marque como pendente.
