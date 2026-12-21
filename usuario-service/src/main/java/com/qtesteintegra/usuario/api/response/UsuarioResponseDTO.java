package com.qtesteintegra.usuario.api.response;

import com.qtesteintegra.usuario.api.request.EnderecoRequestDTO;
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
