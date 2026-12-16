#!/usr/bin/env python3
"""DatHost MCP server: console, power and files for a DatHost game server.

Standard library only. Speaks MCP (JSON-RPC 2.0) over stdio, one message per line.

Login is read from, in order:
  1. Environment: DATHOST_EMAIL, DATHOST_PASSWORD, optional DATHOST_SERVER_ID,
     DATHOST_ACCOUNT_EMAIL, DATHOST_BASE_URL
  2. File: ~/.dathost/credentials.json  (Windows: C:\\Users\\<you>\\.dathost\\credentials.json)
     {"email": "...", "password": "...", "server_id": "optional",
      "account_email": "optional, owner's email when this login was invited",
      "base_url": "optional, default https://dathost.net/api/0.1"}
The password is never returned by any tool.
"""
import base64
import json
import os
import sys
import uuid
import urllib.error
import urllib.parse
import urllib.request

PROTOCOL_VERSION = "2024-11-05"
DEFAULT_BASE = "https://dathost.net/api/0.1"
CRED_PATH = os.path.join(os.path.expanduser("~"), ".dathost", "credentials.json")
MAX_TEXT = 200_000


# ---------------------------------------------------------------- config / http
def load_config():
    cfg = {}
    if os.path.isfile(CRED_PATH):
        try:
            with open(CRED_PATH, "r", encoding="utf-8-sig") as f:
                cfg = json.load(f)
        except Exception as e:  # report, don't crash
            cfg = {"_error": f"Could not read {CRED_PATH}: {e}"}
    env = {
        "email": os.environ.get("DATHOST_EMAIL"),
        "password": os.environ.get("DATHOST_PASSWORD"),
        "server_id": os.environ.get("DATHOST_SERVER_ID"),
        "account_email": os.environ.get("DATHOST_ACCOUNT_EMAIL"),
        "base_url": os.environ.get("DATHOST_BASE_URL"),
    }
    for k, v in env.items():
        if v:
            cfg[k] = v
    cfg.setdefault("base_url", DEFAULT_BASE)
    cfg["base_url"] = cfg["base_url"].rstrip("/")
    return cfg


class ApiError(Exception):
    pass


def _auth_headers(cfg):
    if not cfg.get("email") or not cfg.get("password"):
        raise ApiError(
            "No DatHost login found. Create the file " + CRED_PATH +
            ' with {"email": "...", "password": "..."} (see the plugin README).')
    token = base64.b64encode(f'{cfg["email"]}:{cfg["password"]}'.encode()).decode()
    h = {"Authorization": "Basic " + token, "User-Agent": "dathost-minecraft-plugin/0.1"}
    if cfg.get("account_email"):
        h["Account-Email"] = cfg["account_email"]
    return h


def api(method, path, params=None, form=None, files=None, raw=False, timeout=60):
    cfg = load_config()
    url = cfg["base_url"] + path
    if params:
        url += "?" + urllib.parse.urlencode({k: v for k, v in params.items() if v is not None})
    headers = _auth_headers(cfg)
    body = None
    if form is not None or files is not None:
        boundary = "----dathost" + uuid.uuid4().hex
        parts = []
        for k, v in (form or {}).items():
            parts.append(f'--{boundary}\r\nContent-Disposition: form-data; name="{k}"\r\n\r\n'.encode()
                         + str(v).encode("utf-8") + b"\r\n")
        for k, (fname, data) in (files or {}).items():
            parts.append(f'--{boundary}\r\nContent-Disposition: form-data; name="{k}"; filename="{fname}"\r\n'
                         f"Content-Type: application/octet-stream\r\n\r\n".encode() + data + b"\r\n")
        parts.append(f"--{boundary}--\r\n".encode())
        body = b"".join(parts)
        headers["Content-Type"] = "multipart/form-data; boundary=" + boundary
    req = urllib.request.Request(url, data=body, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=timeout) as r:
            data = r.read()
    except urllib.error.HTTPError as e:
        detail = e.read()[:500].decode("utf-8", "replace")
        msg = {401: "DatHost rejected the login (wrong email or password, or this login has no access).",
               404: "Not found (wrong server id or file path).",
               507: "The server is over its storage allowance."}.get(e.code, "")
        raise ApiError(f"HTTP {e.code} on {method} {path}. {msg} {detail}".strip())
    except urllib.error.URLError as e:
        raise ApiError(f"Could not reach DatHost: {e.reason}")
    if raw:
        return data
    if not data:
        return None
    try:
        return json.loads(data)
    except ValueError:
        return data.decode("utf-8", "replace")


def server_id(arg=None):
    if arg:
        return arg
    cfg = load_config()
    if cfg.get("server_id"):
        return cfg["server_id"]
    servers = api("GET", "/game-servers") or []
    mc = [s for s in servers if s.get("game") == "minecraft"] or servers
    if len(mc) == 1:
        return mc[0]["id"]
    if not mc:
        raise ApiError("This DatHost login has no servers.")
    names = ", ".join(f'{s.get("name")} ({s.get("id")})' for s in mc)
    raise ApiError("Several servers found; pass server_id or set it in the credentials file: " + names)


def enc(path):
    return urllib.parse.quote(path.lstrip("/"), safe="/")


# ---------------------------------------------------------------- tools
def t_setup_check(a):
    cfg = load_config()
    out = {"credentials_file": CRED_PATH, "file_found": os.path.isfile(CRED_PATH),
           "email_set": bool(cfg.get("email")), "password_set": bool(cfg.get("password")),
           "server_id_set": bool(cfg.get("server_id")), "account_email": cfg.get("account_email"),
           "base_url": cfg["base_url"]}
    if cfg.get("_error"):
        out["file_error"] = cfg["_error"]
    if out["email_set"] and out["password_set"]:
        try:
            servers = api("GET", "/game-servers") or []
            out["login_ok"] = True
            out["servers"] = [{"id": s.get("id"), "name": s.get("name"), "game": s.get("game"),
                               "on": s.get("on")} for s in servers]
        except ApiError as e:
            out["login_ok"] = False
            out["error"] = str(e)
    return out


def t_list_servers(a):
    return [{"id": s.get("id"), "name": s.get("name"), "game": s.get("game"), "on": s.get("on"),
             "players_online": s.get("players_online"), "ip": s.get("ip"),
             "port": (s.get("ports") or {}).get("game")} for s in (api("GET", "/game-servers") or [])]


def t_status(a):
    s = api("GET", f"/game-servers/{server_id(a.get('server_id'))}")
    mc = s.get("minecraft_settings") or {}
    return {"id": s.get("id"), "name": s.get("name"), "on": s.get("on"), "booting": s.get("booting"),
            "players_online": s.get("players_online"),
            "address": f'{s.get("ip")}:{(s.get("ports") or {}).get("game")}',
            "server_type": mc.get("server_type"), "server_version": mc.get("server_version"),
            "disk_used_gb": round((s.get("disk_usage_bytes") or 0) / 1e9, 2),
            "disk_max_gb": s.get("max_disk_usage_gb")}


def t_console_read(a):
    lines = max(1, min(int(a.get("lines", 200)), 100000))
    data = api("GET", f"/game-servers/{server_id(a.get('server_id'))}/console", params={"max_lines": lines})
    if isinstance(data, dict):
        data = data.get("lines", data)
    text_lines = data if isinstance(data, list) else str(data).splitlines()
    flt = (a.get("filter") or "").lower()
    if flt:
        text_lines = [l for l in text_lines if flt in str(l).lower()]
    text = "\n".join(str(l) for l in text_lines)
    return text[-MAX_TEXT:] if text else "(console is empty)"


def t_console_send(a):
    line = a["line"].strip()
    if line.startswith("/"):
        line = line[1:]  # server console takes commands without the slash
    api("POST", f"/game-servers/{server_id(a.get('server_id'))}/console", form={"line": line})
    return f"Sent: {line}. Read the console to see the reply."


def t_start(a):
    api("POST", f"/game-servers/{server_id(a.get('server_id'))}/start", timeout=120)
    return "Start sent (DatHost restarts the server if it was already running)."


def t_stop(a):
    api("POST", f"/game-servers/{server_id(a.get('server_id'))}/stop", timeout=120)
    return "Stop sent."


def t_list_files(a):
    params = {"path": a.get("path") or "", "max_depth": a.get("max_depth", 1),
              "hide_default_files": "true" if a.get("hide_default_files") else None}
    data = api("GET", f"/game-servers/{server_id(a.get('server_id'))}/files", params=params)
    if isinstance(data, list):
        rows = []
        for f in data[:2000]:
            if isinstance(f, dict):
                rows.append(f'{f.get("path")}  {f.get("size", "")}'.rstrip())
            else:
                rows.append(str(f))
        return "\n".join(rows) or "(no files)"
    return data


def t_read_file(a):
    data = api("GET", f"/game-servers/{server_id(a.get('server_id'))}/files/{enc(a['path'])}", raw=True)
    if b"\x00" in data[:4096]:
        return f"{a['path']} is a binary file ({len(data)} bytes). Use download_file to save it to the PC."
    text = data.decode("utf-8", "replace")
    limit = int(a.get("max_chars", MAX_TEXT))
    if len(text) > limit:
        text = ("...(start cut)...\n" + text[-limit:]) if a.get("tail", True) else (text[:limit] + "\n...(cut)...")
    return text


def t_write_file(a):
    api("POST", f"/game-servers/{server_id(a.get('server_id'))}/files/{enc(a['path'])}",
        files={"file": (os.path.basename(a["path"]), a["content"].encode("utf-8"))}, timeout=120)
    return f"Wrote {a['path']} ({len(a['content'])} characters)."


def t_upload_local(a):
    p = os.path.expanduser(a["local_path"])
    size = os.path.getsize(p)
    if size > 100 * 1024 * 1024:
        return f"{p} is {size // 1048576} MB; DatHost's API takes up to 100 MB. Use FTP for this one."
    with open(p, "rb") as f:
        data = f.read()
    dest = a.get("remote_path") or os.path.basename(p)
    api("POST", f"/game-servers/{server_id(a.get('server_id'))}/files/{enc(dest)}",
        files={"file": (os.path.basename(dest), data)}, timeout=600)
    return f"Uploaded {p} to {dest} ({size} bytes)."


def t_download(a):
    data = api("GET", f"/game-servers/{server_id(a.get('server_id'))}/files/{enc(a['path'])}", raw=True, timeout=600)
    dest = os.path.expanduser(a["local_path"])
    if os.path.isdir(dest) or dest.endswith(("/", "\\")):
        os.makedirs(dest, exist_ok=True)
        name = os.path.basename(a["path"].rstrip("/")) or "download"
        if a["path"].endswith("/"):
            name += ".zip"  # DatHost returns folders as a zip
        dest = os.path.join(dest, name)
    os.makedirs(os.path.dirname(os.path.abspath(dest)), exist_ok=True)
    with open(dest, "wb") as f:
        f.write(data)
    return f"Saved {a['path']} to {dest} ({len(data)} bytes)."


def t_delete(a):
    api("DELETE", f"/game-servers/{server_id(a.get('server_id'))}/files/{enc(a['path'])}")
    return f"Deleted {a['path']}."


def t_sync(a):
    api("POST", f"/game-servers/{server_id(a.get('server_id'))}/sync-files", timeout=300)
    return "File sync requested."


SID = {"server_id": {"type": "string", "description": "DatHost server id. Optional when the login has one Minecraft server or the credentials file sets it."}}


def schema(props=None, required=None):
    p = dict(SID)
    p.update(props or {})
    return {"type": "object", "properties": p, "required": required or []}


TOOLS = {
    "setup_check": (t_setup_check, "Check that the DatHost login is set up and working, and list the servers it can see. Never shows the password.", {"type": "object", "properties": {}}),
    "list_servers": (t_list_servers, "List the game servers on the DatHost account.", {"type": "object", "properties": {}}),
    "server_status": (t_status, "Server status: on/off, booting, players online, address, server type and version, disk use.", schema()),
    "console_read": (t_console_read, "Read the last lines of the live server console. Read-only.", schema({
        "lines": {"type": "integer", "description": "How many lines (default 200, max 100000)."},
        "filter": {"type": "string", "description": "Only return lines containing this text (case-insensitive)."}})),
    "console_send": (t_console_send, "Send one command or line to the server console (for example 'list', 'say hi', 'whitelist add Name'). Changes the server: confirm with the user first unless it only reads information.", schema({
        "line": {"type": "string", "description": "The command, with or without a leading slash."}}, ["line"])),
    "start_server": (t_start, "Start the server, or restart it if it is already running. Confirm with the user first.", schema()),
    "stop_server": (t_stop, "Stop the server. Confirm with the user first.", schema()),
    "list_files": (t_list_files, "List files and folders on the server.", schema({
        "path": {"type": "string", "description": "Folder to list, relative to the server root (empty = root)."},
        "max_depth": {"type": "integer", "description": "1 = direct children only (default 1)."},
        "hide_default_files": {"type": "boolean", "description": "Only show files you added."}})),
    "read_file": (t_read_file, "Read a text file from the server, such as logs/latest.log, a crash report or a config. Read-only.", schema({
        "path": {"type": "string", "description": "File path relative to the server root."},
        "max_chars": {"type": "integer", "description": "Character limit (default 200000)."},
        "tail": {"type": "boolean", "description": "When cut, keep the end of the file (default true)."}}, ["path"])),
    "write_file": (t_write_file, "Create or overwrite a text file on the server. Confirm with the user first.", schema({
        "path": {"type": "string"}, "content": {"type": "string"}}, ["path", "content"])),
    "upload_local_file": (t_upload_local, "Upload a file from this PC to the server (up to 100 MB), for example a mod jar. Confirm with the user first.", schema({
        "local_path": {"type": "string", "description": "Full path of the file on this PC."},
        "remote_path": {"type": "string", "description": "Destination on the server, e.g. mods/example.jar."}}, ["local_path", "remote_path"])),
    "download_file": (t_download, "Download a file (or a folder as a zip) from the server to this PC.", schema({
        "path": {"type": "string"}, "local_path": {"type": "string", "description": "File or folder on this PC to save to."}}, ["path", "local_path"])),
    "delete_file": (t_delete, "Delete a file or folder on the server. Cannot be undone: confirm with the user first.", schema({
        "path": {"type": "string"}}, ["path"])),
    "sync_files": (t_sync, "Ask DatHost to sync its file cache with the running server (use if a file listing looks out of date).", schema()),
}


# ---------------------------------------------------------------- MCP loop
def send(msg):
    sys.stdout.write(json.dumps(msg) + "\n")
    sys.stdout.flush()


def handle(req):
    method, rid = req.get("method"), req.get("id")
    if rid is None:
        return  # notification
    if method == "initialize":
        pv = (req.get("params") or {}).get("protocolVersion") or PROTOCOL_VERSION
        return send({"jsonrpc": "2.0", "id": rid, "result": {
            "protocolVersion": pv, "capabilities": {"tools": {}},
            "serverInfo": {"name": "dathost", "version": "0.1.0"}}})
    if method == "ping":
        return send({"jsonrpc": "2.0", "id": rid, "result": {}})
    if method == "tools/list":
        return send({"jsonrpc": "2.0", "id": rid, "result": {"tools": [
            {"name": n, "description": d, "inputSchema": s} for n, (_, d, s) in TOOLS.items()]}})
    if method == "tools/call":
        p = req.get("params") or {}
        name, args = p.get("name"), p.get("arguments") or {}
        if name not in TOOLS:
            return send({"jsonrpc": "2.0", "id": rid, "error": {"code": -32602, "message": f"Unknown tool {name}"}})
        try:
            res = TOOLS[name][0](args)
            text = res if isinstance(res, str) else json.dumps(res, indent=1)
            err = False
        except (ApiError, KeyError, OSError, ValueError) as e:
            text, err = (f"Missing argument: {e}" if isinstance(e, KeyError) else str(e)), True
        return send({"jsonrpc": "2.0", "id": rid, "result": {
            "content": [{"type": "text", "text": text}], "isError": err}})
    send({"jsonrpc": "2.0", "id": rid, "error": {"code": -32601, "message": f"Method not found: {method}"}})


def main():
    for line in sys.stdin:
        line = line.strip()
        if not line:
            continue
        try:
            req = json.loads(line)
        except ValueError:
            continue
        try:
            handle(req)
        except Exception as e:  # never die on one bad request
            if isinstance(req, dict) and req.get("id") is not None:
                send({"jsonrpc": "2.0", "id": req["id"], "error": {"code": -32603, "message": str(e)}})


if __name__ == "__main__":
    main()
