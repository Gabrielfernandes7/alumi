# Alumi — orientação do projeto

## Produto

Alumi é um leitor de EPUB para Android. O produto deve parecer uma biblioteca silenciosa iluminada por uma luminária: a aplicação existe para que a pessoa leia com conforto.

Não adicionar gamificação, metas, sequências, badges, barras de progresso, anúncios, recomendações, recursos sociais ou contas. O leitor é o protagonista e a interface deve desaparecer durante a leitura.

## Stack e limites

- Kotlin, Jetpack Compose e Material 3 com design system próprio.
- MVVM, Repository Pattern, Coroutines e `StateFlow` imutável.
- Hilt para injeção, Navigation Compose, Room preparado para persistência futura, DataStore para preferências e Coil para imagens.
- Gradle Kotlin DSL e Version Catalog em `gradle/libs.versions.toml`.
- Suporte a telefone, tablet e foldable com layouts adaptativos; não usar dimensões fixas para estruturar telas.
- Biblioteca e leitura são mobile/offline-first. Não criar backend, login ou dependência de rede sem decisão explícita.

## Arquitetura

```text
Compose UI → ViewModel → Repository → fontes locais
                                      ├─ Room
                                      ├─ DataStore
                                      └─ parser EPUB
```

Composables apenas renderizam estado e emitem eventos. Regras de negócio ficam em ViewModels/repositórios. ViewModels expõem somente `StateFlow` de estado imutável. Features não devem importar detalhes de outras features; dependências compartilhadas pertencem a `core` ou `data`.

Estrutura esperada:

```text
app/
core/{accessibility,designsystem,navigation,theme,ui,util}/
feature/{library,reader,importbook,settings,about}/
data/{database,epub,preferences,repository}/
```

## Direção visual

Usar calor, espaço e silêncio. A paleta base é fundo `#FFF8EE`, superfície `#FFF4DC`, primária `#E5A623`, secundária `#F4D58D`, acento `#5C4328` e texto `#2F2F2F`. Literata/Lora são famílias de leitura; Inter é a família de interface. Preparar os temas claro, escuro e sépia.

Preferir componentes `Alumi*` (`AlumiButton`, `AlumiCard`, `AlumiSurface`, `AlumiScaffold`, `AlumiTopBar`, `AlumiBookCard`, `AlumiDialog`, tokens de cor, tipografia e espaçamento) em vez de espalhar componentes Material diretamente pelas features.

Toda interação deve ter semântica, descrição útil, suporte a TalkBack, fonte dinâmica, contraste suficiente, teclado quando aplicável e alvo mínimo de 48dp. Movimento deve ser curto, sutil e nunca competir com a leitura.

## Escopo inicial

Library é a primeira tela implementada: estado vazio polido, marca Alumi, mensagem “No books yet”, subtítulo “Import your first EPUB to begin reading.” e FAB de importação. Reader, Settings e About devem ter navegação e arquitetura prontas, mas podem permanecer como placeholders. EPUB rendering não faz parte deste slice.

Room deve manter entidades preparadas para `Book`, `Bookmark`, `Highlight`, `Annotation` e `ReadingProgress`. DataStore deve reservar preferências de tema, fonte, tamanho, brilho, margens, modo de leitura e último livro aberto.

## Qualidade e verificação

Antes de concluir uma mudança:

1. Verifique `git diff` e preserve mudanças existentes.
2. Rode `git diff --check`.
3. Rode `GRADLE_USER_HOME="$PWD/.gradle-local" ./gradlew --no-daemon assembleDebug test` quando o ambiente permitir.
4. Diferencie claramente build/teste local de validação em aparelho real, TalkBack e telas adaptativas.

Não declare rendering EPUB, importação, Room em produção ou QA de dispositivo como concluídos antes de existir evidência correspondente.
