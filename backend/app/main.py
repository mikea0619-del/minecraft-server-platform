"""
FastAPI application entry point.
 
This file's only job is to build the app and wire in routers. Route logic
lives in routers/, data logic lives in store.py — nothing gets implemented
directly in this file.
"""
 
from fastapi import FastAPI
 
from app.routers import servers
 
app = FastAPI(
    title="Minecraft Control Plane API",
    version="0.1.0",
)
 
app.include_router(servers.router)
 
 
@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "healthy"}