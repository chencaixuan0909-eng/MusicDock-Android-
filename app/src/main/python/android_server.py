"""Android entry point for the embedded MusicDock FastAPI server."""
import os
from pathlib import Path

_started = False

def start_server(app_files_dir, external_files_dir=None):
    global _started
    if _started:
        return

    app_root = Path(app_files_dir)
    music_root = Path(external_files_dir) if external_files_dir else app_root / "MusicDock"
    music_root.mkdir(parents=True, exist_ok=True)
    (app_root / "musicdock").mkdir(parents=True, exist_ok=True)

    # These must be set before importing musicdock.config (which reads them at import time).
    os.environ["MUSICDOCK_HOME"] = str(app_root / "musicdock")
    os.environ["MUSICDOCK_MUSIC_DIR"] = str(music_root)
    os.environ["MUSICDOCK_HOST"] = "127.0.0.1"
    os.environ["MUSICDOCK_PORT"] = "8765"

    import uvicorn
    from musicdock.api import app

    _started = True
    config = uvicorn.Config(app, host="127.0.0.1", port=8765, log_level="info")
    server = uvicorn.Server(config)
    server.run()
