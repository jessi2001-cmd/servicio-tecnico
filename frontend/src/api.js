const API = "http://localhost:8080/api";

async function req(path, options = {}) {
  const res = await fetch(`${API}${path}`, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  if (!res.ok) throw new Error((await res.text()) || `Error ${res.status}`);
  return res.json();
}

export const api = {
  getAlertas: () => req("/asistente/alertas"),
  getClientes: (q = "") => req(q ? `/clientes?q=${encodeURIComponent(q)}` : "/clientes"),
  crearCliente: (data) => req("/clientes", { method: "POST", body: JSON.stringify(data) }),
  getAccesorios: () => req("/accesorios"),
  crearVenta: (data) => req("/ventas", { method: "POST", body: JSON.stringify(data) }),
  getOrdenes: () => req("/ordenes"),
  crearOrden: (data) => req("/ordenes", { method: "POST", body: JSON.stringify(data) }),
  actualizarOrden: (id, data) => req(`/ordenes/${id}/diagnostico`, { method: "PATCH", body: JSON.stringify(data) }),
  getPagosOrden: (ordenId) => req(`/pagos/orden/${ordenId}`),
  registrarPago: (data) => req("/pagos", { method: "POST", body: JSON.stringify(data) }),
  pdfUrl: (id) => `${API}/ordenes/${id}/pdf`,
};
