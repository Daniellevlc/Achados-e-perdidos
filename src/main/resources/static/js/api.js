
// ENDEREÇO DO BACK-END
const API_URL = "http://localhost:8080";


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
        throw new Error(
            dados?.mensagem || `Erro na requisição: ${resposta.status}`
        );
    }

    return dados;
}


// DISPONIBILIZA AS FUNÇÕES PARA OS OUTROS ARQUIVOS.

window.api = {
    requisicao,
    salvarToken,
    obterToken,
    removerToken
};
