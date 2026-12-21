package com.qtesteintegra.cadastrousuario.api.response;

import com.qtesteintegra.cadastrousuario.api.request.EnderecoRequestDTO;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UsuarioResponseDTO {

    private Long id;

    private String nome;

    private String email;

    private String documento;

    private EnderecoResponseDTO endereco;
}
