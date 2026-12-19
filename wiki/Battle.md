The Battle script repeats a quest: it picks a support, plays the battle according to your battle config, collects the rewards, refills AP and starts the next run.

- [Starting a battle](#starting-a-battle)
  - [Refills](#refills)
  - [Limits](#limits)
- [Battle Configs](#battle-configs)
  - [Creating a config](#creating-a-config)
  - [Config settings](#config-settings)
  - [Materials](#materials)
  - [Server](#server)
  - [Party](#party)
  - [Raid](#raid)
  - [Shuffle cards](#shuffle-cards)
  - [Sharing configs](#sharing-configs)

# Starting a battle

Press PLAY on one of these screens:

- The quest list, with the quest you want to farm at the **top**. FGA always taps the uppermost quest.
- The support selection screen of the quest.
- The "Repeat quest" dialog after a battle.
- During a battle.

The dialog lists your battle configs on the left. Pick one and press OK.
Only configs whose [Server](#server) matches the current game server are shown.

## Refills

- **Refill:** how many times to refill AP. The count goes down by the refills used, so it carries over to your next session.
- **Apple type:** Copper, Blue, Silver, Gold or SQ. Tap the selected type again to turn refills off. SQ is hidden unless you turn off `Hide SQ in AP Resources` in [Settings](Settings#battle).
- **Wait for AP Regeneration:** when the refills are used up, wait for AP to regenerate instead of stopping.

## Limits

Each limit is a checkbox with a number. The script stops when it reaches one:

- **Runs:** number of completed runs.
- **Materials:** number of dropped materials. Only the [Materials](#materials) selected in the battle config count.
- **CEs:** number of dropped CEs.

Limits count down and carry over to the next session. Once one reaches 0, it turns itself off. **Reset all** turns all limits off.

The dialog saves everything when it closes, even when you press Cancel.

# Battle Configs

## Creating a config

In FGA, tap **Battle Configs** in the navigation bar.

![Battle Configs image](img/battle/battle-configs.jpeg "Battle Configs")

Tap **+** at the bottom right.

![Battle Configs - Create New Script](img/battle/create-new-config.jpeg "Battle Configs - Create New Script")

Give it a name first. The other settings appear once it has one. The notes are optional, for example which Servants the config is meant for.

![Battle Configs - Name Script](img/battle/name-config.jpeg "Battle Configs - Name Script")

Then record the command, which tells FGA which skills and NPs to use in which wave. Tap **Command** to open the [Command Editor](Command-Editor).

![Battle Configs - Command](img/battle/command.jpeg "Command")

The terminal icon next to it lets you type or paste a command as text instead.

## Config settings

| Setting | Page |
|---|---|
| Command | [Command Editor](Command-Editor) |
| Materials, Server, Party, Raid | below |
| Spam | [Spam](Spam) |
| Card Priority | [Card Priority](Card-Priority) |
| Support | [Support Selection](Support-Selection) |
| Shuffle cards | [below](#shuffle-cards) |

Everything except the command is optional.

## Materials

Select the materials you want to farm. FGA counts their drops for the **Materials** [limit](#limits) and shows them when the script ends.
With nothing selected, the cell shows "Don't count".

![Battle Configs - Material](img/battle/materials.jpeg "Battle Configs - Material")

![Material Selection](img/battle/material-selection.png)

Selected materials move to the top of the list.

![Selected Material](img/battle/selected-material.png)

## Server

If you play on several servers, set the server a config is meant for. The PLAY dialog only lists configs for the current server, plus the configs without a server.
The config list also gets one tab per server.

![Battle Configs - Server Selection](img/battle/server-selection.jpeg "Battle Configs - Server Selection")

## Party

Pick a manual preset from 1–14. **Default** keeps the currently selected manual preset.
The last preset (15) is reserved for native Agent calls. The Agent does not tap other
presets as a fallback and stops before launching if it cannot verify preset 15.

![Battle Configs - Party Selection](img/battle/party-selection.jpeg "Battle Configs - Party Selection")

### Own party lineup

In the battle configuration, **Own party lineup** records your own Servants in
positions 1–3 (front) and 4–6 (back). Leave the position occupied by the quest's support
unassigned; set which support to borrow separately under **Support Selection**.
Search the same catalog by a name or number. The lineup saves the unique Atlas
ID in each position, with local names for display, without downloading support images.

Per owned Servant, a Craft Essence plan can keep the current item, unequip it, or name a
specific Atlas Craft Essence by ID. Event equipment plans prefer the in-game Event Bonus
filter, followed by exact item confirmation. This is separate from borrowed support equipment.

The numbered **Party** setting still selects a manual in-game preset. The Agent uses
preset 15 but does not yet edit or verify the roster or equipment in the game. With a
nonempty lineup plan, it stops at confirmation instead of launching with an old team.
Configuration edits are saved only when you tap **Save**.

## Raid

**Raid Turn Delay** waits an extra 1 to 10 seconds at the start of every turn, for raid battles.
Also see [Raid battles](Command-Editor#raid-battles) in the Command Editor.

## Shuffle cards

Shuffles the command cards with **Master Skill 3** when the cards are bad. The 3rd skill of your Mystic Code must be a card shuffle.

- **When:**
  - **No effective cards:** none of the cards is effective against the enemy.
  - **No cards matching NP:** no card belongs to a Servant whose NP is used this turn.
- **Wave:** the wave to check in. FGA shuffles at most once per battle.

This doesn't work if `Skip servant face-card checks` is on in [Settings](Settings#battle).

## Sharing configs

The menu in the top right of a config has **Export**, **Copy** and **Delete**. Export saves the config as a `.fga` file.
The config list has **Import** and **Export all**.
