# Drake 360

Emulador de Xbox 360 para Android 10 e 11, com otimização para Snapdragon 800 em diante e GPUs Adreno 600 ou superior.
Visual roxo e preto, com ícone de dragão.

## Estado atual

- App base com tela inicial, detecção de SoC e GPU e perfil de otimização (Base ou Ultra).
- Lista de jogos lendo a pasta do app e abertura de arquivos `.iso` e `.xex` pelo gerenciador de arquivos.
- Núcleo de emulação ainda não integrado. A tela de jogo mostra o arquivo selecionado e avisa que o núcleo não está ligado.

## Requisitos

- Android 10 (API 29) ou Android 11 (API 30), arm64.
- Snapdragon 800 em diante. Perfil Ultra para SM8250 e SM8350 (865/866 e acima).
- GPU Adreno 600 ou superior.

## Como compilar

O GitHub Actions gera o APK de debug a cada push (aba Actions, artefato `Drake360-debug`).
Para compilar localmente, abra a pasta no Android Studio ou rode `gradle assembleDebug`.

## Pastas e jogos

Veja [docs/PASTAS.md](docs/PASTAS.md) para saber o que colocar em cada pasta.

## Aviso

Use apenas jogos e dumps que você possui legalmente.
