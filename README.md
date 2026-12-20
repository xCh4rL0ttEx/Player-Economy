<img src="images/banner.png" alt="Player Economy: simple server money that just works">

# Player Economy

A Minecraft Java plugin for Paper servers. It gives every player a balance, and lets other plugins use that money through Vault.

It's made to work with [Player Bounties](https://github.com/xCh4rL0ttEx/Player-Bounties), and any other plugin that uses Vault for money will work with it too.

Players don't need to install anything.

## What it does

- Every player gets a balance, with starting money the first time they join
- `/balance` to check your money, or someone else's
- `/pay` to send money to another player, even if they're offline
- `/baltop` for the richest players, with pages and the server total
- `/eco` for admins to give, take, set or reset money
- Amounts like `500`, `2.5k` or `1m` all work
- Set your own currency symbol, names and decimal places
- Optional highest balance, so nobody can go over it
- Balances are saved every minute and when the server stops

<img src="images/chat.png" alt="Balance, pay and baltop messages in chat">

This is a drawn preview with made-up players, so it may look slightly different in the game.

## Installing

You need a [Paper](https://papermc.io) 26.3 server with Java 25, plus [Vault](https://www.spigotmc.org/resources/vault.34315/).

1. Download the `.jar` from [Releases](https://github.com/xCh4rL0ttEx/Player-Economy/releases)
2. Put it in your server's `plugins` folder, next to Vault
3. Restart the server
4. Edit `plugins/PlayerEconomy/config.yml`, then run `/eco reload`

Only use one economy plugin at a time. If you have EssentialsX, turn its economy off or remove it.

## Commands

| Command | What it does | Who can use it |
|---|---|---|
| `/balance [player]` | Shows your balance, or someone else's | Everyone |
| `/pay <player> <amount>` | Sends money to a player | Everyone |
| `/baltop [page]` | The richest players | Everyone |
| `/eco give <player> <amount>` | Adds money to a player | Operators |
| `/eco take <player> <amount>` | Takes money from a player | Operators |
| `/eco set <player> <amount>` | Sets a player's balance | Operators |
| `/eco reset <player>` | Puts a player back to the starting balance | Operators |
| `/eco reload` | Reloads the config | Operators |

`/bal` and `/money` work for `/balance`, and `/balancetop` works for `/baltop`.

## Permissions

| Permission | What it's for | Default |
|---|---|---|
| `economy.balance` | Check your own balance | Everyone |
| `economy.balance.others` | Check other players' balances | Everyone |
| `economy.pay` | Send money | Everyone |
| `economy.baltop` | See the richest players | Everyone |
| `economy.admin` | Use `/eco` | Operators |

## Config

Everything is in `config.yml`: the currency symbol and names, decimal places, starting balance, highest balance, smallest payment, how many players show on each `/baltop` page, how often it saves, and every message. Messages use colours like `<gray>`, `<white>` or `<#9ca3af>`.

Balances are kept in `plugins/PlayerEconomy/accounts.yml`.

## Building it

You need Java 25.

```
./gradlew build
```

The `.jar` will be in `build/libs`. GitHub also builds it after every change, and you can download it from the Actions tab.

## Good to know

- There are no banks, and the money is the same in every world
- Players count once they've joined at least once

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.

See [LICENSE](LICENSE) for what you can do with the code.
