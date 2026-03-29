#  ███████╗   .   █████╗   .  ███╗   ███╗
#  ██╔════╝   .  ██╔══██╗  .  ████╗ ████║
#  ███████╗   .  ███████║  .  ██╔████╔██║
#  ╚════██║   .  ██╔══██║  .  ██║╚██╔╝██║
#  ███████║   .  ██║  ██║  .  ██║ ╚═╝ ██║
#  ╚══════╝   .  ╚═╝  ╚═╝  .  ╚═╝     ╚═╝
#
#  Simple Admin Manager · Paper · GUI · kick · ban · mute · warn · TP · pt / en / es
#
# Developed by: Thalisson Dev | Discord: thalissongdev_
# Contributor: Arlan VOID     | Discord: arlan_
# ───────────────────────────────────────────────────────────────────────────────────────

## Simple Admin Manager

Plugin para **Paper**: abre um menu com jogadores online e ações de moderação (kick, ban, mute, warn, teleporte, visualização de inventário). Textos em **português (BR), inglês e espanhol**; cada staff escolhe o idioma no menu.

## Qual JAR usar

| Servidor        | Arquivo                      | Requisito |
|----------------|------------------------------|-----------|
| **Paper 1.21+** (ex.: 1.21.5) | `SimpleAdminManager-1.0.jar` | Java **21+** no servidor |
| **Paper 1.20.x** (ex.: 1.20.4) | `SimpleAdminManager-1.20.jar` | Java **17+** no servidor |

Coloque **apenas um** dos JARs na pasta `plugins/`. Não use o JAR 1.21 em servidor 1.20 (e vice-versa).

## Instalação

1. Copie o JAR correto para `plugins/`.
2. Reinicie o servidor (ou recarregue com cuidado).
3. Na primeira execução são criados: `config.yml`, pasta `locales/` (traduções editáveis), `mutes.yml`, `player-locale.yml`.

## Comandos

- `/simpleadmin` (aliases: `/sam`, `/admin`) — abre a lista de jogadores.

Permissão para abrir o menu: `simpleadmin.use` (padrão: OP).

## Permissões principais

- `simpleadmin.use` — abrir menu
- `simpleadmin.kick` / `ban` / `mute` / `warn` / `teleport` / `inventory`
- `simpleadmin.*` — todas as anteriores

## Idioma

No menu principal, use o item de **idioma** (livro) para pt_BR, en ou es. Traduções ficam em `plugins/SimpleAdminManager/locales/`.

## Compilar do código (desenvolvedores)

- Paper **1.21+**: `mvn clean package` (JDK 21+).
- Paper **1.20.x**: `mvn clean package -Ppaper-1.20` (JDK 17+).

## Licença / uso

Use nos seus servidores conforme a política do seu projeto. Créditos no cabeçalho deste arquivo são apreciados.
