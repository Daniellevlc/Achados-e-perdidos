// FORMULÁRIO DE CADASTRO

const formularioCadastro = document.getElementById("formCadastro");

if (formularioCadastro) {

    formularioCadastro.addEventListener("submit", async (evento) => {

        // Impede o recarregamento da página.
        evento.preventDefault();

        // Captura os dados digitados.
        const nome = document.getElementById("nome").value.trim();
        const email = document.getElementById("email").value.trim();
        const senha = document.getElementById("senha").value;

        const mensagem = document.getElementById("mensagem");

        // Verifica o tamanho da senha.
        if (senha.length < 8 || senha.length > 72) {
            mensagem.textContent = "A senha deve ter entre 8 e 72 caracteres.";
            return;
        }

        try {

            // Envia os dados para o back-end.
            const resposta = await api.requisicao("/auth/cadastro", {
                method: "POST",

                body: JSON.stringify({
                    nome: nome,
                    email: email,
                    senha: senha
                })
            });

            // Salva o token recebido.
            api.salvarToken(resposta.token);

            // Exibe uma mensagem de sucesso.
            mensagem.textContent = "Cadastro realizado com sucesso! Você já está conectado.";            
            mensagem.style.color = "#a405c8";

            // Redireciona para a página inicial.
            window.location.href = "index.html";

            // Limpa os campos.
            formularioCadastro.reset();

        } catch (erro) {

            // Exibe o erro retornado pelo back-end.
            mensagem.textContent = erro.message;
            mensagem.style.color = "#c0392b";

        }

    });

}

// FORMULÁRIO DE LOGIN
const formularioLogin = document.getElementById("formLogin");

if (formularioLogin) {

    formularioLogin.addEventListener("submit", async (evento) => {

        // Impede o recarregamento da página.
        evento.preventDefault();

        // Captura os dados digitados.
        const email = document.getElementById("email").value.trim();
        const senha = document.getElementById("senha").value;

        const mensagem = document.getElementById("mensagem");

        try {

            // Envia os dados para o back-end.
            const resposta = await api.requisicao("/auth/login", {
                method: "POST",

                body: JSON.stringify({
                    email: email,
                    senha: senha
                })
            });

            // Salva o token recebido.
            api.salvarToken(resposta.token);

            mensagem.textContent = "Login realizado com sucesso!";
            mensagem.style.color = "#27834a";

            // Redireciona para a página inicial.
            window.location.href = "index.html";

        } catch (erro) {

            // Exibe o erro retornado pelo back-end.
            mensagem.textContent = erro.message;
            mensagem.style.color = "#c0392b";

        }

    });

}
