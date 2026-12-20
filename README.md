# CatTennis

Jogo de tênis/Pong em retrato para Android, feito em Kotlin com Jetpack Compose Canvas.
Você controla uma raquete e enfrenta gatos tenistas com habilidades diferentes.

## Funcionalidades

- Raquete com movimento livre (X e Y) na metade inferior da quadra, controlada pelo toque.
- 15 níveis com dificuldade progressiva e tela especial de final de campanha.
- 10 gatos adversários: Bolinha, Mimi, Tigrão, Luna (com visor VR), Nuvem, Zeca, Byte, Fumaça, o chefe Rei e a chefe final Estrela.
- Modo MultiCats (desafios amistosos) com pontos configuráveis (3, 5 ou 7), chefes bloqueados até vencer os níveis 7 e 14 e botão **Dialogar** para conversar com cada gato.
- Falas dos gatos durante as partidas, com balões de fala para elogios, reações a pontos, rallies e fim de jogo.
- Modo Cat vs Cat: escolha dois gatos e assista à partida entre eles, controlada pela IA.
- 4 cenários: Saibro, Grama, Rápida e Noite, com opção "Automático" ou escolha manual.
- Raquete para todos os gatos e 6 estilos de raquete para o jogador (Clássica, Lima, Pôr do Sol, Chiclete, Real e Dourada).
- Partida de exemplo em que o jogador controla as duas raquetes: metade superior move a raquete do gato e a metade inferior move a sua.
- Placar simples: primeiro a atingir a pontuação alvo vence.
- Efeitos sonoros gerados por código (raquete, bola, rede, miado, ponto, vitória/derrota) com opção de mudo.
- Vibração/háptica com opção de desligar.
- Progresso, configurações, cenário e estatísticas locais (partidas, vitórias, derrotas, aproveitamento e pontos) salvos no dispositivo.
- Exportação de dados (progresso, configurações e estatísticas) em JSON ou XML e importação automática dos dois formatos.
- Idiomas no app: Automático (segue o dispositivo), English, Português do Brasil (`pt-BR`) e Português de Portugal (`pt-PT`).
- Tela Sobre com créditos a **rebangkkuser** e licença GPL-3.0.

## Controles

- Toque/arraste na quadra para mover a raquete.
- Botão de pausa no topo ou botão voltar do sistema.
- Pausa permite continuar, reiniciar ou sair.

## Estrutura

- `app/src/main/java/org/bangkkuser/cattennis/game/` — modelos, motor do jogo e renderização na Canvas.
- `app/src/main/java/org/bangkkuser/cattennis/ui/` — tema, componentes e telas Compose.
- `app/src/main/java/org/bangkkuser/cattennis/audio/` — `SoundPool` e eventos sonoros.
- `app/src/main/java/org/bangkkuser/cattennis/data/` — preferências persistentes.
- `app/src/main/res/raw/` — efeitos sonoros WAV.
- `app/src/main/res/values*/strings.xml` — traduções.
- `assets/` — imagens do gato, bola e `assets/rackets/` com os estilos de raquete.
- `tools/generate_sounds.py` — gerador dos sons WAV (Python puro, sem dependências).

## Compilação

### GitHub Actions

O workflow em `.github/workflows/build.yml` compila e assina o APK release a cada push, pull request ou execução manual.
O APK fica disponível no artefato `cattennis-release`.

### Local

Requer JDK 21 e Android SDK com a plataforma `android-37` (ou superior compatível):

```sh
./gradlew assembleDebug
```

O APK gerado fica em `app/build/outputs/apk/debug/app-debug.apk`.

## Licença

Distribuído sob a licença **GPL-3.0**. Veja [LICENSE](LICENSE).

Criado por [rebangkkuser](https://github.com/rebangkkuser).
