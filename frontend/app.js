const form = document.getElementById("formVeiculo");
const formError = document.getElementById("formError");
const lista = document.getElementById("lista");
const listaMsg = document.getElementById("listaMsg");
const formTitle = document.getElementById("formTitle");
const btnCancelar = document.getElementById("btnCancelar");
const btnSalvar = document.getElementById("btnSalvar");

const PLACA_REGEX = /^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$/;

function apiBase() {
  return document.getElementById("apiBase").value.replace(/\/$/, "");
}

function money(value) {
  return Number(value).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
}

function limparFormulario() {
  form.reset();
  document.getElementById("veiculoId").value = "";
  document.getElementById("status").value = "DISPONIVEL";
  formTitle.textContent = "Cadastrar veículo";
  btnSalvar.textContent = "Salvar veículo";
  btnCancelar.classList.add("hidden");
  formError.textContent = "";
}

function preencherFormulario(veiculo) {
  document.getElementById("veiculoId").value = veiculo.id;
  document.getElementById("marca").value = veiculo.marca;
  document.getElementById("modelo").value = veiculo.modelo;
  document.getElementById("ano").value = veiculo.ano;
  document.getElementById("preco").value = veiculo.preco;
  document.getElementById("placa").value = veiculo.placa;
  document.getElementById("cor").value = veiculo.cor;
  document.getElementById("quilometragem").value = veiculo.quilometragem;
  document.getElementById("status").value = veiculo.status;
  formTitle.textContent = `Editando #${veiculo.id}`;
  btnSalvar.textContent = "Atualizar veículo";
  btnCancelar.classList.remove("hidden");
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function validarFront(payload) {
  const erros = [];
  if (!payload.marca?.trim()) erros.push("Marca é obrigatória");
  if (!payload.modelo?.trim()) erros.push("Modelo é obrigatório");
  if (!payload.ano || payload.ano < 1980 || payload.ano > 2030) erros.push("Ano inválido");
  if (!payload.preco || Number(payload.preco) <= 0) erros.push("Preço deve ser maior que zero");
  if (!PLACA_REGEX.test(payload.placa)) erros.push("Placa inválida. Use o padrão Mercosul: ABC1D23");
  if (!payload.cor?.trim()) erros.push("Cor é obrigatória");
  if (payload.quilometragem === "" || Number(payload.quilometragem) < 0) erros.push("Quilometragem inválida");
  return erros;
}

async function request(path, options = {}) {
  const response = await fetch(`${apiBase()}${path}`, {
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    ...options,
  });

  const correlationId = response.headers.get("X-Correlation-Id");
  let body = null;
  const text = await response.text();
  if (text) {
    try {
      body = JSON.parse(text);
    } catch {
      body = { mensagem: text };
    }
  }

  if (!response.ok) {
    const detalhes = body?.detalhes?.length ? ` (${body.detalhes.join("; ")})` : "";
    const msg = `${body?.mensagem || "Erro na requisição"}${detalhes}`;
    const err = new Error(correlationId ? `${msg} [correlationId=${correlationId}]` : msg);
    err.status = response.status;
    throw err;
  }

  return body;
}

function renderCards(veiculos) {
  if (!veiculos.length) {
    lista.innerHTML = "";
    listaMsg.textContent = "Nenhum veículo encontrado com os filtros atuais.";
    return;
  }

  listaMsg.textContent = `${veiculos.length} veículo(s) encontrado(s).`;
  lista.innerHTML = veiculos
    .map(
      (v) => `
      <article class="card">
        <div class="card-top">
          <div>
            <h3>${v.marca} ${v.modelo} · ${v.ano}</h3>
            <p class="meta">Placa ${v.placa} · ${v.cor} · ${v.quilometragem.toLocaleString("pt-BR")} km</p>
            <p class="meta">${money(v.preco)}</p>
          </div>
          <span class="badge ${v.status}">${v.status}</span>
        </div>
        <div class="actions">
          <button class="ghost" data-action="editar" data-id="${v.id}">Editar</button>
          ${
            v.status === "DISPONIVEL"
              ? `<button class="warn" data-action="reservar" data-id="${v.id}">Reservar</button>`
              : ""
          }
          ${
            v.status !== "VENDIDO"
              ? `<button class="ok" data-action="vender" data-id="${v.id}">Vender</button>`
              : ""
          }
          ${
            v.status !== "VENDIDO"
              ? `<button class="danger" data-action="remover" data-id="${v.id}">Remover</button>`
              : ""
          }
        </div>
      </article>`
    )
    .join("");
}

async function carregarLista() {
  listaMsg.textContent = "Carregando...";
  const status = document.getElementById("filtroStatus").value;
  const marca = document.getElementById("filtroMarca").value.trim();
  const params = new URLSearchParams();
  if (status) params.set("status", status);
  if (marca) params.set("marca", marca);

  try {
    const query = params.toString() ? `?${params}` : "";
    const veiculos = await request(`/veiculos${query}`);
    renderCards(veiculos);
  } catch (error) {
    lista.innerHTML = "";
    listaMsg.textContent = error.message;
  }
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  formError.textContent = "";

  const id = document.getElementById("veiculoId").value;
  const payload = {
    marca: document.getElementById("marca").value.trim(),
    modelo: document.getElementById("modelo").value.trim(),
    ano: Number(document.getElementById("ano").value),
    preco: Number(document.getElementById("preco").value),
    placa: document.getElementById("placa").value.trim().toUpperCase().replace("-", ""),
    cor: document.getElementById("cor").value.trim(),
    quilometragem: Number(document.getElementById("quilometragem").value),
    status: document.getElementById("status").value,
  };

  const erros = validarFront(payload);
  if (erros.length) {
    formError.textContent = erros.join(" · ");
    return;
  }

  try {
    if (id) {
      await request(`/veiculos/${id}`, { method: "PUT", body: JSON.stringify(payload) });
    } else {
      await request("/veiculos", { method: "POST", body: JSON.stringify(payload) });
    }
    limparFormulario();
    await carregarLista();
  } catch (error) {
    formError.textContent = error.message;
  }
});

lista.addEventListener("click", async (event) => {
  const button = event.target.closest("button[data-action]");
  if (!button) return;

  const id = button.dataset.id;
  const action = button.dataset.action;

  try {
    if (action === "editar") {
      const veiculo = await request(`/veiculos/${id}`);
      preencherFormulario(veiculo);
      return;
    }
    if (action === "reservar") {
      await request(`/veiculos/${id}/reservar`, { method: "POST" });
    }
    if (action === "vender") {
      await request(`/veiculos/${id}/vender`, { method: "POST" });
    }
    if (action === "remover") {
      if (!confirm("Remover este veículo do estoque?")) return;
      await request(`/veiculos/${id}`, { method: "DELETE" });
    }
    await carregarLista();
  } catch (error) {
    alert(error.message);
    await carregarLista();
  }
});

btnCancelar.addEventListener("click", limparFormulario);
document.getElementById("btnFiltrar").addEventListener("click", carregarLista);
document.getElementById("btnRecarregar").addEventListener("click", carregarLista);

carregarLista();
