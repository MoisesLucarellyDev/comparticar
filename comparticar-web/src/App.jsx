import { useEffect, useState } from "react";
import { api } from "./api";

export default function App() {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem("comparticar_user");
    return saved ? JSON.parse(saved) : null;
  });
  const [tab, setTab] = useState("explorar");
  const [feedback, setFeedback] = useState(null);

  function notify(type, text) {
    setFeedback({ type, text });
    setTimeout(() => setFeedback(null), 5000);
  }

  function handleLoginSuccess(u) {
    setUser(u);
    localStorage.setItem("comparticar_user", JSON.stringify(u));
    setTab("explorar");
    notify("ok", `Bem-vindo(a), ${u.nome} (${u.perfil})!`);
  }

  function logout() {
    setUser(null);
    localStorage.removeItem("comparticar_user");
    setTab("auth");
  }

  return (
    <div>
      <header className="navbar">
        <div className="brand">CompartiCar</div>
        <div className="nav-links">
          <button className={tab === "explorar" ? "active-tab" : "secondary"} onClick={() => setTab("explorar")}>
            Explorar Veículos
          </button>
          {user?.perfil === "LOCATARIO" && (
            <button className={tab === "locatario" ? "active-tab" : "secondary"} onClick={() => setTab("locatario")}>
              Minhas Reservas
            </button>
          )}
          {user?.perfil === "PROPRIETARIO" && (
            <button className={tab === "proprietario" ? "active-tab" : "secondary"} onClick={() => setTab("proprietario")}>
              Painel Proprietário
            </button>
          )}
          {!user ? (
            <button className={tab === "auth" ? "active-tab" : ""} onClick={() => setTab("auth")}>
              Entrar / Cadastrar
            </button>
          ) : (
            <>
              <span className="badge">{user.nome} ({user.perfil})</span>
              <button className="secondary" onClick={logout}>Sair</button>
            </>
          )}
        </div>
      </header>

      <main className="container">
        {feedback && <div className={`alert ${feedback.type}`}>{feedback.text}</div>}

        {tab === "explorar" && <ExplorarTab user={user} notify={notify} onNeedAuth={() => setTab("auth")} />}
        {tab === "locatario" && user && <LocatarioTab user={user} notify={notify} />}
        {tab === "proprietario" && user && <ProprietarioTab user={user} notify={notify} />}
        {tab === "auth" && <AuthTab onSuccess={handleLoginSuccess} notify={notify} />}
      </main>
    </div>
  );
}

/* ==================== ABA 1: EXPLORAR E RESERVAR ==================== */
function ExplorarTab({ user, notify, onNeedAuth }) {
  const [anuncios, setAnuncios] = useState([]);
  const [cidade, setCidade] = useState("");
  const [inicio, setInicio] = useState("");
  const [fim, setFim] = useState("");
  const [selecionado, setSelecionado] = useState(null);
  const [dataRetirada, setDataRetirada] = useState("2026-12-10T09:00");
  const [dataDevolucao, setDataDevolucao] = useState("2026-12-12T09:00");

  async function carregar(e) {
    if (e) e.preventDefault();
    try {
      const lista = await api.buscarAnuncios({
        cidade,
        inicio: inicio ? `${inicio}:00` : "",
        fim: fim ? `${fim}:00` : "",
      });
      setAnuncios(lista);
    } catch (err) {
      notify("error", err.message);
    }
  }

  useEffect(() => {
    carregar();
  }, []);

  async function confirmarReserva(e) {
    e.preventDefault();
    if (!user) return onNeedAuth();
    try {
      const res = await api.solicitarReserva({
        anuncioId: selecionado.id,
        locatarioId: user.id,
        dataRetirada: `${dataRetirada}:00`,
        dataDevolucao: `${dataDevolucao}:00`,
      });
      notify("ok", `Reserva #${res.id} solicitada! Total: R$ ${res.valorTotal} (${res.numeroDiarias} diárias + 10% taxa).`);
      setSelecionado(null);
    } catch (err) {
      notify("error", err.message);
    }
  }

  return (
    <div>
      <form className="card" onSubmit={carregar}>
        <h3>Buscar veículos disponíveis</h3>
        <div className="row">
          <div>
            <label>Cidade</label>
            <input placeholder="Ex.: Pau dos Ferros" value={cidade} onChange={(e) => setCidade(e.target.value)} />
          </div>
          <div>
            <label>Retirada (filtro opcional)</label>
            <input type="datetime-local" value={inicio} onChange={(e) => setInicio(e.target.value)} />
          </div>
          <div>
            <label>Devolução (filtro opcional)</label>
            <input type="datetime-local" value={fim} onChange={(e) => setFim(e.target.value)} />
          </div>
        </div>
        <button type="submit">Filtrar Anúncios</button>
      </form>

      {selecionado && (
        <form className="card" onSubmit={confirmarReserva}>
          <h3>Solicitar Reserva: {selecionado.titulo}</h3>
          <p className="muted">
            Veículo: {selecionado.veiculo.marca} {selecionado.veiculo.modelo} ({selecionado.veiculo.ano}) • Diária: R$ {selecionado.valorDiaria}
          </p>
          <div className="row">
            <div>
              <label>Data e Hora de Retirada</label>
              <input type="datetime-local" required value={dataRetirada} onChange={(e) => setDataRetirada(e.target.value)} />
            </div>
            <div>
              <label>Data e Hora de Devolução</label>
              <input type="datetime-local" required value={dataDevolucao} onChange={(e) => setDataDevolucao(e.target.value)} />
            </div>
          </div>
          <div className="row">
            <button type="submit">Confirmar Solicitação (+10% taxa de serviço)</button>
            <button type="button" className="secondary" onClick={() => setSelecionado(null)}>Cancelar</button>
          </div>
        </form>
      )}

      <div className="grid">
        {anuncios.map((a) => (
          <div className="card" key={a.id}>
            <span className="badge">{a.cidade} - {a.bairro}</span>
            <h4>{a.titulo}</h4>
            <p className="muted">
              {a.veiculo.marca} {a.veiculo.modelo} {a.veiculo.ano} • {a.veiculo.cambio} • {a.veiculo.lugares} lugares
            </p>
            <p>{a.descricao}</p>
            {a.regras && <p className="muted"><strong>Regras:</strong> {a.regras}</p>}
            <p className="price">R$ {a.valorDiaria} <span className="muted">/ dia</span></p>
            <button onClick={() => (user ? setSelecionado(a) : onNeedAuth())}>
              Reservar este carro
            </button>
          </div>
        ))}
        {anuncios.length === 0 && <p className="muted">Nenhum anúncio disponível para o filtro informado.</p>}
      </div>
    </div>
  );
}

/* ==================== ABA 2: PAINEL DO LOCATÁRIO ==================== */
function LocatarioTab({ user, notify }) {
  const [reservas, setReservas] = useState([]);
  const [kmDev, setKmDev] = useState("");
  const [combDev, setCombDev] = useState("Cheio");
  const [obsDev, setObsDev] = useState("");
  const [nota, setNota] = useState(5);
  const [comentario, setComentario] = useState("");

  async function carregar() {
    try {
      setReservas(await api.listarReservasLocatario(user.id));
    } catch (err) {
      notify("error", err.message);
    }
  }

  useEffect(() => { carregar(); }, []);

  async function pagar(id) {
    try {
      await api.pagarReserva(id, "PIX");
      notify("ok", "Pagamento via PIX confirmado!");
      carregar();
    } catch (err) {
      notify("error", err.message);
    }
  }

  async function cancelar(id) {
    try {
      await api.cancelarReserva(id);
      notify("ok", "Reserva cancelada.");
      carregar();
    } catch (err) {
      notify("error", err.message);
    }
  }

  async function devolver(r) {
    try {
      await api.registrarDevolucao(r.id, {
        quilometragem: Number(kmDev || r.anuncio.veiculo.quilometragem + 50),
        nivelCombustivel: combDev,
        observacoes: obsDev || "Devolução sem avarias",
      });
      notify("ok", "Vistoria de devolução registrada e reserva concluída!");
      carregar();
    } catch (err) {
      notify("error", err.message);
    }
  }

  async function enviarAvaliacao(r) {
    try {
      await api.avaliar({
        reservaId: r.id,
        autorId: user.id,
        avaliadoId: r.anuncio.veiculo.proprietario.id,
        nota: Number(nota),
        comentario,
      });
      notify("ok", "Avaliação enviada com sucesso!");
      setComentario("");
    } catch (err) {
      notify("error", err.message);
    }
  }

  return (
    <div>
      <h3>Minhas Reservas</h3>
      {reservas.map((r) => (
        <div className="card" key={r.id}>
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <strong>Reserva #{r.id} — {r.anuncio.titulo}</strong>
            <span className={`badge ${r.status}`}>{r.status}</span>
          </div>
          <p className="muted">
            Retirada: {r.dataRetirada} | Devolução: {r.dataDevolucao} | Diárias: {r.numeroDiarias} | Total: <strong>R$ {r.valorTotal}</strong>
          </p>

          <div className="row">
            {(r.status === "PENDENTE" || r.status === "APROVADA") && (
              <>
                <button className="success" onClick={() => pagar(r.id)}>Pagar (PIX Simulado)</button>
                <button className="danger" onClick={() => cancelar(r.id)}>Cancelar Reserva</button>
              </>
            )}
          </div>

          {r.status === "EM_ANDAMENTO" && (
            <div style={{ marginTop: 12, borderTop: "1px solid #e2e8f0", paddingTop: 12 }}>
              <h4>Registrar Vistoria de Devolução</h4>
              <div className="row">
                <input type="number" placeholder={`KM atual (mín. ${r.anuncio.veiculo.quilometragem})`} value={kmDev} onChange={(e) => setKmDev(e.target.value)} />
                <input placeholder="Nível combustível" value={combDev} onChange={(e) => setCombDev(e.target.value)} />
                <input placeholder="Observações" value={obsDev} onChange={(e) => setObsDev(e.target.value)} />
              </div>
              <button onClick={() => devolver(r)}>Concluir Devolução</button>
            </div>
          )}

          {r.status === "CONCLUIDA" && (
            <div style={{ marginTop: 12, borderTop: "1px solid #e2e8f0", paddingTop: 12 }}>
              <h4>Avaliar Proprietário ({r.anuncio.veiculo.proprietario.nome})</h4>
              <div className="row">
                <select value={nota} onChange={(e) => setNota(e.target.value)}>
                  <option value={5}>5 - Excelente</option>
                  <option value={4}>4 - Muito bom</option>
                  <option value={3}>3 - Regular</option>
                  <option value={2}>2 - Ruim</option>
                  <option value={1}>1 - Péssimo</option>
                </select>
                <input placeholder="Comentário sobre o veículo/atendimento" value={comentario} onChange={(e) => setComentario(e.target.value)} />
              </div>
              <button onClick={() => enviarAvaliacao(r)}>Enviar Avaliação</button>
            </div>
          )}
        </div>
      ))}
      {reservas.length === 0 && <p className="muted">Você ainda não solicitou nenhuma reserva.</p>}
    </div>
  );
}

/* ==================== ABA 3: PAINEL DO PROPRIETÁRIO ==================== */
function ProprietarioTab({ user, notify }) {
  const [veiculos, setVeiculos] = useState([]);
  const [reservas, setReservas] = useState([]);

  const [placa, setPlaca] = useState("");
  const [marca, setMarca] = useState("");
  const [modelo, setModelo] = useState("");
  const [ano, setAno] = useState(2023);
  const [cor, setCor] = useState("Branco");
  const [cambio, setCambio] = useState("MANUAL");
  const [combustivel, setCombustivel] = useState("Flex");
  const [lugares, setLugares] = useState(5);
  const [quilometragem, setQuilometragem] = useState(20000);

  const [veiculoId, setVeiculoId] = useState("");
  const [titulo, setTitulo] = useState("");
  const [descricao, setDescricao] = useState("");
  const [valorDiaria, setValorDiaria] = useState("130.00");
  const [cidade, setCidade] = useState("Pau dos Ferros");
  const [bairro, setBairro] = useState("Centro");
  const [regras, setRegras] = useState("Não fumar");

  async function carregar() {
    try {
      const vs = await api.listarVeiculos(user.id);
      setVeiculos(vs);
      if (vs.length > 0 && !veiculoId) setVeiculoId(String(vs[0].id));
      setReservas(await api.listarReservasProprietario(user.id));
    } catch (err) {
      notify("error", err.message);
    }
  }

  useEffect(() => { carregar(); }, []);

  async function criarVeiculo(e) {
    e.preventDefault();
    try {
      await api.cadastrarVeiculo({
        proprietarioId: user.id,
        placa, marca, modelo,
        ano: Number(ano),
        cor, cambio, combustivel,
        lugares: Number(lugares),
        quilometragem: Number(quilometragem),
      });
      notify("ok", "Veículo cadastrado!");
      setPlaca(""); setMarca(""); setModelo("");
      carregar();
    } catch (err) {
      notify("error", err.message);
    }
  }

  async function publicarAnuncio(e) {
    e.preventDefault();
    try {
      await api.criarAnuncio({
        veiculoId: Number(veiculoId),
        titulo, descricao,
        valorDiaria: Number(valorDiaria),
        cidade, bairro, regras,
        fotos: ["foto1.jpg"],
      });
      notify("ok", "Anúncio publicado!");
      setTitulo(""); setDescricao("");
    } catch (err) {
      notify("error", err.message);
    }
  }

  async function acaoReserva(id, tipo, r) {
    try {
      if (tipo === "aprovar") await api.aprovarReserva(id);
      if (tipo === "recusar") await api.recusarReserva(id);
      if (tipo === "retirada") {
        await api.registrarRetirada(id, {
          quilometragem: r.anuncio.veiculo.quilometragem,
          nivelCombustivel: "Cheio",
          observacoes: "Vistoria de retirada OK",
        });
      }
      notify("ok", "Status da reserva atualizado!");
      carregar();
    } catch (err) {
      notify("error", err.message);
    }
  }

  return (
    <div>
      <div className="row">
        <form className="card" onSubmit={criarVeiculo}>
          <h3>1. Cadastrar Veículo</h3>
          <input required placeholder="Placa (ex: ABC1D23)" value={placa} onChange={(e) => setPlaca(e.target.value)} />
          <input required placeholder="Marca (ex: Fiat)" value={marca} onChange={(e) => setMarca(e.target.value)} />
          <input required placeholder="Modelo (ex: Argo)" value={modelo} onChange={(e) => setModelo(e.target.value)} />
          <div className="row">
            <input type="number" placeholder="Ano" value={ano} onChange={(e) => setAno(e.target.value)} />
            <input placeholder="Cor" value={cor} onChange={(e) => setCor(e.target.value)} />
          </div>
          <div className="row">
            <select value={cambio} onChange={(e) => setCambio(e.target.value)}>
              <option value="MANUAL">MANUAL</option>
              <option value="AUTOMATICO">AUTOMATICO</option>
            </select>
            <input placeholder="Combustível" value={combustivel} onChange={(e) => setCombustivel(e.target.value)} />
          </div>
          <div className="row">
            <input type="number" placeholder="Lugares" value={lugares} onChange={(e) => setLugares(e.target.value)} />
            <input type="number" placeholder="Quilometragem" value={quilometragem} onChange={(e) => setQuilometragem(e.target.value)} />
          </div>
          <button type="submit">Salvar Veículo</button>
        </form>

        <form className="card" onSubmit={publicarAnuncio}>
          <h3>2. Publicar Anúncio</h3>
          <label>Veículo</label>
          <select required value={veiculoId} onChange={(e) => setVeiculoId(e.target.value)}>
            <option value="">Selecione um veículo</option>
            {veiculos.map((v) => (
              <option key={v.id} value={v.id}>{v.marca} {v.modelo} ({v.placa})</option>
            ))}
          </select>
          <input required placeholder="Título do anúncio" value={titulo} onChange={(e) => setTitulo(e.target.value)} />
          <textarea required placeholder="Descrição" value={descricao} onChange={(e) => setDescricao(e.target.value)} />
          <div className="row">
            <input required type="number" step="0.01" placeholder="Valor da diária (R$)" value={valorDiaria} onChange={(e) => setValorDiaria(e.target.value)} />
            <input required placeholder="Cidade" value={cidade} onChange={(e) => setCidade(e.target.value)} />
          </div>
          <input required placeholder="Bairro" value={bairro} onChange={(e) => setBairro(e.target.value)} />
          <input placeholder="Regras" value={regras} onChange={(e) => setRegras(e.target.value)} />
          <button type="submit">Publicar Anúncio</button>
        </form>
      </div>

      <h3>3. Solicitações de Reserva Recebidas</h3>
      {reservas.map((r) => (
        <div className="card" key={r.id}>
          <div style={{ display: "flex", justifyContent: "space-between" }}>
            <strong>Reserva #{r.id} — {r.anuncio.titulo} (Locatário: {r.locatario.nome})</strong>
            <span className={`badge ${r.status}`}>{r.status}</span>
          </div>
          <p className="muted">
            Período: {r.dataRetirada} até {r.dataDevolucao} • Total: R$ {r.valorTotal}
          </p>
          <div className="row">
            {r.status === "PENDENTE" && (
              <>
                <button className="success" onClick={() => acaoReserva(r.id, "aprovar", r)}>Aprovar</button>
                <button className="danger" onClick={() => acaoReserva(r.id, "recusar", r)}>Recusar</button>
              </>
            )}
            {r.status === "APROVADA" && (
              <button onClick={() => acaoReserva(r.id, "retirada", r)}>Registrar Vistoria de Retirada (Iniciar Locação)</button>
            )}
          </div>
        </div>
      ))}
      {reservas.length === 0 && <p className="muted">Nenhuma reserva recebida ainda.</p>}
    </div>
  );
}

/* ==================== ABA 4: LOGIN E CADASTRO ==================== */
function AuthTab({ onSuccess, notify }) {
  const [loginEmail, setLoginEmail] = useState("carlos@comparticar.com");
  const [loginSenha, setLoginSenha] = useState("senhaSegura123");

  const [nome, setNome] = useState("");
  const [cpf, setCpf] = useState("");
  const [dataNascimento, setDataNascimento] = useState("1995-01-01");
  const [email, setEmail] = useState("");
  const [telefone, setTelefone] = useState("");
  const [senha, setSenha] = useState("");
  const [perfil, setPerfil] = useState("LOCATARIO");
  const [cnhNumero, setCnhNumero] = useState("");
  const [cnhValidade, setCnhValidade] = useState("2030-12-31");
  const [dadosRecebimento, setDadosRecebimento] = useState("");

  async function handleLogin(e) {
    e.preventDefault();
    try {
      const u = await api.login({ email: loginEmail, senha: loginSenha });
      onSuccess(u);
    } catch (err) {
      notify("error", err.message);
    }
  }

  async function handleCadastro(e) {
    e.preventDefault();
    try {
      const u = await api.cadastrarUsuario({
        nome, cpf, dataNascimento, email, telefone, senha, perfil,
        cnhNumero: perfil === "LOCATARIO" ? cnhNumero : null,
        cnhValidade: perfil === "LOCATARIO" ? cnhValidade : null,
        dadosRecebimento: perfil === "PROPRIETARIO" ? dadosRecebimento : null,
      });
      onSuccess(u);
    } catch (err) {
      notify("error", err.message);
    }
  }

  return (
    <div className="row">
      <form className="card" onSubmit={handleLogin}>
        <h3>Entrar</h3>
        <label>E-mail</label>
        <input type="email" required value={loginEmail} onChange={(e) => setLoginEmail(e.target.value)} />
        <label>Senha</label>
        <input type="password" required value={loginSenha} onChange={(e) => setLoginSenha(e.target.value)} />
        <button type="submit">Entrar</button>
        <p className="muted" style={{ marginTop: 12 }}>
          Dica: você pode entrar com <code>carlos@comparticar.com</code> (Proprietário) ou <code>ana@comparticar.com</code> (Locatária) criados no teste!
        </p>
      </form>

      <form className="card" onSubmit={handleCadastro}>
        <h3>Criar Conta</h3>
        <label>Perfil</label>
        <select value={perfil} onChange={(e) => setPerfil(e.target.value)}>
          <option value="LOCATARIO">LOCATARIO (Quero alugar carros)</option>
          <option value="PROPRIETARIO">PROPRIETARIO (Quero anunciar meu carro)</option>
        </select>
        <input required placeholder="Nome completo" value={nome} onChange={(e) => setNome(e.target.value)} />
        <div className="row">
          <input required placeholder="CPF (somente números)" value={cpf} onChange={(e) => setCpf(e.target.value)} />
          <input required type="date" value={dataNascimento} onChange={(e) => setDataNascimento(e.target.value)} />
        </div>
        <div className="row">
          <input required type="email" placeholder="E-mail" value={email} onChange={(e) => setEmail(e.target.value)} />
          <input required placeholder="Telefone" value={telefone} onChange={(e) => setTelefone(e.target.value)} />
        </div>
        <input required type="password" placeholder="Senha (mínimo 8 caracteres)" value={senha} onChange={(e) => setSenha(e.target.value)} />

        {perfil === "LOCATARIO" ? (
          <div className="row">
            <input required placeholder="Número da CNH" value={cnhNumero} onChange={(e) => setCnhNumero(e.target.value)} />
            <input required type="date" value={cnhValidade} onChange={(e) => setCnhValidade(e.target.value)} />
          </div>
        ) : (
          <input placeholder="Dados de recebimento (ex: Chave Pix)" value={dadosRecebimento} onChange={(e) => setDadosRecebimento(e.target.value)} />
        )}

        <button type="submit">Cadastrar</button>
      </form>
    </div>
  );
}
