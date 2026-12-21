package com.qtesteintegra.usuario.api.request;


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
