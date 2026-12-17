# Commons

This module is a modified copy of [Fossify Commons](https://github.com/FossifyOrg/Commons)
version 7.1.3, licensed under the GNU General Public License v3.0. It was copied into
Rpix Launcher on 2026-12-17, and the original copyright notices are kept.

## Changes from Fossify Commons 7.1.3

- Removed the checks that treat apps with a package name outside `org.fossify.` as fake:
  the "fake version" dialog (which opened Fossify's Play Store page), the refusal to open
  the colour customization after 100 launches, and the closing of the primary colour
  picker after 50 launches.
- Removed the prompts to buy Fossify Thank You from the colour customization: a custom font
  file can always be chosen, and theme sharing across Fossify apps is offered only when
  Fossify Thank You is already installed.
- Removed the detekt and Maven publishing configuration; the module is built as part of
  Rpix Launcher.

The Kotlin package `org.fossify.commons` is kept, to make the history easy to follow.
