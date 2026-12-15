// ELEMENTOS DO HTML

const listaObjetos = document.getElementById("listaObjetos");
const campoPesquisa = document.getElementById("campoPesquisa");
const botaoPesquisar = document.getElementById("botaoPesquisar");


// EVITAR INTERPRETAÇÃO DE HTML NOS TEXTOS RECEBIDOS

function escaparHTML(texto) {

    return String(texto ?? "").replace(/[&<>"']/g, caractere => {

        const entidades = {
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        };

        return entidades[caractere];

    });

}


// FORMATAR A DATA (yyyy-mm-ddTHH:mm:ss -> dd/mm/yyyy)

function formatarData(data) {

    if (!data) return "Não informada";

    const partes = data.substring(0, 10).split("-");

    if (partes.length !== 3) return data;

    return `${partes[2]}/${partes[1]}/${partes[0]}`;

}


// BOTÕES DE ADMINISTRADOR
// Só aparecem para quem tem o perfil ADMIN (a API também confere a permissão).

function botoesAdmin(objeto) {

    return `
        <div class="acoes-admin">

            <p class="acoes-admin-titulo">
                Administração · publicado por
                ${escaparHTML(objeto.nomeUsuario)}
                (ID ${escaparHTML(objeto.usuarioId)})
            </p>

            <div class="acoes-admin-botoes">

                <button type="button" class="botao-admin"
                        data-acao="DEVOLVIDO" data-id="${objeto.id}">
                    Marcar como entregue
                </button>

                <button type="button" class="botao-admin botao-admin-neutro"
                        data-acao="ENCERRADO" data-id="${objeto.id}">
                    Encerrar
                </button>

                <button type="button" class="botao-admin botao-admin-perigo"
                        data-acao="EXCLUIR" data-id="${objeto.id}">
                    Excluir
                </button>

            </div>

        </div>
    `;
}


// CARREGAR OS OBJETOS (TODOS OU RESULTADO DA PESQUISA)

async function carregarObjetos(termo = "") {

    // A listagem exige login: sem token, convida o usuário a entrar.
    if (!api.obterToken()) {

        listaObjetos.innerHTML = `
            <p>
                Faça <a href="login.html">login</a> ou
                <a href="cadastro.html">cadastre-se</a>
                para consultar os objetos.
            </p>
        `;

        return;
    }

    listaObjetos.innerHTML = "<p>Carregando objetos...</p>";

    try {

        // Sem termo: lista todos os pendentes. Com termo: pesquisa.
        const endpoint = termo
            ? `/objetos/pesquisar?termo=${encodeURIComponent(termo)}`
            : "/objetos";

        const objetos = await api.requisicao(endpoint);

        if (!objetos || objetos.length === 0) {

            listaObjetos.innerHTML = termo
                ? "<p>Nenhum objeto encontrado para essa pesquisa.</p>"
                : "<p>Ainda não há objetos cadastrados.</p>";

            return;
        }

        // Administradores veem os botões de gerenciamento em cada cartão.
        const admin = await api.ehAdmin();

        // Cria um card para cada objeto.
        listaObjetos.innerHTML = objetos.map(objeto => {

            const imagem = objeto.fotos && objeto.fotos.length > 0
                ? montarCarrossel(
                    objeto.fotos,
                    `Foto de ${escaparHTML(objeto.nome)}`
                )
                : `<div class="sem-foto-home">Sem foto</div>`;

            return `
                <article class="card-objeto">

                    ${imagem}

                    <div class="card-conteudo">

                        <span class="tipo-objeto">
                            ${escaparHTML(objeto.tipo)}
                        </span>

                        <h3>${escaparHTML(objeto.nome)}</h3>

                        <p>${escaparHTML(objeto.descricao)}</p>

                        <p>
                            ${escaparHTML(objeto.categoria)} ·
                            ${escaparHTML(objeto.cor)}
                        </p>

                        <p>Data: ${formatarData(objeto.dataOcorrencia)}</p>

                        <p>
                            <strong>Contato:</strong>
                            ${escaparHTML(objeto.contato || "não informado")}
                        </p>

                        ${admin ? botoesAdmin(objeto) : ""}

                    </div>

                </article>
            `;

        }).join("");

    } catch (erro) {

        listaObjetos.innerHTML = `<p>${escaparHTML(erro.message)}</p>`;

    }

}


// AÇÕES DO ADMINISTRADOR (um único "ouvinte" para todos os cartões)

listaObjetos.addEventListener("click", async (evento) => {

    const botao = evento.target.closest(".botao-admin");

    if (!botao) return;

    const id = botao.dataset.id;
    const acao = botao.dataset.acao;

    const avisos = {
        DEVOLVIDO: "Marcar este anúncio como entregue? Depois disso ele não poderá mais ser alterado.",
        ENCERRADO: "Encerrar este anúncio? Depois disso ele não poderá mais ser alterado.",
        EXCLUIR: "Excluir este anúncio e as fotos dele? Essa ação não pode ser desfeita."
    };

    if (!confirm(avisos[acao])) return;

    const textoOriginal = botao.textContent;

    try {

        botao.disabled = true;
        botao.textContent = "Aguarde...";

        if (acao === "EXCLUIR") {

            await api.requisicao(`/objetos/${id}`, { method: "DELETE" });

        } else {

            await api.requisicao(`/objetos/${id}`, {
                method: "PUT",
                body: JSON.stringify({ status: acao })
            });
        }

        // Atualiza a lista mantendo a pesquisa atual.
        await carregarObjetos(campoPesquisa.value.trim());

    } catch (erro) {

        alert("Não foi possível concluir: " + erro.message);

        botao.disabled = false;
        botao.textContent = textoOriginal;
    }
});


// EVENTOS DA PESQUISA

botaoPesquisar.addEventListener("click", () => {
    carregarObjetos(campoPesquisa.value.trim());
});

campoPesquisa.addEventListener("keydown", (evento) => {
    if (evento.key === "Enter") {
        carregarObjetos(campoPesquisa.value.trim());
    }
});


// INICIAR A PÁGINA

carregarObjetos();