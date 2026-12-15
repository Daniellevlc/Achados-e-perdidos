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

                    </div>

                </article>
            `;

        }).join("");

    } catch (erro) {

        listaObjetos.innerHTML = `<p>${escaparHTML(erro.message)}</p>`;

    }

}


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