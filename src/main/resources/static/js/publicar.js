// ELEMENTOS DO HTML

const formulario = document.getElementById("formPublicar");
const localEntrega = document.getElementById("localEntrega");
const campoContato = document.getElementById("campoContato");
const contato = document.getElementById("contato");
const mensagem = document.getElementById("mensagem");
const campoData = document.getElementById("dataEncontrado");

// Tamanho máximo da foto aceito pela API: 5 MB.
const TAMANHO_MAXIMO_FOTO = 5 * 1024 * 1024;


// A DATA NÃO PODE ESTAR NO FUTURO (a API recusa)

const hoje = new Date();
campoData.max = [
    hoje.getFullYear(),
    String(hoje.getMonth() + 1).padStart(2, "0"),
    String(hoje.getDate()).padStart(2, "0")
].join("-");


// ESCONDER O CAMPO DE CONTATO INICIALMENTE

campoContato.hidden = true;


// MOSTRAR OU ESCONDER O MEIO DE CONTATO

localEntrega.addEventListener("change", function () {

    if (localEntrega.value === "COMIGO") {

        campoContato.hidden = false;
        contato.required = true;

    } else {

        campoContato.hidden = true;
        contato.required = false;
        contato.value = "";

    }

});


// ENVIAR O FORMULÁRIO PARA A API

formulario.addEventListener("submit", async (evento) => {

    // Impede o recarregamento da página.
    evento.preventDefault();

    mensagem.style.color = "#c0392b";

    // Sem login não é possível publicar.
    if (!api.obterToken()) {
        window.location.href = "login.html";
        return;
    }

    // Valida a foto antes de enviar.
    const arquivo = document.getElementById("fotoObjeto").files[0];

    if (!arquivo) {
        mensagem.textContent = "Selecione uma foto do objeto.";
        return;
    }

    if (arquivo.size > TAMANHO_MAXIMO_FOTO) {
        mensagem.textContent = "A foto deve ter no máximo 5 MB.";
        return;
    }

    const comigo = localEntrega.value === "COMIGO";
    const localEncontrado =
        document.getElementById("localEncontrado").value.trim();

    // Monta o corpo no formato esperado pela API (CadastroObjetoDTO).
    //
    // A API ainda não tem campos para "onde foi encontrado" nem para "contato":
    //  - o local onde foi encontrado vai no final da descrição;
    //  - "Comigo" vira localEntrega OUTRO, e o contato vai em outroLocal.
    const dados = {
        nome: document.getElementById("objeto").value.trim(),
        descricao:
            document.getElementById("descricao").value.trim() +
            `\n\nEncontrado em: ${localEncontrado}`,
        cor: document.getElementById("cor").value.trim(),
        categoria: document.getElementById("categoria").value.trim(),
        tipo: "ENCONTRADO",
        dataOcorrencia: `${campoData.value}T00:00:00`,
        localEntrega: comigo ? "OUTRO" : "APOIO",
        outroLocal: comigo
            ? `Com quem encontrou. Contato: ${contato.value.trim()}`
            : null
    };

    const botao = formulario.querySelector("button[type='submit']");
    let criado = null;

    try {

        botao.disabled = true;
        mensagem.textContent = "Enviando...";
        mensagem.style.color = "#a405c8";

        // ETAPA 1: cria o anúncio.
        criado = await api.requisicao("/objetos", {
            method: "POST",
            body: JSON.stringify(dados)
        });

        // ETAPA 2: envia a foto (o campo precisa se chamar "arquivo").
        const formData = new FormData();
        formData.append("arquivo", arquivo);

        await api.requisicao(`/objetos/${criado.id}/fotos`, {
            method: "POST",
            body: formData
        });

        mensagem.textContent = "Objeto cadastrado com sucesso!";
        mensagem.style.color = "#27834a";

        window.location.href = "meus-anuncios.html";

    } catch (erro) {

        // Se a foto falhar, remove o anúncio para não deixá-lo sem foto.
        if (criado) {
            try {
                await api.requisicao(`/objetos/${criado.id}`, {
                    method: "DELETE"
                });
            } catch {
                // Ignora: o usuário ainda poderá excluí-lo em "Meus anúncios".
            }
        }

        mensagem.textContent = erro.message;
        mensagem.style.color = "#c0392b";
        botao.disabled = false;

    }

});