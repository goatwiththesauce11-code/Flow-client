"""Flow Client installer: adds a Flow Client profile to the official Minecraft Launcher."""
import base64, datetime, json, os, shutil, sys, threading, urllib.request
import tkinter as tk
from pathlib import Path

MC, LOADER, API = "1.21.11", "0.20.1", "0.141.7+1.21.11"
HERE = Path(getattr(sys, "_MEIPASS", Path(__file__).parent))
if sys.platform == "win32":
    ROOT = Path(os.environ["APPDATA"]) / ".minecraft"
elif sys.platform == "darwin":
    ROOT = Path.home() / "Library/Application Support/minecraft"
else:
    ROOT = Path.home() / ".minecraft"

def fetch(url):
    req = urllib.request.Request(url, headers={"User-Agent": "FlowClient/2.0"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return r.read()

def install():
    profiles = ROOT / "launcher_profiles.json"
    if not profiles.exists():
        raise RuntimeError("Open the Minecraft Launcher once, close it, then try again.")
    meta = json.loads(fetch(f"https://meta.fabricmc.net/v2/versions/loader/{MC}/{LOADER}/profile/json"))
    api = fetch(f"https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{API}/fabric-api-{API}.jar")
    version = ROOT / "versions" / meta["id"]
    version.mkdir(parents=True, exist_ok=True)
    (version / f"{meta['id']}.json").write_text(json.dumps(meta))
    game = ROOT / "flow-client"
    (game / "mods").mkdir(parents=True, exist_ok=True)
    (game / "mods" / "fabric-api.jar").write_bytes(api)
    shutil.copy(HERE / "flow-client.jar", game / "mods" / "flow-client.jar")
    data = json.loads(profiles.read_text(encoding="utf-8"))
    shutil.copy(profiles, profiles.with_suffix(".json.bak"))
    now = datetime.datetime.now(datetime.timezone.utc).isoformat()
    data.setdefault("profiles", {})["flow-client"] = {
        "name": "Flow Client", "type": "custom", "created": now, "lastUsed": now,
        "lastVersionId": meta["id"], "gameDir": str(game),
        "icon": "data:image/png;base64," + base64.b64encode((HERE / "icon.png").read_bytes()).decode()}
    profiles.write_text(json.dumps(data, indent=2), encoding="utf-8")

BG, SNOW, AMBER = "#1b1a2e", "#e8e6f2", "#ffb85c"
app = tk.Tk()
app.title("Flow Client")
app.geometry("360x440")
app.resizable(False, False)
app.configure(bg=BG)
photo = tk.PhotoImage(file=HERE / "icon.png")
app.iconphoto(True, photo)

def label(text, size, color=SNOW, **kw):
    w = tk.Label(app, text=text, bg=BG, fg=color, font=("Segoe UI", size), wraplength=310, **kw)
    w.pack(pady=6)
    return w

tk.Label(app, image=photo, bg=BG).pack(pady=(28, 8))
label("Flow Client", 24)
label("Minecraft Java " + MC, 11)
status = label("Close the Minecraft Launcher, then install.", 10)

def done(message):
    status.config(text=message)
    button.config(state="normal")

def run():
    try:
        install()
        message = "Installed. Open the Minecraft Launcher and play the Flow Client profile."
    except Exception as e:
        message = f"Install failed: {e}"
    app.after(0, done, message)

def click():
    button.config(state="disabled")
    status.config(text="Installing…")
    threading.Thread(target=run, daemon=True).start()

button = tk.Button(app, text="Install Flow Client", command=click, bg=AMBER, fg=BG,
                   font=("Segoe UI", 13, "bold"), relief="flat", padx=24, pady=8)
button.pack(pady=16)
app.mainloop()
