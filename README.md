# Trigonometry Challenge

**Trigonometry Challenge** is a Fabric mod for Minecraft 26.3 that periodically tests your knowledge of the unit circle. At a random moment, a trigonometric circle with a target angle in radians pops up on your screen: point in the right direction in time to survive, or miss / run out of time to get struck by lightning and killed by trigonometry.

## Features

* **Two difficulty modes:**
  * **Normal:** standard table angles (multiples of $\pi/4$ and $\pi/6$) in the range $[0, 4\pi]$.
  * **Hardcore:** complex fractional values (multiples of $\pi/5$, $\pi/8$, $\pi/10$, $\pi/12$, such as $3\pi/8$, $5\pi/12$, $7\pi/10$).
* **Fair protection while solving:**
  * When the challenge pops up, the player freezes mid-air (if flying or falling) and becomes invulnerable for the entire duration of the test.
  * After a correct answer, **2 seconds** of extra invulnerability are granted so you can safely resume playing.
* **Tense finale:**
  * An escalating ticking sound plays during the last 3 seconds of the timer.
  * Failing or running out of time triggers a lightning sound effect and kills the player with a custom damage type (`trigonometry`) that can bypass the Totem of Undying.
* **Flexible configuration:**
  * Built-in GUI configuration menu (`/trig config`) synced between server and client.
  * Per-player toggle stored in the world save folder.

## How It Works

1. While the mod is enabled, a random interval timer ticks for each eligible player (10 to 90 minutes by default).
2. When the timer expires, a window opens displaying a unit circle and a target angle (e.g., $5\pi/6$).
3. Aim your cursor in the desired direction from the center of the circle and **Left-Click** to submit your answer.
4. If the chosen angle falls within the allowed tolerance ($\pm 15^\circ$ by default), the challenge is passed.

## Commands

| Command | Description | Required Permissions |
| :--- | :--- | :--- |
| `/trig config` | Open the settings GUI (personal toggle is available to everyone; server settings require OP) | All players |
| `/trig toggle` | Enable or disable the challenge for yourself | All players |
| `/trig toggle <player>` | Toggle the challenge for a specific player | OP (Gamemaster) |
| `/trig test` | Immediately trigger a test challenge for yourself | OP (Gamemaster) |
| `/trig reload` | Reload the server configuration file | OP (Gamemaster) |

## Configuration

Server settings are stored in `config/trig_challenge.json` and can be edited either manually or via `/trig config`:

```json
{
  "minIntervalMinutes": 10,
  "maxIntervalMinutes": 90,
  "minAnswerSeconds": 10,
  "maxAnswerSeconds": 15,
  "toleranceDegrees": 15.0,
  "maxAnglePiMultiplier": 4,
  "bypassTotem": true,
  "enableInCreative": false,
  "enabledByDefault": true,
  "hardcoreMode": false
}
```

Per-player toggle states are saved separately in `<world_folder>/trig_challenge_players.json`.

## Installation

1. Install **Fabric Loader** for Minecraft **26.3**.
2. Download the latest **Fabric API** for 26.3.
3. Place both the mod `.jar` file and Fabric API into your `mods` folder.

> This mod must be installed on **both the client and the server**.

## Building from Source

```bash
git clone <your-repository-url>
cd trigonometry_challenge
./gradlew build
```

The compiled `.jar` file will be located in `build/libs/`.

## License

This project is licensed under the terms specified in the `LICENSE` file.