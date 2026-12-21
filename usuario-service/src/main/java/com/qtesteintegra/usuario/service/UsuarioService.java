package com.qtesteintegra.usuario.service;


import com.qtesteintegra.usuario.api.converter.UsuarioConverter;
import com.qtesteintegra.usuario.api.request.UsuarioRequestDTO;
import com.qtesteintegra.usuario.api.response.UsuarioResponseDTO;
import com.qtesteintegra.usuario.entity.UsuarioEntity;
import com.qtesteintegra.usuario.repository.UsuarioRepository;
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
