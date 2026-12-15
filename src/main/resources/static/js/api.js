// ENDEREÇO DO BACK-END
// Quando o site é aberto pelo próprio Spring (http://localhost:8080), as páginas
// e a API ficam no mesmo endereço, então basta usar caminhos relativos.
// Se o front-end for aberto de outro lugar (ex.: Live Server), aponta para o Spring.
const API_URL = location.port === "8080" ? "" : "http://localhost:8080";


// MONTA O ENDEREÇO COMPLETO DE UMA FOTO
// O back-end devolve as fotos como "/fotos/<arquivo>".
function urlFoto(caminho) {
    return `${API_URL}${caminho}`;
}


// FUNÇÕES DE AUTENTICAÇÃO

function salvarToken(token) {
    localStorage.setItem("token", token);
}

function obterToken() {
    return localStorage.getItem("token");
}

function removerToken() {
    localStorage.removeItem("token");
}


// FUNÇÃO PRINCIPAL DE COMUNICAÇÃO COM A API

async function requisicao(endpoint, opcoes = {}) {

    const cabecalhos = {
        ...opcoes.headers
    };

    // Verifica se existe um token salvo.
    const token = obterToken();

    // Se existir, envia o token para o back-end.
    if (token) {
        cabecalhos.Authorization = `Bearer ${token}`;
    }

    // Verifica se o corpo da requisição é um formulário de arquivo.
    const corpoEhFormData = opcoes.body instanceof FormData;

    // Se não for FormData, utiliza JSON.
    // (Com FormData o navegador define o Content-Type sozinho.)
    if (opcoes.body && !corpoEhFormData) {
        cabecalhos["Content-Type"] = "application/json";
    }

    // Realiza a comunicação com o back-end.
    const resposta = await fetch(`${API_URL}${endpoint}`, {
        ...opcoes,
        headers: cabecalhos
    });

    // Verifica se existe conteúdo na resposta.
    const texto = await resposta.text();

    let dados = null;

    if (texto) {
        try {
            dados = JSON.parse(texto);
        } catch {
            dados = texto;
        }
    }

    // Trata possíveis erros.
    if (!resposta.ok) {

        // 401 fora do login/cadastro: o token expirou (vale 2 horas) ou é inválido.
        if (resposta.status === 401 && !endpoint.startsWith("/auth/")) {
            removerToken();
            window.location.href = "login.html";
        }

        throw new Error(
            dados?.mensagem || `Erro na requisição: ${resposta.status}`
        );
    }

    return dados;
}


// USUÁRIO LOGADO (nome, e-mail e perfil USER/ADMIN)
// A chamada é feita uma vez por página e o resultado é reaproveitado.

let promessaUsuario = null;

function obterUsuarioAtual() {

    if (!obterToken()) {
        return Promise.resolve(null);
    }

    if (!promessaUsuario) {
        promessaUsuario = requisicao("/usuarios/me").catch(() => null);
    }

    return promessaUsuario;
}

// Informa se o usuário logado tem o perfil de administrador.
async function ehAdmin() {

    const usuario = await obterUsuarioAtual();

    return !!usuario && usuario.role === "ADMIN";
}


// MENU: ESCONDE "ENTRAR" E "CADASTRAR" QUANDO O USUÁRIO ESTÁ LOGADO
// E ACRESCENTA O BOTÃO "SAIR".

document.addEventListener("DOMContentLoaded", () => {

    const logado = !!obterToken();
    const menu = document.querySelector("nav");

    document.querySelectorAll(
        'nav a[href="login.html"], nav a[href="cadastro.html"]'
    ).forEach(link => {
        link.hidden = logado;
    });

    if (logado && menu) {

        const sair = document.createElement("a");
        sair.href = "#";
        sair.textContent = "Sair";
        sair.id = "botaoSair";

        sair.addEventListener("click", (evento) => {
            evento.preventDefault();
            removerToken();
            window.location.href = "login.html";
        });

        menu.appendChild(sair);

        // Para administradores, acrescenta o link do painel de administração.
        ehAdmin().then(admin => {

            if (!admin) return;

            const painel = document.createElement("a");
            painel.href = "admin.html";
            painel.textContent = "Administração";

            if (location.pathname.endsWith("admin.html")) {
                painel.classList.add("link-ativo");
            }

            menu.insertBefore(painel, sair);
        });
    }
});


// CARROSSEL DE FOTOS
// Monta o HTML das fotos de um anúncio. Com mais de uma foto, mostra setas
// e um contador (1 / 3). O texto alternativo (altTexto) já deve vir escapado.
function montarCarrossel(fotos, altTexto) {

    const imagens = fotos.map((foto, i) =>
        `<img src="${urlFoto(foto)}" alt="${altTexto} (foto ${i + 1})">`
    ).join("");

    if (fotos.length === 1) {
        return `
            <div class="carrossel">
                <div class="carrossel-faixa">${imagens}</div>
            </div>`;
    }

    return `
        <div class="carrossel">
            <div class="carrossel-faixa">${imagens}</div>
            <button type="button" class="carrossel-seta carrossel-anterior"
                    onclick="moverCarrossel(this, -1)"
                    aria-label="Foto anterior">&#8249;</button>
            <button type="button" class="carrossel-seta carrossel-proximo"
                    onclick="moverCarrossel(this, 1)"
                    aria-label="Próxima foto">&#8250;</button>
            <span class="carrossel-contador">1 / ${fotos.length}</span>
        </div>`;
}

// Vai para a foto anterior (-1) ou a próxima (1). Depois da última, volta à primeira.
function moverCarrossel(botao, direcao) {

    const faixa = botao.parentElement.querySelector(".carrossel-faixa");
    const total = faixa.children.length;
    const atual = Math.round(faixa.scrollLeft / faixa.clientWidth);
    const novo = (atual + direcao + total) % total;

    faixa.scrollTo({ left: novo * faixa.clientWidth, behavior: "smooth" });
}

// Atualiza o contador quando a pessoa arrasta ou usa as setas.
// (O evento "scroll" não "borbulha", por isso usamos a fase de captura.)
document.addEventListener("scroll", (evento) => {

    const faixa = evento.target;

    if (!faixa.classList || !faixa.classList.contains("carrossel-faixa")) {
        return;
    }

    const contador = faixa.parentElement.querySelector(".carrossel-contador");

    if (contador) {
        const posicao = Math.round(faixa.scrollLeft / faixa.clientWidth) + 1;
        contador.textContent = `${posicao} / ${faixa.children.length}`;
    }
}, true);


// DISPONIBILIZA AS FUNÇÕES PARA OS OUTROS ARQUIVOS.

window.api = {
    requisicao,
    salvarToken,
    obterToken,
    removerToken,
    urlFoto,
    obterUsuarioAtual,
    ehAdmin
};
