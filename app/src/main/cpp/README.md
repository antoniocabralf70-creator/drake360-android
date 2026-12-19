# Núcleo do emulador

Esta pasta recebe o núcleo de emulação (código nativo C++), ainda não integrado.
Quando entrar, o CMake deve compilar com flags por perfil:
- Ultra (SM8250/SM8350): -O3 -march=armv8.2-a+dotprod
- Base (Snapdragon 800): -O3 -march=armv8-a
