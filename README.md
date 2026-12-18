# Native Breakpoint Fix

CLion 2026.3.1 and 2026.3.2 refuse line breakpoints in Odin, Rust and assembly files: clicking the gutter does
nothing. This plugin lets you set them again until a CLion update fixes the regression.

- JetBrains issues: [RUST-21819](https://youtrack.jetbrains.com/issue/RUST-21819) (Rust, marked
  fixed, but 2026.3.2 still has the bug) and [CPP-53706](https://youtrack.jetbrains.com/issue/CPP-53706)
  (assembly).
- Covers `.odin`, `.rs`, `.s`, `.S` and `.asm` files.
- Tested on CLion 2026.3.2 with Odin, Rust and assembly (`.S`): breakpoints can be placed, and
  debugging stops at them.
- Works on CLion 2026.3.1 and 2026.3.2 (builds 263.8311 and 263.9005). JetBrains' own workaround is downgrading to 2026.3.0.3,
  which also loses that release's other fixes.

## Install

1. Download `clion-breakpoint-fix-<version>.zip` from
   [Releases](https://github.com/vulturetone/clion-breakpoint-fix/releases).
2. In CLion: Settings → Plugins → ⚙ → Install Plugin from Disk…, pick the zip, and restart.

Uninstall it once a CLion update fixes the issue. Leaving it installed does no harm, because CLion
only asks it about files that its own check has already rejected.

## Why it happens

`CidrLineBreakpointType.canPutAt` decides whether a line can take a breakpoint. Languages add their
file types through the `cidr.debugger.lineBreakpointFileTypesProvider` extension point.

- 2026.2 asked every provider, so any of them could allow a file.
- 2026.3.1 and 2026.3.2 use `computeSafeIfAny { it.getFileTypes().contains(file.fileType) }`. That stops at the
  first non-null answer, and `false` is non-null, so only the first provider is ever asked. CLion's
  own C++ and assembly providers come first, so Rust, Odin and even assembly files are refused.

When the providers say no, CLion falls back to the `cidr.debugger.lineBreakpointPlacementFilter`
extension point. CLion registers no filters there, so this plugin's filter is the only one, and it
allows the file types above.

## Other languages

Any language whose plugin registers a `lineBreakpointFileTypesProvider` has the same problem. To
cover it, add its file extensions to `EXTENSIONS` in
`src/main/java/io/github/vulturetone/breakpointfix/BreakpointPlacementFilter.java` and build the
plugin. Extensions are matched case-sensitively and without the dot (`"zig"`, not `".zig"`).

## Build

```
./gradlew buildPlugin
```

The zip is written to `build/distributions/`. The build needs JDK 21 and compiles against a local
CLion 2026.3 (`~/.local/share/JetBrains/Toolbox/apps/clion` by default, or
`-PplatformPath=/path/to/clion`).

## License

MIT
