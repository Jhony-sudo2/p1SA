#!/usr/bin/env python3
"""Carga de los datos ficticios minimos del enunciado (seccion 13) por la API REST.

Crea, sobre una base sin otra eleccion sin publicar, la eleccion ELEC-CARGA-2027 completa:
  - 3 partidos aprobados, mas uno PENDIENTE, uno OBSERVADO y uno RECHAZADO
  - 3 presidencias y una alcaldia aprobadas por municipio con centro, mas una candidatura PENDIENTE,
    una OBSERVADA y una RECHAZADA
  - 39 centros y 39 mesas en 39 municipios de 6 departamentos
  - 50 empadronados (las cuentas las precarga el perfil demo) y 30 papeletas aceptadas
  - cierre, escrutinio, resultados preliminares y definitivos (la eleccion termina PUBLICADA, asi
    que despues se puede ejecutar la coleccion requests/00-flujo-completo-demostracion.http)

Todo pasa por la API: RENAP valida a cada candidato y empadronado, los archivos van a Silo y se
envian las notificaciones. No se escribe nada directamente en la base de datos.

Requisitos: aplicacion arrancada con SPRING_PROFILES_ACTIVE=demo (sin el perfil, el script registra
las cuentas por la API), cuentas iniciales activas (INITIAL_USERS_ENABLED=true) y Python 3.9+.

Uso:
    python scripts/carga-datos-minimos.py [--base-url http://localhost:8080/api] [--env-file .env]

Credenciales de administrador y revisor: variables ADMIN_CUI, ADMIN_PASSWORD, REVIEWER_CUI y
REVIEWER_PASSWORD o, si no existen, INITIAL_ADMIN_* e INITIAL_REVIEWER_1_* del archivo .env.
El script no imprime credenciales ni tokens.
"""
import argparse
import json
import os
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import uuid

CITIZEN_PASSWORD = "hola123456"  # contrasena ficticia de las cuentas del perfil demo
ELECTION_CODE = "ELEC-CARGA-2027"
TZ = "-06:00"

# CUI del RENAP simulado del curso (sin nombres). Generado a partir del listado de RENAP: todos
# estan habilitados y son mayores de edad el 2027-04-11, dia de esta eleccion.
DATA = {
    "municipalities": [
        {
            "code": "0905",
            "department": "09"
        },
        {
            "code": "0907",
            "department": "09"
        },
        {
            "code": "0102",
            "department": "01"
        },
        {
            "code": "0105",
            "department": "01"
        },
        {
            "code": "0914",
            "department": "09"
        },
        {
            "code": "0109",
            "department": "01"
        },
        {
            "code": "0110",
            "department": "01"
        },
        {
            "code": "0112",
            "department": "01"
        },
        {
            "code": "0113",
            "department": "01"
        },
        {
            "code": "0115",
            "department": "01"
        },
        {
            "code": "0116",
            "department": "01"
        },
        {
            "code": "0117",
            "department": "01"
        },
        {
            "code": "0101",
            "department": "01"
        },
        {
            "code": "0103",
            "department": "01"
        },
        {
            "code": "0104",
            "department": "01"
        },
        {
            "code": "0106",
            "department": "01"
        },
        {
            "code": "0107",
            "department": "01"
        },
        {
            "code": "0108",
            "department": "01"
        },
        {
            "code": "0111",
            "department": "01"
        },
        {
            "code": "0114",
            "department": "01"
        },
        {
            "code": "0201",
            "department": "02"
        },
        {
            "code": "0202",
            "department": "02"
        },
        {
            "code": "0203",
            "department": "02"
        },
        {
            "code": "0206",
            "department": "02"
        },
        {
            "code": "0208",
            "department": "02"
        },
        {
            "code": "0301",
            "department": "03"
        },
        {
            "code": "0302",
            "department": "03"
        },
        {
            "code": "0313",
            "department": "03"
        },
        {
            "code": "0315",
            "department": "03"
        },
        {
            "code": "0316",
            "department": "03"
        },
        {
            "code": "0404",
            "department": "04"
        },
        {
            "code": "0406",
            "department": "04"
        },
        {
            "code": "0407",
            "department": "04"
        },
        {
            "code": "0408",
            "department": "04"
        },
        {
            "code": "0409",
            "department": "04"
        },
        {
            "code": "0507",
            "department": "05"
        },
        {
            "code": "0509",
            "department": "05"
        },
        {
            "code": "0510",
            "department": "05"
        },
        {
            "code": "0511",
            "department": "05"
        }
    ],
    "representatives": [
        "0010043860905",
        "2923435510102",
        "3038849200105",
        "3846745030109",
        "3231205350110",
        "3885216260110"
    ],
    "voters": [
        "0010043860905",
        "0100155920907",
        "2654136900905",
        "2731079360907",
        "2923435510102",
        "3038849200105",
        "3577446420102",
        "3692860110105",
        "0100292350914",
        "3192734120109",
        "3846745030109",
        "3231205350110",
        "3885216260110",
        "3308147810112",
        "3962158720112",
        "3346619040113",
        "4000629950113",
        "3423561500115",
        "4077572410115",
        "3462032730116",
        "4116043640116",
        "3500503960117",
        "4154514870117",
        "2884964280101",
        "3615917650103",
        "3000377970104",
        "3077320430106",
        "3769802570107",
        "3808273800108",
        "3269676580111",
        "4039101180114",
        "4346871020201",
        "4385342250202",
        "4423813480203",
        "4231457330206",
        "4308399790208",
        "4654640860301",
        "4693112090302",
        "4500755940313",
        "4577698400315",
        "4616169630316",
        "4770054550404",
        "4846997010406",
        "4885468240407",
        "4923939470408",
        "4962410700409",
        "5039353160507",
        "5116295620509",
        "5154766850510",
        "5193238080511"
    ],
    "voterMunicipality": {
        "0010043860905": "0905",
        "0100155920907": "0907",
        "2654136900905": "0905",
        "2731079360907": "0907",
        "2923435510102": "0102",
        "3038849200105": "0105",
        "3577446420102": "0102",
        "3692860110105": "0105",
        "0100292350914": "0914",
        "3192734120109": "0109",
        "3846745030109": "0109",
        "3231205350110": "0110",
        "3885216260110": "0110",
        "3308147810112": "0112",
        "3962158720112": "0112",
        "3346619040113": "0113",
        "4000629950113": "0113",
        "3423561500115": "0115",
        "4077572410115": "0115",
        "3462032730116": "0116",
        "4116043640116": "0116",
        "3500503960117": "0117",
        "4154514870117": "0117",
        "2884964280101": "0101",
        "3615917650103": "0103",
        "3000377970104": "0104",
        "3077320430106": "0106",
        "3769802570107": "0107",
        "3808273800108": "0108",
        "3269676580111": "0111",
        "4039101180114": "0114",
        "4346871020201": "0201",
        "4385342250202": "0202",
        "4423813480203": "0203",
        "4231457330206": "0206",
        "4308399790208": "0208",
        "4654640860301": "0301",
        "4693112090302": "0302",
        "4500755940313": "0313",
        "4577698400315": "0315",
        "4616169630316": "0316",
        "4770054550404": "0404",
        "4846997010406": "0406",
        "4885468240407": "0407",
        "4923939470408": "0408",
        "4962410700409": "0409",
        "5039353160507": "0507",
        "5116295620509": "0509",
        "5154766850510": "0510",
        "5193238080511": "0511"
    },
    "candidatePool": [
        "0100155920907",
        "0100292350914",
        "2115539680915",
        "2154010910916",
        "2192482140917",
        "2269424600919",
        "2346367060921",
        "2384838290922",
        "2461780750924",
        "2500251980901",
        "2538723210902",
        "2615665670904",
        "2654136900905",
        "2692608130906",
        "2731079360907",
        "2769550590908",
        "2808021820909",
        "2884964280101",
        "3000377970104",
        "3077320430106",
        "3192734120109",
        "3269676580111",
        "3308147810112",
        "3346619040113",
        "3423561500115",
        "3462032730116",
        "3500503960117",
        "3577446420102",
        "3615917650103",
        "3692860110105",
        "3769802570107",
        "3808273800108",
        "3962158720112",
        "4000629950113",
        "4039101180114",
        "4077572410115",
        "4116043640116",
        "4154514870117",
        "4231457330206",
        "4308399790208",
        "4346871020201",
        "4385342250202",
        "4423813480203",
        "4500755940313",
        "4577698400315",
        "4616169630316",
        "4654640860301",
        "4693112090302"
    ]
}


class ApiError(RuntimeError):
    pass


class Api:
    def __init__(self, base_url):
        self.base_url = base_url.rstrip("/")
        self.renap_retries = 0

    def call(self, method, path, token=None, body=None, form=None, expect=(200, 201, 204)):
        url = self.base_url + path
        headers = {"Accept": "application/json"}
        data = None
        if token:
            headers["Authorization"] = "Bearer " + token
        if body is not None:
            data = json.dumps(body).encode()
            headers["Content-Type"] = "application/json"
        elif form is not None:
            boundary = "CargaDatos" + uuid.uuid4().hex
            data = multipart(form, boundary)
            headers["Content-Type"] = "multipart/form-data; boundary=" + boundary
        delay = 2
        for attempt in range(8):
            request = urllib.request.Request(url, data=data, method=method, headers=headers)
            try:
                with urllib.request.urlopen(request, timeout=60) as response:
                    status, raw, retry_after = response.status, response.read(), None
            except urllib.error.HTTPError as error:
                status, raw = error.code, error.read()
                retry_after = error.headers.get("Retry-After")
            except urllib.error.URLError as error:
                raise ApiError(f"No se pudo conectar con {self.base_url}: {error.reason}") from error
            # RENAP puede fallar o limitar la frecuencia de forma aleatoria: se reintenta con espera.
            if status in (502, 503, 504) and status not in expect and attempt < 7:
                self.renap_retries += 1
                wait = int(retry_after) if (retry_after or "").isdigit() else delay
                time.sleep(min(wait, 30))
                delay = min(delay * 2, 30)
                continue
            break
        payload = None
        if raw:
            try:
                payload = json.loads(raw)
            except ValueError:
                payload = None
        if status not in expect:
            detail = payload.get("detail") if isinstance(payload, dict) else raw[:200]
            raise ApiError(f"{method} {path} respondio {status}: {detail}")
        return status, payload


def multipart(fields, boundary):
    out = bytearray()
    for name, value in fields:
        out += f"--{boundary}\r\n".encode()
        if isinstance(value, tuple):
            filename, content_type, content = value
            out += (f'Content-Disposition: form-data; name="{name}"; filename="{filename}"\r\n'
                    f"Content-Type: {content_type}\r\n\r\n").encode()
            out += content + b"\r\n"
        else:
            out += f'Content-Disposition: form-data; name="{name}"\r\n\r\n{value}\r\n'.encode()
    out += f"--{boundary}--\r\n".encode()
    return bytes(out)


def read_env_file(path):
    values = {}
    if os.path.isfile(path):
        for line in open(path, encoding="utf-8"):
            line = line.strip()
            if line and not line.startswith("#") and "=" in line:
                key, value = line.split("=", 1)
                values[key.strip()] = value.strip().strip('"').strip("'")
    return values


def credential(env_file, primary, fallback):
    value = os.environ.get(primary) or env_file.get(fallback)
    if not value:
        sys.exit(f"Falta la credencial {primary} (o {fallback} en el archivo .env).")
    return value


def step(message):
    print(f"\n== {message}", flush=True)


def at(date_time):
    return date_time + TZ


def main():
    root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    parser = argparse.ArgumentParser(description="Carga de datos ficticios minimos por la API")
    parser.add_argument("--base-url", default="http://localhost:8080/api")
    parser.add_argument("--env-file", default=os.path.join(root, ".env"))
    args = parser.parse_args()

    env_file = read_env_file(args.env_file)
    admin = (credential(env_file, "ADMIN_CUI", "INITIAL_ADMIN_CUI"),
             credential(env_file, "ADMIN_PASSWORD", "INITIAL_ADMIN_PASSWORD"))
    reviewer = (credential(env_file, "REVIEWER_CUI", "INITIAL_REVIEWER_1_CUI"),
                credential(env_file, "REVIEWER_PASSWORD", "INITIAL_REVIEWER_1_PASSWORD"))
    assets = os.path.join(root, "requests", "assets")
    logo = ("logo.png", "image/png", open(os.path.join(assets, "sample-logo.png"), "rb").read())
    photo = ("foto.png", "image/png", open(os.path.join(assets, "sample-candidate-photo.png"), "rb").read())
    pdf = ("documento.pdf", "application/pdf",
           open(os.path.join(assets, "sample-legal-document.pdf"), "rb").read())
    api = Api(args.base_url)
    started = time.time()

    def login(cui, password):
        return api.call("POST", "/v1/login", body={"cui": cui, "password": password})[1]["token"]

    step("Sesiones de administrador y revisor")
    admin_token = login(*admin)
    reviewer_token = login(*reviewer)

    citizen_tokens = {}

    def citizen(cui):
        number = DATA["voters"].index(cui) + 1
        if cui not in citizen_tokens:
            status, payload = api.call("POST", "/v1/login", body={"cui": cui, "password": CITIZEN_PASSWORD},
                                       expect=(200, 401))
            if status == 401:  # sin perfil demo: se registra la cuenta por la API (valida con RENAP)
                api.call("POST", "/v1/users", body={"cui": cui, "email": f"carga.demo+{number:02d}@example.com",
                                                    "password": CITIZEN_PASSWORD}, expect=(201,))
                payload = api.call("POST", "/v1/login", body={"cui": cui, "password": CITIZEN_PASSWORD})[1]
            citizen_tokens[cui] = payload["token"]
        return citizen_tokens[cui]

    step(f"Eleccion {ELECTION_CODE} (CONFIGURACION)")
    status, election = api.call("POST", "/v1/elections", token=admin_token, expect=(201, 409), body={
        "code": ELECTION_CODE, "name": "Elecciones generales de carga 2027",
        "partyRegistrationDeadline": at("2027-01-05T23:59:00"),
        "candidacyRegistrationDeadline": at("2027-02-05T23:59:00"),
        "voterRegistrationDeadline": at("2027-03-05T23:59:00"),
        "startDate": at("2027-04-11T07:00:00"), "endDate": at("2027-04-11T17:00:00"),
        "evaluationDate": at("2026-12-20T08:00:00")})
    if status == 409:
        sys.exit("No se puede crear la eleccion: ya existe otra eleccion sin publicar o el codigo "
                 f"{ELECTION_CODE} ya fue cargado. El script necesita una base sin eleccion en curso.")
    election_id = election["id"]

    step("Centros de votacion y mesas")
    tables = 0
    departments = set()
    for municipality in DATA["municipalities"]:
        code, department = municipality["code"], municipality["department"]
        station = api.call("POST", f"/v1/elections/{ELECTION_CODE}/polling-stations", token=admin_token, body={
            "code": f"CV-{code}-01", "name": f"Escuela Oficial Urbana Mixta {code}",
            "address": f"Calle principal, municipio {code}", "departmentCode": department,
            "municipalityCode": code, "evaluationDate": at("2026-12-21T09:00:00")})[1]
        api.call("POST", f"/v1/polling-stations/{station['id']}/tables", token=admin_token, body={
            "code": "MESA-01", "capacity": 30, "evaluationDate": at("2026-12-21T09:30:00")})
        tables += 1
        departments.add(department)
    print(f"   {len(DATA['municipalities'])} centros y {tables} mesas en {len(DATA['municipalities'])} "
          f"municipios de {len(departments)} departamentos")

    step("Partidos politicos")
    reps = DATA["representatives"]
    party_specs = [("Partido Alianza Democratica", "PAD", "APROBAR"),
                   ("Movimiento Union Nacional", "MUN", "APROBAR"),
                   ("Frente Progresista Ciudadano", "FPC", "APROBAR"),
                   ("Partido Verde Comunitario", "PVC", None),
                   ("Coalicion Esperanza Rural", "CER", "OBSERVAR"),
                   ("Union Patriotica Independiente", "UPI", "RECHAZAR")]
    parties = []
    for number, (name, acronym, decision) in enumerate(party_specs):
        token = citizen(reps[number])
        party = api.call("POST", f"/v1/elections/{ELECTION_CODE}/parties", token=token, form=[
            ("name", name), ("acronym", acronym), ("phone", f"5555{2000 + number}"), ("logo", logo),
            ("documentation", pdf), ("evaluationDate", at("2027-01-02T10:00:00"))])[1]
        parties.append(party["id"])
        if decision:
            query = {"decision": decision, "evaluationDate": at("2027-01-03T09:00:00")}
            if decision != "APROBAR":
                query["reason"] = ("Falta el acta notarial de constitucion" if decision == "OBSERVAR"
                                   else "La documentacion no corresponde al partido")
            api.call("POST", f"/v1/parties/{party['id']}/review?" + urllib.parse.urlencode(query),
                     token=reviewer_token)
    print("   3 APROBADO, 1 PENDIENTE, 1 OBSERVADO, 1 RECHAZADO")

    step("Candidaturas (RENAP valida a cada candidato)")
    pool = iter(DATA["candidatePool"])
    approved = parties[:3]

    def candidacy(party_index, office, municipality=None, decision="APROBAR", reason=None):
        fields = [("candidateCui", next(pool)), ("publicOffice", office)]
        if municipality:
            fields.append(("municipalityCode", municipality))
        fields += [("photo", photo), ("legalDocument", pdf), ("evaluationDate", at("2027-01-20T10:00:00"))]
        created = api.call("POST", f"/v1/elections/{ELECTION_CODE}/parties/{approved[party_index]}/candidacies",
                           token=citizen(reps[party_index]), form=fields)[1]
        if decision:
            query = {"decision": decision, "evaluationDate": at("2027-01-25T09:00:00")}
            if reason:
                query["reason"] = reason
            api.call("POST", f"/v1/candidacies/{created['id']}/review?" + urllib.parse.urlencode(query),
                     token=reviewer_token)
        return created["id"]

    presidents = [candidacy(index, "PRESIDENCIA") for index in range(3)]
    mayors = {}
    for index, municipality in enumerate(DATA["municipalities"]):
        mayors[municipality["code"]] = candidacy(index % 3, "ALCALDIA", municipality["code"])
    first = [m["code"] for m in DATA["municipalities"][:3]]
    candidacy(1, "ALCALDIA", first[0], decision=None)
    candidacy(2, "ALCALDIA", first[1], decision="OBSERVAR", reason="La fotografia no es legible")
    candidacy(0, "ALCALDIA", first[2], decision="RECHAZAR", reason="La constancia legal esta vencida")
    print(f"   {3 + len(mayors)} APROBADO (3 presidencias, {len(mayors)} alcaldias), "
          "1 PENDIENTE, 1 OBSERVADO, 1 RECHAZADO")

    step("CONFIGURACION -> PROGRAMADA")
    api.call("PATCH", f"/v1/elections/{ELECTION_CODE}/state", token=admin_token,
             body={"evaluationDate": at("2027-02-06T08:00:00")})

    step("Empadronamiento (RENAP asigna el municipio de residencia)")
    for number, cui in enumerate(DATA["voters"], 1):
        api.call("POST", f"/v1/elections/{election_id}/register", token=citizen(cui),
                 body={"registrationDate": f"2027-02-{10 + number % 18:02d}"})
        if number % 10 == 0:
            print(f"   {number} empadronados", flush=True)

    step("PROGRAMADA -> ABIERTA y emision de 30 papeletas")
    api.call("PATCH", f"/v1/elections/{ELECTION_CODE}/state", token=admin_token,
             body={"evaluationDate": at("2027-04-11T07:00:00")})
    president_pattern = [0, 1, 0, 2, None, 1, 0, 2, 1, 0]
    for number, cui in enumerate(DATA["voters"][:30]):
        president = president_pattern[number % len(president_pattern)]
        mayor = None if number % 7 == 6 else mayors[DATA["voterMunicipality"][cui]]
        api.call("POST", f"/v1/elections/{election_id}/votes", token=citizen(cui), body={
            "evaluationDate": at(f"2027-04-11T{8 + number // 6:02d}:{(number % 6) * 10:02d}:00"),
            "selections": [
                {"publicOffice": "PRESIDENCIA", "candidacyId": None if president is None else presidents[president],
                 "blank": president is None},
                {"publicOffice": "ALCALDIA", "candidacyId": mayor, "blank": mayor is None}]})
    print("   30 papeletas aceptadas")

    step("Cierre, escrutinio y publicacion")
    api.call("PATCH", f"/v1/elections/{ELECTION_CODE}/state", token=admin_token,
             body={"evaluationDate": at("2027-04-11T17:00:00")})
    api.call("POST", f"/v1/elections/{election_id}/results/preliminary/publication", token=admin_token,
             body={"publicationDate": at("2027-04-11T18:00:00")})
    api.call("PATCH", f"/v1/elections/{ELECTION_CODE}/state", token=admin_token,
             body={"evaluationDate": at("2027-04-12T09:00:00")})

    step("Verificacion")
    national = api.call("GET", f"/v1/elections/{election_id}/participation")[1]["metrics"][0]
    results = api.call("GET", f"/v1/elections/{election_id}/results/final?scope=NACIONAL&scopeCode=NACIONAL")[1]
    office = results["offices"][0]
    print(f"   Participacion nacional: {national['registeredVoters']} empadronados, "
          f"{national['participants']} votantes ({national['participationPercentage']} %)")
    print(f"   Presidencia (DEFINITIVO): {office['totalVotes']} papeletas, {office['blankVotes']} en blanco, "
          + ", ".join(f"candidatura {c['candidacyId']}: {c['votes']}" for c in office["candidates"]))
    print(f"\nCarga completa en {int(time.time() - started)} s "
          f"(reintentos por fallos temporales de RENAP: {api.renap_retries}). "
          f"Eleccion {ELECTION_CODE} (id {election_id}) en estado PUBLICADA.")


if __name__ == "__main__":
    try:
        main()
    except ApiError as error:
        sys.exit(f"\nERROR: {error}")
