#!/usr/bin/env python3
"""Inspecciona el AAB REAL antes de publicarlo. No imprime valores sensibles: solo OK/FALLO por control.

Uso: verify_aab.py <aab> <google-services.json> <bundletool.jar> <versionName> <sbom.json> [keystore alias storepass]
Cualquier fallo termina con código 1 y bloquea la publicación.
"""
import json, re, subprocess, sys, zipfile

aab, gsj, bt, version, sbom = sys.argv[1:6]
signing = sys.argv[6:9]
PKG = "com.nexum.nexum"
fails = []


def check(name, ok):
    print(("OK    " if ok else "FALLO ") + name)
    if not ok:
        fails.append(name)


def run(*args):
    return subprocess.run(args, capture_output=True, text=True, check=False)


manifest = run("java", "-jar", bt, "dump", "manifest", "--bundle", aab).stdout
check("manifiesto legible", "<manifest" in manifest)
check("applicationId correcto", f'package="{PKG}"' in manifest)
check(f"versionName {version}", f'android:versionName="{version}"' in manifest)
check("versionCode presente", re.search(r'android:versionCode="\d+"', manifest) is not None)
check("FirebaseInitProvider", "com.google.firebase.provider.FirebaseInitProvider" in manifest)
check("NexumFirebaseMessagingService", "NexumFirebaseMessagingService" in manifest)
check("permiso POST_NOTIFICATIONS", "android.permission.POST_NOTIFICATIONS" in manifest)
check("canal de notificaciones por defecto", "default_notification_channel_id" in manifest)

cfg = json.load(open(gsj, encoding="utf-8"))
client = next(c for c in cfg["client"] if c["client_info"]["android_client_info"]["package_name"] == PKG)
expected = {
    "google_app_id": client["client_info"]["mobilesdk_app_id"],
    "google_api_key": client["api_key"][0]["current_key"],
    "gcm_defaultSenderId": cfg["project_info"]["project_number"],
    "project_id": cfg["project_info"]["project_id"],
}
for res, value in expected.items():
    out = run("java", "-jar", bt, "dump", "resources", "--bundle", aab, "--resource", f"string/{res}", "--values").stdout
    check(f"recurso Firebase {res} presente y coincide con la configuración esperada", value in out)

with zipfile.ZipFile(aab) as z:
    names = z.namelist()
    check("R8 activo (mapa de ofuscación incluido)", any(n.endswith("proguard.map") for n in names))
    check("firma JAR presente", any(n.startswith("META-INF/") and n.endswith((".RSA", ".DSA", ".EC")) for n in names))

jv = run("jarsigner", "-verify", aab)
check("jarsigner verifica el AAB", "jar verified" in jv.stdout)
if len(signing) == 3:
    alias, ks, pw = signing[0], "app/upload-key.jks", signing[2]
    def sha(txt):
        m = re.search(r"SHA-?256:\s*([0-9A-F:]+)", txt)
        return m.group(1) if m else None
    a = sha(run("keytool", "-printcert", "-jarfile", aab).stdout)
    b = sha(run("keytool", "-list", "-keystore", ks, "-alias", alias, "-storepass", pw).stdout)
    check("el AAB está firmado con la clave de subida esperada", a is not None and a == b)

sb = json.load(open(sbom, encoding="utf-8"))
check(f"SBOM con versión {version}", version in json.dumps(sb))

sys.exit(1 if fails else 0)
