<h1 align="center">
  <img src=".github/assets/logo.png" alt="Logo" width="200" />
  <br />Slick for Android
</h1>
<h3 align="center">Native <a href="https://github.com/3kh0/slick">Slick</a> mods for Slack on Android via Morphe</h3>

<p align="center">
  <a href="https://morphe.software/add-source?github=3kh0/slick-morphe&name=Slick%20Android">
    <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
  </a>
</p>

Slack should not be awful to use on Android. Let's fix that!

## Features

- Block telemetry: stop Slack usage events, performance traces and Sentry reports
- Silent typing: don't send typing indicators
- Message logger: keep deleted messages and edit history
- AMOLED theme: true black dark mode for the night owls
- Custom font: choose Lexend or your own TTF/OTF
- Show pronouns next to message timestamps
- Who reacted next to reaction counts
- Anonymous file names for uploads
- Huddle noise suppression: turn on the Voice Focus noise filter Slack ships but never enables
- Last seen: latest message activity per person
- Cache cleaner: manage Slack's cache and storage
- Feature flags: turn Slack features and experiments on or off

Open your profile in the top right, then **Preferences > Slick settings**. The older profile menu also has a direct **Slick settings** shortcut.

## Selecting the right patch

Supported Slack versions are **26.12.20.0** and **26.12.10.0**.

For most people, **Slick Android** is the only patch you will need. It includes every individual patch, has ways of toggling features on and off within the app, and has the most polish.

If you want to create a custom build, enable [Morphe's **Expert mode**](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patching-expert-mode.md), deselect **Slick Android**, and select only the individual patches you want. This is not recommended unless you know what you're doing.

## Build from source

You will wanna nab a copy of JDK 21+ on Linux or macOS. I made a few handy scripts that will all the goodies into `work/`.

```sh
export JAVA_HOME=/path/to/your/awesome/jdk
bash build.sh   # writes dist/slick-android-0.0.0-dev.mpp
bash lint.sh    # format and lint (--fix to apply!)
```

## Updates in Morphe

Use **Add to Morphe** above to get automatic updates. In **Sources**, open Slick Android and tap **Version** to read what changed. After updating the source, patch Slack again to apply the changes. The Slick bundle version and the Slack APK version are independent.

## Testing Slack compatibility

Before publishing, Linux CI patches each supported Slack base APK on pushes to `main` and `dev`. Pull requests run lint and build without access to private APKs. These tests verify patch application and archive integrity. Check runtime behavior on Android separately.

Maintainers with fixture access can run `bash test-patches.sh /path/to/fixtures` after `bash build.sh`. When changing Slack targets, add the gzip-compressed base APKs to the private fixtures repo, pin its commit in `ci.yml`, and update `scripts/slack.sha256` with hashes of the uncompressed files.

## Releasing

After CI passes on `main`, [semantic-release](https://semantic-release.org/) reads the commits since the last release, builds the versioned bundle, tags it and publishes it to GitHub. Once the upload matches the local SHA-256, CI updates both Morphe metadata files together. Keep the [Morphe source](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md) on `main` for stable updates. The optional `dev` branch publishes prereleases such as `1.3.0-dev.1` to its own metadata.

Use a Conventional Commit title for the final commit on the release branch. Write it for someone reading the changelog on their phone.

| Example | Version change |
| --- | --- |
| `fix: Restore reaction avatars` | Patch |
| `perf: Load message history faster` | Patch |
| `bump: Support Slack 26.12.20.0` | Patch |
| `feat: Add Voice Focus to huddles` | Minor |
| `feat!: Require a newer Android version` | Major |
| `docs: Update install instructions` or `ci: Update release tooling` | None |

A `BREAKING CHANGE:` footer also triggers a major release. No manual tag or version edit is needed.

## License

GPLv3, see [`LICENSE`](LICENSE). Lexend is under the [SIL Open Font License 1.1](fonts/Lexend-OFL.txt). The feature flags and telemetry patches and general inspiration are from [`HagiaHaya/morphe-patches`](https://github.com/HagiaHaya/morphe-patches) (GPLv3).
