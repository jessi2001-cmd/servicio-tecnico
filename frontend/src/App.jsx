import CajaTab from "./CajaTab";
import { Wallet as WalletIcon } from "lucide-react";
import { useEffect, useState } from "react";
import { Bell, Wrench, ShoppingCart, Users, FileDown, MessageCircle, Plus, RefreshCw, ClipboardEdit } from "lucide-react";
import { api } from "./api";
import OrdenModal from "./OrdenModal";
import "./index.css";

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

export default function App() {
  const [tab, setTab] = useState("alertas");
  const [alertas, setAlertas] = useState({ admin: [], tecnico: [], recepcion: [] });
  const [ordenes, setOrdenes] = useState([]);
  const [clientes, setClientes] = useState([]);
  const [accesorios, setAccesorios] = useState([]);
  const [ordenActiva, setOrdenActiva] = useState(null);
  const [error, setError] = useState("");
  const [nuevaOrden, setNuevaOrden] = useState({
    clienteId: "",
    usuarioReceptorId: 1,
    tipoEquipo: "Notebook",
    marcaModelo: "",
    fallaReportada: "",
    urgencia: "NORMAL",
    reparadoPreviamente: false,
    presupuestoEstimado: "",
  });
  const [nuevoCliente, setNuevoCliente] = useState({ dni: "", nombreCompleto: "", telefono: "", email: "" });
  const [venta, setVenta] = useState({ clienteId: "", accesorioId: "", cantidad: 1, metodoPago: "EFECTIVO" });

  const cargarTodo = async () => {
    try {
      setError("");
      const [al, or, cl, ac] = await Promise.all([
        api.getAlertas(),
        api.getOrdenes(),
        api.getClientes(),
        api.getAccesorios(),
      ]);
      setAlertas(al);
      setOrdenes(or);
      setClientes(cl);
      setAccesorios(ac);
      if (ordenActiva) {
        const actualizada = or.find((x) => x.id === ordenActiva.id);
        if (actualizada) setOrdenActiva(actualizada);
      }
    } catch (e) {
      setError("No se pudo conectar al backend en http://localhost:8080. Verificá que Spring Boot esté corriendo.");
    }
  };

  useEffect(() => { cargarTodo(); }, []);

  const handleCrearOrden = async (e) => {
    e.preventDefault();
    try {
      await api.crearOrden({
        ...nuevaOrden,
        clienteId: Number(nuevaOrden.clienteId),
        usuarioReceptorId: 1,
        presupuestoEstimado: nuevaOrden.presupuestoEstimado ? Number(nuevaOrden.presupuestoEstimado) : null,
      });
      setNuevaOrden({ ...nuevaOrden, marcaModelo: "", fallaReportada: "", presupuestoEstimado: "" });
      await cargarTodo();
    } catch (err) { setError(err.message); }
  };

  const cambiarEstado = async (id, estado) => {
    try {
      const payload = { estado };
      if (estado === "PRESUPUESTO_RECHAZADO") {
        const motivo = window.prompt("Motivo del rechazo (opcional):", "No acepta presupuesto");
        if (motivo === null) return;
        payload.motivoRechazo = motivo;
      }
      await api.actualizarOrden(id, payload);
      await cargarTodo();
    } catch (err) { setError(err.message); }
  };

  const handleCrearCliente = async (e) => {
    e.preventDefault();
    try {
      await api.crearCliente(nuevoCliente);
      setNuevoCliente({ dni: "", nombreCompleto: "", telefono: "", email: "" });
      await cargarTodo();
    } catch (err) { setError(err.message); }
  };

  const handleRegistrarVenta = async (e) => {
    e.preventDefault();
    try {
      await api.crearVenta({
        clienteId: venta.clienteId ? Number(venta.clienteId) : null,
        usuarioId: 1,
        metodoPago: venta.metodoPago,
        items: [{ accesorioId: Number(venta.accesorioId), cantidad: Number(venta.cantidad) }],
      });
      await cargarTodo();
      alert("Venta registrada y stock descontado.");
    } catch (err) { setError(err.message); }
  };

  const whatsappLink = (o) => {
    const tel = (o.clienteTelefono || "").replace(/\D/g, "");
    const monto = o.costoFinal > 0 ? o.costoFinal : o.presupuestoEstimado || 0;
    const msg = `Hola ${o.clienteNombre}, te escribimos por tu ${o.tipoEquipo} ${o.marcaModelo} (Orden ${o.numeroOrden}). Estado: ${o.estado}. Presupuesto/Total: $${monto}.`;
    return `https://wa.me/${tel}?text=${encodeURIComponent(msg)}`;
  };

  return (
    <div className="app">
      <header className="topbar">
        <h1>Servicio Técnico</h1>
        <nav className="tabs">
          <button className={tab === "alertas" ? "active" : ""} onClick={() => setTab("alertas")}><Bell size={16} /> Alertas</button>
          <button className={tab === "ordenes" ? "active" : ""} onClick={() => setTab("ordenes")}><Wrench size={16} /> Órdenes</button>
          <button className={tab === "ventas" ? "active" : ""} onClick={() => setTab("ventas")}><ShoppingCart size={16} /> Stock / Ventas</button>
          <button className={tab === "clientes" ? "active" : ""} onClick={() => setTab("clientes")}><Users size={16} /> Clientes</button>
        <button className={tab === "caja" ? "active" : ""} onClick={() => setTab("caja")}><WalletIcon size={16} /> Caja</button>
        </nav>
        <button className="btn-sec" onClick={cargarTodo}><RefreshCw size={16} /> Actualizar</button>
      </header>

      {error && <div className="alert-error">{error}</div>}

      <main className="content">
      {tab === "caja" && <CajaTab />}
        {tab === "alertas" && (
          <div className="grid-3">
            <section className="card">
              <h2>Administrador</h2>
              {alertas.admin.length === 0 ? <p className="muted">Sin alertas pendientes.</p> :
                <ul>{alertas.admin.map((a, i) => <li key={i}>{a}</li>)}</ul>}
            </section>
            <section className="card">
              <h2>Técnico</h2>
              {alertas.tecnico.length === 0 ? <p className="muted">Sin alertas pendientes.</p> :
                <ul>{alertas.tecnico.map((a, i) => <li key={i}>{a}</li>)}</ul>}
            </section>
            <section className="card">
              <h2>Recepción</h2>
              {alertas.recepcion.length === 0 ? <p className="muted">Sin alertas pendientes.</p> :
                <ul>{alertas.recepcion.map((a, i) => <li key={i}>{a}</li>)}</ul>}
            </section>
          </div>
        )}

        {tab === "ordenes" && (
          <>
            <form className="card form-row" onSubmit={handleCrearOrden}>
              <h3><Plus size={16} /> Nueva Orden</h3>
              <select required value={nuevaOrden.clienteId} onChange={(e) => setNuevaOrden({ ...nuevaOrden, clienteId: e.target.value })}>
                <option value="">Seleccionar cliente...</option>
                {clientes.map((c) => <option key={c.id} value={c.id}>{c.nombreCompleto} ({c.dni})</option>)}
              </select>
              <input required placeholder="Tipo (Notebook, Celular, PC)" value={nuevaOrden.tipoEquipo} onChange={(e) => setNuevaOrden({ ...nuevaOrden, tipoEquipo: e.target.value })} />
              <input required placeholder="Marca / Modelo" value={nuevaOrden.marcaModelo} onChange={(e) => setNuevaOrden({ ...nuevaOrden, marcaModelo: e.target.value })} />
              <input required placeholder="Falla reportada" value={nuevaOrden.fallaReportada} onChange={(e) => setNuevaOrden({ ...nuevaOrden, fallaReportada: e.target.value })} />
              <input type="number" placeholder="Presupuesto est." value={nuevaOrden.presupuestoEstimado} onChange={(e) => setNuevaOrden({ ...nuevaOrden, presupuestoEstimado: e.target.value })} />
              <select value={nuevaOrden.urgencia} onChange={(e) => setNuevaOrden({ ...nuevaOrden, urgencia: e.target.value })}>
                <option value="NORMAL">NORMAL</option>
                <option value="URGENTE">URGENTE</option>
                <option value="CRITICA">CRITICA</option>
              </select>
              <button className="btn-pri" type="submit">Crear orden</button>
            </form>

            <div className="card table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>N° Orden</th>
                    <th>Cliente</th>
                    <th>Equipo / Falla</th>
                    <th>Urgencia</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                  </tr>
                </thead>
                <tbody>
                  {ordenes.map((o) => (
                    <tr key={o.id}>
                      <td><strong>{o.numeroOrden}</strong></td>
                      <td>{o.clienteNombre}<br /><small className="muted">{o.clienteTelefono}</small></td>
                      <td>{o.tipoEquipo} - {o.marcaModelo}<br /><small className="muted">{o.fallaReportada}</small></td>
                      <td><span className={`badge ${o.urgencia.toLowerCase()}`}>{o.urgencia}</span></td>
                      <td>
                        <select value={o.estado} onChange={(e) => cambiarEstado(o.id, e.target.value)}>
                          {ESTADOS.map((es) => <option key={es} value={es}>{es}</option>)}
                        </select>
                      </td>
                      <td className="actions">
                        <button className="btn-pri-sm" onClick={() => setOrdenActiva(o)}><ClipboardEdit size={14} /> Gestionar</button>
                        <a className="btn-sec" href={api.pdfUrl(o.id)} target="_blank" rel="noreferrer"><FileDown size={14} /> PDF</a>
                        <a className="btn-wa" href={whatsappLink(o)} target="_blank" rel="noreferrer"><MessageCircle size={14} /> WhatsApp</a>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}

        {tab === "ventas" && (
          <>
            <form className="card form-row" onSubmit={handleRegistrarVenta}>
              <h3><ShoppingCart size={16} /> Venta Rápida de Mostrador</h3>
              <select value={venta.clienteId} onChange={(e) => setVenta({ ...venta, clienteId: e.target.value })}>
                <option value="">Consumidor final</option>
                {clientes.map((c) => <option key={c.id} value={c.id}>{c.nombreCompleto}</option>)}
              </select>
              <select required value={venta.accesorioId} onChange={(e) => setVenta({ ...venta, accesorioId: e.target.value })}>
                <option value="">Elegir accesorio...</option>
                {accesorios.map((a) => <option key={a.id} value={a.id}>{a.nombre} (${a.precioVenta} - stock: {a.stockActual})</option>)}
              </select>
              <input type="number" min="1" value={venta.cantidad} onChange={(e) => setVenta({ ...venta, cantidad: e.target.value })} />
              <select value={venta.metodoPago} onChange={(e) => setVenta({ ...venta, metodoPago: e.target.value })}>
                <option value="EFECTIVO">EFECTIVO</option>
                <option value="TRANSFERENCIA">TRANSFERENCIA</option>
                <option value="DEBITO">DEBITO</option>
                <option value="CREDITO">CREDITO</option>
                <option value="QR">QR</option>
              </select>
              <button className="btn-pri" type="submit">Registrar venta</button>
            </form>

            <div className="card table-wrap">
              <table>
                <thead><tr><th>Código</th><th>Nombre</th><th>Precio Venta</th><th>Stock</th><th>Mínimo</th></tr></thead>
                <tbody>
                  {accesorios.map((a) => (
                    <tr key={a.id} className={a.stockActual <= a.stockMinimo ? "row-warn" : ""}>
                      <td>{a.codigo}</td>
                      <td>{a.nombre}</td>
                      <td>${a.precioVenta}</td>
                      <td><strong>{a.stockActual}</strong></td>
                      <td>{a.stockMinimo}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}

        {tab === "clientes" && (
          <>
            <form className="card form-row" onSubmit={handleCrearCliente}>
              <h3><Plus size={16} /> Nuevo Cliente (no eliminable)</h3>
              <input required placeholder="DNI" value={nuevoCliente.dni} onChange={(e) => setNuevoCliente({ ...nuevoCliente, dni: e.target.value })} />
              <input required placeholder="Nombre completo" value={nuevoCliente.nombreCompleto} onChange={(e) => setNuevoCliente({ ...nuevoCliente, nombreCompleto: e.target.value })} />
              <input required placeholder="Teléfono" value={nuevoCliente.telefono} onChange={(e) => setNuevoCliente({ ...nuevoCliente, telefono: e.target.value })} />
              <input placeholder="Email (opcional)" value={nuevoCliente.email} onChange={(e) => setNuevoCliente({ ...nuevoCliente, email: e.target.value })} />
              <button className="btn-pri" type="submit">Guardar cliente</button>
            </form>

            <div className="card table-wrap">
              <table>
                <thead><tr><th>DNI</th><th>Nombre</th><th>Teléfono</th><th>Email</th></tr></thead>
                <tbody>
                  {clientes.map((c) => (
                    <tr key={c.id}>
                      <td>{c.dni}</td>
                      <td><strong>{c.nombreCompleto}</strong></td>
                      <td>{c.telefono}</td>
                      <td>{c.email || "-"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}
      </main>

      {ordenActiva && (
        <OrdenModal
          orden={ordenActiva}
          onClose={() => setOrdenActiva(null)}
          onSaved={cargarTodo}
        />
      )}
    </div>
  );
}
