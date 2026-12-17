# Changelog
All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]
### Changed
- Renamed to Rpix Launcher, a fork of Fossify Launcher, with the new app ID `dk.rpix.launcher`
- Removed the "More Fossify apps" menu item and the automatic rating and donation prompts
- New app icon
- New About page, and removed the Fossify Thank You promotion from the settings
- The app list is now updated when apps are installed, updated or uninstalled, instead of being rebuilt every time you return to the home screen ([#229], [#449])
- App icons are loaded at the size they are shown and kept in a memory cache with a fixed limit, instead of keeping a full-size copy of every icon ([#229], [#449])
- Folder icons and labels on the home screen are reused between frames instead of being built again for every frame ([#66])
- Home screen icons are only deleted when an app is uninstalled. Apps that are disabled or on an unmounted SD card keep their place and are shown greyed out until they are available again ([#69])

### Fixed
- Fixed home screen icons disappearing with few columns and many rows, e.g. 2 × 10 in landscape on tablets and foldables
- microG can be launched from the app drawer again ([#114])
- Removed the "fake version" warning that sent users to Fossify's Play Store page, and the hidden checks that blocked the colour customization after many launches
- Fixed search and scrolling becoming slow after long use ([#431])
- Fixed widgets losing configuration after changing grid size ([#197])
- Fixed duplicated widget rendering on the home screen ([#320])
- Fixed widgets disappearing or staying stuck in the loading state ([#146])
- Fixed unreadable dark-on-dark text in the icon/folder rename dialog when using light mode ([#198])
- Fixed apps being added to a folder on another home screen page ([#103])
- Fixed home screen layout not updating after rotation on tablets
- Fixed oversized home screen icons on large screens

## [1.10.0] - 2026-02-14
### Added
- Pressing enter in app drawer launches the first app in search results ([#331])
- Ability to search on the widgets screen ([#56])

### Changed
- Updated translations

## [1.9.0] - 2026-02-02
### Added
- Option to hide app labels ([#55])

### Changed
- Updated translations

## [1.8.0] - 2026-01-30
### Added
- Added support for custom fonts

### Changed
- Updated translations

### Fixed
- Fixed invisible status bar icons on home screen ([#278])

## [1.7.0] - 2025-12-16
### Changed
- Updated translations

### Fixed
- Fixed invalid search results after opening and closing apps ([#100])

## [1.6.0] - 2025-11-30
### Changed
- Search now ignores accents and diacritics ([#282])
- Updated translations

### Fixed
- Fixed overlap between app drawer and status bar ([#277])

## [1.5.0] - 2025-10-29
### Changed
- Compatibility updates for Android 15 & 16
- Updated translations

## [1.4.0] - 2025-09-12
### Changed
- Pressing home button on home screen now returns to the first page ([#170])
- Updated translations

## [1.3.0] - 2025-09-01
### Changed
- The app will now prompt to set as default launcher on startup ([#230])
- Updated translations

### Fixed
- Fixed home screen hover events not working with TalkBack ([#234])

## [1.2.0] - 2025-07-15
### Added
- Option to show keyboard automatically in app drawer ([#106])

### Changed
- Updated translations

## [1.1.4] - 2025-06-28
### Fixed
- Addressed crash on startup due to widgets ([#182])

## [1.1.3] - 2025-06-19
### Changed
- Updated translations

### Fixed
- Addressed frequently occurring crashes ([#6])

## [1.1.2] - 2025-06-06
### Changed
- Updated translations

### Fixed
- Clicking home screen app labels now works as expected ([#115])

## [1.1.1] - 2025-05-14
### Changed
- Updated translations

### Removed
- Removed redundant launcher settings icon from the app drawer ([#51])

## [1.1.0] - 2025-03-19
### Added
- Added double tap to lock screen feature ([#63])

### Changed
- Added more translations

## [1.0.1] - 2025-01-01
### Changed
- Other minor bug fixes and improvements
- Added more translations

### Fixed
- Fixed scrolling performance issues ([#65])
- Fixed various issues related to widgets ([#5], [#44], [#74])

## [1.0.0] - 2024-10-16
### Added
- Initial release

[#5]: https://github.com/FossifyOrg/Launcher/issues/5
[#6]: https://github.com/FossifyOrg/Launcher/issues/6
[#44]: https://github.com/FossifyOrg/Launcher/issues/44
[#51]: https://github.com/FossifyOrg/Launcher/issues/51
[#55]: https://github.com/FossifyOrg/Launcher/issues/55
[#56]: https://github.com/FossifyOrg/Launcher/issues/56
[#63]: https://github.com/FossifyOrg/Launcher/issues/63
[#65]: https://github.com/FossifyOrg/Launcher/issues/65
[#66]: https://github.com/FossifyOrg/Launcher/issues/66
[#69]: https://github.com/FossifyOrg/Launcher/issues/69
[#74]: https://github.com/FossifyOrg/Launcher/issues/74
[#100]: https://github.com/FossifyOrg/Launcher/issues/100
[#103]: https://github.com/FossifyOrg/Launcher/issues/103
[#106]: https://github.com/FossifyOrg/Launcher/issues/106
[#114]: https://github.com/FossifyOrg/Launcher/issues/114
[#115]: https://github.com/FossifyOrg/Launcher/issues/115
[#146]: https://github.com/FossifyOrg/Launcher/issues/146
[#170]: https://github.com/FossifyOrg/Launcher/issues/170
[#182]: https://github.com/FossifyOrg/Launcher/issues/182
[#197]: https://github.com/FossifyOrg/Launcher/issues/197
[#198]: https://github.com/FossifyOrg/Launcher/issues/198
[#229]: https://github.com/FossifyOrg/Launcher/issues/229
[#230]: https://github.com/FossifyOrg/Launcher/issues/230
[#234]: https://github.com/FossifyOrg/Launcher/issues/234
[#277]: https://github.com/FossifyOrg/Launcher/issues/277
[#278]: https://github.com/FossifyOrg/Launcher/issues/278
[#282]: https://github.com/FossifyOrg/Launcher/issues/282
[#320]: https://github.com/FossifyOrg/Launcher/issues/320
[#331]: https://github.com/FossifyOrg/Launcher/issues/331
[#431]: https://github.com/FossifyOrg/Launcher/issues/431
[#449]: https://github.com/FossifyOrg/Launcher/issues/449

[Unreleased]: https://github.com/FossifyOrg/Launcher/compare/1.10.0...HEAD
[1.10.0]: https://github.com/FossifyOrg/Launcher/compare/1.9.0...1.10.0
[1.9.0]: https://github.com/FossifyOrg/Launcher/compare/1.8.0...1.9.0
[1.8.0]: https://github.com/FossifyOrg/Launcher/compare/1.7.0...1.8.0
[1.7.0]: https://github.com/FossifyOrg/Launcher/compare/1.6.0...1.7.0
[1.6.0]: https://github.com/FossifyOrg/Launcher/compare/1.5.0...1.6.0
[1.5.0]: https://github.com/FossifyOrg/Launcher/compare/1.4.0...1.5.0
[1.4.0]: https://github.com/FossifyOrg/Launcher/compare/1.3.0...1.4.0
[1.3.0]: https://github.com/FossifyOrg/Launcher/compare/1.2.0...1.3.0
[1.2.0]: https://github.com/FossifyOrg/Launcher/compare/1.1.4...1.2.0
[1.1.4]: https://github.com/FossifyOrg/Launcher/compare/1.1.3...1.1.4
[1.1.3]: https://github.com/FossifyOrg/Launcher/compare/1.1.2...1.1.3
[1.1.2]: https://github.com/FossifyOrg/Launcher/compare/1.1.1...1.1.2
[1.1.1]: https://github.com/FossifyOrg/Launcher/compare/1.1.0...1.1.1
[1.1.0]: https://github.com/FossifyOrg/Launcher/compare/1.0.1...1.1.0
[1.0.1]: https://github.com/FossifyOrg/Launcher/compare/1.0.0...1.0.1
[1.0.0]: https://github.com/FossifyOrg/Launcher/releases/tag/1.0.0
