import json, re, time, datetime, urllib.request

API = "https://marvel.emreparker.com/v1"
hoje = datetime.date.today().isoformat()
falhas = 0

def baixar(caminho):
    for tentativa in range(3):
        time.sleep(1.1)  # limite da API: 60 por minuto
        try:
            req = urllib.request.Request(API + caminho, headers={"User-Agent": "HqCheck"})
            with urllib.request.urlopen(req, timeout=30) as r:
                return json.load(r)
        except Exception as e:
            print(caminho, e, flush=True)
            time.sleep(30)

def todos(caminho):
    global falhas
    inicio = 0
    while True:
        j = baixar(f"{caminho}?limit=200&offset={inicio}")
        if j is None:
            falhas += 1
            return
        yield from j["items"]
        inicio += len(j["items"])
        if not j.get("has_next") or not j["items"]:
            return

series = list(todos("/series"))
assert falhas == 0 and len(series) > 6000, "lista de series incompleta"
coletanea = re.compile(r"\b(TPB|HC|OMNIBUS)\b|\bVol\.", re.I)
hqs = {}
for s in series:
    if coletanea.search(s["name"]):
        continue
    for i in todos(f"/series/{s['id']}/issues"):
        data = (i.get("onSaleDate") or "")[:10]
        if "1961" <= data <= hoje:
            hqs[i["title"]] = (data, int(i.get("issueNumber") or 0) if str(i.get("issueNumber")).isdigit() else 0, s["name"])
    assert falhas < 50, "muitas falhas, guia antigo mantido"

ordem = sorted(hqs.items(), key=lambda x: (x[1][0], x[1][2], x[1][1]))
with open("guia.json", "w") as f:
    json.dump([[t, int(v[0][:4]), v[2]] for t, v in ordem], f, separators=(",", ":"))
print(len(ordem), "HQs;", falhas, "series com falha")
