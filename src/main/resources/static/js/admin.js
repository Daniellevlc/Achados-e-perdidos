// ELEMENTOS DO HTML

const corpoUsuarios = document.getElementById("corpoUsuarios");
const resumoUsuarios = document.getElementById("resumoUsuarios");
const filtroUsuarios = document.getElementById("filtroUsuarios");

// Lista completa de usuários (o filtro trabalha em cima dela).
let usuarios = [];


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


// MONTAR AS LINHAS DA TABELA

function montarLinhas(lista) {

    if (lista.length === 0) {
        return `<tr><td colspan="4">Nenhum usuário encontrado.</td></tr>`;
    }

    return lista.map(usuario => {

        const admin = usuario.role === "ADMIN";

        return `
            <tr>
                <td>${escaparHTML(usuario.id)}</td>
                <td>${escaparHTML(usuario.nome)}</td>
                <td>${escaparHTML(usuario.email)}</td>
                <td>
                    <span class="etiqueta-perfil ${admin ? "perfil-admin" : "perfil-usuario"}">
                        ${admin ? "Administrador" : "Usuário"}
                    </span>
                </td>
            </tr>
        `;

    }).join("");

}


// INICIAR A PÁGINA

async function iniciar() {

    // Sem login, volta para a tela de entrada.
    if (!api.obterToken()) {
        window.location.href = "login.html";
        return;
    }

    // Esta página é só para administradores (a API também bloqueia os demais).
    const admin = await api.ehAdmin();

    if (!admin) {

        resumoUsuarios.textContent = "Acesso restrito ao administrador.";
        corpoUsuarios.innerHTML =
            `<tr><td colspan="4">Você não tem permissão para ver esta página.</td></tr>`;
        filtroUsuarios.hidden = true;

        return;
    }

    try {

        usuarios = await api.requisicao("/usuarios");

        const quantidadeAdmins =
            usuarios.filter(usuario => usuario.role === "ADMIN").length;

        resumoUsuarios.textContent =
            `${usuarios.length} usuário(s) cadastrado(s), ` +
            `${quantidadeAdmins} administrador(es).`;

        corpoUsuarios.innerHTML = montarLinhas(usuarios);

    } catch (erro) {

        resumoUsuarios.textContent = "Não foi possível carregar os usuários.";
        corpoUsuarios.innerHTML =
            `<tr><td colspan="4">${escaparHTML(erro.message)}</td></tr>`;
    }
}


// FILTRAR POR NOME OU E-MAIL

filtroUsuarios.addEventListener("input", () => {

    const termo = filtroUsuarios.value.trim().toLowerCase();

    const filtrados = usuarios.filter(usuario =>
        usuario.nome.toLowerCase().includes(termo) ||
        usuario.email.toLowerCase().includes(termo)
    );

    corpoUsuarios.innerHTML = montarLinhas(filtrados);

});


iniciar();
