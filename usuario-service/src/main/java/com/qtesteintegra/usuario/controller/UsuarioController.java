package com.qtesteintegra.usuario.controller;

import com.qtesteintegra.usuario.api.request.UsuarioRequestDTO;
import com.qtesteintegra.usuario.api.response.UsuarioResponseDTO;
import com.qtesteintegra.usuario.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(value = "/user")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @RequestMapping()
    public ResponseEntity<UsuarioResponseDTO> gravarDadosUsuario(@RequestBody UsuarioRequestDTO usuarioRequestDTO){
        return ResponseEntity.ok(usuarioService.gravarUsuario(usuarioRequestDTO));
    }

    @GetMapping()
    public ResponseEntity<UsuarioResponseDTO> buscarUsuarioPorEmail(@RequestParam("email") String email){
        return ResponseEntity.ok(usuarioService.buscaDadosUsuario(email));
    }

    @DeleteMapping()
    public ResponseEntity<Void> deletarDadosUsuario(@RequestParam("email") String email){
        usuarioService.DeleteDadosUsuario(email);
        return ResponseEntity.accepted().build();
    }

}
