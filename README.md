![Header](.github/assets/v2/Header.png)

# Information

![release](https://img.shields.io/github/v/release/whereareiam/Socialismus)
![build](https://img.shields.io/github/actions/workflow/status/whereareiam/Socialismus/build-cache.yml?branch=dev)

[![GitHub Downloads](https://img.shields.io/github/downloads/whereareiam/Socialismus/total?&label=GitHub%20Downloads)](https://github.com/whereareiam/Socialismus/releases)
[![SpigotMC Downloads](https://img.shields.io/spiget/downloads/113119?&label=SpigotMC%20Downloads)](https://www.spigotmc.org/resources/113119/)
[![Modrinth Downloads](https://img.shields.io/modrinth/dt/aeIrNw73?&label=Modrinth%20Downloads)](https://modrinth.com/project/aeIrNw73)

[![Discord](https://discord.com/api/guilds/856839365938118698/widget.png?style=banner2)](https://discord.arcadeya.com/)

# Official modules

> If you've developed a module for Socialismus and would like to have it featured on the Unofficial Modules list, please
> submit an issue for review.

> Modules marked with **[WIP]** are not yet implemented, those with **[PREVIEW]** are partially implemented but not
> feature-complete. The order of modules in the list reflects their development sequence.

## Free modules

- [Chirper](./modules/module-chirper) - The loudmouth of the server! Make sure your announcements are
  heard by all. Ideal for rallying the troops or just making sure everyone knows it’s pizza night.
- [Bubbler](./modules/module-bubbler) - The chat bubble artist! Elevate your conversations with animated bubbles that
  hover above players’ heads. Great for adding a splash of creativity to your chat.
- [Dialogue](./modules/module-dialogue) - The private line! Players message each other with
  `/msg` and answer with `/reply`, on one server or across the network, and a message
  to someone who is away waits for them. Great for the words not meant for everyone.
- [Mentionator](./modules/module-mentionator) - The @mention maestro! Summon anyone and everyone with ease. Great for
  announcements, jokes, or just making sure you’re heard.
- [Essentials](./modules/module-essentials) - The caretaker! Lock a chat, slow it down, or let newcomers play a while
  before they write. Great for keeping busy chats calm.
- [Swapper](./modules/module-swapper) - The message magician! Transform words into emojis, phrases, or anything you fancy. Perfect for
  adding a touch of surprise to your chat.
- [Colorizer](./modules/module-colorizer) - The chat colorist! Players choose the color or gradient of their messages.
  Ideal for adding a touch of personalization to your chat.
- [Roomster](./modules/module-roomster) - The group-chat guru! Create dedicated chat rooms, manage invites, and give your community a space
  for focused discussion.
- Bridger *[WIP]* - The connection expert! Seamlessly link your server with
  Discord using DiscordSRV and similar plugins.
- [Warden](./modules/module-warden) - The chat cop! Keep your server safe and friendly with
  automatic moderation. Ideal for filtering out bad language, spam, or anything else you don’t want to see.
- [Chatter](./modules/module-chatter) - Conditional chat helper! Your personal chat assistant
  that can help you with your chat needs. Great for adding a touch of automation to your server.
- Statistics *[WIP]* - The data analyst! Keep track of your server’s
  activity with detailed statistics. Ideal for monitoring chat trends, player activity, and more.

### Infrastructure modules

- [SocialismusNetwork](./modules/module-network) - The network keeper! Shares chat, players and private messages
  between the servers and proxies of your network, over one of the transports below.
- [SocialismusRedis](./modules/module-redis) - The resource provider! A transport for SocialismusNetwork through a
  Redis server.
- [SocialismusChannelizer](./modules/module-channelizer) - The messenger! A transport for SocialismusNetwork through
  BungeeCord channels, without a further server.
- [SocialismusLink](./modules/module-link) - The direct line! A transport for SocialismusNetwork straight between a
  proxy and its servers.
- [SocialismusDatabase](./modules/module-database) - The record keeper! A database for the modules that store data, on
  MySQL, MariaDB, PostgreSQL or SQLite.

## Premium modules

- ChatterPlus *[WIP]* - Same as Chatter, but with AI capabilities.
- WardenPlus *[WIP]* - Same as Warden, allows you to connect to external services for better moderation.

# Statistics

Socialismus sends anonymous usage statistics to bStats and FastStats, and reports its own errors to FastStats. The
[documentation](docs/content/configuration/statistics/index.mdx) lists what is sent and how to turn it off.

![bStats](https://bstats.org/signatures/bukkit/socialismus.svg)
