"""
/servers endpoints.

Each function here does three things and three things only:
parse/validate input (FastAPI + Pydantic do this automatically from type
hints), call the store, shape the response. No data manipulation happens
in this file — that's ServerStore's job.
"""

from uuid import UUID

from fastapi import APIRouter, Depends, HTTPException, status

from app.models import Server, ServerCreate
from app.store import ServerNotFoundError, ServerStore, server_store

router = APIRouter(prefix="/servers", tags=["servers"])


def get_store() -> ServerStore:
    """
    FastAPI dependency. Routes ask for a store via this function instead of
    importing `server_store` directly — that's what lets tests swap in a
    fresh store per test instead of sharing state across the whole test run.
    """
    return server_store


@router.get("", response_model=list[Server])
def list_servers(store: ServerStore = Depends(get_store)) -> list[Server]:
    return store.list()


@router.post("", response_model=Server, status_code=status.HTTP_201_CREATED)
def create_server(data: ServerCreate, store: ServerStore = Depends(get_store)) -> Server:
    return store.create(data)


@router.get("/{server_id}", response_model=Server)
def get_server(server_id: UUID, store: ServerStore = Depends(get_store)) -> Server:
    try:
        return store.get(server_id)
    except ServerNotFoundError:
        raise HTTPException(status_code=404, detail=f"Server {server_id} not found")


@router.delete("/{server_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_server(server_id: UUID, store: ServerStore = Depends(get_store)) -> None:
    try:
        store.delete(server_id)
    except ServerNotFoundError:
        raise HTTPException(status_code=404, detail=f"Server {server_id} not found")