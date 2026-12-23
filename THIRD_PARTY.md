# Third-party components

The Gradle Wrapper scripts and JAR are Gradle components, not covered by the project's MIT license. The JAR includes the Gradle license. See the [Gradle project](https://github.com/gradle/gradle/blob/v8.10.2/LICENSE). Dependencies downloaded by the build are under their own licenses.

## Vendored pages

`docs/eval/pages/` holds three third-party pages, copied whole so the eval scripts read the same bytes the
measurements used. They are not covered by this project's MIT license. Sources and licensing status for
each are in `docs/eval/pages/LICENSES.md`: the Rust book chapter is MIT or Apache-2.0 as the book states,
and the Paul Graham and Steph Ango pages state no licence and are here as measurement fixtures.
