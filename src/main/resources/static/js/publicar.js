const tipoObjeto = document.getElementById("tipoObjeto");

const labelLocal = document.getElementById("labelLocal");
const localObjeto = document.getElementById("localObjeto");
const labelData = document.getElementById("labelData");

const campoLocalEntrega = document.getElementById("campoLocalEntrega");
const localEntrega = document.getElementById("localEntrega");

const campoContato = document.getElementById("campoContato");
const contato = document.getElementById("contato");

const campoNumeroContato = document.getElementById("campoNumeroContato");
const numeroContato = document.getElementById("numeroContato");


// INICIALIZAÇÃO

campoLocalEntrega.hidden = true;
campoContato.hidden = true;
campoNumeroContato.hidden = true;


// ATUALIZAR TIPO DE OBJETO

tipoObjeto.addEventListener("change", function () {

    const tipo = tipoObjeto.value;

    // ESCONDER TODOS OS CAMPOS CONDICIONAIS
    campoLocalEntrega.hidden = true;
    campoContato.hidden = true;
    campoNumeroContato.hidden = true;

    contato.required = false;
    numeroContato.required = false;
    localEntrega.required = false;

    if (tipo === "ENCONTRADO") {

        labelLocal.textContent = "Local onde foi encontrado";
        localObjeto.placeholder = "Informe onde encontrou o objeto";

        labelData.textContent = "Data em que foi encontrado";

        campoLocalEntrega.hidden = false;
        localEntrega.required = true;

        atualizarContato();

    }

    else if (tipo === "PERDIDO") {

        labelLocal.textContent = "Local onde foi perdido";
        localObjeto.placeholder = "Informe onde perdeu o objeto";

        labelData.textContent = "Data em que foi perdido";

        // GARANTIR QUE LOCAL DE DEVOLUÇÃO FIQUE OCULTO
        campoLocalEntrega.hidden = true;
        localEntrega.required = false;
        localEntrega.value = "";

        // MOSTRAR APENAS NÚMERO PARA CONTATO
        campoNumeroContato.hidden = false;
        numeroContato.required = true;

    }

});


// ATUALIZAR CAMPOS DE CONTATO

function atualizarContato() {

    campoContato.hidden = true;
    campoNumeroContato.hidden = true;

    contato.required = false;
    numeroContato.required = false;

    if (
        tipoObjeto.value === "ENCONTRADO" &&
        localEntrega.value === "COMIGO"
    ) {

        campoContato.hidden = false;
        contato.required = true;

    }

}


// ALTERAÇÃO DO LOCAL DE DEVOLUÇÃO

localEntrega.addEventListener("change", atualizarContato);