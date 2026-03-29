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

**Paper** plugin: browse online players from a GUI and run moderation actions (kick, ban, mute, warn, teleport, read-only inventory view). Strings in **Portuguese (BR), English, and Spanish**; each staff member can pick a language from the menu.

## Which JAR to use

| Server          | File                         | Requirement      |
|-----------------|------------------------------|------------------|
| **Paper 1.21+** | `SimpleAdminManager-1.0.jar` | Server Java **21+** |
| **Paper 1.20.x** | `SimpleAdminManager-1.20.jar` | Server Java **17+** |

Put **only one** JAR in `plugins/`. Do not load the 1.21 build on a 1.20 server (or the other way around).

## Install

1. Copy the correct JAR into `plugins/`.
2. Restart the server.
3. First run creates `config.yml`, a `locales/` folder (editable translations), `mutes.yml`, and `player-locale.yml`.

## Commands

- `/simpleadmin` (aliases: `/sam`, `/admin`) — opens the player list.

Permission to open the menu: `simpleadmin.use` (default: OP).

## Permissions

- `simpleadmin.use` — open menu  
- `simpleadmin.kick` / `ban` / `mute` / `warn` / `teleport` / `inventory`  
- `simpleadmin.*` — all of the above  

## Language

In the main menu, use the **language** item (book) for pt_BR, en, or es. Files live under `plugins/SimpleAdminManager/locales/`.

## Build from source

- Paper **1.21+**: `mvn clean package` (JDK 21+).  
- Paper **1.20.x**: `mvn clean package -Ppaper-1.20` (JDK 17+).  

## Credits

Header credits apply to this distribution. Thanks for using Simple Admin Manager.
