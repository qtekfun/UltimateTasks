<!--
SPDX-FileCopyrightText: 2026 UltimateTasks contributors
SPDX-License-Identifier: GPL-3.0-or-later
-->

# Google Play

The app is in the Play Console as `com.alforjadigital.ultimatetasks`, in **internal testing** since 2026-12-30. The first bundle (version code 1020099) was sent by hand, as Google requires.

## Every release goes by itself

`release.yml` signs the bundle with the upload key in its job `sign-bundle` and keeps it in the release, next to the APK, with its SHA-256. The last job, `play`, sends that same file to internal testing and, once a person has released a first version in closed testing, there too, with `tools/release/play_upload.py` and the notes of `fastlane/metadata`. The closed testing track it uses is the one every app has (*Alpha*), not one made by hand. It never touches open testing or production: those are always done by a person in the console.

It runs after the release is published. If Google refuses, the release is out all the same and only that job has to be run again. The **Release** workflow run by hand signs the bundle and logs in to Google, and sends nothing.

| Secret | What it is |
|---|---|
| `PLAY_UPLOAD_KEYSTORE_BASE64`, `PLAY_UPLOAD_PASSWORD` | The upload key (alias `upload`). Google can reset it if it is lost or leaks. |
| `PLAY_SERVICE_ACCOUNT_JSON` | The key of a Google Cloud service account, in a project with the Google Play Android Developer API enabled. In *Users and permissions* of the console it has permission to release to testing tracks, app by app, and nothing else. |

Until the app is published for the first time, Google may take only **drafts** through the API. The script then leaves a draft and warns: open it in the console and roll it out.

## Keys

| Key | Signs |
|---|---|
| Project key (`UT_*`) | The APK of the releases of this repository. Google does not have it. |
| Upload key | The bundle, so that Google knows who sends it |
| App signing key | What the phone installs from Play. Made and kept by Google. |

So the APK and the Play version have different signatures: to go from one to the other, uninstall first. The tasks are in Nextcloud, and sync again after signing in.

## Before anybody outside the internal test gets it

Google reviews these permissions for closed testing, open testing and production. Checked in its policies in December 2026:

- `USE_EXACT_ALARM` is only for alarm, timer and calendar apps. For the rest, Google points to `SCHEDULE_EXACT_ALARM`, which the user grants in the system settings.
- `FOREGROUND_SERVICE_SPECIAL_USE` (robust mode) takes a form with its description and a video.
- `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` is only for apps whose main function breaks without it.

The store descriptions of `fastlane/metadata` name another company's app: use the ones below.

- Spanish: `Tus tareas de Nextcloud, sin conexión y con avisos que llegan a su hora`
- English: `Your Nextcloud tasks, offline first, with reminders that arrive on time`
