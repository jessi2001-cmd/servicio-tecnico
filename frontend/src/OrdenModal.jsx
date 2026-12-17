import { useEffect, useState } from "react";
import { X, Save, DollarSign, FileDown } from "lucide-react";
import { api } from "./api";

const ESTADOS = [
  "INGRESADO",
  "EN_DIAGNOSTICO",
  "ESPERANDO_APROBACION",
  "PRESUPUESTO_RECHAZADO",
  "EN_REPARACION",
  "LISTO_ENTREGA",
  "ENTREGADO",
  "CANCELADO",
];

const num = (v) => {
  if (v === null || v === undefined || v === "") return 0;
  const n = Number(String(v).replace(",", "."));
  return Number.isFinite(n) ? n : 0;
};

export default function OrdenModal({ orden, onClose, onSaved }) {
  const [form, setForm] = useState({
    diagnosticoTecnico: orden.diagnosticoTecnico || "",
    trabajoRealizado: orden.trabajoRealizado || "",
    estado: orden.estado || "INGRESADO",
    presupuestoEstimado: orden.presupuestoEstimado ?? "",
    presupuestoAceptado: Boolean(orden.presupuestoAceptado),
    motivoRechazo: orden.motivoRechazo || "",
    costoRevision: orden.costoRevision ?? 0,
    costoFinal: orden.costoFinal ?? 0,
  });

  const [pagos, setPagos] = useState([]);
  const [nuevoPago, setNuevoPago] = useState({
    tipoPago: "SENA",
    metodoPago: "EFECTIVO",
    monto: "",
    referenciaComprobante: "",
    observaciones: "",
  });
  const [msg, setMsg] = useState("");
  const [err, setErr] = useState("");

  const cargarPagos = async () => {
    try {
      const data = await api.getPagosOrden(orden.id);
      setPagos(Array.isArray(data) ? data : []);
    } catch (e) {
      setErr("No se pudieron cargar los pagos.");
    }
  };

  useEffect(() => {
    cargarPagos();
  }, [orden.id]);

  const totalPagado = pagos.reduce((acc, p) => {
    const m = num(p.monto);
    return p.tipoPago === "DEVOLUCION" ? acc - m : acc + m;
  }, 0);

  const totalOrden =
    num(form.costoFinal) > 0
      ? num(form.costoFinal)
      : num(form.presupuestoEstimado);
  const diferencia = totalOrden - totalPagado;
  const saldoPendiente = Math.max(diferencia, 0);
  const vueltoAFavor = diferencia < 0 ? Math.abs(diferencia) : 0;

  const guardarCambios = async (e) => {
    e.preventDefault();
    try {
      setErr("");
      await api.actualizarOrden(orden.id, {
        diagnosticoTecnico: form.diagnosticoTecnico,
        trabajoRealizado: form.trabajoRealizado,
        estado: form.estado,
        presupuestoEstimado: form.presupuestoEstimado === "" ? null : num(form.presupuestoEstimado),
        presupuestoAceptado: form.presupuestoAceptado,
        motivoRechazo: form.estado === "PRESUPUESTO_RECHAZADO" ? form.motivoRechazo : null,
        costoRevision: num(form.costoRevision),
        costoFinal: num(form.costoFinal),
      });
      setMsg("Diagnóstico y estado guardados.");
      await onSaved();
    } catch (e2) {
      setErr(e2.message);
    }
  };

  const agregarPago = async (e) => {
    e.preventDefault();
    const monto = num(nuevoPago.monto);

    if (nuevoPago.tipoPago !== "DEVOLUCION" && totalOrden > 0 && monto > saldoPendiente) {
      const confirmar = window.confirm(
        `El monto ($${monto}) supera el saldo pendiente ($${saldoPendiente}). ¿Querés registrarlo igual? (Se generará un saldo a favor de $${monto - saldoPendiente})`
      );
      if (!confirmar) return;
    }

    if (nuevoPago.tipoPago === "DEVOLUCION" && monto > totalPagado) {
      setErr(`No podés devolver $${monto} porque solo hay $${totalPagado} abonado.`);
      return;
    }

    try {
      setErr("");
      await api.registrarPago({
        ordenId: orden.id,
        usuarioId: 1,
        tipoPago: nuevoPago.tipoPago,
        metodoPago: nuevoPago.metodoPago,
        monto,
        referenciaComprobante: nuevoPago.referenciaComprobante || null,
        observaciones: nuevoPago.observaciones || null,
      });
      setNuevoPago({ ...nuevoPago, tipoPago: "SALDO", monto: "", referenciaComprobante: "", observaciones: "" });
      setMsg(`Pago (${nuevoPago.tipoPago}) registrado.`);
      await cargarPagos();
      await onSaved();
    } catch (e2) {
      setErr(e2.message);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <div>
            <h2>{orden.numeroOrden} — {orden.marcaModelo}</h2>
            <small className="muted">
              Cliente: {orden.clienteNombre} | Falla: {orden.fallaReportada}
            </small>
          </div>
          <div className="actions">
            <a className="btn-sec" href={api.pdfUrl(orden.id)} target="_blank" rel="noreferrer">
              <FileDown size={15} /> Ver PDF
            </a>
            <button className="btn-sec" onClick={onClose}><X size={16} /></button>
          </div>
        </div>

        {err && <div className="alert-error">{err}</div>}
        {msg && <div className="alert-ok">{msg}</div>}

        <div className="modal-grid">
          <form onSubmit={guardarCambios} className="stack">
            <h3>Diagnóstico y Presupuesto</h3>
            <label>Estado
              <select value={form.estado} onChange={(e) => setForm({ ...form, estado: e.target.value })}>
                {ESTADOS.map((es) => <option key={es} value={es}>{es}</option>)}
              </select>
            </label>

            <label>Diagnóstico técnico
              <textarea rows={3} value={form.diagnosticoTecnico} onChange={(e) => setForm({ ...form, diagnosticoTecnico: e.target.value })} />
            </label>

            <label>Trabajo realizado
              <textarea rows={2} value={form.trabajoRealizado} onChange={(e) => setForm({ ...form, trabajoRealizado: e.target.value })} />
            </label>

            <div className="row-2">
              <label>Presupuesto est. ($)
                <input type="number" value={form.presupuestoEstimado} onChange={(e) => setForm({ ...form, presupuestoEstimado: e.target.value })} />
              </label>
              <label>Costo final ($)
                <input type="number" value={form.costoFinal} onChange={(e) => setForm({ ...form, costoFinal: e.target.value })} />
              </label>
            </div>

            <label className="check-row">
              <input
                type="checkbox"
                checked={form.presupuestoAceptado}
                onChange={(e) => setForm({ ...form, presupuestoAceptado: e.target.checked })}
              />
              Presupuesto aceptado por el cliente
            </label>

            {form.estado === "PRESUPUESTO_RECHAZADO" && (
              <div className="row-2">
                <label>Motivo del rechazo
                  <input value={form.motivoRechazo} onChange={(e) => setForm({ ...form, motivoRechazo: e.target.value })} />
                </label>
                <label>Costo de revisión ($)
                  <input type="number" value={form.costoRevision} onChange={(e) => setForm({ ...form, costoRevision: e.target.value })} />
                </label>
              </div>
            )}

            <button className="btn-pri" type="submit" style={{ display: "inline-flex", alignItems: "center", justifyContent: "center", gap: "6px" }}>
              <Save size={15} /> Guardar diagnóstico
            </button>
          </form>

          <div className="stack">
            <h3>Pagos y Señas</h3>
            <div className="resumen-box">
              <div><small className="muted">Total</small><strong>${totalOrden}</strong></div>
              <div><small className="muted">Abonado</small><strong className="text-ok">${totalPagado}</strong></div>
              <div>
                <small className="muted">{vueltoAFavor > 0 ? "A favor / Vuelto" : "Saldo"}</small>
                <strong className={vueltoAFavor > 0 ? "text-warn" : "text-warn"}>
                  ${vueltoAFavor > 0 ? vueltoAFavor : saldoPendiente}
                </strong>
              </div>
            </div>

            {vueltoAFavor > 0 && (
              <div className="alert-error" style={{ margin: 0 }}>
                Hay un excedente de <strong>${vueltoAFavor}</strong>. Registrá una <strong>DEVOLUCION</strong> por ese monto para dejar la orden en $0.
              </div>
            )}

            <form onSubmit={agregarPago} className="stack">
              <div className="row-2">
                <select value={nuevoPago.tipoPago} onChange={(e) => setNuevoPago({ ...nuevoPago, tipoPago: e.target.value })}>
                  <option value="SENA">SEÑA</option>
                  <option value="SALDO">SALDO</option>
                  <option value="TOTAL">TOTAL</option>
                  <option value="DEVOLUCION">DEVOLUCION</option>
                </select>
                <select value={nuevoPago.metodoPago} onChange={(e) => setNuevoPago({ ...nuevoPago, metodoPago: e.target.value })}>
                  <option value="EFECTIVO">EFECTIVO</option>
                  <option value="TRANSFERENCIA">TRANSFERENCIA</option>
                  <option value="DEBITO">DEBITO</option>
                  <option value="CREDITO">CREDITO</option>
                  <option value="QR">QR</option>
                </select>
              </div>
              <input required type="number" min="1" step="0.01" placeholder="Monto ($)" value={nuevoPago.monto} onChange={(e) => setNuevoPago({ ...nuevoPago, monto: e.target.value })} />
              <input placeholder="Referencia / Comprobante (opcional)" value={nuevoPago.referenciaComprobante} onChange={(e) => setNuevoPago({ ...nuevoPago, referenciaComprobante: e.target.value })} />
              <button className="btn-wa" type="submit" style={{ justifyContent: "center" }}>
                <DollarSign size={15} /> Registrar pago
              </button>
            </form>

            <div className="pagos-lista">
              {pagos.length === 0 ? <p className="muted">Sin pagos registrados.</p> :
                pagos.map((p) => (
                  <div key={p.id} className="pago-item">
                    <span><strong>{p.tipoPago}</strong> ({p.metodoPago})</span>
                    <strong>{p.tipoPago === "DEVOLUCION" ? "-" : ""}${num(p.monto)}</strong>
                  </div>
                ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
