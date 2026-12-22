<p align="center">
  <img src="src/main/resources/pack.png" width="96" height="96" alt="Better Quenya emblem">
</p>

<h1 align="center">Better Quenya</h1>

<p align="center">Minecraft Java 1.21.1 · NeoForge 21.1.268+ · Java 21 · Optional server support</p>

Better Quenya lets you use **Tengwar**, Tolkien’s Elvish script, throughout Minecraft or just where you want it.

- **[Use Elvish script throughout the game](#full-quenya-mode).** Select **Quenya (Arda)** as your game language. Menus, item names, tooltips and chat automatically use Tengwar Pixel. The language menu keeps its usual font so you can always switch back.
- **[Add Elvish script to individual words or phrases](#inline-tengwar).** Keep any game language and type `tw{your text}` almost anywhere you can write, including chat, books, signs, item names and name tags. Only the text inside the braces changes.

For example, rename a sword to `Sword of tw{Gondor}` on an anvil. **Sword of** stays in your usual font, and **Gondor** appears in Tengwar.

## Installation

1. Place `better_quenya-1.1.0.jar` in your NeoForge instance’s `mods` folder. Remove older versions first.
2. Launch Minecraft and open [Mods → Better Quenya](docs/mod-card.png) to check that it loaded.
3. Try `tw{Arda 42}` in chat. The font is included.

For server support, install the same JAR on your NeoForge server and restart it. Players can still join without Better Quenya.

## Inline Tengwar

| In chat | On an item |
| :---: | :---: |
| ![Chat with inline Tengwar words and numerals](docs/inline-chat.png) | ![An item tooltip with a mixed-script name](docs/inline-item.png) |

### Syntax

Wrap a word or phrase in lowercase `tw{` and `}`. The editor shows the source so you can change it. The displayed text uses Tengwar once you send the message or save the name. The markers count toward Minecraft’s input limits.

### Examples

| Input | What changes |
| --- | --- |
| `tw{calma}` | The two short vowels appear as marks above the consonants. |
| `Year tw{2026}` | Only the digits change. Their order and decimal value stay the same. |
| `tw{Arda} and tw{Valinor}` | Each name is rendered independently. |
| `tw{Arda 42! Мир 漢字 🐉}` | Latin letters and digits change. Punctuation, other scripts and emoji keep their original characters. |
| `\tw{Arda}` | Displays the literal text `tw{Arda}`. |

Empty, unfinished and nested markers are left as written. Keep each marker within one line of a sign, one book page or one styled text segment. Minecraft still needs a glyph for each character you leave unchanged.

### How transliteration works

The mod follows Quenya spelling conventions without translating the meaning of words. It ignores case, places short vowels above the preceding consonant and uses carriers for initial and long vowels. It supports acute and diaeresis vowels, ñ, the diphthongs ai, oi, ui, au, eu and iu, and consonant groups such as qu, ng, nd, mb, nt, mp, rd and ld.

For words outside Quenya, the spelling is approximate. These choices make ordinary Latin input predictable.

| Input | Reading used |
| --- | --- |
| c, k | k |
| qu, kw, standalone q | kw |
| standalone b, d, g | mb, nd, ng |
| j, x, z | y, ks, ss |
| aa, ee, ii, oo, uu | á, é, í, ó, ú |

## Multiplayer support

For a player sending `tw{Arda}` from a modded client, the server determines what other players receive.

| Server | Player with Better Quenya | Player without Better Quenya |
| --- | --- | --- |
| With Better Quenya 1.1 | Tengwar | `Arda` |
| Without Better Quenya | Tengwar | `tw{Arda}` |

With server support, Minecraft signs and delivers plain chat text. An optional channel carries the positions of marked passages. If the server filters or reformats a message, the client can fall back to ordinary text. Commands and third-party chat systems that bypass normal player chat can still expose literal markers.

The server also stores formatting for anvil names, name tags, signs and books. Vanilla clients can read the plain fallback. Editing the plain text without the mod can remove its formatting. Existing worlds need no migration.

## Full Quenya mode

Click the globe next to **Options**, choose **Quenya (Arda)** and click **Done**. To switch back, open the globe again, select another language and click **Carina** (Done).

| Main menu with Quenya selected | Language menu with the original font |
| :---: | :---: |
| ![Minecraft menu in Tengwar Pixel](docs/quenya.png) | ![Quenya selected in the language list](docs/language-menu.png) |

Outside markers, full Quenya mode keeps the original Tengwar Pixel keyboard layout, including its number and punctuation keys. Inside markers, the spelling rules and decimal numerals described above take precedence.

## Build from source

With JDK 21 installed, run `./gradlew build` on Linux or macOS, or `gradlew.bat build` on Windows. The build runs the tests and places the JAR in `build/libs/`.

## Credits

- **Nokros** — Better Quenya
- **Tengwar Pixel** — bundled pixel font and icon
- **Daniel Steven Smith** — Tengwar Quenya keyboard layout and guide
- **J. R. R. Tolkien** — Tengwar writing system
