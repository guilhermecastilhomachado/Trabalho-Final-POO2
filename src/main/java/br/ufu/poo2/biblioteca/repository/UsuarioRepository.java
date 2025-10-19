package br.ufu.poo2.biblioteca.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufu.poo2.biblioteca.model.Usuario;


public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Usuario findByEmail(String email);

}