<p align="center">
  <img src="docs/icon.svg" width="120" alt="Ícone do Alumi: uma luminária iluminando um livro aberto">
</p>

<h1 align="center">Alumi</h1>

<p align="center">Um leitor de EPUB para Android, silencioso como uma biblioteca à luz de uma luminária.</p>

O Alumi existe para você ler com conforto. Não tem contas, anúncios, metas, sequências nem
recomendações. Funciona offline, e seus livros, marcadores e destaques ficam só no seu aparelho.

## O que o Alumi entrega

**Biblioteca**
- Importa arquivos EPUB do aparelho. O Alumi guarda uma cópia própria e não altera o arquivo original.
- Estante com capas; livros sem capa ganham uma capa tipográfica.
- Remover um livro apaga a cópia do Alumi e os marcadores e destaques dele.

**Leitura**
- Modo **Páginas**: cada página tem o tamanho exato da tela e sempre começa e termina em linhas inteiras.
- Modo **Rolagem**: um capítulo em uma coluna contínua.
- Toque na borda direita ou esquerda (ou deslize) para virar a página; toque no centro para mostrar os controles.
- Tela cheia durante a leitura, sem barras do sistema, e a tela não apaga enquanto você lê.
- Largura de linha limitada a cerca de 66 caracteres, a faixa mais confortável para leitura contínua.
- Links internos e sumário levam ao ponto exato do livro.

**Marcadores e destaques**
- Marque a página atual; uma pequena fita aparece no canto da página marcada.
- Toque e segure no texto e escolha **Destacar** ou **Nota**.
- Cinco marcadores: amarelo, verde, azul, rosa e sublinhado, com nota opcional.
- Painel lateral com **Sumário**, **Marcadores** e **Destaques**; um toque leva ao trecho.

**Aparência e acessibilidade**
- Temas claro, escuro, sépia ou o padrão do aparelho.
- Fontes Literata e Lora para leitura e Inter para a interface, embutidas no app.
- Tamanho do texto e margens ajustáveis, com prévia ao vivo.
- Interface em português do Brasil e inglês, com rótulos para TalkBack e alvos de toque de pelo menos 48dp.

## Como baixar e instalar

Ainda não há versão publicada em loja nem arquivo APK pronto para download. Por enquanto, o app
é instalado a partir do código-fonte.

### Requisitos

- Um aparelho com Android 7.0 (API 24) ou mais recente.
- JDK 21 e o Android SDK (o Android Studio instala os dois).

### 1. Baixar o código

```bash
git clone https://github.com/Gabrielfernandes7/alumi.git
cd alumi
```

### 2. Gerar o APK

```bash
./gradlew assembleDebug
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`. Você pode copiar esse arquivo para o
celular e abri-lo para instalar (o Android pede permissão para instalar apps de fontes desconhecidas).

### 3. Ou instalar direto no celular pelo adb

No celular, ative as **Opções do desenvolvedor** e então a **Depuração USB** ou a **Depuração por Wi-Fi**.

Por cabo USB:

```bash
./gradlew installDebug
```

Por Wi-Fi (Android 11 ou mais recente), com o celular e o computador na mesma rede:

```bash
# Em Depuração por Wi-Fi → "Parear dispositivo com código de pareamento"
adb pair IP:PORTA_DE_PAREAMENTO CODIGO
# Use o "Endereço IP e porta" da tela principal de Depuração por Wi-Fi
adb connect IP:PORTA
./gradlew installDebug
```

## Para desenvolver

Kotlin, Jetpack Compose e Material 3 com o design system próprio do Alumi (`core/designsystem`),
MVVM com `StateFlow`, Hilt, Navigation Compose, Room (marcadores e destaques), DataStore
(preferências e biblioteca) e Coil. As regras do projeto estão em [`AGENTS.md`](AGENTS.md).

```bash
./gradlew assembleDebug test lintDebug
```

## Licenças

As fontes Literata, Lora e Inter são distribuídas sob a SIL Open Font License 1.1
(`app/src/main/assets/fonts/OFL-*.txt`).
