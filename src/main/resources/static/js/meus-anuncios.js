// ELEMENTO ONDE OS ANÚNCIOS SERÃO EXIBIDOS

const listaAnuncios = document.getElementById("listaMeusAnuncios");


// TRADUZIR OS STATUS DO JAVA PARA O SITE

function traduzirStatus(status) {

    const statusTexto = {
        PENDENTE: "Pendente",
        DEVOLVIDO: "Entregue",
        ENCERRADO: "Encerrado"
    };

    return statusTexto[status] || status;

}


// DEFINIR A COR DE CADA STATUS

function corStatus(status) {

    const cores = {
        PENDENTE: "status-andamento",
        DEVOLVIDO: "status-entregue",
        ENCERRADO: "status-descartado"
    };

    return cores[status] || "";

}


// FORMATAR A DATA

function formatarData(data) {

    if (!data) return "Não informada";

    const partes = data.substring(0, 10).split("-");

    if (partes.length !== 3) return data;

    return `${partes[2]}/${partes[1]}/${partes[0]}`;

}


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


// CARREGAR OS ANÚNCIOS DO USUÁRIO

async function carregarAnuncios() {

    try {

        // Busca somente os anúncios do usuário conectado.
        const anuncios = await api.requisicao("/objetos/meus");

        listaAnuncios.innerHTML = "";

        // Verifica se existem anúncios.
        if (!anuncios || anuncios.length === 0) {

            listaAnuncios.innerHTML = `
                <div class="anuncios-vazios">

                    <h3>Você ainda não possui anúncios.</h3>

                    <p>
                        Quando cadastrar um objeto, ele aparecerá aqui.
                    </p>

                    <a href="publicar.html" class="botao-principal">
                        Cadastrar objeto
                    </a>

                </div>
            `;

            return;

        }

        // Cria um cartão para cada anúncio.
        anuncios.forEach(anuncio => {

            const cartao = document.createElement("article");

            cartao.className = "cartao-anuncio";

            const status = anuncio.status;

            const statusFinal =
                status === "DEVOLVIDO" ||
                status === "ENCERRADO";

            // Exibe a primeira foto cadastrada, se existir.
            const foto = anuncio.fotos && anuncio.fotos.length > 0
                ? `
                    <img
                        src="${urlFoto(anuncio.fotos[0])}"
                        alt="Foto de ${escaparHTML(anuncio.nome)}"
                        class="foto-anuncio"
                    >
                `
                : `
                    <div class="sem-foto">
                        <span>Sem foto</span>
                    </div>
                `;

            cartao.innerHTML = `

                <div class="imagem-anuncio">
                    ${foto}
                </div>

                <div class="informacoes-anuncio">

                    <div class="cabecalho-anuncio">

                        <h3>${escaparHTML(anuncio.nome)}</h3>

                        <span class="etiqueta-status ${corStatus(status)}">
                            ${traduzirStatus(status)}
                        </span>

                    </div>

                    <p class="descricao-anuncio">
                        ${escaparHTML(anuncio.descricao)}
                    </p>

                    <div class="detalhes-anuncio">

                        <p>
                            <strong>Categoria:</strong>
                            ${escaparHTML(anuncio.categoria)}
                        </p>

                        <p>
                            <strong>Cor:</strong>
                            ${escaparHTML(anuncio.cor)}
                        </p>

                        <p>
                            <strong>Tipo:</strong>
                            ${escaparHTML(anuncio.tipo)}
                        </p>

                        <p>
                            <strong>Data da ocorrência:</strong>
                            ${formatarData(anuncio.dataOcorrencia)}
                        </p>

                        <p>
                            <strong>Contato:</strong>
                            ${escaparHTML(anuncio.contato || "não informado")}
                        </p>

                        <p>
                            <strong>Publicado em:</strong>
                            ${formatarData(anuncio.dataPublicacao)}
                        </p>

                    </div>


                    <div class="gerenciar-anuncio">

                        <label for="status-${anuncio.id}">
                            Situação do anúncio
                        </label>

                        <select
                            id="status-${anuncio.id}"
                            class="seletor-status"
                            ${statusFinal ? "disabled" : ""}
                        >

                            <option value="PENDENTE"
                                ${status === "PENDENTE" ? "selected" : ""}>
                                Em andamento
                            </option>

                            <option value="DEVOLVIDO"
                                ${status === "DEVOLVIDO" ? "selected" : ""}>
                                Entregue
                            </option>

                            <option value="ENCERRADO"
                                ${status === "ENCERRADO" ? "selected" : ""}>
                                Descartado
                            </option>

                        </select>

                        ${
                            statusFinal
                            ? `
                                <p class="aviso-final">
                                    Este anúncio já foi finalizado.
                                </p>
                            `
                            : `
                                <button
                                    class="botao-status"
                                    data-id="${anuncio.id}"
                                >
                                    Salvar situação
                                </button>
                            `
                        }

                    </div>

                </div>

            `;

            listaAnuncios.appendChild(cartao);

        });


        // ADICIONAR AÇÃO AOS BOTÕES DE ATUALIZAÇÃO

        document.querySelectorAll(".botao-status").forEach(botao => {

            botao.addEventListener("click", async function () {

                const id = this.dataset.id;

                const seletor = document.getElementById(`status-${id}`);

                const novoStatus = seletor.value;

                try {

                    this.disabled = true;

                    this.textContent = "Salvando...";

                    // Envia o novo status para o Spring Boot.
                    await api.requisicao(`/objetos/${id}`, {

                        method: "PUT",

                        body: JSON.stringify({
                            status: novoStatus
                        })

                    });

                    alert("Situação atualizada com sucesso!");

                    // Atualiza a lista de anúncios.
                    await carregarAnuncios();

                } catch (erro) {

                    alert("Não foi possível atualizar: " + erro.message);

                    this.disabled = false;

                    this.textContent = "Salvar situação";

                }

            });

        });


    } catch (erro) {

        console.error(erro);

        if (!api.obterToken()) {

            listaAnuncios.innerHTML = `
                <div class="anuncios-vazios">

                    <h3>Faça login para continuar.</h3>

                    <p>
                        Entre na sua conta para visualizar seus anúncios.
                    </p>

                    <a href="login.html" class="botao-principal">
                        Entrar na conta
                    </a>

                </div>
            `;

        } else {

            listaAnuncios.innerHTML = `
                <p class="mensagem-lista">
                    Não foi possível carregar seus anúncios.
                    ${escaparHTML(erro.message)}
                </p>
            `;

        }

    }

}


// INICIAR A PÁGINA

carregarAnuncios();
