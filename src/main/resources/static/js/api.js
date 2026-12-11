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
    }
});


// DISPONIBILIZA AS FUNÇÕES PARA OS OUTROS ARQUIVOS.

window.api = {
    requisicao,
    salvarToken,
    obterToken,
    removerToken,
    urlFoto
};
