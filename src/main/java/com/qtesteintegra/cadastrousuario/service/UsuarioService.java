package com.qtesteintegra.cadastrousuario.service;


import com.qtesteintegra.cadastrousuario.api.converter.UsuarioConverter;
import com.qtesteintegra.cadastrousuario.api.request.UsuarioRequestDTO;
import com.qtesteintegra.cadastrousuario.api.response.UsuarioResponseDTO;
import com.qtesteintegra.cadastrousuario.entity.UsuarioEntity;
import com.qtesteintegra.cadastrousuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioConverter usuarioConverter;



    public UsuarioEntity salvarusuario(UsuarioEntity usuarioEntity){
        return usuarioRepository.save(usuarioEntity);
    }

    public UsuarioResponseDTO gravarUsuario(UsuarioRequestDTO usuarioRequestDTO){
       try{
           UsuarioEntity usuarioEntity = salvarusuario(usuarioConverter.paraUsuarioEntity(usuarioRequestDTO));
           return usuarioConverter.paraUsuarioResponseDTO(usuarioEntity);
       } catch (Exception e) {
           throw new RuntimeException("erro ao gravar dados de novo usuario");
       }
    }

    public UsuarioResponseDTO buscaDadosUsuario(String email) {
        return usuarioConverter.paraUsuarioResponseDTO(usuarioRepository.findByEmail(email));
    }

    public void DeleteDadosUsuario(String email) {

        usuarioRepository.deleteByEmail(email);
    }

}
