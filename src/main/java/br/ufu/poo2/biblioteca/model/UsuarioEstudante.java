package br.ufu.poo2.biblioteca.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Estudante")
public class UsuarioEstudante extends Usuario {

    public UsuarioEstudante() {
        super();
    }

    public UsuarioEstudante(String nome, String email, String senha) {
        super(nome, email, senha, TipoUsuario.Estudante);
    }
}
