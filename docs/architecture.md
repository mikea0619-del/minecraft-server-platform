# Architecture

## Current state (Week 1)

A single Paper plugin running on a local test server. It reads live
server state (players, TPS, version) and responds to `/mcp status`.
No backend, no network calls yet — everything happens in-process.

```
Player runs /mcp status
        |
        v
   McpCommand (in-process)
        |
        v
   Bukkit/Paper API (players, TPS, version)
        |
        v
   Formatted chat message back to the player
```

## Target state

See the main project README for the full target architecture
(plugin -> FastAPI -> Postgres/Redis -> Kubernetes -> React dashboard).
This file will be updated as each phase lands, with a decision record
in `docs/decisions/` for any non-obvious choice.
