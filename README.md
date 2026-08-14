# Minecraft Control Plane

A Minecraft server management platform. The Minecraft plugin is a
telemetry/control agent; the backend and frontend form the actual
"control plane" around it.

## Status

- [x] Week 1 — Paper plugin skeleton, `/mcp status`
- [ ] Week 2 — Backend (FastAPI) receives heartbeats from the plugin
- [ ] Week 3 — Frontend dashboard
- [ ] Week 4+ — Docker, Kubernetes, observability, CI/CD

## Structure

```
plugin/    Paper plugin (Java, Gradle) — see plugin/README.md to run it
backend/   FastAPI service (not started yet)
docs/      Architecture notes and decision records
```

## Quick start

See `plugin/README.md` for exact setup and run instructions for this week.
