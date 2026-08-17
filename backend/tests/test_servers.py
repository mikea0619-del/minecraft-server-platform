"""
Basic tests covering /health and the /servers CRUD flow.

Run with: pytest (from the backend/ directory, with the venv active)
"""

from fastapi.testclient import TestClient

from app.main import app
from app.store import server_store

client = TestClient(app)


def setup_function() -> None:
    # Reset shared state between tests so they don't leak into each other.
    server_store._servers.clear()


def test_health() -> None:
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "healthy"}


def test_create_and_list_server() -> None:
    response = client.post("/servers", json={"name": "survival-01"})
    assert response.status_code == 201
    body = response.json()
    assert body["name"] == "survival-01"
    assert body["status"] == "stopped"
    assert "id" in body

    response = client.get("/servers")
    assert response.status_code == 200
    assert len(response.json()) == 1


def test_get_server_by_id() -> None:
    created = client.post("/servers", json={"name": "creative-01"}).json()

    response = client.get(f"/servers/{created['id']}")
    assert response.status_code == 200
    assert response.json()["name"] == "creative-01"


def test_get_missing_server_returns_404() -> None:
    response = client.get("/servers/00000000-0000-0000-0000-000000000000")
    assert response.status_code == 404


def test_delete_server() -> None:
    created = client.post("/servers", json={"name": "temp-server"}).json()

    response = client.delete(f"/servers/{created['id']}")
    assert response.status_code == 204

    response = client.get(f"/servers/{created['id']}")
    assert response.status_code == 404


def test_create_server_rejects_invalid_max_players() -> None:
    response = client.post("/servers", json={"name": "bad-server", "max_players": 0})
    assert response.status_code == 422