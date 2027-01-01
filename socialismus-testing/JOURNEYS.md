# Journeys

Live player journeys start the packaged Socialismus jars on real servers through
[Anvil](https://github.com/whereareiam/anvil) and drive simulated players through them. This file
is the plan: every journey Socialismus should have, grouped into the suites they will run in. Tick a
journey off in the pull request that adds it, and add a line here when a feature needs a new one.

## How the suites work

- Each suite is a JUnit tag and an `anvil<Suite>Test` task, such as `anvilChatTest`; CI runs one job
  per suite, platform and version.
- A journey is written once and runs on every platform. `@Platforms` limits the ones that cannot run
  elsewhere. A network with a proxy has Paper or NeoForge servers; NeoForge's take players from Velocity
  through the mod Proxy Compatible Forge, which the network installs on them and which does not start on 26.3
  yet, so those journeys run on NeoForge only at older versions, in the compatibility workflow.
- A journey belongs to exactly one suite; a check fails when one is in none or in several.
- A journey gets a fresh network of its own, declared on the test class, and names player-facing
  messages through Socialismus's message models instead of copying their text.
- Every suite that has journeys runs on every pull request; `upgrade` moves to the release workflow once
  it outgrows that.

## Choosing what runs

Suite, platform and version are chosen independently; what a run leaves out is Paper at the newest version:

| To test | Run `./gradlew :socialismus-testing:` with |
| --- | --- |
| a feature | `anvilChatTest` |
| a feature on a platform | `anvilChatTest -Psocialismus.journeys.platform=neoforge` |
| a platform at a version | `anvil -Psocialismus.journeys.platform=neoforge -Psocialismus.journeys.minecraft=1.21.1` |
| one journey class | `anvilChatTest --tests '*ChatToggleTest'` |

A run covers one platform and one version. The `Journeys` workflow on GitHub covers several at once, each
in a job of its own: it takes lists of suites, platforms and versions, or `all`.

## Versions

`servers.json` pins the builds the journeys can run on each platform, and a run picks one with
`-Psocialismus.journeys.minecraft=<version>` and `-Psocialismus.journeys.velocity=<version>`; Anvil
starts each server on the Java its version needs. The compatibility workflow runs the journeys
tagged `compatibility`, whatever their suite, at the versions where the game or the platforms
changed what Socialismus depends on. A journey carries that tag beside its suite when its outcome
depends on the version: a jar starting, a module loading, a bubble entity, servers sharing chat as a
network. One whose outcome is the same everywhere, such as a chat rule, runs only at the newest versions:

| Minecraft | Java | Why |
| --- | --- | --- |
| 1.16.5 | 11 | the oldest version the BUKKIT jar names; Bubbler draws armor stands |
| 1.19.4 | 17 | signed chat, text displays |
| 1.20.6 | 21 | Java 21, item components |
| 1.21.1 | 21 | before the packet changes of 1.21.2; the oldest version with a NEOFORGE jar |
| 1.21.11 | 21 | after the text components of 1.21.5 and Paper's hard fork; the oldest version the PAPER jar and the bundle are tested on |
| 26.1.2 | 25 | Java 25, the oldest version Velocity 4.0.0 speaks |
| 26.2 | 25 | the first NEOFORGE jar on Adventure 5 |
| 26.3 | 25 | the newest; every suite runs here on every pull request |

Velocity 4.0.0, the oldest Velocity the VELOCITY jar runs on, runs the `compatibility` journeys in
front of 26.1.2 servers, the newest it speaks. Paper below
1.21.10, whose Adventure is older than the 4.25 Semantica's format needs, installs the BUKKIT jar, as admins
of those servers do, and `@MinecraftVersions` skips a journey
at the versions it does not apply to, such as text display bubbles before 1.19.4. Anvil's players
speak no 1.20.4, 1.21.4, 1.21.5 or 1.21.10, so the PAPER jar's oldest version, 1.21.10, is tested at 1.21.11, and Anvil starts no Folia yet.

The journeys of a job run one after another on GitHub, and servers of old versions are slow. At the versions
before a platform's `splitBefore` in `servers.json`, two jobs share the compatibility journeys. Each journey
belongs to one of them by how many servers it starts, so a new one joins by itself. To run one part locally, add
`-Psocialismus.journeys.part=1 -Psocialismus.journeys.parts=2`.

## Downloads

A journey downloads nothing from Maven Central, except the one about a new server's downloads
(`LibrariesTest`, on one Paper server), which declares `@Socialismus(downloads = true)`. The build collects every library Socialismus and its modules
load at runtime, and each server starts with them; a server that still downloads one fails its journey and
names the library. `./gradlew :socialismus-testing:anvilDownload --scenario=pinned-servers` fetches the servers
of the whole matrix and the libraries of Anvil's players into Anvil's cache without starting any. On GitHub
the `Prepare` job does both once, and every journey job reads the result. Only the images of the containers, such as
Redis, are downloaded by each job, with `anvilDownload --scenario=containers`, since Docker keeps them.

## What Anvil can observe

Players send chat and commands and receive chat as plain text, including action bars sent as chat,
and Anvil models the chat lines a player can still scroll back to. Anvil also records titles, action
bars, boss bars and sounds, the entities around a player with their names and display text, the
command tree a player holds, the server a player is on, kicks and console output, and lets players
move and use items.

## First wave

The pull request that added the `socialismus-testing` module brought the infrastructure and the
journeys marked **first**:

- [x] the module with Anvil 1.0.0, the Paper, Spigot and Velocity platforms, and the PAPER, BUKKIT,
  VELOCITY and BUNDLE jars as artifacts; the module jars follow with the `modules` suite
- [x] `@Socialismus`, which starts a Paper server, a Spigot server, or a Velocity proxy in front of a
  Paper backend, and writes Socialismus's files through its configuration models
- [x] the suite check, a CI job per suite that has journeys, and the build cache job preparing
  Anvil's servers
- [x] a "Live Tests" section in `AGENTS.md`

The first wave found three bugs: `/socialismus reload` sometimes kept the old chats, chat reached
nobody on Velocity, and the BUKKIT jar did not start on Spigot. Their journeys run now that the fixes
have landed.

## chat

One server unless stated otherwise.

- [x] A message reaches every player in the format of the chat it matched **first**
- [x] A symbol trigger picks its chat and is stripped from the message, such as `!` for global chat **first**
- [x] Local chat reaches only the players `nearby` in its `reaches` **first**
- [x] `same: world` keeps a chat to the players of the sender's world, however far
- [x] A message that reaches nobody is kept back and tells its sender why, in the `socialismus.chat.denied.recipient` text of the reason
- [x] A chat with `nobody: true` in its `parameters` tells its sender so while `notifications.nobody` is off, and the other chats say nothing
- [x] A `cooldown` in a chat's `requires` keeps a sender from writing again until it ends; another sender writes on
- [x] A message a `cooldown` refuses reaches no fallback chat, and a line with a `when` counts only for the senders who meet it
- [x] A `permission` condition decides who may send in a chat and who receives it
- [x] A `world` condition keeps a chat to the players of its worlds
- [x] A sender a chat's conditions refuse is told why in the `socialismus.chat.denied` texts, or in the `socialismus.conditions.denied` texts of
  everything where chat words nothing, such as the permission or the worlds the chat needs
- [x] A line's own `denied` text, pulling in a text as `{@key}`, and its `hint` are told instead
- [x] A sender a negated condition refuses is told why the condition inside it held, such as the world they are in
- [x] A `content` condition selects the chat by the message being sent
- [ ] A `placeholder` condition, such as a balance `above` a number, selects the chat when PlaceholderAPI is installed
- [x] The chat with the highest priority wins when several match
- [x] A message takes the last format whose conditions its sender meets
- [x] `/socialspy chats` shows staff the local chat that does not reach them, once each and marked, but not a chat with `spyable: false`
- [x] A message whose sender meets none of its chat's formats gets the no-format message
- [ ] A chat shows each recipient the format whose conditions they meet: Socialismus picks one
  format for the sender and does not read a format's recipient conditions yet
- [x] A regex trigger sends to its chat
- [x] A command trigger sends to its chat, by each command the chat has, and tells who may not write there why
- [x] A chat's command without a message switches what the player writes in chat to it, and back
- [x] A disabled chat is skipped
- [x] A message that matches no chat gets the no-chat message
- [x] Chats from several files in `chat/list/` are all loaded
- [x] Only the players who meet chat history's conditions see the clear button, also when Socialismus sends the messages itself (`vanilla.sending: false`)
- [x] A moderation plugin edits a message, cancels it, which keeps it out of the chat history too, and takes a player off its recipients (Paper and Spigot)
- [x] A message whose broadcast a module cancels reaches nobody, on a server and on a proxy
- [x] A placeholder a module brings is filled in formats and read by a format's `placeholder` condition, both for the writer
- [ ] PlaceholderAPI placeholders are filled in formats when PlaceholderAPI is installed
- [x] `/socialismus toggle <chat>` keeps a chat from the player, except from senders who meet `toggle.bypass`; a chat with `parameters.toggleable: false` refuses
- [x] A sender formats with the tags of the last style of their chat they meet; other tags, and every tag in a chat
  without styles, stay as typed
- [x] No style lets a player write a click, even one that allows every tag

## commands

- [x] `/socialismus help` lists the commands the player may use **first**
- [x] A command run again within its `cooldown` of `commands.yml` tells the player to wait
- [x] `/socialismus reload` applies a changed format without a restart **first**
- [x] A permission that a reload adds to a chat decides at once who writes in it
- [x] `/socialismus clear` clears the chat of the players
- [x] `/socialismus clear` keeps the messages of a player who meets chat history's bypass conditions
- [x] `/socialismus debug` reports the platform and version
- [x] A player without permission neither sees nor runs the administrator commands
- [x] On Paper and Spigot such a player is told that the permission is missing; NeoForge answers that there is no such command

## platform

- [x] The PAPER jar starts on the latest Paper and a player chats **first**
- [x] The BUKKIT jar starts on the latest Spigot and a player chats **first**
- [x] The VELOCITY jar starts on Velocity alone and a player chats **first**
- [x] The BUNDLE jar starts on Paper and on Velocity **first**
- [x] The BUKKIT jar starts on Paper below 1.21.10 and a player chats, at every version of the matrix
- [x] The BUKKIT jar and the PAPER jar start at the versions of the matrix they name
- [x] The BUKKIT jar replies to a command on Spigot and on Paper below 1.21.10, at every version of the matrix
- [x] The NEOFORGE jar of each version starts on its NeoForge beside Attache's locator, a player chats and a command replies
- [x] NeoForge knows every permission the files name when it starts: an operator holds them, another player does not
- [x] The game's join message is hidden when `vanilla.joinMessage` is off
- [x] The game's quit message is hidden when `vanilla.quitMessage` is off
- [x] NeoForge servers behind a Velocity proxy share chat, private messages and tags; the journeys of `sync` and `mentionator` run on them
- [x] A server and a proxy send how they are set up and their own errors, and nothing players wrote or a third-party module did
- [x] A new server downloads the libraries of Socialismus and its modules; on Paper only, so a run asks Maven Central for them once
- [ ] The BUKKIT jar on Paper 1.21.10 or newer recommends the PAPER jar
- [ ] The PAPER jar refuses to start on Paper below 1.21.10 with a reason

## network

A Velocity proxy with backends.

- [ ] A proxy chat reaches the players on every backend
- [ ] A `server` condition keeps a chat to the players of its servers
- [ ] A split installation delivers the proxy's staff chat and the backends' local and global chats, none of them twice
- [ ] A player who switches servers stays in the proxy's chats
- [ ] PAPIProxyBridge fills backend placeholders in proxy formats

## sync

Two backends, lobby and survival, behind a Velocity proxy: `Network.BACKENDS` runs Socialismus on both
backends, `PROXY_AND_BACKENDS` on the proxy as well, and `PROXY_AND_LOBBY` on the proxy and the lobby. Redis runs
as a container process of the network (`containers = Container.REDIS`), so those journeys need Docker.

- [x] SocialismusRedis brings its Redis client and refuses to load with a reason when Redis cannot be reached
- [x] SocialismusRedis carries SocialismusNetwork through a Redis it reaches
- [x] SocialismusNetwork joins the network under the node id its first start wrote, alone when no transport is there
- [x] SocialismusLink on a server writes a secret and keeps trying to reach the proxy, saying so once
- [x] With SocialismusLink, a proxy and its servers share chat without Redis, the proxy listening on a port Anvil reserves
- [x] With SocialismusChannelizer, a global message reaches the players on the other backend and a local one stays on its own
- [x] With SocialismusRedis, the same holds through Redis, and the sender's name and format arrive as written
- [x] A backend keeps chatting while Redis hangs, and shares chat again once Redis answers
- [ ] A backend that starts later receives the messages sent after it joined
- [x] A proxy and its servers, all with SocialismusNetwork, show each message exactly once
- [x] A server without Socialismus behind such a proxy still gets its players' chat handled by the proxy
- [x] A server with `chat.owner: PROXY` leaves its players' chat to the proxy and shows each message once
- [x] A server that stops answering hands its players' chat to the proxy within the lease time, and takes it back once it answers
- [x] A server behind a proxy learns its name, so a `server` condition judges its players
- [x] `/msg` reaches a player on another backend, and the sender sees it once that backend confirms
- [x] A chat a player turned off on one backend stays off after they switch to another
- [x] A chat a player turned back on while a backend with a database of its own was offline stays on once it is back
- [x] A private message to a player on no backend waits; they are told once on joining, not on switching, and read it on any backend

## modules

Socialismus's module system. Each module built for Socialismus has a suite of its own below;
SocialismusRedis and SocialismusChannelizer, which carry chat between servers, are in `sync`.

- [x] The jars in `modules/` load, each logs that it loaded, `/socialismus debug` lists them, and a private message
  reaches its reader with its sound
- [x] A module that needs another Socialismus version is refused with a reason
- [x] A module that does not list the running platform is refused with a reason
- [x] A module reaches the exports of a module it depends on, never the rest of that module, and the
  classes of a plugin it depends on
- [x] A module stops before the module it depends on
- [x] `/socialismus reload` reloads the modules' configuration

## chirper

- [x] Chirper broadcasts the chat announcements of an announcer on its schedule
- [x] `chirper:messages` holds an announcer back from a player until they read that many messages since the last
- [x] `/socialismus announce` sends an announcement right away
- [x] An announcer's conditions limit who receives its announcements
- [x] Chirper's title, action-bar, boss-bar and sound announcements arrive
- [x] A part of an announcement with its own `requires` reaches only the players who meet it

## dialogue

- [x] `/msg` delivers a private message and confirms it to the sender
- [x] `/reply` answers the last conversation partner
- [x] Messaging an unknown player fails with a reason
- [x] A message to a player who is away waits; they are told on joining, read it with `/unread <player>` and are not told again
- [x] Replying reads what waited from that player
- [x] With `messaging.offline.enabled: false`, the sender is told the player is not online and nothing waits
- [x] A player who renamed reads what was sent under their old name, and whoever took that name never does
- [x] Another module's message system handles the messages, also to someone who is no player, until it withdraws
- [x] `/reply` without a conversation fails with a reason
- [x] A private message takes the last format whose conditions its participants meet
- [x] `messaging.requires` and `messaging.reaches` refuse a message to a player they exclude
- [x] A refused sender is told why in Dialogue's texts for the participant that failed, such as the
  recipient's missing permission, and gets `dialogue.messaging.not-allowed` only when nothing words it
- [x] A private message is shown as its sender wrote it, never read as formatting such as a click
- [x] The recipient gets the alert of their format: a sound, an action bar and a title
- [x] `/message <player>` without a message sends chat to that player until the same command ends it
- [x] `/msgtoggle` turns private messages off, except from senders who meet `control.toggle.bypass`
- [x] `/ignore <player>` keeps that player's private messages away, and `/ignore` lists the ignored players
- [x] With `control.ignore.includesChat`, ignoring a player hides their chat as well
- [x] `/socialspy` shows staff the private messages of others, whose sender and recipient are told once that staff can read them; with `spy.enabled: false` nobody spies
- [x] `/socialspy messages <player>` shows only the private messages of that player
- [x] Messages that wait, toggles and ignores outlive a restart with SocialismusDatabase
- [ ] A player hidden from the sender, such as by a vanish plugin, looks offline to them **needs a vanish plugin on the test server**
- [ ] Clicking a received message suggests a reply to its sender **needs Anvil**: players see messages as plain text, without their click events
- [ ] `/reply` to a conversation older than `messaging.reply.timeout` lists the recent conversations

## essentials

Locking chats, slowing them down, and the rules of its restrictions, with its default files unless a journey writes its own.

- [x] `/socialismus features` lists which features are on, a reload turns them on and off, and the command of one that is off says so
- [x] A locked chat refuses everyone but staff and leaves other chats open, until it is unlocked
- [x] A slow chat makes each player wait on their own, until the slow mode ends
- [x] The default rule keeps a newcomer from chatting and from private messages, and tells them how long is left
- [x] A player who played long enough chats, from the game's own statistic
- [x] Playtime on one backend counts on another, and with `on: server` only where it was played
- [x] A chat locked on one backend is locked on another
- [x] A proxy locks a chat, and counts the time players are connected as their playtime

## bubbler

- [x] Bubbler shows a bubble above a player who chats or runs `/socialismus bubble`, with each render strategy
- [x] Bubbler shows bubbles on Spigot and on Paper below 26.1, where the BUKKIT jar relocates its Adventure
- [x] Bubbler warns below Minecraft 1.19.4 that text display bubbles show nothing

## mentionator

Mentionator's tags, with its default tags and notifications unless a journey writes its own.

- [x] A tagged player is notified with the default `ping`, and every recipient sees the tag in its plain format
- [x] An escaped tag such as `\@Bob`, and the name of an offline player, stay plain text
- [x] `@everyone` needs its permission, tells a refused sender why, and is not used again during its `cooldown`
- [x] `/socialismus mentions` shows the player's mode and tags; `direct` silences group tags, `none` every tag, and the tag is still shown
- [x] With SocialismusNetwork, a player on another backend is tagged and notified by their own server
- [ ] A tagged player sees their own name in the format whose `reaches` holds `mentionator:targeted` **needs Anvil**: players see messages as plain text, without their colors
- [ ] A chat whose `reaches` holds `mentionator:targeted` lets a tagged player outside it receive the message
- [ ] With Dialogue, a player who ignores the sender is not tagged
- [ ] On a proxy that owns chat, the server the tagged player is on plays the sounds of their notification
- [ ] `limits.received` and `limits.repeat` keep a player from being notified too often
- [ ] Paper offers the tags a player may use as chat completions

## chatter

Chatter's answers to the questions of players, with its default answers unless a journey writes its own.

- [x] A question is answered to its asker alone, or to everyone who received it with `audience: CHAT`, once per shared cooldown
- [x] A question with `question: HIDE` and its answer stay with the player who asked
- [x] An answer follows its question, however long the question takes to go out
- [x] The console runs the commands of an answer, with the asker's name
- [x] With `notifications.nobody` on, a player who is alone is answered
- [x] A question another plugin cancelled is not answered
- [x] `/ask` answers its asker alone, and says when no answer fits
- [x] With SocialismusNetwork, readers on another backend see an answer for the chat, and no hidden question
- [x] A proxy that owns chat answers, hides a question and runs `/ask`
- [x] On Bukkit's platforms a question raises a bubble, and none with `question: HIDE`

## swapper

Swapper's swaps and catalogs, with its default files unless a journey writes its own.

- [x] The default emojis, phrases and links are swapped for every recipient, and the writer hears the sound
- [x] A swapper its `requires` refuses leaves the text as typed and tells the writer why
- [x] A pattern of an own file swaps what it matches, and a word is swapped only as a word of its own
- [x] With Dialogue, private messages are swapped
- [x] A Velocity proxy swaps chat and opens the catalogs
- [x] `/emojis` lists the default emojis in columns, without those the player may not use
- [x] A catalog puts the pictures of a resource pack's font in columns
- [x] A catalog with `locked` marks what the player may not use, and a long one has pages
- [x] Each catalog of a file has a command of its own, and one with nothing for the player says so
- [ ] Clicking an entry of a catalog puts it into the chat box **needs Anvil**: players see messages as plain text, without their click events
- [ ] Paper offers the written forms a player may use as chat completions

## colorizer

Colorizer with its default palettes, and a global chat whose format has a colour of its own.

- [x] `/color` shows the palettes and a preview; the chosen color is the one others see, and `/color off` takes it away
- [x] A palette a player may not use says why; `/color set` from the console gives it to them, and its gradient runs through the message
- [x] With a channel in `excluded`, chat stays as it is while private messages are colored
- [x] With SocialismusNetwork, a player keeps their color on another backend
- [x] On a proxy that owns chat, `/color` on the proxy colors what players write on its backends
- [ ] A choice outlives a restart with SocialismusDatabase

## warden

Warden's rules on what players write, with rules of the journey's own unless it names the default ones.

- [x] A broken rule takes the words out of a message or refuses it, the writer reads why, and the staff reads what was written
- [x] The second offence of a rule gets a stricter reaction, whose command the console runs; `/socialismus offences` lists offences and `/socialismus forgive` forgets them
- [x] A player with the bypass permission writes anything
- [x] The default rules lower capitals, refuse links, and stop repeated messages and floods
- [x] A private message of Dialogue is checked, and the staff is told of it without its text
- [x] What is written in a private room of Roomster is checked, and the staff is told of it without its text
- [x] On Bukkit's platforms the text of `/socialismus bubble` is checked
- [x] With SocialismusNetwork, the staff on another backend is told, and offences follow the player there
- [x] A proxy that owns chat moderates it

## roomster

Roomster's chat rooms, with its default files unless a journey writes its own.

- [x] A player makes a room, invites another, and what they write with `/g` reaches its members only
- [x] `/g` alone switches the chat into the room and back, and what was meant for a room the player lost reaches nobody
- [x] With Dialogue, `/g` ends a conversation, and the player is told
- [x] A member who muted the room no longer sees it, and one who was removed neither
- [x] A public room is listed and joined without an invite; only players with the permission make one
- [x] Rooms and their chat survive `/socialismus reload`
- [x] With SocialismusNetwork, a player on another backend is invited, joins and reads the room there
- [x] `/socialspy rooms` shows staff rooms they are not in, and who makes a room is told that they can
- [x] With SocialismusNetwork, staff on another backend read the one room they watch
- [x] With SocialismusDatabase, a room and its members are back after a restart

## database

SocialismusDatabase on one server; its tests against PostgreSQL and MariaDB run in containers in
`integrationTest`.

- [x] SocialismusDatabase loads its SQLite driver, opens the database and registers it for the other modules
- [ ] A module keeps its data in the database once SocialismusDatabase registers it, and in memory before

## upgrade

Start from the data directory an earlier version left.

- [x] The 2.0.0-RC6 data directory, with edited values, starts; `settings` records the latest version, no other document carries `_version`, and the edits stay **first**
- [x] Language files with a text that pulls in a missing one start, and the console names it
- [ ] A directory of the development builds after RC6, which wrote `_version: 1` into every document, starts and loses those versions
- [ ] The RC6 directories of Bubbler, Chirper, Essentials and SocialismusRedis migrate when their module loads; Dialogue starts fresh
- [ ] A directory already at the latest version starts without running a migration
- [ ] A migration that fails stops the startup and names the document
