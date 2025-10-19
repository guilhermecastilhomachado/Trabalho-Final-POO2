package br.ufu.poo2.biblioteca.service;

import br.ufu.poo2.biblioteca.model.*;
import br.ufu.poo2.biblioteca.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service para inicializar dados de exemplo no banco
 * Implementa CommandLineRunner para executar após a inicialização do Spring
 */
@Service
public class DataInitializationService implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Só inicializar dados se o banco estiver vazio
        if (usuarioRepository.count() == 0) {
            System.out.println("🔄 Inicializando dados de exemplo...");
            criarUsuarios();
            criarLivros();
            System.out.println("✅ Dados de exemplo criados com sucesso!");
        } else {
            System.out.println("ℹ️ Dados já existem no banco, pulando inicialização...");
        }
    }

    private void criarUsuarios() {
        // Senha padrão para todos os usuários
        String senhaEncriptada = passwordEncoder.encode("biblioteca123");

        // Admin
        Usuario admin = new UsuarioAdministrador();
        admin.setNome("Administrador do Sistema");
        admin.setEmail("admin@ufu.br");
        admin.setSenha(senhaEncriptada);
        usuarioRepository.save(admin);
        System.out.println("👤 Admin criado: " + admin.getEmail());

        // Estudantes
        Usuario estudante1 = new UsuarioEstudante();
        estudante1.setNome("João Silva Santos");
        estudante1.setEmail("joao.silva@estudante.ufu.br");
        estudante1.setSenha(senhaEncriptada);
        usuarioRepository.save(estudante1);

        Usuario estudante2 = new UsuarioEstudante();
        estudante2.setNome("Ana Costa Lima");
        estudante2.setEmail("ana.costa@estudante.ufu.br");
        estudante2.setSenha(senhaEncriptada);
        usuarioRepository.save(estudante2);

        // Professores
        Usuario professor1 = new UsuarioProfessor();
        professor1.setNome("Prof. Maria Oliveira");
        professor1.setEmail("maria.oliveira@professor.ufu.br");
        professor1.setSenha(senhaEncriptada);
        usuarioRepository.save(professor1);

        Usuario professor2 = new UsuarioProfessor();
        professor2.setNome("Prof. Carlos Eduardo");
        professor2.setEmail("carlos.eduardo@professor.ufu.br");
        professor2.setSenha(senhaEncriptada);
        usuarioRepository.save(professor2);

        System.out.println("👥 Usuários criados: 1 admin, 2 estudantes, 2 professores");
    }

    private void criarLivros() {
        // Livros de exemplo
        String[][] dadosLivros = {
            {"Clean Code: A Handbook of Agile Software Craftsmanship", "Robert C. Martin", "978-0132350884", "Prentice Hall", "2008", "15", "15", "15", "2.00"},
            {"Design Patterns: Elements of Reusable Object-Oriented Software", "Gang of Four", "978-0201633610", "Addison-Wesley", "1994", "10", "10", "15", "2.00"},
            {"Effective Java", "Joshua Bloch", "978-0134685991", "Addison-Wesley", "2017", "12", "12", "15", "2.00"},
            {"Spring in Action", "Craig Walls", "978-1617294945", "Manning Publications", "2018", "8", "8", "15", "2.00"},
            {"Java: The Complete Reference", "Herbert Schildt", "978-1260440232", "McGraw-Hill", "2020", "20", "20", "15", "2.00"},
            {"Algoritmos: Teoria e Prática", "Thomas H. Cormen", "978-8535236996", "Elsevier", "2012", "25", "25", "15", "2.00"},
            {"Estruturas de Dados e Algoritmos em Java", "Michael T. Goodrich", "978-8582604786", "Bookman", "2013", "18", "18", "15", "2.00"},
            {"Padrões de Projeto: Soluções Reutilizáveis", "Eric Freeman", "978-8576081746", "Alta Books", "2007", "14", "14", "15", "2.00"},
            {"Banco de Dados: Fundamentos e Modelagem", "Carlos Alberto Heuser", "978-8577807932", "Sagra Luzzatto", "2009", "22", "22", "15", "2.00"},
            {"Engenharia de Software", "Ian Sommerville", "978-8579361081", "Pearson", "2019", "16", "16", "15", "2.00"}
        };

        for (String[] dados : dadosLivros) {
            Livro livro = new Livro();
            livro.setTitulo(dados[0]);
            livro.setAutor(dados[1]);
            livro.setIsbn(dados[2]);
            livro.setEditora(dados[3]);
            livro.setAno(Integer.parseInt(dados[4]));
            livro.setQuantidadeTotal(Integer.parseInt(dados[5]));
            livro.setQuantidadeDisponivel(Integer.parseInt(dados[6]));
            livro.setPrazoEmprestimoDias(Integer.parseInt(dados[7]));
            livro.setValorMultaDiaria(Double.parseDouble(dados[8]));

            livroRepository.save(livro);
        }

        System.out.println("📚 Livros criados: " + dadosLivros.length + " títulos");
    }
}
