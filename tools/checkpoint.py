import sys, os, zipfile
lane = sys.argv[1] if len(sys.argv) > 1 else "candidate"
task = sys.argv[2] if len(sys.argv) > 2 else "T00"
ver = sys.argv[3] if len(sys.argv) > 3 else "0.0.0"
root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
out_dir = sys.argv[4] if len(sys.argv) > 4 else os.path.dirname(root)
EX_DIR = {".git", "build", ".gradle", "node_modules", ".idea", "__pycache__"}
EX_EXT = (".zip", ".apk", ".aab", ".jks", ".keystore", ".pem", ".key")
EX_FILE = {"password.txt", ".env", "local.properties"}
name = f"TanuAlarm_v{ver}_{task}_{lane}.zip"
path = os.path.join(out_dir, name)
n = 0
with zipfile.ZipFile(path, "w", zipfile.ZIP_DEFLATED) as z:
    for d, ds, fs in os.walk(root):
        ds[:] = [x for x in ds if x not in EX_DIR]
        for f in fs:
            if f in EX_FILE or f.endswith(EX_EXT): continue
            p = os.path.join(d, f); z.write(p, 'TanuAlarm/' + os.path.relpath(p, root)); n += 1
with zipfile.ZipFile(path) as z:
    bad = z.testzip(); names = z.namelist()
leak = [x for x in names if os.path.basename(x) in EX_FILE or x.endswith(EX_EXT)]
need = {"TanuAlarm/HANDOFF.md", "TanuAlarm/AI_RULES.md"}
ok = bad is None and not leak and need <= set(names)
print(f"{name} files={n} integrity={'OK' if bad is None else bad} secrets_leak={leak or 'none'} required={'OK' if need<=set(names) else 'MISSING'} -> {'VERIFIED' if ok else 'NOT VERIFIED'}")
