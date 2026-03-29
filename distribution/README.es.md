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

Plugin para **Paper**: menú con jugadores en línea y acciones de moderación (kick, ban, mute, advertencia, teletransporte, ver inventario). Textos en **portugués (BR), inglés y español**; cada miembro del staff puede elegir idioma en el menú.

## Qué JAR usar

| Servidor         | Archivo                      | Requisito        |
|------------------|------------------------------|------------------|
| **Paper 1.21+**  | `SimpleAdminManager-1.0.jar` | Java **21+** en el servidor |
| **Paper 1.20.x** | `SimpleAdminManager-1.20.jar` | Java **17+** en el servidor |

Coloca **solo un** JAR en `plugins/`. No uses el JAR de 1.21 en un servidor 1.20 (ni al revés).

## Instalación

1. Copia el JAR correcto a `plugins/`.
2. Reinicia el servidor.
3. En el primer arranque se crean `config.yml`, la carpeta `locales/`, `mutes.yml` y `player-locale.yml`.

## Comandos

- `/simpleadmin` (alias: `/sam`, `/admin`) — abre la lista de jugadores.

Permiso para abrir el menú: `simpleadmin.use` (por defecto: OP).

## Permisos

- `simpleadmin.use` — abrir menú  
- `simpleadmin.kick` / `ban` / `mute` / `warn` / `teleport` / `inventory`  
- `simpleadmin.*` — todos los anteriores  

## Idioma

En el menú principal, usa el ítem de **idioma** (libro) para pt_BR, en o es. Archivos en `plugins/SimpleAdminManager/locales/`.

## Compilar

- Paper **1.21+**: `mvn clean package` (JDK 21+).  
- Paper **1.20.x**: `mvn clean package -Ppaper-1.20` (JDK 17+).  
