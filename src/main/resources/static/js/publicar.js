
// FORMULÁRIO DE PUBLICAÇÃO

const formulario = document.getElementById("formPublicar");

const tipoObjeto = document.getElementById("tipoObjeto");

const campoLocalEntrega = document.getElementById("campoLocalEntrega");
const localEntrega = document.getElementById("localEntrega");

const campoOutroLocal = document.getElementById("campoOutroLocal");
const outroLocal = document.getElementById("outroLocal");

const campoNumeroContato = document.getElementById("campoNumeroContato");
const campoContato = document.getElementById("campoContato");

const mensagem = document.getElementById("mensagem");


// INICIALIZAÇÃO

campoLocalEntrega.hidden = true;
campoOutroLocal.hidden = true;
campoNumeroContato.hidden = true;
campoContato.hidden = true;

localEntrega.required = false;
outroLocal.required = false;


// ATUALIZAÇÃO DO TIPO DE OBJETO

tipoObjeto.addEventListener("change", function () {

    const tipo = tipoObjeto.value;

    // Esconde os campos condicionais.
    campoLocalEntrega.hidden = true;
    campoOutroLocal.hidden = true;
    campoNumeroContato.hidden = true;
    campoContato.hidden = true;

    // Remove obrigatoriedade dos campos condicionais.
    localEntrega.required = false;
    outroLocal.required = false;

    // Limpa os valores anteriores.
    localEntrega.value = "";
    outroLocal.value = "";

    if (tipo === "ENCONTRADO") {

        document.getElementById("labelLocal").textContent =
            "Local onde foi encontrado";

        document.getElementById("labelData").textContent =
            "Data em que foi encontrado";

        campoLocalEntrega.hidden = false;
        localEntrega.required = true;

    }

    else if (tipo === "PERDIDO") {

        document.getElementById("labelLocal").textContent =
            "Local onde foi perdido";

        document.getElementById("labelData").textContent =
            "Data em que foi perdido";

        // Não existe local de entrega para objetos perdidos.
        campoLocalEntrega.hidden = true;
        localEntrega.required = false;

        localEntrega.value = "";

        // Telefone permanece apenas como informação visual.
        campoNumeroContato.hidden = false;
    }

});


// ATUALIZAÇÃO DO LOCAL DE ENTREGA

localEntrega.addEventListener("change", function () {

    if (localEntrega.value === "OUTRO") {

        campoOutroLocal.hidden = false;
        outroLocal.required = true;

    } else {

        campoOutroLocal.hidden = true;
        outroLocal.required = false;

        outroLocal.value = "";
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

    // Captura os valores do formulário.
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

    const arquivo =
        document.getElementById("fotoObjeto").files[0];

    // Validações adicionais.
    if (!nome || !descricao || !cor || !categoria || !tipo || !data) {

        mensagem.textContent =
            "Preencha todos os campos obrigatórios.";

        mensagem.style.color = "#c0392b";

        return;
    }

    if (!arquivo) {

        mensagem.textContent =
            "Selecione uma foto do objeto.";

        mensagem.style.color = "#c0392b";

        return;
    }

    if (data > new Date().toLocaleDateString("en-CA")) {

        mensagem.textContent =
            "A data não pode ser futura.";

        mensagem.style.color = "#c0392b";

        return;
    }

    // Monta os dados exigidos pelo backend.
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

        outroLocal:
            tipo === "ENCONTRADO" &&
            localEntrega.value === "OUTRO"
                ? outroLocal.value.trim()
                : null

    };

    // Valida o local de entrega.
    if (
        tipo === "ENCONTRADO" &&
        !localEntrega.value
    ) {

        mensagem.textContent =
            "Selecione o local de entrega.";

        mensagem.style.color = "#c0392b";

        return;
    }

    if (
        tipo === "ENCONTRADO" &&
        localEntrega.value === "OUTRO" &&
        !outroLocal.value.trim()
    ) {

        mensagem.textContent =
            "Informe qual é o outro local.";

        mensagem.style.color = "#c0392b";

        return;
    }

    try {

        // ETAPA 1: CADASTRAR O OBJETO EM JSON.

        mensagem.textContent =
            "Cadastrando objeto...";

        const resposta = await api.requisicao("/objetos", {

            method: "POST",

            body: JSON.stringify(dadosObjeto)

        });

        // Recupera o ID gerado pelo backend.
        const idObjeto = resposta.id;

        if (!idObjeto) {

            throw new Error(
                "O objeto foi enviado, mas o servidor não retornou seu ID."
            );

        }

        // ETAPA 2: ENVIAR A FOTO.

        mensagem.textContent =
            "Objeto cadastrado! Enviando fotografia...";

        const formularioFoto = new FormData();

        formularioFoto.append("arquivo", arquivo);

        await api.requisicao(
            `/objetos/${idObjeto}/fotos`,
            {
                method: "POST",
                body: formularioFoto
            }
        );

        // SUCESSO.

        mensagem.textContent =
            "Objeto publicado com sucesso!";

        mensagem.style.color = "#27834a";

        formulario.reset();

        // Restaura os campos condicionais.
        campoLocalEntrega.hidden = true;
        campoOutroLocal.hidden = true;
        campoNumeroContato.hidden = true;
        campoContato.hidden = true;

        localEntrega.required = false;
        outroLocal.required = false;

        localEntrega.value = "";
        outroLocal.value = "";

        // Redireciona após a publicação.
        setTimeout(() => {

            window.location.href = "meus-anuncios.html";

        }, 1500);

    } catch (erro) {

        mensagem.textContent =
            erro.message || "Não foi possível publicar o objeto.";

        mensagem.style.color = "#c0392b";

    }

});
