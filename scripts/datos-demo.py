# -*- coding: utf-8 -*-
"""
Carga datos de demostracion en una instancia del sistema de citas medicas
usando la propia API REST (los mismos endpoints que usa el portal).

Registra pacientes ficticios por /api/auth/registro, reserva citas por
/api/citas respetando los horarios y la disponibilidad de cada medico y
confirma o cancela una parte de ellas. Como la API no permite reservar en
el pasado, las citas historicas se reservan a futuro y luego se trasladan
hacia atras con un archivo SQL que genera este mismo script (una sola
sentencia UPDATE por cita), que puede ejecutarse con el comando --psql.

Uso tipico contra el sistema en Docker:

  python scripts/datos-demo.py --seco                  # solo muestra el plan
  python scripts/datos-demo.py                          # carga por la API y
                                                        # escribe datos-demo-historial.sql
  python scripts/datos-demo.py --psql "docker compose exec -T db psql -U citas -d citas_medicas"

Contra la nube basta cambiar --url por la direccion publica del portal.
Es idempotente en lo esencial: un paciente ya registrado se reutiliza y
una cita que choca con otra se descarta y se intenta en otro turno.
Todos los datos son ficticios (DNI 7xxxxxxx, correos @ejemplo.com).
"""
import argparse
import json
import os
import random
import subprocess
import sys
import urllib.error
import urllib.request
from datetime import date, datetime, timedelta

NOMBRES_F = ["María", "Rosa", "Carmen", "Lucía", "Ana", "Patricia", "Gloria", "Elena", "Sofía", "Teresa",
             "Julia", "Mónica", "Claudia", "Verónica", "Liliana", "Karina", "Pilar", "Beatriz"]
NOMBRES_M = ["José", "Luis", "Carlos", "Jorge", "Miguel", "Pedro", "Víctor", "Raúl", "Juan", "Manuel",
             "Ricardo", "Héctor", "Óscar", "Walter", "César", "Daniel", "Eduardo", "Alberto"]
APELLIDOS = ["Quispe", "Flores", "Sánchez", "Rodríguez", "García", "Huamán", "Mamani", "Chávez", "Vásquez",
             "Ramos", "Torres", "Díaz", "Castillo", "Vargas", "Rojas", "Gutiérrez", "Cruz", "Espinoza",
             "Medina", "Paredes", "Salazar", "Mendoza", "Reyes", "Cárdenas", "Aguilar", "Delgado", "Ortiz",
             "Campos", "Silva", "Herrera", "Zapata", "Navarro", "Ponce", "Bravo", "Lozano", "Acosta"]
MOTIVOS = {
    "Medicina general": ["Control general", "Malestar y fiebre", "Dolor de cabeza frecuente", "Chequeo anual"],
    "Pediatría": ["Control de crecimiento", "Tos y fiebre", "Vacunas", "Dolor abdominal"],
    "Ginecología": ["Control anual", "Control de embarazo", "Consulta por irregularidad", "Papanicolaou"],
    "Odontología": ["Limpieza dental", "Dolor de muela", "Caries", "Control de ortodoncia"],
    "Cardiología": ["Control de presión arterial", "Palpitaciones", "Resultados de electrocardiograma"],
    "Dermatología": ["Alergia en la piel", "Lunar que cambió", "Acné", "Control de dermatitis"],
    "Traumatología": ["Dolor de rodilla", "Esguince de tobillo", "Dolor lumbar", "Control post fractura"],
    "Oftalmología": ["Medida de la vista", "Ojo rojo", "Control de lentes", "Visión borrosa"],
    "Otorrinolaringología": ["Dolor de oído", "Sinusitis", "Dolor de garganta", "Zumbido en el oído"],
    "Gastroenterología": ["Gastritis", "Dolor abdominal", "Reflujo", "Control de colon"],
}
MOTIVOS_GENERAL = ["Consulta", "Control", "Segunda opinión", "Resultados de exámenes"]
CLAVE_DEMO = "demo123"


class Api:
    def __init__(self, base, seco):
        self.base = base.rstrip("/")
        self.seco = seco
        self.token = None

    def pedir(self, metodo, ruta, cuerpo=None, token=None, escribe=True):
        if self.seco and escribe:
            return {"id": -1, "token": "", "pacienteId": -1}
        datos = None if cuerpo is None else json.dumps(cuerpo, ensure_ascii=False).encode("utf-8")
        req = urllib.request.Request(self.base + ruta, data=datos, method=metodo)
        req.add_header("Content-Type", "application/json; charset=utf-8")
        req.add_header("Accept", "application/json")
        tok = token or self.token
        if tok:
            req.add_header("Authorization", "Bearer " + tok)
        try:
            with urllib.request.urlopen(req, timeout=60) as r:
                texto = r.read().decode("utf-8")
                return json.loads(texto) if texto else None
        except urllib.error.HTTPError as e:
            cuerpo_err = e.read().decode("utf-8", "replace")
            raise RuntimeError(f"{metodo} {ruta} -> {e.code}: {cuerpo_err[:200]}") from None

    def login(self, usuario, clave):
        r = self.pedir("POST", "/api/auth/login", {"usuario": usuario, "clave": clave}, escribe=False)
        self.token = r["token"]
        return r


def generar_pacientes(n, azar):
    vistos = set()
    lista = []
    base_dni = 70000000 + azar.randint(100000, 800000)
    while len(lista) < n:
        mujer = azar.random() < 0.55
        nombres = azar.choice(NOMBRES_F if mujer else NOMBRES_M)
        if azar.random() < 0.35:
            nombres += " " + azar.choice(NOMBRES_F if mujer else NOMBRES_M)
        apellidos = azar.choice(APELLIDOS) + " " + azar.choice(APELLIDOS)
        clave_nombre = (nombres.split()[0] + "." + apellidos.split()[0]).lower()
        clave_nombre = clave_nombre.translate(str.maketrans("áéíóúñ", "aeioun"))
        if clave_nombre in vistos:
            continue
        vistos.add(clave_nombre)
        dni = str(base_dni + len(lista) * 37)
        lista.append({"dni": dni, "nombres": nombres, "apellidos": apellidos,
                      "telefono": "9" + str(azar.randint(10000000, 99999999)),
                      "correo": clave_nombre + "@ejemplo.com", "clave": CLAVE_DEMO})
    return lista


def registrar_pacientes(api, pacientes, log):
    ids = []
    for p in pacientes:
        try:
            r = api.pedir("POST", "/api/auth/registro", p)
            ids.append(r["pacienteId"])
            log(f"  paciente {p['dni']} {p['nombres']} {p['apellidos']} -> id {r['pacienteId']}")
        except RuntimeError as e:
            if "409" in str(e) or "ya" in str(e).lower():
                r = api.pedir("GET", "/api/pacientes/" + p["dni"], escribe=False)
                ids.append(r["id"])
                log(f"  paciente {p['dni']} ya existia -> id {r['id']}")
            else:
                raise
    return ids


def reservar_citas(api, pacientes_ids, medicos, n, dias, azar, log):
    """Reserva n citas en los proximos `dias` dias usando la disponibilidad real."""
    hoy = date.today()
    citas = []
    ocupados = set()
    intentos = 0
    while len(citas) < n and intentos < n * 6:
        intentos += 1
        m = azar.choice(medicos)
        fecha = hoy + timedelta(days=azar.randint(1, dias))
        libres = api.pedir("GET", f"/api/citas/disponibilidad?medicoId={m['id']}&fecha={fecha.isoformat()}",
                           escribe=False)
        libres = [datetime.fromisoformat(h) for h in libres]
        libres = [h for h in libres if (m["id"], h) not in ocupados]
        if not libres:
            continue
        h = azar.choice(libres)
        esp = m["especialidad"]["nombre"]
        motivo = azar.choice(MOTIVOS.get(esp, MOTIVOS_GENERAL))
        pid = azar.choice(pacientes_ids)
        try:
            r = api.pedir("POST", "/api/citas", {"pacienteId": pid, "medicoId": m["id"],
                                                 "fechaHora": h.strftime("%Y-%m-%dT%H:%M:%S"), "motivo": motivo})
        except RuntimeError as e:
            log(f"  (descartada) {e}")
            continue
        ocupados.add((m["id"], h))
        citas.append({"id": r["id"], "medicoId": m["id"], "pacienteId": pid, "fechaHora": h,
                      "medico": m["nombres"] + " " + m["apellidos"], "especialidad": esp, "motivo": motivo})
        log(f"  cita {r['id']:>4}  {h:%d/%m %H:%M}  {esp:<22} {m['apellidos']:<18} paciente {pid}")
    return citas


def repartir(citas, azar, frac_historicas):
    """Decide que citas se quedan a futuro y cuales se trasladan al pasado, y con que estado."""
    azar.shuffle(citas)
    corte = int(len(citas) * frac_historicas)
    historicas, futuras = citas[:corte], citas[corte:]
    for c in historicas:
        c["semanas_atras"] = azar.randint(1, 6)
        c["estado"] = "CANCELADA" if azar.random() < 0.12 else "ATENDIDA"
    for c in futuras:
        c["semanas_atras"] = 0
        r = azar.random()
        c["estado"] = "CONFIRMADA" if r < 0.3 else ("CANCELADA" if r < 0.36 else "RESERVADA")
    return historicas, futuras


def resolver_choques(historicas, futuras):
    """Garantiza que no haya dos citas del mismo medico a la misma hora tras el traslado."""
    ocupado = {(c["medicoId"], c["fechaHora"]) for c in futuras}
    for c in historicas:
        for _ in range(8):
            destino = c["fechaHora"] - timedelta(weeks=c["semanas_atras"])
            if (c["medicoId"], destino) not in ocupado:
                break
            c["semanas_atras"] = c["semanas_atras"] % 6 + 1
        c["fechaDestino"] = c["fechaHora"] - timedelta(weeks=c["semanas_atras"])
        ocupado.add((c["medicoId"], c["fechaDestino"]))


def aplicar_estados_futuros(api, futuras, log):
    for c in futuras:
        if c["estado"] == "CONFIRMADA":
            api.pedir("PUT", f"/api/citas/{c['id']}/estado?valor=CONFIRMADA")
        elif c["estado"] == "CANCELADA":
            api.pedir("DELETE", f"/api/citas/{c['id']}")
        log(f"  cita {c['id']:>4} queda {c['estado']}")


def escribir_sql(ruta, historicas, pacientes_ids, azar):
    lineas = ["-- Generado por scripts/datos-demo.py el " + datetime.now().strftime("%d/%m/%Y %H:%M"),
              "-- Traslada al pasado las citas historicas de demostracion y fija su estado.",
              "BEGIN;"]
    for c in historicas:
        lineas.append(f"UPDATE cita SET fecha_hora = TIMESTAMP '{c['fechaDestino']:%Y-%m-%d %H:%M:%S}', "
                      f"estado = '{c['estado']}' WHERE id = {c['id']};")
    primera = {}
    for c in historicas:
        primera[c["pacienteId"]] = min(primera.get(c["pacienteId"], c["fechaDestino"]), c["fechaDestino"])
    for pid in pacientes_ids:
        if pid in primera and azar.random() < 0.8:
            reg = primera[pid] - timedelta(days=azar.randint(0, 20), hours=azar.randint(1, 9))
            lineas.append(f"UPDATE paciente SET registrado_en = TIMESTAMP '{reg:%Y-%m-%d %H:%M:%S}' WHERE id = {pid};")
    lineas.append("COMMIT;")
    with open(ruta, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(lineas) + "\n")
    return len(lineas) - 4


def main():
    ap = argparse.ArgumentParser(description="Carga datos de demostracion por la API del sistema de citas.")
    ap.add_argument("--url", default="http://localhost:8081", help="direccion del portal o de la API")
    ap.add_argument("--admin", default="admin")
    ap.add_argument("--clave", default=os.environ.get("ADMIN_PASSWORD", "admin123"))
    ap.add_argument("--pacientes", type=int, default=30)
    ap.add_argument("--citas", type=int, default=120)
    ap.add_argument("--dias", type=int, default=14, help="ventana a futuro para reservar")
    ap.add_argument("--historicas", type=float, default=0.75, help="fraccion que se traslada al pasado")
    ap.add_argument("--semilla", type=int, default=2026)
    ap.add_argument("--sql", default="datos-demo-historial.sql", help="archivo SQL de traslado al pasado")
    ap.add_argument("--psql", default=None, help="comando al que enviar el SQL por entrada estandar")
    ap.add_argument("--seco", action="store_true", help="no graba nada, solo muestra lo que haria")
    ap.add_argument("--silencio", action="store_true")
    a = ap.parse_args()

    def log(t):
        if not a.silencio:
            print(t)

    azar = random.Random(a.semilla)
    api = Api(a.url, a.seco)
    sesion = api.login(a.admin, a.clave)
    print(f"Sesion: {sesion['nombre']} ({sesion['rol']}) en {a.url}" + ("  [MODO SECO]" if a.seco else ""))
    medicos = api.pedir("GET", "/api/medicos", escribe=False)
    print(f"Medicos disponibles: {len(medicos)}")

    pacientes = generar_pacientes(a.pacientes, azar)
    print(f"\n1. Registro de {len(pacientes)} pacientes (clave de todos: {CLAVE_DEMO})")
    ids = registrar_pacientes(api, pacientes, log) if not a.seco else list(range(-1, -len(pacientes) - 1, -1))
    if a.seco:
        for p in pacientes:
            log(f"  paciente {p['dni']} {p['nombres']} {p['apellidos']}")

    print(f"\n2. Reserva de {a.citas} citas en los proximos {a.dias} dias")
    citas = reservar_citas(api, ids, medicos, a.citas, a.dias, azar, log)
    print(f"   reservadas: {len(citas)}")

    historicas, futuras = repartir(citas, azar, a.historicas)
    resolver_choques(historicas, futuras)
    print(f"\n3. Estados de las {len(futuras)} citas que quedan a futuro")
    if not a.seco:
        aplicar_estados_futuros(api, futuras, log)

    print(f"\n4. Traslado al pasado de {len(historicas)} citas (1 a 6 semanas atras)")
    n = escribir_sql(a.sql, historicas, ids, azar)
    print(f"   {n} sentencias UPDATE escritas en {a.sql}")
    if a.psql and not a.seco:
        with open(a.sql, "rb") as f:
            res = subprocess.run(a.psql, shell=True, stdin=f, capture_output=True)
        print("   psql:", res.stdout.decode("utf-8", "replace").strip()[-300:],
              res.stderr.decode("utf-8", "replace").strip()[-300:])
        if res.returncode != 0:
            sys.exit("El traslado al pasado fallo; revise el comando --psql.")

    estados = {}
    for c in citas:
        estados[c["estado"]] = estados.get(c["estado"], 0) + 1
    print("\nResumen:", ", ".join(f"{k} {v}" for k, v in sorted(estados.items())))
    print(f"Periodo cubierto: {min([c.get('fechaDestino', c['fechaHora']) for c in citas]):%d/%m/%Y} a "
          f"{max([c['fechaHora'] for c in citas]):%d/%m/%Y}")


if __name__ == "__main__":
    main()
