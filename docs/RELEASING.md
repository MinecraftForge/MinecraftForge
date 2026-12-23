# Releasing Forge

Forge uses **per-subproject versioning**. Each published sub-project has its own
version that moves only when the files that affect *that* project change. The root
project (`forge`) is the installer and re-bundles the published sub-projects, so
its version moves whenever any of them do — that keeps the installer a unique
snapshot of the exact set of sub-project versions it ships.

Versions are computed by [GitVersion](https://github.com/MinecraftForge/GitVersion)
from git tags. Nothing is auto-tagged; you tag by hand.

## The point in ten seconds

Run it once and you can see exactly what version every project would publish:

```
$ ./gradlew versionReport

| project             | version     |
| ------------------- | ----------- |
| root                | 26.4-67.0.5 |
| :fmlcore            | 26.4-67.0.1 |
| :fmlearlydisplay    | 26.4-67.0.1 |
| :fmlloader          | 26.4-67.0.1 |
| :fmlloader-tests    | 26.4-67.0.5 |
| :forge-examiner     | 26.4-67.0.1 |
| :forge-mdk          | 26.4-67.0.5 |
| :forge-tests        | 26.4-67.0.3 |
| :forge-transformers | 26.4-67.0.1 |
| :javafmllanguage    | 26.4-67.0.1 |
| :lowcodelanguage    | 26.4-67.0.1 |
| :mclanguage         | 26.4-67.0.1 |
```

Add `-PversionReportVerbose` to also see the shared tag, each project's offset,
and whether a project is published independently or inherits the root version.

That is the whole idea in one command. Everything below explains how the numbers
are computed.

## Version shape

    <mc>-<tag>.<offset>            e.g.   26.4-66.0.3

* `<mc>`     the Minecraft version, from the build (e.g. `26.4`).
* `<tag>`    the root tag (shared by all projects via `shared-tag = true`).
* `<offset>` the commits since that tag that affect *this* project. It is `0` when
             the repo sits exactly on the tag, so a fresh tag reads `66.0.0`, never
             `66.0.1`.

There is no project name in the version: every project is published to its own
maven artifact, so the coordinate is already unambiguous.

## Versioning

By default every sub-project shares the root tag (via `shared-tag = true`). The
root declares no tag prefix, so the shared tag is a plain number (e.g. `67.0`)
and every project reads `26.4-67.0.<offset>` -- they all move off the same tag
and differ only in their offset. The shared tag should be updated for every new
Minecraft version.

### Giving a project its own tag

To let one project version off its own tag series instead of the shared one, set
an explicit `tag` on that project in `.gitversion.toml`. An explicit tag is always
respected, even while `shared-tag = true`:

    [fmlcore]
    tag = "fmlcore"

Then cut tags for that project using the same prefix (`fmlcore-1.0`,
`fmlcore-1.1`). `fmlcore` now versions off its own series (e.g. `26.4-1.0.3`)
while the other projects keep sharing the root tag.

## What bumps what

A project's offset counts a commit when it touches that project's folder **or** one
of the shared build inputs the project includes (such as build logic — see
`.gitversion.toml` for the exact list).

| A commit touches ...                                      | Bumps                                 |
|-----------------------------------------------------------|---------------------------------------|
| a project's own folder (e.g. `fmlcore/`)                  | that project **and** the root         |
| a shared input (such as build logic)                      | **all** sub-projects **and** the root |
| the root's own files (`src/`, `patches/`, `build.gradle`) | the root only                         |


Because the installer re-bundles the published projects, any published-project
change also moves the root, so the installer is rebuilt as a new unique coordinate.

## The .gitversion.toml

The config lives in `.gitversion.toml`. Shared settings sit in `[root]` and apply
to every published project, so they are not repeated in each section:

* `shared-tag` -- sub-projects share the same un-prefixed tag as the root.
* `shared-include` -- extra files outside the sub-project folders to include in
  their build number calculations.
* `count_subprojects` -- the root counts its sub-projects so it stays a unique
  snapshot; set `false` to opt out.

Each published project is a single bare section; the section name is its `path`
and `tag` prefix, and the shared inputs above are inherited:

    [fmlcore]

Add `include` / `exclude` to a section only when that project needs inputs of its
own:

    [fmlearlydisplay]
    include = [ "gradle/earlyDisplayLibs.versions.toml",
                "gradle/earlyDisplayTestLibs.versions.toml" ]

## Tagging

Tags are shared across Minecraft branches, so choose a distinct version per branch
when you need one. A single tag on the root (e.g. `66.0`) sets the base for all
projects. The offset is added automatically, producing the `26.4-66.0.3` shape.

    git tag 66.0

### Seed tag (first release on a branch)

One tag on the root is enough — `shared-tag = true` propagates it to every
sub-project. Cut it at the commit you treat as the baseline:

    git tag 66.0
    git push origin 66.0

Every project then reads `26.4-66.0.0` at that commit.

### Releasing a newer version

1. Commit the change.
2. Check the current state:

       ./gradlew versionReport

   This prints each project's computed `version`.
3. Cut a new root tag and push it:

       git tag 66.1
       git push origin 66.1

4. Build and publish. All projects reset to offset 0 at the new tag
   (e.g. `26.4-66.1.0`). Projects whose offset was non-zero since the previous tag
   are now published at their new coordinate; the installer downloads them instead
   of bundling them.

## Changelogs

Each published project ships its own changelog, and it is scoped to **that**
project. Its start point is the **last major** of the current tag -- the first
octet followed by `.0` (GitVersion's `lastMajor`): tag `66.1` anchors to `66.0`.
So the changelog spans the whole current major series, not just the commits
since the latest release.

This is wired in `ConventionPlugin`: the changelog `from` marker is set to
`versions.changelogBase` (which is `gitversion.of(project).lastMajor()`), giving
a resolvable git ref (e.g. `66.0`). You do not configure it per project; it
follows from the tags you cut.
