# backend

FastAPI service exposing server management endpoints. Uses an in-memory
store for now — no database yet, that's a later phase.

## Structure

```
app/
├── main.py           FastAPI app + /health
├── models.py         Pydantic request/response schemas
├── store.py          In-memory data layer (routers never touch data directly)
└── routers/
    └── servers.py    /servers CRUD endpoints
tests/
└── test_servers.py
```

## 1. Set up a virtual environment

```bash
cd backend
python3 -m venv .venv
source .venv/bin/activate   # Windows: .venv\Scripts\activate
```

## 2. Install dependencies

```bash
pip install -r requirements.txt
```

## 3. Run the server

```bash
uvicorn app.main:app --reload
```

`--reload` restarts the server automatically when you edit a file — useful
during development, don't use it in production later.

You should see something like:

```
INFO:     Uvicorn running on http://127.0.0.1:8000
```

## 4. Try it

FastAPI generates interactive docs for free. Open:

```
http://127.0.0.1:8000/docs
```

You can call every endpoint from that page directly, no curl needed. Or:

```bash
curl http://127.0.0.1:8000/health

curl -X POST http://127.0.0.1:8000/servers \
  -H "Content-Type: application/json" \
  -d '{"name": "survival-01", "max_players": 20}'

curl http://127.0.0.1:8000/servers
```

## 5. Run the tests

```bash
pytest
```

## Endpoints

| Method | Path             | Description              |
|--------|------------------|---------------------------|
| GET    | /health          | Liveness check             |
| GET    | /servers         | List all servers           |
| POST   | /servers         | Create a server             |
| GET    | /servers/{id}    | Get one server              |
| DELETE | /servers/{id}    | Delete a server             |

## What's next (Week 4 preview)

Right now `/servers` just tracks metadata in memory — creating one doesn't
actually start a Minecraft server anywhere. Week 4 introduces Docker so
`POST /servers` can launch a real containerized Paper server, and the
Minecraft plugin from Week 1-2 starts POSTing its `/mcp status` data here
on a timer instead of only printing it in chat.