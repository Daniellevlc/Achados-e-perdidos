
// FORMULÁRIO DE PUBLICAÇÃO

const formulario = document.getElementById("formPublicar");
const tipoObjeto = document.getElementById("tipoObjeto");

const campoLocalEntrega = document.getElementById("campoLocalEntrega");
const localEntrega = document.getElementById("localEntrega");

const campoContato = document.getElementById("campoContato");
const contato = document.getElementById("contato");

const mensagem = document.getElementById("mensagem");


// INICIALIZAÇÃO

campoLocalEntrega.hidden = true;
campoContato.hidden = true;

localEntrega.required = false;
contato.required = false;


// ATUALIZAÇÃO DO TIPO DE OBJETO

tipoObjeto.addEventListener("change", function () {

    const tipo = tipoObjeto.value;

    // Limpa e esconde os campos condicionais.
    campoLocalEntrega.hidden = true;
    campoContato.hidden = true;

    localEntrega.required = false;
    contato.required = false;

    localEntrega.value = "";
    contato.value = "";

    if (tipo === "ENCONTRADO") {

        document.getElementById("labelLocal").textContent =
            "Local onde foi encontrado";

        document.getElementById("labelData").textContent =
            "Data em que foi encontrado";

        campoLocalEntrega.hidden = false;
        localEntrega.required = true;

        campoContato.hidden = false;
        contato.required = true;

    } else if (tipo === "PERDIDO") {

        document.getElementById("labelLocal").textContent =
            "Local onde foi perdido";

        document.getElementById("labelData").textContent =
            "Data em que foi perdido";

        // Objeto perdido não possui local de devolução.
      
        localEntrega.value = "";

        campoContato.hidden = false;
        contato.required = true;
    }

});


// ATUALIZAÇÃO DO LOCAL DE ENTREGA

localEntrega.addEventListener("change", function () {

    // APOIO e OUTRO não precisam de descrição de local.
    // O meio de contato permanece visível nos dois casos.

    if (
        localEntrega.value === "APOIO" ||
        localEntrega.value === "OUTRO"
    ) {
        campoContato.hidden = false;
        contato.required = true;
    }

});


// ENVIO DO FORMULÁRIO

formulario.addEventListener("submit", async function (evento) {

    evento.preventDefault();

    mensagem.textContent = "";
    mensagem.style.color = "";

    // Verifica se o usuário está autenticado.
    if (!api.obterToken()) {

        mensagem.textContent =
            "Faça login antes de cadastrar um objeto.";

        mensagem.style.color = "#c0392b";
        return;
    }

    // Captura os valores.
    const nome = document.getElementById("objeto").value.trim();

    const descricao =
        document.getElementById("descricao").value.trim();

    const cor =
        document.getElementById("cor").value.trim();

    const categoria =
        document.getElementById("categoria").value;

    const tipo = tipoObjeto.value;

    const data =
        document.getElementById("dataObjeto").value;

    const arquivos =
        Array.from(document.getElementById("fotoObjeto").files);

    const meioContato = contato.value.trim();

    // Valida os campos obrigatórios.
    if (!nome || !descricao || !cor || !categoria || !tipo || !data) {

        mensagem.textContent =
            "Preencha todos os campos obrigatórios.";

        mensagem.style.color = "#c0392b";
        return;
    }

    // Limites iguais aos da API: até 5 fotos de 5 MB cada.
    const MAX_FOTOS = 5;
    const MAX_TAMANHO = 5 * 1024 * 1024;

    if (arquivos.length === 0) {

        mensagem.textContent =
            "Selecione pelo menos uma foto do objeto.";

        mensagem.style.color = "#c0392b";
        return;
    }

    if (arquivos.length > MAX_FOTOS) {

        mensagem.textContent =
            "Envie no máximo 5 fotos.";

        mensagem.style.color = "#c0392b";
        return;
    }

    if (arquivos.some((foto) => foto.size > MAX_TAMANHO)) {

        mensagem.textContent =
            "Cada foto deve ter no máximo 5 MB.";

        mensagem.style.color = "#c0392b";
        return;
    }

    if (!meioContato) {

        mensagem.textContent =
            "Informe um telefone ou @ para contato.";

        mensagem.style.color = "#c0392b";
        return;
    }

    // Compara a data usando o formato AAAA-MM-DD.
    const hoje = new Date();
    const ano = hoje.getFullYear();
    const mes = String(hoje.getMonth() + 1).padStart(2, "0");
    const dia = String(hoje.getDate()).padStart(2, "0");
    const dataHoje = `${ano}-${mes}-${dia}`;

    if (data > dataHoje) {

        mensagem.textContent =
            "A data não pode ser futura.";

        mensagem.style.color = "#c0392b";
        return;
    }

    // Valida o local de entrega dos objetos encontrados.
    if (tipo === "ENCONTRADO" && !localEntrega.value) {

        mensagem.textContent =
            "Selecione o local de devolução.";

        mensagem.style.color = "#c0392b";
        return;
    }

    // Monta os dados enviados ao backend.
    const dadosObjeto = {

        nome: nome,
        descricao: descricao,
        cor: cor,
        categoria: categoria,
        tipo: tipo,

        dataOcorrencia: `${data}T00:00:00`,

        localEntrega:
            tipo === "ENCONTRADO"
                ? localEntrega.value
                : null,

        // Telefone ou @ informado pelo usuário.
        contato: meioContato

    };

    // Guarda o ID do anúncio criado, para desfazer o cadastro se as fotos falharem.
    let idObjeto = null;

    try {

        // ETAPA 1: CADASTRAR O OBJETO.

        mensagem.textContent = "Cadastrando objeto...";

        const resposta = await api.requisicao("/objetos", {

            method: "POST",
            body: JSON.stringify(dadosObjeto)

        });

        idObjeto = resposta.id;

        if (!idObjeto) {

            throw new Error(
                "O servidor não retornou o ID do objeto."
            );
        }

        // ETAPA 2: ENVIAR AS FOTOS (uma requisição para cada foto).

        for (let i = 0; i < arquivos.length; i++) {

            mensagem.textContent =
                `Objeto cadastrado! Enviando foto ${i + 1} de ${arquivos.length}...`;

            const formularioFoto = new FormData();

            formularioFoto.append("arquivo", arquivos[i]);

            await api.requisicao(
                `/objetos/${idObjeto}/fotos`,
                {
                    method: "POST",
                    body: formularioFoto
                }
            );
        }

        // SUCESSO.

        mensagem.textContent =
            "Objeto publicado com sucesso!";

        mensagem.style.color = "#27834a";

        formulario.reset();

        campoLocalEntrega.hidden = true;
        campoContato.hidden = true;

        localEntrega.required = false;
        contato.required = false;

        localEntrega.value = "";
        contato.value = "";

        setTimeout(() => {

            window.location.href = "meus-anuncios.html";

        }, 1500);

    } catch (erro) {

        // Se o anúncio foi criado mas alguma foto falhou, desfaz o cadastro
        // para não ficar um anúncio incompleto.
        let anuncioRemovido = false;

        if (idObjeto) {

            try {

                await api.requisicao(`/objetos/${idObjeto}`, {
                    method: "DELETE"
                });

                anuncioRemovido = true;

            } catch (erroExclusao) {
                // Se não der para excluir, o anúncio continua em "Meus anúncios".
            }
        }

        mensagem.textContent =
            (erro.message || "Não foi possível publicar o objeto.") +
            (anuncioRemovido
                ? " O anúncio não foi publicado. Tente novamente."
                : "");

        mensagem.style.color = "#c0392b";

    }

});
