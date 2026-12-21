package com.qtesteintegra.cadastrousuario.api.request;


import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UsuarioRequestDTO {

    private Long id;
    private String nome;

    private String email;

    private String documento;

    private EnderecoRequestDTO endereco;

}
