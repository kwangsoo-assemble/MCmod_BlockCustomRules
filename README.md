# MCmod_BlockCustomRules

A Fabric client mod that sets per-block render rules and sound rules from resource packs.
It continues Block Render Rules 2.0, and it replaces Presence Footsteps.
This mod was written with an AI coding tool (Claude Code) and verified in real use by the maintainer.

## At a glance

| | 26.4.1 (`main`) | 1.21.8 ([`1.21.8`](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/tree/1.21.8) branch) |
|---|---|---|
| Version | `3.2.3+26.4.1` | `3.2.1` |
| Target | Fabric, client only | Fabric, client only |
| Requires | Fabric Loader 0.20.1+, Fabric API `0.169.5+26.4.1` | Fabric Loader 0.19.3+, Fabric API |
| Works with | Sodium `0.9.4+mc26.4`, Iris `1.12.4+mc26.4`, Mod Menu `22` | Sodium 0.7.x, Iris, Mod Menu |
| Java | 25 | 21 |

Do not install it together with `block_render_rules`, `cull_pass`, `sway` or `presencefootsteps`.
They would do the same work twice, so the game refuses to start.
Downloads are on the [Releases](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/releases) page.

## What it does

- Sets the texture draw mode of a block: `solid`, `cutout` or `translucent`.
- Lets a block stop hiding the faces of its neighbours (`cull_pass`).
- Makes blocks lean away from entities and stand back up (`sway`).
- Groups blocks into sound categories to change step, break and place sounds.
- Plays footsteps for players and mobs itself.
- Stops the client from redrawing a right-click before the server answers, for chosen blocks.
- Rule files live in resource packs, and the mod options file sits on top.
- Has a Mod Menu settings screen and a `/bcr` command for checking rules and sounds.
- With no rules at all it behaves almost exactly like vanilla.

## More

The [wiki](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/wiki) has the details.

- [Render and sway](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/wiki/Render-and-Sway): draw mode, face culling and sway
- [Sounds and footsteps](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/wiki/Sounds-and-Footsteps): sound categories and the footstep engine
- [Right-click prediction](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/wiki/Right-Click-Prediction)
- [Rule files](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/wiki/Rule-Files): locations, format, order and every field
- [Mod options and settings screen](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/wiki/Mod-Options)
- [Commands](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/wiki/Commands): `/bcr`
- [Server cue sounds](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/wiki/Server-Cue-Sounds): the marker seed
- [Moving over and known limits](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/wiki/Moving-Over-and-Limits)
- [Source files](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/wiki/Source-Files)
- [Builds](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/wiki/Builds): the two builds and how to build them
- [History](https://github.com/kwangsoo-assemble/MCmod_BlockCustomRules/wiki/History)

## License

MIT (`LICENSE`).
The idea of leaning blocks by entity position came from [SWAY](https://github.com/RazorPlay01/SWAY) (RazorPlay01).
The footstep ideas came from [Presence Footsteps](https://github.com/Sollace/Presence-Footsteps) (Sollace, MIT).
No code was copied from either mod.
