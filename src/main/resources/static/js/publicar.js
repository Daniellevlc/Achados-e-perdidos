// ELEMENTOS DO HTML

const localEntrega = document.getElementById("localEntrega");
const campoContato = document.getElementById("campoContato");
const contato = document.getElementById("contato");


// ESCONDER O CAMPO INICIALMENTE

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