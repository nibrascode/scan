#!/usr/bin/env python3
"""Builds app/src/main/res/values-*/strings.xml for the 30 UI languages.

az (default `values/`) and English are written by hand (new_strings.py). Every other locale keeps its
existing human translations and machine-translates only missing/changed keys from English (cached in
mt_cache.json, so re-runs are offline). Placeholders (%1$s, %2$d…) are verified; if a translation loses
one, the English text is used for that string.
"""
import json, os, re, sys, time, urllib.parse, urllib.request
from xml.sax.saxutils import unescape

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "..", "app", "src", "main", "res")
sys.path.insert(0, HERE)
from new_strings import S, UPDATED  # noqa

# resource dir -> Google MT target code
LOCALES = {
    "values-en-rGB": None, "values-tr": "tr", "values-ru": "ru", "values-ar": "ar", "values-de": "de", "values-fr": "fr",
    "values-es": "es", "values-b+es+419": "es", "values-pt": "pt", "values-pt-rBR": "pt", "values-pt-rPT": "pt-PT",
    "values-it": "it", "values-in": "id", "values-ms": "ms", "values-uk": "uk", "values-kk": "kk", "values-uz": "uz",
    "values-hi": "hi", "values-ur": "ur", "values-zh": "zh-CN", "values-zh-rCN": "zh-CN", "values-zh-rTW": "zh-TW",
    "values-zh-rHK": "zh-TW", "values-ja": "ja", "values-ko": "ko", "values-pl": "pl", "values-nl": "nl", "values-ro": "ro",
    "values-vi": "vi", "values-th": "th",
}
# Keys that must not be translated (brand names, endonyms, URLs).
KEEP = {"app_name", "website_url_display", "support_email_display", "lang_az", "lang_en", "lang_tr", "lang_ru", "lang_ar",
        "filter_original", "filter_auto", "ocr_chip_cyrillic", "lock_pin_hint"}

RX = re.compile(r'<string name="([^"]+)"(?:[^>]*)>(.*?)</string>', re.S)
PH = re.compile(r'%\d\$[sd]')
CACHE_F = os.path.join(HERE, "mt_cache.json")
cache = json.load(open(CACHE_F, encoding="utf-8")) if os.path.exists(CACHE_F) else {}


def read(path):
    if not os.path.exists(path):
        return {}
    out = {}
    for k, v in RX.findall(open(path, encoding="utf-8").read()):
        v = unescape(v, {"&quot;": '"', "&apos;": "'"})
        v = v.replace("\\n", "\n").replace("\\'", "'").replace('\\"', '"').replace("\\@", "@").replace("\\?", "?")
        out[k] = v
    return out


def esc(v):
    v = v.replace("\\", "\\\\").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    v = v.replace("'", "\\'").replace('"', '\\"').replace("\n", "\\n")
    if v[:1] in "@?":
        v = "\\" + v
    return v


def write(path, keys, vals):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    lines = ["<?xml version=\"1.0\" encoding=\"utf-8\"?>", "<resources>"]
    for k in keys:
        if k in vals:
            attr = ' translatable="false"' if (k in KEEP and path.endswith(os.path.join("values", "strings.xml"))) else ""
            lines.append(f'    <string name="{k}"{attr}>{esc(vals[k])}</string>')
    lines.append("</resources>\n")
    open(path, "w", encoding="utf-8").write("\n".join(lines))


def mt_batch(texts, tl):
    todo = [t for t in texts if f"{tl}\t{t}" not in cache and t.strip()]
    i = 0
    while i < len(todo):
        batch, size = [], 0
        while i < len(todo) and size + len(todo[i]) < 1400 and len(batch) < 40:
            batch.append(todo[i]); size += len(todo[i]); i += 1
        if not batch:
            batch = [todo[i]]; i += 1
        qs = [("client", "dict-chrome-ex"), ("sl", "en"), ("tl", tl)] + [("q", t) for t in batch]
        url = "https://clients5.google.com/translate_a/t?" + urllib.parse.urlencode(qs)
        for attempt in range(5):
            try:
                req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
                res = json.loads(urllib.request.urlopen(req, timeout=30).read().decode("utf-8"))
                break
            except Exception as e:  # throttled -> back off
                print("  retry", tl, e, file=sys.stderr); time.sleep(3 * (attempt + 1))
        else:
            raise SystemExit("MT failed for " + tl)
        for src, out in zip(batch, res):
            if isinstance(out, list):
                out = out[0]
            cache[f"{tl}\t{src}"] = out
        json.dump(cache, open(CACHE_F, "w", encoding="utf-8"), ensure_ascii=False, indent=0)
        time.sleep(0.4)


def translate(text, tl):
    parts = text.split("\n")
    mt_batch(parts, tl)
    out = "\n".join(cache.get(f"{tl}\t{p}", p) if p.strip() else p for p in parts)
    if sorted(PH.findall(out)) != sorted(PH.findall(text)):
        print(f"  placeholder lost [{tl}] {text!r} -> {out!r}; using English", file=sys.stderr)
        return text
    return out


def head_version(d):
    """Human translations as committed before 1.2.0 (git HEAD), never earlier MT output."""
    import subprocess
    try:
        txt = subprocess.run(["git", "show", f"HEAD:app/src/main/res/{d}/strings.xml"], cwd=os.path.join(HERE, "..", ".."),
                             capture_output=True, text=True, check=True).stdout
    except Exception:
        return {}
    tmp = os.path.join(HERE, ".head.xml"); open(tmp, "w", encoding="utf-8").write(txt)
    try:
        return read(tmp)
    finally:
        os.remove(tmp)


# Hand fixes where MT left English or was weak.
OVERRIDES = {
    ("values-kk", "translate_offline_substitute"): "Офлайн үлгілерде әлі %1$s жоқ, сондықтан бұл офлайн аударма %2$s тілінде. Нақты %1$s үшін онлайн аударманы қосыңыз.",
    ("values-kk", "translate_engine_desc"): "Офлайн режимде бәрі телефоныңызда қалады. Онлайн ең жақсы сапаны (және нақты әзірбайжан тілін) береді, бірақ мәтінді Nibras серверіне жібереді.",
    ("values-kk", "translate_online_not_configured"): "Бұл нұсқада онлайн аударма қолжетімді емес. Офлайн аударма жұмыс істейді.",
    ("values-kk", "translate_online_consent"): "Аудару түймесін басқанда, тек аударылатын мәтін шифрланған байланыс арқылы Nibras аударма серверіне жіберіледі, ол оны AI үлгісімен аударады. Мәтін сақталмайды және басқа мақсатта пайдаланылмайды. Сканерлеулер, суреттер және құжаттар телефоннан шықпайды. Мұны кез келген уақытта Баптаулардан өшіре аласыз.",
}
NON_LATIN = {"ru", "ar", "uk", "kk", "hi", "ur", "zh-CN", "zh-TW", "ja", "ko", "th"}


def main():
    base = read(os.path.join(RES, "values", "strings.xml"))
    en = read(os.path.join(RES, "values-en", "strings.xml"))
    order = list(base.keys())
    for k, (e, a) in list(S.items()) + list(UPDATED.items()):
        base[k] = a; en[k] = e
        if k not in order:
            order.append(k)
    write(os.path.join(RES, "values", "strings.xml"), order, base)
    us = {k: v.replace("Recognise", "Recognize").replace("recognise", "recognize").replace("Recognising", "Recognizing")
          for k, v in en.items()}
    write(os.path.join(RES, "values-en", "strings.xml"), order, us)
    changed = set(S) | set(UPDATED)
    for d, tl in LOCALES.items():
        path = os.path.join(RES, d, "strings.xml")
        have = head_version(d)
        if tl is None:  # en-GB: English source as written (British spelling)
            write(path, order, en); continue
        need = [k for k in order if k not in KEEP and (k not in have or k in changed)]
        mt_batch([p for k in need for p in en[k].split("\n")], tl)
        vals = dict(have)
        for k in order:
            if k in KEEP:
                vals[k] = base[k]
            elif k in need:
                vals[k] = translate(en[k], tl)
            if (d, k) in OVERRIDES:
                vals[k] = OVERRIDES[(d, k)]
            if tl in NON_LATIN and k in vals and k not in KEEP and re.search(r"[A-Za-z]{3,} [A-Za-z]{3,} [A-Za-z]{3,}", vals[k]) and vals[k] != en[k]:
                print(f"  check [{d}] {k}: {vals[k]}", file=sys.stderr)
        write(path, order, vals)
        print(d, "translated", len(need))


if __name__ == "__main__":
    main()
