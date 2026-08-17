"""
Pydantic models — the data shapes that flow in and out of the API.

Note the split: ServerCreate is what a client sends (only the fields they
should be allowed to set), while Server is what the API returns (adds
server-generated fields like id, status, created_at). Never reuse a single
model for both input and output — a client should never be able to set
their own `id` or `status` on creation by slipping extra fields into the
request body.
"""

from datetime import datetime, timezone
from enum import Enum
from uuid import UUID, uuid4

from pydantic import BaseModel, Field


class ServerStatus(str, Enum):
    STOPPED = "stopped"
    RUNNING = "running"


class ServerCreate(BaseModel):
    """What a client sends in the POST /servers body."""

    name: str = Field(..., min_length=1, max_length=64, examples=["survival-01"])
    version: str = Field(default="1.21.1", examples=["1.21.1"])
    max_players: int = Field(default=20, ge=1, le=200)


class Server(BaseModel):
    """What the API returns for a server resource."""

    id: UUID = Field(default_factory=uuid4)
    name: str
    version: str
    max_players: int
    status: ServerStatus = ServerStatus.STOPPED
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

    @classmethod
    def from_create(cls, data: ServerCreate) -> "Server":
        return cls(name=data.name, version=data.version, max_players=data.max_players)