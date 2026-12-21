package com.qtesteintegra.usuario.api.converter;

import com.qtesteintegra.usuario.api.request.EnderecoRequestDTO;

import com.qtesteintegra.usuario.api.request.UsuarioRequestDTO;
import com.qtesteintegra.usuario.api.response.EnderecoResponseDTO;
import com.qtesteintegra.usuario.api.response.UsuarioResponseDTO;
import com.qtesteintegra.usuario.entity.EnderecoEntity;
import com.qtesteintegra.usuario.entity.UsuarioEntity;
import org.springframework.stereotype.Component;

@Component
public class UsuarioConverter {

    public UsuarioEntity paraUsuarioEntity(UsuarioRequestDTO usuarioDTO){
       return UsuarioEntity.builder()
                .nome(usuarioDTO.getNome())
                .documento(usuarioDTO.getDocumento())
                .email(usuarioDTO.getEmail())
                .endereco(paraEnderecoEntity(usuarioDTO.getEndereco()))
               .build();


    }

    private EnderecoEntity paraEnderecoEntity(EnderecoRequestDTO enderecoDTO) {
        return EnderecoEntity.builder()
                .rua(enderecoDTO.getRua())
                .cep(enderecoDTO.getCep())
                .bairro(enderecoDTO.getBairro())
                .numero(enderecoDTO.getNumero())
                .cidade(enderecoDTO.getCidade())
                .complemento(enderecoDTO.getComplemento())
                .build();

    }

    public UsuarioResponseDTO paraUsuarioResponseDTO(UsuarioEntity entity){
        return UsuarioResponseDTO.builder()
                .nome(entity.getNome())
                .documento(entity.getDocumento())
                .email(entity.getEmail())
                .endereco(paraEnderecoResponseDTO(entity.getEndereco()))
                .build();


    }

    private EnderecoResponseDTO paraEnderecoResponseDTO(EnderecoEntity endereco) {
        return EnderecoResponseDTO.builder()
                .rua(endereco.getRua())
                .cep(endereco.getCep())
                .bairro(endereco.getBairro())
                .numero(endereco.getNumero())
                .cidade(endereco.getCidade())
                .complemento(endereco.getComplemento())
                .build();
    }


}
