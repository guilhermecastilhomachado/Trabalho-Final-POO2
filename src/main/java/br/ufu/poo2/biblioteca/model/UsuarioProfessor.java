package br.ufu.poo2.biblioteca.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Professor")
public class UsuarioProfessor extends Usuario {

    public UsuarioProfessor() {
        super();
    }

    public UsuarioProfessor(String nome, String email, String senha) {
        super(nome, email, senha, TipoUsuario.Professor);
    }
}