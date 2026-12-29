<!--
SPDX-FileCopyrightText: 2026 UltimateTasks contributors
SPDX-License-Identifier: GPL-3.0-or-later
-->

# Changelog

All notable changes are listed here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and versions follow [Semantic Versioning](https://semver.org).

## [Unreleased]

## [1.2.0-rc.8] - 2026-12-29

### Changed
- New package name: `com.alforjadigital.ultimatetasks`. Android sees a new app: it installs next to the old one and does not take its data.

## [1.2.0-rc.7] - 2026-12-27

### Security
- The app only opens a secure web page when you sign in to Nextcloud, whatever the server asks for.

## [1.2.0-rc.6] - 2026-12-26

### Fixed
- With robust mode on, the settings always show how its notification stands. If you had hidden its icon or switched the notification off, the option no longer disappears: it says so and takes you to the system settings to change it.

## [1.2.0-rc.5] - 2026-12-26

### Changed
- The name under the icon follows the phone's language: Tareas in Spanish.

## [1.2.0-rc.4] - 2026-12-26

### Changed
- The fixed notification of robust mode no longer shows on the lock screen.

### Added
- "Hide its icon", next to robust mode: opens the Android setting that takes the notification's icon out of the status bar.

## [1.2.0-rc.3] - 2026-12-26

### Changed
- The icon on the home screen now says Tasks. The app keeps its full name, UltimateTasks, in the system settings and inside the app.

## [1.2.0-rc.2] - 2026-12-25

### Added
- On tablets, drag a task onto a list of the sidebar to move it there: hold it, drop it, and undo if it was a slip. Its subtasks go with it.

### Fixed
- Changing the list of a task from its details no longer leaves its subtasks behind.

## [1.2.0-rc.1] - 2026-12-25

Add tasks without opening the app.

### Added
- Quick add: a small window to write a task over any app, from a quick settings tile, a home screen widget, a long press on the app icon, the text selected in another app, or as the phone's assistant if you choose it.
- One line says it all, in English or Spanish: "call the dentist tomorrow at 10 #health !!" sets the date, tag and priority. What was understood is shown, and a tap undoes it.
- With robust mode on, add a task right from its notification.

## [1.1.0-rc.5] - 2026-12-25

An icon that matches the new look.

### Changed
- A new app icon: the wavy badge a task gets when you complete it.

### Fixed
- The icon in notifications and the themed app icon now show the tick, instead of a plain disc.

## [1.1.0-rc.4] - 2026-12-24

Phones on their side.

### Fixed
- A phone in landscape no longer splits into panes, which left no room for anything: it shows one screen at a time, as upright, with the four smart lists in a single row.

## [1.1.0-rc.3] - 2026-12-24

A layout made for tablets and foldables.

### Added
- On tablets and foldables, home is a sidebar that marks the open list, the list and task details are rounded panes sized to the window, and settings, sign-in and the other single screens keep a comfortable width.

### Fixed
- With two panes and a task open, choosing another list now shows it.
- With several panes, a task half typed in one list is added to that list when you switch to another, and "New task" focuses the field even when its list is already open.

## [1.1.0-rc.2] - 2026-12-24

Choose how the app looks and what home leads with.

### Added
- A Home setting in Appearance: the smart list grid, or Today first, with the progress of the day and today's tasks right on the home screen. It is part of the settings backup.
- A Style setting in Appearance: Serene, or Expressive, with big shapes, blocks of color for the lists and tinted titles. It is part of the settings backup.

## [1.1.0-rc.1] - 2026-12-24

A new look, based on Material 3 Expressive.

### Added
- A field to add tasks is always at the foot of each list. Enter adds the task and opens its details; the + button adds it and lets you type the next one.
- Each list shows how many tasks are left.

### Changed
- New look, based on Material 3 Expressive: grouped rows, bolder titles, livelier motion and shapes, and list colors that adapt to stay readable in light and dark.
- On phones, a task's details open in a sheet over the list. On tablets they stay in the side pane.
- Home has the search field at the top and Today stands out from the other smart lists.

## [1.0.0-rc.7] - 2026-11-12

Foldable and tablet fix.

### Fixed
- On foldables and tablets, the "New task" and "Add list" buttons at the bottom were hidden behind the dock or taskbar. They now stay clear of the navigation bar, the taskbar and the display cutout.

## [1.0.0-rc.6] - 2026-11-12

Add a task and fill in its details at once, and times that follow you when you travel.

### Added
- Pressing Enter on a new task now opens its details, so you can set the date, time, reminder and the rest right away.
- A Time zone row for tasks with a time: floating (the same time wherever you are), your device's zone, or any other zone. When the zone differs from your device's, the equivalent local time is shown too.

### Changed
- A time you set on a task is now floating by default: "9:00" stays 9:00 local when you travel to another time zone, instead of being tied to the zone you were in when you set it.
- Today, the home counts and the list sections update when the day, the clock or the time zone changes, instead of staying out of date until you reopen the screen.
- Time zone names written by Windows and Outlook calendars are understood.

## [1.0.0-rc.5] - 2026-10-20

Sync right away once the local network is allowed.

### Fixed
- After you allowed local network access, or after a run of failed syncs, opening the app or pulling to refresh could do nothing for a long while (up to hours), because the app waited for the retry delay of the failed syncs. Now it syncs at once.

## [1.0.0-rc.4] - 2026-10-19

Reach a server on your local network on Android 17.

### Fixed
- On Android 17 the app could not reach a server on your local network (for example a home server reached through split DNS), and every sync timed out. Now, only when your server is on the local network, the app explains why it needs the "Nearby devices" permission and asks for it.

## [1.0.0-rc.3] - 2026-10-15

### Changed

- A new task or subtask is kept when you tap elsewhere or leave the screen, as Enter does: no need to press Enter.
- Gradle 9.8.1 and Kotlin 2.4.21.

## [1.0.0-rc.2] - 2026-10-05

Second release candidate: reminders that survive phones which stop apps in the background.

### Added

- Missed reminders come back: when the app runs again (start, sync or any alarm), reminders the phone kept from showing in the last 24 hours (6, 24, 48 hours or never) are shown, marked "Missed at 10:30".
- Heartbeat: while reminders are pending, a silent alarm every 30 minutes brings back missed ones and sets every alarm again.
- Robust mode (optional, recommended on OPPO, Xiaomi, vivo, Huawei/Honor…): a foreground service with a minimal ongoing notification keeps the app alive so reminders arrive; it never uses the network.
- The test reminder now travels the real way, an alarm a minute ahead, and says whether it arrived on time, late or not at all.
- Reminders guide: warns when notifications are blocked in the system settings, asks not to pause the app when unused, and gives exact steps for each phone maker's settings.

### Fixed

- Notifications counted as allowed when the phone blocked them in its settings.
 - 2026-10-04

First release candidate of 1.0.0.

### Added

- Sign in with Nextcloud's Login Flow v2; the app password is encrypted with the Android Keystore.
- Offline-first CalDAV sync of Nextcloud tasks (VTODO): local database, operation queue with retries and backoff, ETags and sync tokens, periodic sync and pull to refresh. Unknown iCalendar properties are kept untouched.
- Conflicts never lost: a title or notes changed on both sides waits for you to choose; other fields are merged.
- Home as in Apple Reminders: Today, Scheduled, All and Completed tiles, then your lists; search.
- Lists: create, rename, recolor, choose an icon, reorder; delete only once allowed in Settings. Choose which lists are visible, so Deck's task lists stay out of the way.
- Tasks: round checkboxes with undo, notes, due date and time, priority, tags, URL, subtasks, moving between lists, manual or sorted order.
- Repeating tasks, including "the 3rd Friday of every month" and custom rules.
- Reminders that arrive: exact alarms, early reminders, snooze from the notification, an alarm-clock mode and a wizard for phones that stop apps in the background.
- Share text from any app to create a task.
- Settings: theme, pure black, dynamic colors, language, default list; export and restore them, optionally with the session sealed by a password.
- Tablets and wide windows: two or three panes.
- Accessibility: TalkBack reads each task as one element with its actions; layouts hold at 200% font size.
- English and Spanish.

[Unreleased]: https://github.com/qtekfun/UltimateTasks/compare/v1.0.0-rc.5...HEAD
[1.0.0-rc.5]: https://github.com/qtekfun/UltimateTasks/compare/v1.0.0-rc.4...v1.0.0-rc.5
[1.0.0-rc.4]: https://github.com/qtekfun/UltimateTasks/compare/v1.0.0-rc.3...v1.0.0-rc.4
[1.0.0-rc.3]: https://github.com/qtekfun/UltimateTasks/compare/v1.0.0-rc.2...v1.0.0-rc.3
[1.0.0-rc.2]: https://github.com/qtekfun/UltimateTasks/compare/v1.0.0-rc.1...v1.0.0-rc.2
[1.0.0-rc.1]: https://github.com/qtekfun/UltimateTasks/releases/tag/v1.0.0-rc.1
