package br.ufu.poo2.biblioteca.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import br.ufu.poo2.biblioteca.model.Livro;
import br.ufu.poo2.biblioteca.model.Usuario;
import br.ufu.poo2.biblioteca.model.UsuarioAdministrador;
import br.ufu.poo2.biblioteca.model.UsuarioEstudante;
import br.ufu.poo2.biblioteca.model.UsuarioProfessor;
import br.ufu.poo2.biblioteca.repository.LivroRepository;
import br.ufu.poo2.biblioteca.repository.UsuarioRepository;

@Component
public class Bootstrap {
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private LivroRepository livroRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        // Verifica se os dados já existem antes de criar
        if (usuarioRepository.count() > 0) {
            System.out.println("💡 Dados já existem no banco, pulando inicialização...");
            return;
        }

        System.out.println("=== BOOTSTRAP INICIANDO ===");

        criarUsuarios();
        criarLivros();

        System.out.println("=== BOOTSTRAP CONCLUÍDO ===");
        System.out.println("Total de usuários criados: " + usuarioRepository.count());
        System.out.println("Total de livros criados: " + livroRepository.count());
    }

    private void criarUsuarios() {
        try {
            // Administrador principal
            Usuario admin = new UsuarioAdministrador();
            admin.setEmail("admin@ufu.br");
            admin.setSenha(passwordEncoder.encode("admin"));
            admin.setNome("Administrador");
            usuarioRepository.save(admin);
            System.out.println("✅ Admin criado: " + admin.getEmail());

            // Professores
            Usuario professor1 = new UsuarioProfessor();
            professor1.setEmail("prof.silva@ufu.br");
            professor1.setSenha(passwordEncoder.encode("123456"));
            professor1.setNome("Prof. João Silva");
            usuarioRepository.save(professor1);

            Usuario professor2 = new UsuarioProfessor();
            professor2.setEmail("prof.oliveira@ufu.br");
            professor2.setSenha(passwordEncoder.encode("123456"));
            professor2.setNome("Profa. Maria Oliveira");
            usuarioRepository.save(professor2);

            // Estudantes
            Usuario estudante1 = new UsuarioEstudante();
            estudante1.setEmail("ana.costa@ufu.br");
            estudante1.setSenha(passwordEncoder.encode("123456"));
            estudante1.setNome("Ana Costa");
            usuarioRepository.save(estudante1);

            Usuario estudante2 = new UsuarioEstudante();
            estudante2.setEmail("carlos.santos@ufu.br");
            estudante2.setSenha(passwordEncoder.encode("123456"));
            estudante2.setNome("Carlos Santos");
            usuarioRepository.save(estudante2);

            System.out.println("✅ Usuários criados com sucesso!");

        } catch (Exception e) {
            System.err.println("❌ Erro ao criar usuários: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void criarLivros() {
        try {
            // Lista expandida de livros para alcançar 100+
            String[][] livrosData = {
                // Literatura Clássica
                {"Dom Casmurro", "Machado de Assis", "9788525406958", "Literatura", "15"},
                {"O Cortiço", "Aluísio Azevedo", "9788544001059", "Literatura", "12"},
                {"Iracema", "José de Alencar", "9788544001066", "Literatura", "10"},
                {"O Guarani", "José de Alencar", "9788544001073", "Literatura", "8"},
                {"Senhora", "José de Alencar", "9788544001080", "Literatura", "9"},
                {"Memórias Póstumas de Brás Cubas", "Machado de Assis", "9788544001097", "Literatura", "14"},
                {"Quincas Borba", "Machado de Assis", "9788544001103", "Literatura", "11"},
                {"Helena", "Machado de Assis", "9788544001110", "Literatura", "7"},
                {"A Mão e a Luva", "Machado de Assis", "9788544001127", "Literatura", "6"},
                {"Ressurreição", "Machado de Assis", "9788544001134", "Literatura", "5"},

                // Literatura Brasileira Moderna
                {"Capitães da Areia", "Jorge Amado", "9788535914456", "Literatura", "18"},
                {"Gabriela, Cravo e Canela", "Jorge Amado", "9788535914463", "Literatura", "16"},
                {"Tieta do Agreste", "Jorge Amado", "9788535914470", "Literatura", "12"},
                {"Dona Flor e Seus Dois Maridos", "Jorge Amado", "9788535914487", "Literatura", "14"},
                {"O Auto da Compadecida", "Ariano Suassuna", "9788520925188", "Teatro", "20"},
                {"A Hora da Estrela", "Clarice Lispector", "9788571644144", "Literatura", "13"},
                {"Água Viva", "Clarice Lispector", "9788571644151", "Literatura", "9"},
                {"Perto do Coração Selvagem", "Clarice Lispector", "9788571644168", "Literatura", "8"},
                {"Laços de Família", "Clarice Lispector", "9788571644175", "Literatura", "11"},
                {"A Paixão Segundo G.H.", "Clarice Lispector", "9788571644182", "Literatura", "7"},

                // Literatura Internacional
                {"1984", "George Orwell", "9788535914500", "Ficção", "25"},
                {"A Revolução dos Bichos", "George Orwell", "9788535914517", "Ficção", "22"},
                {"O Pequeno Príncipe", "Antoine de Saint-Exupéry", "9788535914524", "Infantil", "30"},
                {"Cem Anos de Solidão", "Gabriel García Márquez", "9788535914531", "Literatura", "18"},
                {"Dom Quixote", "Miguel de Cervantes", "9788535914548", "Literatura", "12"},
                {"Hamlet", "William Shakespeare", "9788535914555", "Teatro", "15"},
                {"Romeu e Julieta", "William Shakespeare", "9788535914562", "Teatro", "17"},
                {"Macbeth", "William Shakespeare", "9788535914579", "Teatro", "14"},
                {"Othello", "William Shakespeare", "9788535914586", "Teatro", "13"},
                {"Rei Lear", "William Shakespeare", "9788535914593", "Teatro", "11"},

                // Ficção Científica e Fantasia
                {"Dune", "Frank Herbert", "9788535914600", "Ficção Científica", "20"},
                {"Fundação", "Isaac Asimov", "9788535914617", "Ficção Científica", "18"},
                {"Eu, Robô", "Isaac Asimov", "9788535914624", "Ficção Científica", "16"},
                {"O Hobbit", "J.R.R. Tolkien", "9788535914631", "Fantasia", "25"},
                {"O Senhor dos Anéis: A Sociedade do Anel", "J.R.R. Tolkien", "9788535914648", "Fantasia", "22"},
                {"O Senhor dos Anéis: As Duas Torres", "J.R.R. Tolkien", "9788535914655", "Fantasia", "20"},
                {"O Senhor dos Anéis: O Retorno do Rei", "J.R.R. Tolkien", "9788535914662", "Fantasia", "19"},
                {"Harry Potter e a Pedra Filosofal", "J.K. Rowling", "9788535914679", "Fantasia", "28"},
                {"Harry Potter e a Câmara Secreta", "J.K. Rowling", "9788535914686", "Fantasia", "26"},
                {"Harry Potter e o Prisioneiro de Azkaban", "J.K. Rowling", "9788535914693", "Fantasia", "24"},

                // Ciências e Tecnologia
                {"Uma Breve História do Tempo", "Stephen Hawking", "9788535914700", "Ciência", "15"},
                {"Cosmos", "Carl Sagan", "9788535914717", "Ciência", "18"},
                {"O Gene Egoísta", "Richard Dawkins", "9788535914724", "Ciência", "12"},
                {"Sapiens", "Yuval Noah Harari", "9788535914731", "História", "25"},
                {"Homo Deus", "Yuval Noah Harari", "9788535914748", "História", "22"},
                {"21 Lições para o Século 21", "Yuval Noah Harari", "9788535914755", "História", "20"},
                {"A Origem das Espécies", "Charles Darwin", "9788535914762", "Ciência", "10"},
                {"Física Quântica", "Max Planck", "9788535914779", "Física", "8"},
                {"Teoria da Relatividade", "Albert Einstein", "9788535914786", "Física", "12"},
                {"Princípios Matemáticos", "Isaac Newton", "9788535914793", "Matemática", "6"},

                // Filosofia e Sociologia
                {"A República", "Platão", "9788535914800", "Filosofia", "12"},
                {"Ética a Nicômaco", "Aristóteles", "9788535914817", "Filosofia", "10"},
                {"Discurso do Método", "René Descartes", "9788535914824", "Filosofia", "8"},
                {"Crítica da Razão Pura", "Immanuel Kant", "9788535914831", "Filosofia", "6"},
                {"O Contrato Social", "Jean-Jacques Rousseau", "9788535914848", "Filosofia", "9"},
                {"Assim Falou Zaratustra", "Friedrich Nietzsche", "9788535914855", "Filosofia", "11"},
                {"O Ser e o Tempo", "Martin Heidegger", "9788535914862", "Filosofia", "7"},
                {"Vigiar e Punir", "Michel Foucault", "9788535914879", "Sociologia", "13"},
                {"A Ética Protestante", "Max Weber", "9788535914886", "Sociologia", "10"},
                {"O Capital", "Karl Marx", "9788535914893", "Economia", "8"},

                // História
                {"História Geral do Brasil", "Boris Fausto", "9788535914900", "História", "20"},
                {"Casa-Grande & Senzala", "Gilberto Freyre", "9788535914917", "História", "15"},
                {"Raízes do Brasil", "Sérgio Buarque de Holanda", "9788535914924", "História", "18"},
                {"Formação do Brasil Contemporâneo", "Caio Prado Júnior", "9788535914931", "História", "12"},
                {"Os Donos do Poder", "Raymundo Faoro", "9788535914948", "História", "10"},
                {"História da Riqueza do Homem", "Leo Huberman", "9788535914955", "História", "14"},
                {"Declínio e Queda do Império Romano", "Edward Gibbon", "9788535914962", "História", "8"},
                {"A Guerra do Peloponeso", "Tucídides", "9788535914979", "História", "6"},
                {"Anais", "Tácito", "9788535914986", "História", "5"},
                {"História de Roma", "Tito Lívio", "9788535914993", "História", "7"},

                // Administração e Negócios
                {"Pai Rico, Pai Pobre", "Robert Kiyosaki", "9788535915000", "Negócios", "25"},
                {"Como Fazer Amigos e Influenciar Pessoas", "Dale Carnegie", "9788535915017", "Autoajuda", "22"},
                {"O Monge e o Executivo", "James C. Hunter", "9788535915024", "Negócios", "18"},
                {"Quem Mexeu no Meu Queijo?", "Spencer Johnson", "9788535915031", "Negócios", "20"},
                {"Good to Great", "Jim Collins", "9788535915048", "Negócios", "16"},
                {"Built to Last", "Jim Collins", "9788535915055", "Negócios", "14"},
                {"A Startup Enxuta", "Eric Ries", "9788535915062", "Negócios", "19"},
                {"O Dilema da Inovação", "Clayton Christensen", "9788535915079", "Negócios", "15"},
                {"Freakonomics", "Steven Levitt", "9788535915086", "Economia", "17"},
                {"Superfreakonomics", "Steven Levitt", "9788535915093", "Economia", "16"},

                // Tecnologia e Programação
                {"Clean Code", "Robert C. Martin", "9788535915100", "Tecnologia", "22"},
                {"Code Complete", "Steve McConnell", "9788535915117", "Tecnologia", "18"},
                {"Design Patterns", "Gang of Four", "9788535915124", "Tecnologia", "20"},
                {"Refactoring", "Martin Fowler", "9788535915131", "Tecnologia", "16"},
                {"The Pragmatic Programmer", "Andy Hunt", "9788535915148", "Tecnologia", "19"},
                {"Introduction to Algorithms", "Cormen", "9788535915155", "Tecnologia", "15"},
                {"Structure and Interpretation", "Abelson", "9788535915162", "Tecnologia", "12"},
                {"The Art of Computer Programming", "Donald Knuth", "9788535915179", "Tecnologia", "10"},
                {"Cracking the Coding Interview", "Gayle McDowell", "9788535915186", "Tecnologia", "17"},
                {"System Design Interview", "Alex Xu", "9788535915193", "Tecnologia", "14"},

                // Psicologia e Desenvolvimento Pessoal
                {"Inteligência Emocional", "Daniel Goleman", "9788535915200", "Psicologia", "20"},
                {"Flow", "Mihaly Csikszentmihalyi", "9788535915217", "Psicologia", "16"},
                {"Mindset", "Carol Dweck", "9788535915224", "Psicologia", "18"},
                {"Pensamento Rápido e Devagar", "Daniel Kahneman", "9788535915231", "Psicologia", "15"},
                {"O Poder do Hábito", "Charles Duhigg", "9788535915248", "Psicologia", "19"},
                {"Atomic Habits", "James Clear", "9788535915255", "Autoajuda", "22"},
                {"Os 7 Hábitos", "Stephen Covey", "9788535915262", "Autoajuda", "17"},
                {"A Coragem de Ser Imperfeito", "Brené Brown", "9788535915279", "Psicologia", "14"},
                {"Nonviolent Communication", "Marshall Rosenberg", "9788535915286", "Psicologia", "13"},
                {"Man's Search for Meaning", "Viktor Frankl", "9788535915293", "Psicologia", "16"},

                // Arte e Cultura
                {"A História da Arte", "Ernst Gombrich", "9788535915300", "Arte", "12"},
                {"O Livro da Arte", "Phaidon", "9788535915317", "Arte", "10"},
                {"Ways of Seeing", "John Berger", "9788535915324", "Arte", "8"},
                {"A Obra de Arte", "Walter Benjamin", "9788535915331", "Arte", "7"},
                {"História da Música", "Paul Griffiths", "9788535915348", "Música", "11"},
                {"História do Cinema", "David Thomson", "9788535915355", "Cinema", "13"},
                {"A Linguagem Cinematográfica", "Marcel Martin", "9788535915362", "Cinema", "9"},
                {"Estética", "Georg Hegel", "9788535915379", "Arte", "6"},
                {"Crítica da Faculdade do Juízo", "Immanuel Kant", "9788535915386", "Arte", "5"},
                {"A Sociedade do Espetáculo", "Guy Debord", "9788535915393", "Cultura", "8"}
            };

            for (String[] dados : livrosData) {
                try {
                    Livro livro = new Livro();
                    livro.setTitulo(dados[0]);
                    livro.setAutor(dados[1]);
                    livro.setIsbn(dados[2]);
                    livro.setCategoria(dados[3]);
                    livro.setQuantidadeDisponivel(Integer.parseInt(dados[4]));
                    livroRepository.save(livro);
                } catch (Exception e) {
                    System.err.println("❌ Erro ao criar livro " + dados[0] + ": " + e.getMessage());
                }
            }

            System.out.println("✅ " + livrosData.length + " livros criados com sucesso!");

        } catch (Exception e) {
            System.err.println("❌ Erro ao criar livros: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
