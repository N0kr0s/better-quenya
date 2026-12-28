<p align="center">
  <img src="src/main/resources/pack.png" width="96" height="96" alt="Better Quenya emblem">
</p>

<h1 align="center">Better Quenya</h1>

<p align="center">Minecraft Java 1.21.1 · NeoForge 21.1.268+ · Java 21 · Optional server support</p>

Better Quenya brings **Tengwar** and **Cirth** to Minecraft. Play the whole game in Elvish script or mix three Middle-earth fonts in a single line.

- **[Use Elvish script throughout the game](#full-quenya-mode).** Select **Quenya (Arda)** as your game language. Menus, item names, tooltips and chat use Tengwar Quenya by default. You can switch to Tengwar Annatar Italic in the mod settings. The language menu keeps its usual font so you can always switch back.
- **[Mix scripts in your own text](#inline-fonts).** Keep any game language and use `tw{...}`, `km{...}` or `mr{...}` in chat, books, signs, item names and name tags. Only the text inside the braces changes.

For example, rename a sword to `km{Thorin} of mr{Moria}` on an anvil. **Thorin** appears in runes, **Moria** in Tengwar Annatar, and **of** stays in your usual font.

## Installation

1. Place `better_quenya-1.2.0.jar` in your NeoForge instance’s `mods` folder. Remove older versions first.
2. Launch Minecraft and open [Mods → Better Quenya](docs/mod-card.png) to check that it loaded.
3. Try `tw{Arda} km{Moria} mr{Annatar}` in chat. All three fonts are bundled in the JAR.

For server support, install the same JAR on your NeoForge server and restart it. Players can still join without Better Quenya.

## Inline fonts

Type ordinary Latin letters and decimal digits. The mod transliterates your spelling without translating the words.

| Example | Font | How it reads your input |
| --- | --- | --- |
| `tw{Arda}` | Tengwar Quenya | Places vowels above consonants or on carriers. |
| `km{Thorin}` | Angerthas Moria | Uses tall uppercase runes and shorter lowercase runes. Each of `th`, `dh` and `sh` forms one rune. |
| `mr{Annatar}` | Tengwar Annatar Italic | Writes in the flowing Mordor style with long, overlapping strokes. |

![Annatar 42 in gold above a Minecraft sunset, with all three fonts in chat](docs/inline-fonts.png)

The title uses `mr{Annatar 42}`. The chat message uses `tw{Arda} km{Thorin} mr{Annatar} km{2026}!`.

| In chat | On an item |
| :---: | :---: |
| ![Chat with inline Tengwar words and numerals](docs/inline-chat.png) | ![An item tooltip with a mixed-script name](docs/inline-item.png) |

### Syntax

Use a lowercase code and wrap the text in braces. The editor shows the original input. The chosen font appears when you send the message or save the text. The markers count toward Minecraft’s input limits.

All three codes work even when Quenya is selected. Punctuation, other scripts and emoji inside a marker keep their original characters. To display a marker literally, put a backslash before it.

### Examples

| Input | What changes |
| --- | --- |
| `tw{calma}` | The two short vowels appear as marks above the consonants. |
| `Year tw{2026}` | Only the digits change. Their order and decimal value stay the same. |
| `tw{Arda} and tw{Valinor}` | Each name is rendered independently. |
| `tw{Arda 42! Мир 漢字 🐉}` | Latin letters and digits change. Punctuation, other scripts and emoji keep their original characters. |
| `\tw{Arda}` | Displays the literal text `tw{Arda}`. |

Empty, unfinished and nested markers are left as written. Keep each marker within one line of a sign, one book page or one styled text segment. Minecraft still needs a glyph for each character you leave unchanged.

### Tengwar spelling in `tw` and `mr`

Both fonts follow Quenya spelling conventions. The mod ignores case, places short vowels above the preceding consonant and uses carriers for initial and long vowels. It supports acute and diaeresis vowels, ñ, the diphthongs ai, oi, ui, au, eu and iu, and consonant groups such as qu, ng, nd, mb, nt, mp, rd and ld.

In `mr`, you can also type `â ê î ô û` for long vowels. Give Annatar its own line when possible. Its tall strokes and long tails can reach into adjacent lines in chat, books and signs.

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
| With Better Quenya 1.2 | Tengwar | `Arda` |
| Without Better Quenya | Tengwar | `tw{Arda}` |

Use version 1.2 or later on both the client and the server for all three fonts. Existing `tw` text from 1.1 still works. With server support, Minecraft signs and delivers plain chat text. An optional channel carries the positions and font choices of marked passages. If the server filters or reformats a message, the client can fall back to ordinary text. Commands and third-party chat systems that bypass normal player chat can still expose literal markers.

The server also stores formatting for anvil names, name tags, signs and books. Vanilla clients can read the plain fallback. Editing the plain text without the mod can remove its formatting. Existing worlds need no migration.

## Full Quenya mode

Click the globe next to **Options**, choose **Quenya (Arda)** and click **Done**. To switch back, open the globe again, select another language and click **Carina** (Done).

| Main menu with Quenya selected | Language menu with the original font |
| :---: | :---: |
| ![Minecraft menu in Tengwar Pixel](docs/quenya.png) | ![Quenya selected in the language list](docs/language-menu.png) |

### Choose your Quenya font

Open [**Mods → Better Quenya → Config**](docs/font-settings.png). Click **Quenya font** to switch between **Tengwar Quenya (TW)** and **Annatar Italic (MR)**, then click **Done** to save. The choice applies only to your client while **Quenya (Arda)** is selected.

After the first launch, you can also edit `config/better_quenya-client.toml`. Use `"MR"` for [Tengwar Annatar Italic](docs/quenya-annatar.png) or `"TW"` for the default.

```toml
quenyaFont = "MR"
```

Full Quenya mode uses the selected font’s keyboard layout, including its number and punctuation keys. Annatar’s long strokes may overlap nearby lines in crowded menus. Explicit `tw{...}`, `mr{...}` and `km{...}` markers always keep their own fonts and spelling rules.

## Build from source

With JDK 21 installed, run `./gradlew build` on Linux or macOS, or `gradlew.bat build` on Windows. The build runs the tests and places the JAR in `build/libs/`.

The Annatar 2.0 bitmaps and spacing tables are included in the repository. To refresh them, run `python3 tools/import_annatar.py ~/minecraft-fonts` with the matching `Tengwar-Annatar-Pixel.zip` and `TengwarAnnatar.html` in that directory.

## Credits

- **Nokros** — Better Quenya
- **Tengwar Pixel** — original pixel font and icon
- **Daniel Steven Smith** — Tengwar Quenya keyboard layout and guide
- **Morten Bek** — Angerthas Moria layout
- **Johan Winge** — Tengwar Annatar Italic layout
- **J. R. R. Tolkien** — Tengwar and Cirth writing systems
