package br.ufu.poo2.biblioteca.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import br.ufu.poo2.biblioteca.model.Usuario;
import br.ufu.poo2.biblioteca.repository.UsuarioRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("=== TENTATIVA DE LOGIN ===");
        System.out.println("Buscando usuário com email: " + username);

        try {
            Usuario usuario = usuarioRepository.findByEmail(username);
            if (usuario == null) {
                System.out.println("ERRO: Usuário não encontrado no banco: " + username);
                System.out.println("Total de usuários no banco: " + usuarioRepository.count());

                // Lista todos os emails para debug
                usuarioRepository.findAll().forEach(u ->
                    System.out.println("Email no banco: '" + u.getEmail() + "'")
                );

                throw new UsernameNotFoundException("Usuário não encontrado: " + username);
            }

            System.out.println("SUCESSO: Usuário encontrado!");
            System.out.println("- Nome: " + usuario.getNome());
            System.out.println("- Email: " + usuario.getEmail());
            System.out.println("- Tipo: " + usuario.getTipoUsuario());
            System.out.println("- Senha hash: " + usuario.getSenha().substring(0, 10) + "...");

            return new CustomUserDetails(usuario);

        } catch (Exception e) {
            System.err.println("ERRO na busca do usuário: " + e.getMessage());
            e.printStackTrace();
            throw new UsernameNotFoundException("Erro ao buscar usuário: " + username, e);
        }
    }
}