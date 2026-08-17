"""
In-memory storage for servers.

This is deliberately the ONLY place that holds server data. Routers ask this
class for things (get, list, create, delete) — they never touch a dict or
database directly themselves. That's what makes swapping this for a real
PostgreSQL-backed store later a one-file change instead of a routes-wide
rewrite.
"""

from threading import Lock
from uuid import UUID

from app.models import Server, ServerCreate


class ServerNotFoundError(Exception):
    """Raised when a lookup or delete targets a server id that doesn't exist."""


class ServerStore:
    def __init__(self) -> None:
        self._servers: dict[UUID, Server] = {}
        # A real database gives you this for free; a plain dict does not.
        # Cheap to add now, saves you a subtle bug later if you ever run
        # this with multiple worker threads.
        self._lock = Lock()

    def list(self) -> list[Server]:
        with self._lock:
            return list(self._servers.values())

    def get(self, server_id: UUID) -> Server:
        with self._lock:
            server = self._servers.get(server_id)
        if server is None:
            raise ServerNotFoundError(server_id)
        return server

    def create(self, data: ServerCreate) -> Server:
        server = Server.from_create(data)
        with self._lock:
            self._servers[server.id] = server
        return server

    def delete(self, server_id: UUID) -> None:
        with self._lock:
            if server_id not in self._servers:
                raise ServerNotFoundError(server_id)
            del self._servers[server_id]


# Single shared instance for the whole app. FastAPI's dependency injection
# (see routers/servers.py) is what makes this swappable/mockable in tests
# rather than routes importing this global directly.
server_store = ServerStore()