# AGENTS.md

## Build, Test, And Validation

### Common Commands

- `./gradlew test`
- `./gradlew pluginJars` (the shaded plugin jars of every platform)
- `./gradlew check assembleDistribution` (what the CI checks run; `check` includes `test`, `integrationTest` and the checks of the jars)
- `./gradlew integrationTest` (tests tagged `integration`, which start database servers in containers; needs Docker)

`assembleDistribution` collects the shipped files under their final names in `build/distribution/`; the root `toolkitDistribution` block declares them, and workflows upload that directory as it is. `VERSION` sets the version; without it, Toolkit names a development build of the next release from git, such as `2.0.0-dev.507+9fb3413`.

### Live Tests

`socialismus-testing` starts the packaged jars on real servers through Anvil and drives simulated players through them. `socialismus-testing/JOURNEYS.md` plans the journeys by suite; tick a journey off in the pull request that adds it, and add one there when a feature needs it.

- every journey class carries the tag of its suite (`chat`, `commands`, `platform`, `sync`, `upgrade`, `modules`, and one per module built for Socialismus: `chirper`, `dialogue`, `essentials`, `bubbler`, `database`, `mentionator`, `chatter`, `swapper`, `colorizer`, `warden`, `roomster`), and each suite has an `anvil<Suite>Test` task; `anvilTest` runs only `JourneySuitesTest`, which fails when a journey is in no suite or in several, or when `servers.json` does not name the suites of each platform
- a journey describes behaviour and runs on every platform: Paper by default, another with `-Psocialismus.journeys.platform=neoforge` or `spigot`. Never copy a journey for a platform; `@Platforms(...)` limits one that cannot run elsewhere, such as Bubbler's, and what differs by platform, such as the name of the jar, comes from `Platform.CURRENT`
- `socialismus-testing/src/anvil/resources/servers.json` is the one list of platforms, their suites and their pinned server builds; the build, the journeys and the workflows read it, so a new version or suite is added there
- run one suite with `./gradlew :socialismus-testing:anvilChatTest`, or one journey with `--tests 'me.whereareiam.socialismus.testing.chat.*'`; `./gradlew :socialismus-testing:anvil` runs them all; a journey takes about half a minute, several run at once (`-Psocialismus.journeys.parallelism=1` runs them one after another)
- declare the network with `@Socialismus(network = ..., bundle = ..., modules = ..., moduleFixtures = ..., containers = ..., data = ..., configure = ..., proxyConfigure = ..., proxyListeners = ..., statistics = ..., accounts = ...)`: `network` picks one server of the run's platform (`STANDALONE`, the default), a proxy, or a proxy with the backends `lobby` and `survival` (`BACKENDS`, `PROXY_AND_BACKENDS`, `PROXY_AND_LOBBY`), whose servers are of the run's platform too, where a proxy can have them (`Platform.behindProxies()`: Paper, and NeoForge before 26.3); `modules` installs module jars in `modules/` and `moduleFixtures` the altered jars of the module-system journeys; `containers` runs containers such as Redis as processes of the network, on Docker while the servers run on the host, which files reach through Anvil's `${anvil.process.redis.host}` and `${anvil.process.redis.port}`; `configure` classes write Socialismus's files through its models (`ServerFiles`, or `ServerFiles.text` for a file with such placeholders), `proxyConfigure` adds files only the proxy gets, `proxyListeners` gives the proxy ports of its own that files name through `${anvil.process.proxy.host}` and `${anvil.process.proxy.listener.<name>}`, `data` starts from a directory of the test resources, such as `data/2.0.0-RC6`, and `statistics` sends the statistics, off otherwise, to `StatisticsReceiver`, which stands for FastStats; `accounts` lets players sign in with the accounts of `Accounts`, which stands for Mojang, so a player can rename; it needs a network with a proxy
- drive players with `Player.joins(anvil, "Alice")`, `switchesTo(Network.SURVIVAL)`, `chat`, `command`, `sees` and `neverSees`, the console with `Console.of(anvil)` or `Console.of(anvil, Network.LOBBY)`, and any process, a container included, with `anvil.processes().freeze("redis")`, `thaw`, `kill` and `restart`; `sees` only looks at what arrived since the player's previous step
- the journeys' classpath leaves out Adventure, which Anvil's player workers only take from their protocol library, so files are written with plain Configura
- the development scenarios in `development/` are networks to join with your own client, declared with `@Socialismus` like a journey: `./gradlew :socialismus-testing:anvilRun --scenario=paper` (also `proxy`, `bundle` and `sync`) starts one in the foreground and prints the address to join; `anvilScenarios` lists them
- a server of a journey downloads no library: it starts with the folder `collectLibraries` fills from the `me.whereareiam.attache` plugin of every project, and a network whose server downloaded another one fails with its name (`LibraryFolder`); declare that library with `attache(...)` instead of adding it to the journeys. Only `LibrariesTest` starts a server without them, through `@Socialismus(downloads = true)`; keep it the only one, since such a server asks Maven Central for dozens of files
- `./gradlew :socialismus-testing:anvilDownload --scenario=pinned-servers` downloads every server of `servers.json`, their Java and the players' libraries, and starts none
- a failed journey keeps its network under `socialismus-testing/build/anvil/`; read the servers' `logs/latest.log` there; one that did not start or stop in time left the stacks of its threads at the end of its `anvil-console.log`
- journeys run on the newest versions; `-Psocialismus.journeys.minecraft=1.16.5` and `-Psocialismus.journeys.velocity=4.0.0` run them at another version that `servers.json` pins, on the Java Anvil picks for it, and `@MinecraftVersions(since = ..., before = ...)` skips a journey where it does not apply; `JOURNEYS.md` lists the versions of the compatibility matrix and why each; a journey whose outcome depends on the version also carries `@Tag("compatibility")`, beside its suite, and `anvilCompatibilityTest` runs those

### Convention Plugins

A module's build file holds its role, dependencies and metadata; shared behaviour lives in `build-logic`:

| Plugin | For |
| --- | --- |
| `module-java` | every Java module: Java 21 toolchain, Lombok, the libraries Socialismus provides at runtime, JUnit |
| `module-api` | a published API: `module-java` plus Maven publishing |
| `module-texts` | beside one of these, a module whose default texts name what a word is, `<name>` or `<bad>`, and no colour: the build fails on any other tag and on two coloured words that touch. New texts take it; modules that still write colours follow |
| `packaging-shaded-jar` | a jar that bundles its dependencies, with the relocations of `LibraryRelocationPlugin` |
| `packaging-platform-jar` | a plugin jar; `platform { name.set("PAPER") }` names its classifier and `Plugin-Type` and it fills `plugin.yml` and `paper-plugin.yml` |
| `packaging-bundle-jar` | the bundle jar: every platform whose `platform` block keeps `bundled`, with the descriptors it lists in `descriptors` |
| `packaging-mod-jar` | the jar of a mod platform for one Minecraft version, such as `NEOFORGE-1.21.1`: `socialismusMod(java, adventure, range)` names the Java, the Adventure major and the Minecraft versions; it holds Socialismus's classes alone, under their own names, and `checkModJar` fails when others get in; `checkAdventure` fails when the jar asks for another Adventure major than its adventure-platform is built for |
| `packaging-module-jar` | the jar of a Socialismus module; `socialismusModule { name.set("Chirper") }` names the jar and fills `module.yml`; every module jar is rewritten for Java 11 with JvmDowngrader when it is built |
| `packaging-downgraded-jar` | the BUKKIT jar, for servers on an older Java, `downgrade { java.set(11) }`: it applies Attache's `me.whereareiam.attache.bootstrap`, `src/bootstrap/resources/plugin.yml` names Attache's `BukkitBootstrap` as `main`, `bootstrapJar` is the jar a server loads and is rewritten for Java 11, and it carries Socialismus's own jar (`shadowJar`) as built, which the bootstrap downgrades together with its libraries only on a server whose Java is older |

What a module's jar is made of lives in `socialismus-module/module-gradle`, a Gradle build of its own that `build-logic` builds on and that is published as the plugins `me.whereareiam.socialismus.module` and `me.whereareiam.socialismus.module-part`, for modules built outside this repository. Change how module jars are built there, never in `build-logic`, so both kinds stay alike; `check` and `publish` of this build include it, and `docs/content/developer/writing-a-module/` describes it for module authors.

The modules compile with Java 21 whichever Java runs Gradle; `platform-bukkit-paper` and `platform-proxy-velocity` use a Java 25 toolchain, because the Paper API of 26.x and the Velocity API of 4.x are built for Java 25. `platform-bukkit-paper` still compiles for Java 21 (`options.release`), which Paper 1.21.10 runs on, so nothing in the PAPER and bundle jars is downgraded.

### Module Families

A family is a folder holding its assembly, which only wires the parts together, beside its `-api` and `-common`:

```text
socialismus-module/
  module/           assembly: ModuleConfiguration     :socialismus-module:module
  module-api/       contracts for modules              :socialismus-module:module-api
  module-common/    loading, resolving, providers      :socialismus-module:module-common
  module-gradle/    Gradle plugins modules are built with, a build of its own

modules/module-dialogue/
  dialogue/         assembly, the Dialogue jar         :module-dialogue
  dialogue-api/     contracts, models, `store/`        :module-dialogue-api
  dialogue-common/  logic, config, message provider    :module-dialogue-common
  dialogue-command/ /message, /reply, /unread          :module-dialogue-command
  dialogue-network/ delivery over SocialismusNetwork   :module-dialogue-network

modules/module-essentials/
  essentials/           assembly, the Essentials jar       :module-essentials
  essentials-api/       contracts, texts                   :module-essentials-api
  essentials-common/    features' lifecycle, playtime      :module-essentials-common
  essentials-command/   /socialismus features              :module-essentials-command
  essentials-feature/   feature-lock/, feature-restrictions/, feature-slow-mode/
  essentials-platform/  platform-bukkit/, platform-neoforge/
```

- logic belongs in `-common`, never in the assembly
- a feature of Essentials is a family member of its own in `essentials-feature/`, with its settings file `features/<id>.yml`, texts and commands: it implements `Feature`, which starts and stops while the server runs, and its Guice module joins the assembly
- what a module reads from the game itself, such as Essentials' playtime, is a part of that module in `<family>-platform/`, never of the core; a NeoForge part is compiled once, for the oldest NeoForge, and names no class a later Minecraft renamed
- add a further side, such as `-command`, only when it exists; a small family starts with its assembly alone
- a module's runtime libraries are Attache libraries of its own: declare them with `attache(...)` in the part that uses them (applying the `me.whereareiam.attache` plugin there), and Socialismus loads them into the module's class loader before its main class; put optional ones, such as one database driver, in a `group(...)` and load it with `context.libraries().load(...)` from the module
- a module shares its API, and the libraries that API exposes, with the modules that depend on it through `socialismusModule { exports.add("org.jdbi") }`: package names, each with its subpackages; the build writes them to `module.yml` and `checkModuleExports` fails when one has no class in the module or on its classpath
- modules are Chassis extensions (`me.whereareiam.chassis`): `socialismus-module` makes one `ChassisHost` of them, and the rest of Socialismus sees it as Chassis's `Extensions`; a main class implements `SocialisticModule` with `enable(ModuleContext)` and `disable()`, is made by Socialismus's injector, and gets its folder `modules/<id>/` from `context.dataFolder()`
- a module's `module.yml` is a Chassis descriptor and says what it is built for and what it needs, one fact in one place:
  - `id`: lowercase with hyphens, such as `socialismus-network`; it names the module's folder and what other modules depend on; `name` is what admins read
  - `host`: the Socialismus versions, as a range filled by the build (`@host@`, `^` and Socialismus's host version); `version` is filled by the build too (`@projectVersion@`)
  - `platforms`: where it runs, any one of them, such as `{name: paper, version: ">=1.16 <1.22 || ~26.1"}`; the detected platform is exact, so Folia runs a module only when it lists `folia`
  - `dependencies` (other modules by id; their exports reach the dependent), `requires` (an integration Socialismus offers, by its name in lower case, such as `packetevents: "*"`) and `peers` (a plugin the platform loaded, with the `packages` of it the module uses); dependencies and peers may be `optional`
  - versions are ranges such as `^2.0.0` or `>=1.16 <1.22`, and any version when left out
  - `updater`: Socialismus's own field, read into `ModuleFields`
- Socialismus's host version is its version with `-RC7` written `-rc.7`, so pre-releases order by number; a development build, such as `2.0.0-dev.508+3293b6e`, is already a pre-release of the release it leads to, and its modules carry the same version
- a module's texts are `@Messages("<id>")`, one file per language in its folder, `modules/<id>/languages/en.yml`, whose keys leave the id out; only the core splits a language into files by subject, `languages/en/socialismus/chat.yml`
- modules stop in reverse dependency order, so a module still reaches what it depends on while it stops
- a folder of files that each hold a list, such as `tags/` or `answers/`, is read with `ConfigFolder`
- conditions, such as `requires`, `reaches` and `bypass`, are the last keys of their block, in the config classes, whose field order is the order of the written files, and in the examples and tables of the documentation; `checkConditionsLast` fails a config class with a field after them
- a module that keeps a chat message from everyone but its sender sets `ChatMessage.setSenderOnly(true)` in a chat worker below priority 90, before the text goes through `Writings`, where Mentionator tags players; the relay, bubbles and tags leave such a message alone
- the message system behind Dialogue is a `MessageProvider`: Dialogue's own holds its rules once, on the stores of `DialogueStores`, which are Socialismus's `Stores` unless a module offers others; a module that brings a message system of its own offers it under `DialogueResources.PROVIDER`. Private messages, ignores and preferences are kept by a player's unique id, never by name
- what has to follow a chat message, such as an answer to it, starts at `ChatDeliveredEvent`; at `ChatBroadcastEvent` the message is still to be sent, which takes a while on a busy server
- run commands about a player as the console with `PlayerCommands`, which runs none for a name that could change them; `PlatformInteractor.runAsConsole(command)` is for a command that names no player. Never put a text a player wrote into either
- a module sees of Socialismus only the packages `ModuleHostFactory` exports: Socialismus's own, the libraries it provides and the server's API; a new library modules use joins that list
- text players write passes the handlers of `Writings` (`me.whereareiam.socialismus.writing`) once, on the writer's server, before it is sent: a module that checks or changes text adds a `WritingHandler` for its step (`ADMIT`, `MODERATE`, `SWAP`, `TAG`, `COLOUR`), never a chat worker, and a module in which players write something of its own hands it in under a `WritingPlace` named `<module id>:<name>`, such as `dialogue:private`, which is `confidential()` when only its writer and readers may see it, while `ChatMessage.setConfidential(true)` says so for one chat message, so whoever reports on a text asks `Writing.isConfidential()`; neither side knows the other
- a module that switches a player's chat to something of its own, as Dialogue does for a conversation and Roomster for a room, hands `ChatFocus` (`service.chat.focus`) a `FocusTarget` instead of listening for the chat, so a player's chat goes to one place at a time, and calls `close("<module id>")` when it stops
- staff read what does not reach them through `Spying` (`service.spy`) alone: a module adds a `SpySubject` with a `spy` block of `SpySettings` in its file, removes it when it stops, and tells players with `notify`; a chat message that belongs to a subject of its own, such as a room, carries `SpyTopic.ATTRIBUTE`, and `ChatSpying` shows it
- `socialismus-testing/fixture/` holds modules built only for the module journeys, such as one that exports a package and one that depends on it, `module-messenger`, which replaces Dialogue's message system, and `plugin-moderator`, a Bukkit plugin that moderates the chat of the chat journeys

### Platforms

Platforms are grouped under `socialismus-platform/type/` by what their members share; beside it, `common/` holds what every platform shares and `bundle/` builds one jar for several platforms:

```text
socialismus-platform/
  bundle/               PAPER and VELOCITY in one jar  :socialismus-platform:bundle
  common/               shared by every platform       :socialismus-platform:common
  relocated/            renames of the plugin jars     :socialismus-platform:relocated
  type/
    platform-bukkit/    the Bukkit API
      common/           shared by Bukkit and Paper     :platform-bukkit-common
      bukkit/           BUKKIT jar                     :platform-bukkit-bukkit
      paper/            PAPER jar                      :platform-bukkit-paper
    platform-proxy/     proxies
      velocity/         VELOCITY jar                   :platform-proxy-velocity
    platform-mod/       mods, one jar per Minecraft version
      neoforge/         src/ shared by every version
        1.21.1/         NEOFORGE-1.21.1 jar            :platform-mod-neoforge-1-21-1
        1.21.11/ 26.1/ 26.2/ 26.3/                     and so on for each version
```

- `common/` starts Socialismus (`PlatformInjector`), binds the integrations every platform offers (`PlatformConfiguration`), turns the statistics on, and keeps scheduled tasks (`PlatformScheduler`); a platform adds only what its own API needs
- the BUKKIT jar runs on Adventure 4 (`adventure-v4` in the version catalog), which adventure-platform-bukkit is built for; on another major it fails while sending and kicks the player, so `checkAdventure` guards it
- Spigot's chat event only carries strings, and moderation plugins edit, cancel and limit messages in it, so chat stays in the event and `ChatDeliveryListener` sends each player their own view at its last step, `MONITOR`; `ModerationTest` holds it to what the other plugins decide
- `module-java` compiles against Adventure 4, the oldest a jar runs on, because the text builders of classes compiled against Adventure 5 are missing in 4; only PAPER compiles against 5, as the Paper API does. The published API names Adventure 4 too, for the modules others write
- the bundle merges the classes of its platforms, so it only carries platforms whose shared classes are identical; Bukkit relocates Adventure and sets `bundled.set(false)`
- `./gradlew :socialismus-testing:anvilRun --scenario=bundle` starts Velocity and Paper with the bundle jar
- `relocated/` holds what the plugin jars rename their downloaded libraries to; a mod jar leaves it out, because mods share one copy of a library
- NeoForge gets its libraries from Attache's locator, `attache-neoforge`, which an admin installs in `mods/` beside Socialismus; the jar nests nothing. A module jar is one file for every platform: `ModuleRelocation` maps the names its classes were relocated to back to NeoForge's plain ones when it is loaded
- NeoForge 1.21.1 loads each library as a Java module, so no two libraries may hold the same package
- NeoForge has a jar per Minecraft version, because each needs its own adventure-platform-neoforge: a folder named after the version holds the build file and only the sources that changed in it, which the newer versions take too (Toolkit's `version-sources`)
- a new Minecraft version is a folder in `neoforge/`, its versions in `gradle/libs.versions.toml`, its NeoForge in the journeys' `Versions`, and its jar in `.github/release-distribution.yml`; the build, the release files and the journeys find the folder themselves
- every permission Socialismus's files name is registered with NeoForge at startup, where operators hold them without a permission mod; one a reload adds follows the operators until the next restart
- NeoForge has no event for the game's join and quit messages, which `mixin/` hides
- `integration-statistics` sends what Socialismus is used with to bStats and FastStats, and its errors to FastStats, through Statistica; a platform binds its `StatisticsPlatform`. Only values Socialismus defines leave the server, never a name or text of a player, chat, server or third-party module; `docs/content/configuration/statistics/` lists every one, so it changes with them. A new module of this repository joins `OfficialModules`
- log an exception with `Logger.severe(exception, "Could not load %s", name)`: the template leaves the server with the error report, the values never do
- every platform's jar brings Statistica and FastStats relocated, also NeoForge's; the BUKKIT jar brings Gson too, because FastStats needs a newer one than old servers have
- a new platform joins the group it shares code with, such as BungeeCord in `platform-proxy/`; a group gets its `common/` once two members share something

## Branching And Pull Requests

### Branch Flow

- Build each feature, fix, or isolated piece of work in its own `feature/...` branch.
- Merge feature work into `dev` through a pull request. Pull requests are merged by rebase: each commit lands on `dev` as written, so a branch holds clean conventional commits and no fixups.
- Releases are cut from `dev`: publishing the release draft tags the current `dev`.

### Pull Request Checks

- Every pull request gets the metadata check (title and label) and the checks: `check` and `assembleDistribution`, and one job per journey suite and platform: every suite on Paper and on NeoForge, and on Spigot the ones `servers.json` lists as its `checks`.
- The `dev` ruleset requires `Title and labels` and `Checks / Result`, which passes only when the build and every journey suite pass, so a new suite needs no change to the ruleset.
- Dependabot groups minor and patch updates into one pull request per ecosystem, and a major update gets a pull request of its own. Our own libraries (`me.whereareiam*`) share one pull request, major updates included. `dependabot-auto-merge.yml` turns on auto-merge for a pull request without a major update, so it merges once the checks pass; one with a major update waits for review. The merge goes through a GitHub App, because a merge by `GITHUB_TOKEN` would not start the workflows of the push to `dev`; its `MERGE_APP_CLIENT_ID` and `MERGE_APP_PRIVATE_KEY` are Dependabot secrets, since a run Dependabot starts gets no Actions secrets.
- Label a pull request with exactly one of `feature`, `change`, `bug`, `dependencies`, or with `skip-changelog`; `major` may accompany a category.
- Add `module:chirper`, `module:bubbler`, `module:dialogue`, `module:essentials`, `module:mentionator`, `module:chatter`, `module:swapper`, `module:colorizer`, `module:warden`, `module:roomster`, `module:redis`, `module:channelizer`, `module:database`, `module:network` or `module:link` when a pull request or issue concerns that module's jar; work on the plugin itself carries no such label.
- A run keeps as artifacts only what someone downloads: `socialismus-plugins-<version>` from a development build or release, and `test-results` when a test failed.
- Development builds are started manually and publish a development build of the next release (`2.0.0-dev.508+3293b6e`: the release the draft resolves to, the commits since the last release, and the commit), resolved by devops' `release/version/resolve`: to Maven, and as a GitHub pre-release of that name with the plugin and module jars and the changes since the previous pre-release (the release categories of `.github/release-drafter.yml` under a development heading; the steps are devops' `release/notes/compose`, `release/prerelease/create` and `release/files/attach`, the last one shared with the release). The workflow token makes it, so it starts no release workflow and the release draft keeps counting from the last release. A published GitHub release publishes Maven artifacts, attaches the jars, and publishes to the stores; a manual run of the release workflow only republishes to the stores.
- Entry workflows only select a trigger and call `reusable-verify.yml`, `reusable-journeys.yml` and `reusable-publish.yml`; shared steps come from `whereareiam/devops`, and the store publishing from `whereareiam/blockops`.
- `compatibility.yml` runs the journeys tagged `compatibility` at the older versions of each platform, one job per platform and version, or two that share them where servers are slow (`splitBefore` in `servers.json`; `JourneyParts` deals the journeys, so nobody lists them), on pull requests that touch the platforms, the modules or the build, and on pushes of those to `dev`; it is not required by the `dev` ruleset.
- The `Journeys` workflow, started by hand, runs any part of the journeys: the suites, platforms and versions given, each a list or `all`. Everything at once, before a release, is `all`, `all`, `all`: every suite at the newest version and the `compatibility` journeys at the older ones. `.github/scripts/journey-runs.sh` splits each selection into jobs.
- The Gradle build cache is on. `build-cache.yml` compiles on every push to `dev` and writes the Gradle cache the checks start from; when the checks start running other tasks before their tests, add those tasks to its command.
- The `prepare` job of `reusable-journeys.yml` downloads everything the journeys need once: the libraries of the build and of the servers and the jars, in a Gradle cache of that run that is deleted when every journey passed or the pull request moves on, and every server of `servers.json` with the libraries of Anvil's players, in an Anvil cache that lasts until a pinned server or Anvil's version changes (`.github/actions/journey-servers`), so pull requests read the one of `dev`. The journey jobs only read both and run Anvil offline (`-Psocialismus.journeys.offline=true`), so a server or player library that is missing fails its journey; only the images of the containers, which Docker keeps, they download first (`ContainersScenario`), and no job but the one with `LibrariesTest` asks Maven Central, which refuses GitHub's machines once many of them do.
- GitHub keeps 10 GB of caches for the whole repository and drops the ones used longest ago, also while a run still needs them. `forget-caches.sh` deletes what no run reads any more, and `pull-request-closed.yml` everything of a pull request that closed; name a new cache after what decides its content and nothing else.

### Issues

- A suggestion opens with `suggestion`, the label of an idea not decided on yet. An accepted one trades it for `feature` or `change`; a declined one is closed as not planned.
- A bug report opens with `bug`.

### Release Notes

A merged pull request lands in the release draft as `* <title> ([#<number>](<url>))`, under the category of its label. The draft is written for server admins and players, so the title and the label decide what they read.

#### Titles

- use the strict format `Area: Description`, with a past-tense description of what changed for the reader: `Introduced`, `Changed`, `Fixed`, `Removed`
- describe the effect, not the implementation: `Chat: Fixed messages of muted players reaching the global chat`, not `Chat: Checked the mute state in the chat pipeline`
- the draft sorts by the exact area, so spell an area exactly as listed below

Areas for admins and players:

`Chat`, `Commands`, `Configuration`, `Integrations`, `Messages`, `Modules`, `Placeholders`, `Platform`, `Spying`, `Synchronization`, `Updates`, `Chirper`, `Bubbler`, `Dialogue`, `Essentials`, `Mentionator`, `Chatter`, `Swapper`, `Colorizer`, `Warden`, `Roomster`, `SocialismusRedis`, `SocialismusChannelizer`, `SocialismusDatabase`, `SocialismusNetwork`, `SocialismusLink`, `Statistics`

- reuse an existing area whenever one fits; a new admin command is `Commands`, a new setting in a module's file belongs to that module's area
- add a new area only for something admins recognise by that name, such as a new feature, module, or config file, and add it to this list in the same pull request
- never use Gradle module, package, or class names as an area: no `Common`, `Adapter`, `Runtime`, `Bootstrap`, `Printer`

`API:` is for changes a module or plugin developer compiles against or listens to: public types, events, and module contracts. The drafter moves `API:` changes out of their category into a closing "For developers" section. A change that matters to both admins and developers takes the admin area; mention the API part in the pull request body.

#### Labels

| Label | Use for | Draft section |
| --- | --- | --- |
| `feature` | something new for admins, players, or developers | What’s new |
| `change` | changed behavior, configuration, or API | Enhancements |
| `bug` | a fix for a bug that shipped in a release | Fixes |
| `dependencies` | a library update | Dependencies |
| `skip-changelog` | anything a reader of the release would not notice | not listed |

Use `skip-changelog` for:

- internal refactors with no effect on admins, players, or the public API
- build, CI, test, and documentation-only changes
- a fix for a bug that never shipped: when the broken code was introduced after the last release, the fix belongs to the work that introduced it, not to the release notes; compare against the last release tag (`git grep <symbol> <tag>`, `git log <tag>..HEAD -- <path>`) to decide
- changes to something that was itself added after the last release and never shipped

Add `major` next to the category when admins or developers must act on upgrade: configuration moved or reset without a migration, stored data that is not carried over, or an incompatible public API change. One `major` pull request makes the draft a major version.

#### Release notes file

The drafter rebuilds the draft on every push to `dev`, so text typed into the draft is lost. Everything written by hand, such as the subtitle, the summary, upgrade notes, and security callouts, lives in `.github/release-notes.md` and is changed through pull requests like any other file.

```markdown
---
version: 2.0.0
---

# Update 2.0.0 - Modules

One or two sentences about the release.

## Upgrading

* Update from 2.0.0-RC6; older versions are not supported.
```

- the content replaces the subtitle and summary placeholders of the draft only while `version` matches the version the draft resolves to; notes of a published release therefore never reach the next draft
- when a change needs a note, add it to this file in the same pull request; if the file names an already published version, start the notes of the next release by replacing the whole file and setting `version` to the version the draft shows
- keep the heading as `# Update <version> - <subtitle>`; the stores take the subtitle as the version name
- bullets in this file are not sorted into the changelog

#### Publishing a release

- fix the changelog part of the draft by editing titles and labels of merged pull requests, then rerun the `Release drafter` workflow
- the subtitle and summary come from `.github/release-notes.md`; the release workflow stops while a placeholder is left
- the summary names what admins must do on upgrade (everything labelled `major`) and calls out security fixes
- the release workflow attaches `release-notes-bbcode.txt` for stores without automatic upload, such as SpigotMC and spigotmc.ru
