const API_URL = "http://localhost:8080/api";

async function request(path, options = {}) {
  const res = await fetch(`${API_URL}${path}`, {
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    ...options,
  });

  const text = await res.text();
  const data = text ? JSON.parse(text) : null;

  if (!res.ok) {
    throw new Error(data?.erro || `Erro HTTP ${res.status}`);
  }
  return data;
}

export const api = {
  // Usuários
  cadastrarUsuario: (body) => request("/usuarios/cadastro", { method: "POST", body: JSON.stringify(body) }),
  login: (body) => request("/usuarios/login", { method: "POST", body: JSON.stringify(body) }),
  listarUsuarios: () => request("/usuarios"),

  // Veículos
  cadastrarVeiculo: (body) => request("/veiculos", { method: "POST", body: JSON.stringify(body) }),
  listarVeiculos: (proprietarioId) =>
    request(proprietarioId ? `/veiculos?proprietarioId=${proprietarioId}` : "/veiculos"),

  // Anúncios
  criarAnuncio: (body) => request("/anuncios", { method: "POST", body: JSON.stringify(body) }),
  buscarAnuncios: ({ cidade, inicio, fim } = {}) => {
    const params = new URLSearchParams();
    if (cidade) params.append("cidade", cidade);
    if (inicio) params.append("inicio", inicio);
    if (fim) params.append("fim", fim);
    const qs = params.toString();
    return request(qs ? `/anuncios?${qs}` : "/anuncios");
  },

  // Reservas, Pagamentos e Vistorias
  solicitarReserva: (body) => request("/reservas", { method: "POST", body: JSON.stringify(body) }),
  aprovarReserva: (id) => request(`/reservas/${id}/aprovar`, { method: "PATCH" }),
  recusarReserva: (id) => request(`/reservas/${id}/recusar`, { method: "PATCH" }),
  cancelarReserva: (id) => request(`/reservas/${id}/cancelar`, { method: "PATCH" }),
  pagarReserva: (id, forma) =>
    request(`/reservas/${id}/pagamentos`, { method: "POST", body: JSON.stringify({ forma }) }),
  registrarRetirada: (id, body) =>
    request(`/reservas/${id}/retirada`, { method: "POST", body: JSON.stringify(body) }),
  registrarDevolucao: (id, body) =>
    request(`/reservas/${id}/devolucao`, { method: "POST", body: JSON.stringify(body) }),
  listarReservasLocatario: (id) => request(`/reservas/locatario/${id}`),
  listarReservasProprietario: (id) => request(`/reservas/proprietario/${id}`),

  // Avaliações e Denúncias
  avaliar: (body) => request("/avaliacoes", { method: "POST", body: JSON.stringify(body) }),
  listarAvaliacoesUsuario: (id) => request(`/avaliacoes/usuario/${id}`),
  denunciar: (body) => request("/denuncias", { method: "POST", body: JSON.stringify(body) }),
};
