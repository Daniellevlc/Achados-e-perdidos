package achadosperdidos.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.tags.Tag;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("API Svoy: Achados e Perdidos")
                        .version("1.0.0")
                        .description("""
                                API REST do **Svoy**, sistema para anunciar objetos **perdidos** e **encontrados**.

                                **Como testar**
                                1. Crie uma conta em `POST /auth/cadastro` ou entre em `POST /auth/login`;
                                2. Copie o campo `token` da resposta;
                                3. Clique em **Authorize** e cole **somente o token** (sem a palavra Bearer);
                                4. Use os demais endpoints. O token vale 2 horas.

                                **Perfis:** `USER` (usuário comum) e `ADMIN`. Editar, excluir, enviar fotos e \
                                alterar a situação de um anúncio só é permitido ao dono do anúncio ou a um administrador.

                                **Situação do anúncio:** `PENDENTE` (em aberto), `DEVOLVIDO` e `ENCERRADO`. \
                                Depois de devolvido ou encerrado, o anúncio não pode mais ser alterado.

                                **Erros:** todos seguem o formato `{ "status": 400, "mensagem": "..." }`.
                                """)
                )
                .tags(List.of(
                        new Tag().name("Autenticação")
                                .description("Cadastro e login (rotas públicas)"),
                        new Tag().name("Objetos")
                                .description("Anúncios de objetos perdidos e encontrados, com envio de fotos"),
                        new Tag().name("Fotos")
                                .description("Exibição das fotos dos anúncios (rota pública)"),
                        new Tag().name("Usuários")
                                .description("Dados do usuário logado e consulta de usuários (administrador)")
                ))
                .components(new Components()
                        .addSecuritySchemes("bearer-key",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                )
                .addSecurityItem(
                        new SecurityRequirement().addList("bearer-key")
                );
    }
}
