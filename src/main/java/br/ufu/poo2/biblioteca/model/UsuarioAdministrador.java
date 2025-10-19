package br.ufu.poo2.biblioteca.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Administrador")
public class UsuarioAdministrador extends Usuario {

    public UsuarioAdministrador() {
        super();
    }

    public UsuarioAdministrador(String nome, String email, String senha) {
        super(nome, email, senha, TipoUsuario.Administrador);
    }
}
