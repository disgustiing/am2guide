# AM2 Guide

[Русская версия](README.md)

A client-side mod for Minecraft **1.7.10**. Opens a condensed guide to **Ars Magica 2** inside the game, on the **O** key. No browser or wiki needed.

## What it does

- An in-game "book": dark background, two heading levels, list items, plain text.
- Scrolling with the mouse wheel and dragging the scrollbar.
- Text is clipped to the page frame (`GL_SCISSOR_TEST`), so lines never spill past the margins.
- The key can be rebound in the controls settings, category "AM2 Guide".
- The mod is purely client-side. No need to install it on the server, it sends nothing over the network.

## The guide

The content lives apart from the code, in `src/main/resources/assets/am2guide/guide.txt` (UTF-8). Line format:

| Prefix | Style |
| --- | --- |
| `# Text` | large yellow heading |
| `## Text` | blue section heading |
| `- Text` | indented list item |
| no prefix | plain text |

The guide currently covers: quick start, mana and burnout, mage levels and the Occulus skill tree, spell crafting. You can extend the guide by editing `guide.txt`, no code changes needed.

## Structure

| File | Role |
| --- | --- |
| `AM2Guide.java` | `@Mod`, registers the `O` key and the handler |
| `GuideKeyHandler.java` | client tick: opens `GuideGui` on key press |
| `GuideGui.java` | the screen itself: loading and parsing `guide.txt`, layout, scrolling, scrollbar |
| `GLClipping.java` | scissor clipping that accounts for the GUI scale |
| `GuiHelper.java` | drawing rectangles and text |

## Building

GTNH build (ExampleMod) for Minecraft 1.7.10 and Forge 10.13.4.1614.

```bash
./gradlew build          # Windows: gradlew.bat build
```

The finished jar lands in `build/libs/`; drop it into the client's `mods/` folder. JDK 8 required.
