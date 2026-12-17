import { useEffect, useState } from "react";
import { RefreshCw, Wallet, BarChart3, CalendarDays, Trophy } from "lucide-react";

const API_BASE = "http://localhost:8080/api";

const hoyISO = () => {
  const d = new Date();
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  return `${y}-${m}-${day}`;
};

const fmtMoney = (v) =>
  Number(v || 0).toLocaleString("es-AR", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });

export default function CajaTab() {
  const anioActual = new Date().getFullYear();
  const [modo, setModo] = useState("diario"); // "diario" | "anual"
  const [fecha, setFecha] = useState(hoyISO());
  const [anio, setAnio] = useState(anioActual);

  const [resumen, setResumen] = useState(null);
  const [anual, setAnual] = useState(null);
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState("");

  const cargarDiario = async (dia = fecha) => {
    setLoading(true);
    setErr("");
    try {
      const res = await fetch(`${API_BASE}/caja/resumen?fecha=${dia}`);
      if (!res.ok) throw new Error(`Error ${res.status} al obtener el arqueo diario`);
      setResumen(await res.json());
    } catch (e) {
      setErr(e.message);
    } finally {
      setLoading(false);
    }
  };

  const cargarAnual = async (y = anio) => {
    setLoading(true);
    setErr("");
    try {
      const res = await fetch(`${API_BASE}/caja/anual?anio=${y}`);
      if (!res.ok) throw new Error(`Error ${res.status} al obtener el resumen anual`);
      setAnual(await res.json());
    } catch (e) {
      setErr(e.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (modo === "diario") cargarDiario(fecha);
    else cargarAnual(anio);
  }, [modo, fecha, anio]);

  const maxNeto = anual
    ? Math.max(...anual.meses.map((m) => Math.max(Number(m.neto || 0), 0)), 1)
    : 1;

  return (
    <div className="stack">
      <div className="card" style={{ display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: "12px" }}>
        <div style={{ display: "flex", alignItems: "center", gap: "8px" }}>
          <Wallet size={20} />
          <h2 style={{ margin: 0 }}>Arqueo / Cierre de Caja</h2>
        </div>

        <div style={{ display: "flex", alignItems: "center", gap: "8px", flexWrap: "wrap" }}>
          <button
            className={modo === "diario" ? "btn-pri" : "btn-sec"}
            onClick={() => setModo("diario")}
            style={{ display: "inline-flex", alignItems: "center", gap: "6px" }}
          >
            <CalendarDays size={15} /> Por día
          </button>
          <button
            className={modo === "anual" ? "btn-pri" : "btn-sec"}
            onClick={() => setModo("anual")}
            style={{ display: "inline-flex", alignItems: "center", gap: "6px" }}
          >
            <BarChart3 size={15} /> Por mes y año
          </button>

          {modo === "diario" ? (
            <input type="date" value={fecha} onChange={(e) => setFecha(e.target.value)} />
          ) : (
            <select value={anio} onChange={(e) => setAnio(Number(e.target.value))}>
              {[anioActual - 2, anioActual - 1, anioActual, anioActual + 1].map((y) => (
                <option key={y} value={y}>{y}</option>
              ))}
            </select>
          )}

          <button
            className="btn-sec"
            onClick={() => (modo === "diario" ? cargarDiario(fecha) : cargarAnual(anio))}
            disabled={loading}
            style={{ display: "inline-flex", alignItems: "center", gap: "6px" }}
          >
            <RefreshCw size={15} /> {loading ? "Cargando..." : "Actualizar"}
          </button>
        </div>
      </div>

      {err && <div className="alert-error">{err}</div>}

      {modo === "diario" && resumen && (
        <>
          <div className="resumen-box" style={{ gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))", display: "grid", gap: "12px" }}>
            <div className="card">
              <small className="muted">Ingresos del día</small>
              <strong style={{ fontSize: "1.3rem", display: "block" }}>${fmtMoney(resumen.totalIngresos)}</strong>
            </div>
            <div className="card">
              <small className="muted">Devoluciones</small>
              <strong className="text-warn" style={{ fontSize: "1.3rem", display: "block" }}>-${fmtMoney(resumen.totalDevoluciones)}</strong>
            </div>
            <div className="card">
              <small className="muted">Total Neto en Caja</small>
              <strong className="text-ok" style={{ fontSize: "1.3rem", display: "block" }}>${fmtMoney(resumen.totalNeto)}</strong>
            </div>
          </div>

          <div className="card">
            <h3>Desglose por método de pago</h3>
            <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(140px, 1fr))", gap: "10px" }}>
              {Object.entries(resumen.porMetodo || {}).map(([metodo, total]) => (
                <div key={metodo} className="pago-item" style={{ flexDirection: "column", alignItems: "flex-start" }}>
                  <small className="muted">{metodo}</small>
                  <strong>${fmtMoney(total)}</strong>
                </div>
              ))}
            </div>
          </div>

          <div className="card">
            <h3>Movimientos del {resumen.fecha} ({resumen.movimientos?.length || 0})</h3>
            {(!resumen.movimientos || resumen.movimientos.length === 0) ? (
              <p className="muted">Sin movimientos registrados en esta fecha.</p>
            ) : (
              <div style={{ overflowX: "auto" }}>
                <table className="tabla">
                  <thead>
                    <tr>
                      <th>Hora</th>
                      <th>Origen</th>
                      <th>Tipo</th>
                      <th>Método</th>
                      <th>Referencia</th>
                      <th style={{ textAlign: "right" }}>Monto</th>
                    </tr>
                  </thead>
                  <tbody>
                    {resumen.movimientos.map((m) => (
                      <tr key={m.id}>
                        <td>{m.fechaPago ? m.fechaPago.slice(11, 16) : "-"}</td>
                        <td>{m.origen}</td>
                        <td><strong>{m.tipoPago}</strong></td>
                        <td>{m.metodoPago}</td>
                        <td>{m.referencia || "-"}</td>
                        <td style={{ textAlign: "right", color: m.tipoPago === "DEVOLUCION" ? "#b91c1c" : "inherit", fontWeight: 600 }}>
                          {Number(m.monto) < 0 ? `-$${fmtMoney(Math.abs(m.monto))}` : `$${fmtMoney(m.monto)}`}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </>
      )}

      {modo === "anual" && anual && (
        <>
          <div className="resumen-box" style={{ gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))", display: "grid", gap: "12px" }}>
            <div className="card">
              <small className="muted">Ingresos {anual.anio}</small>
              <strong style={{ fontSize: "1.3rem", display: "block" }}>${fmtMoney(anual.totalIngresosAnio)}</strong>
            </div>
            <div className="card">
              <small className="muted">Devoluciones {anual.anio}</small>
              <strong className="text-warn" style={{ fontSize: "1.3rem", display: "block" }}>-${fmtMoney(anual.totalDevolucionesAnio)}</strong>
            </div>
            <div className="card">
              <small className="muted">Neto Anual</small>
              <strong className="text-ok" style={{ fontSize: "1.3rem", display: "block" }}>${fmtMoney(anual.totalNetoAnio)}</strong>
            </div>
            <div className="card" style={{ border: "1px solid #16a34a" }}>
              <small className="muted" style={{ display: "flex", alignItems: "center", gap: "4px" }}>
                <Trophy size={14} color="#16a34a" /> Mejor mes de {anual.anio}
              </small>
              <strong className="text-ok" style={{ fontSize: "1.2rem", display: "block" }}>
                {anual.mejorMes} (${fmtMoney(anual.mejorMesMonto)})
              </strong>
            </div>
          </div>

          <div className="card">
            <h3>Gráfico de ingresos netos por mes ({anual.anio})</h3>
            <div style={{ display: "grid", gridTemplateColumns: "repeat(12, minmax(46px, 1fr))", gap: "8px", alignItems: "end", height: "230px", paddingTop: "24px", overflowX: "auto" }}>
              {anual.meses.map((m) => {
                const neto = Math.max(Number(m.neto || 0), 0);
                const altura = neto > 0 ? Math.max((neto / maxNeto) * 160, 10) : 3;
                const esMejor = m.nombreMes === anual.mejorMes && neto > 0;
                return (
                  <div key={m.numeroMes} title={`${m.nombreMes}: $${fmtMoney(m.neto)}`} style={{ display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "flex-end", height: "100%", gap: "6px" }}>
                    <small style={{ fontSize: "0.7rem", color: esMejor ? "#15803d" : "#64748b", fontWeight: esMejor ? 700 : 400 }}>
                      {neto > 0 ? `$${Math.round(neto).toLocaleString("es-AR")}` : ""}
                    </small>
                    <div
                      style={{
                        width: "100%",
                        maxWidth: "42px",
                        height: `${altura}px`,
                        borderRadius: "6px 6px 0 0",
                        background: esMejor ? "#16a34a" : neto > 0 ? "#2563eb" : "#e2e8f0",
                        transition: "height 0.25s ease",
                      }}
                    />
                    <small style={{ fontSize: "0.75rem", fontWeight: esMejor ? 700 : 500 }}>
                      {m.nombreMes.slice(0, 3)}
                    </small>
                  </div>
                );
              })}
            </div>
          </div>

          <div className="card">
            <h3>Detalle mensual ({anual.anio})</h3>
            <div style={{ overflowX: "auto" }}>
              <table className="tabla">
                <thead>
                  <tr>
                    <th>Mes</th>
                    <th style={{ textAlign: "center" }}>Movimientos</th>
                    <th style={{ textAlign: "right" }}>Ingresos</th>
                    <th style={{ textAlign: "right" }}>Devoluciones</th>
                    <th style={{ textAlign: "right" }}>Neto</th>
                  </tr>
                </thead>
                <tbody>
                  {anual.meses.map((m) => {
                    const esMejor = m.nombreMes === anual.mejorMes && Number(m.neto) > 0;
                    return (
                      <tr key={m.numeroMes} style={esMejor ? { background: "#f0fdf4" } : undefined}>
                        <td>
                          <strong>{m.nombreMes}</strong>{" "}
                          {esMejor && <span style={{ color: "#15803d", fontSize: "0.8rem", fontWeight: 700 }}>★ Mejor mes</span>}
                        </td>
                        <td style={{ textAlign: "center" }}>{m.cantidadMovimientos}</td>
                        <td style={{ textAlign: "right" }}>${fmtMoney(m.ingresos)}</td>
                        <td style={{ textAlign: "right", color: "#b91c1c" }}>
                          {Number(m.devoluciones) > 0 ? `-$${fmtMoney(m.devoluciones)}` : "$0,00"}
                        </td>
                        <td style={{ textAlign: "right", fontWeight: 700 }}>
                          ${fmtMoney(m.neto)}
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </div>
        </>
      )}
    </div>
  );
}
