# mcp-plugin — Week 1

A Paper plugin that exposes `/mcp status`, showing player count, TPS, and
version info. This is the "agent" that will later report to your backend.

## Prerequisites

- **JDK 21** installed (`java -version` should show 21)
- **VS Code** with the "Extension Pack for Java" and "Gradle for Java" extensions
- No need to install Gradle separately — the wrapper handles it (see below)

## 1. Add the Gradle wrapper

This project doesn't ship the wrapper jar (binary files don't belong in a
prompt-generated scaffold). Generate it once, locally:

```bash
cd plugin
gradle wrapper --gradle-version 8.9
```

If you don't have Gradle installed at all yet, install it once via your
package manager (`brew install gradle` on macOS, `sdk install gradle` via
SDKMAN, or download from gradle.org) just to run that one command — after
that, everyone (including you in CI later) uses `./gradlew` and never
touches a system Gradle install again.

## 2. Open in VS Code

```bash
code plugin
```

VS Code should detect the Gradle project automatically and start indexing.
Give it a minute the first time — it's downloading the Paper API jar.

## 3. Build the plugin

```bash
./gradlew build
```

This produces `build/libs/mcp-plugin-0.1.0.jar`.

## 4. Set up a local Paper test server

You need a real server to load the plugin into.

```bash
mkdir -p ~/mc-test-server
cd ~/mc-test-server
curl -o paper.jar https://api.papermc.io/v2/projects/paper/versions/1.21.1/builds/latest/downloads/paper-1.21.1-latest.jar
echo "eula=true" > eula.txt
mkdir plugins
```

(Check papermc.io/downloads for the current build number if that URL 404s —
Paper build numbers change frequently.)

## 5. Deploy your plugin and run the server

```bash
cp plugin/build/libs/mcp-plugin-0.1.0.jar ~/mc-test-server/plugins/
cd ~/mc-test-server
java -Xmx2G -Xms2G -jar paper.jar nogui
```

First boot takes a minute (world generation). Once you see `Done!` in the
console, you have a live server.

## 6. Test the command

- In the server console itself, type: `mcp status`
- Or connect with a real Minecraft client (Multiplayer → Add Server →
  `localhost`) and type `/mcp status` in chat.

Expected output:

```
Minecraft Control Plane
------------------------
Server:  Paper
Players: 1/20
TPS:     20.00
Version: 1.21.1-R0.1-SNAPSHOT
```

## Fast iteration loop

Rebuilding and manually copying the jar every time gets old fast. Two options:

- **Manual but simple**: `./gradlew build && cp build/libs/*.jar ~/mc-test-server/plugins/ && cd ~/mc-test-server && java -jar paper.jar nogui`
  Wrap that in `scripts/dev.sh` once it annoys you enough.
- **Plugman** (a Paper plugin itself) lets you `/plugman reload McpPlugin`
  without restarting the whole server — worth adding once your iteration
  loop feels slow.

## What's next (Week 2 preview)

Right now `/mcp status` reads live data and prints it to the player who ran
the command. Week 2 turns this into an actual agent: the plugin will POST
this same data to a FastAPI backend on a timer, instead of (or in addition
to) printing it on demand.
