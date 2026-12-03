
import javax.swing.*;
import java.awt.*;

public class TelaCadastroLivro extends JDialog {

    private final LivroDAO dao = new LivroDAO();

    private final JTextField campoTitulo = new JTextField(20);
    private final JTextField campoAutor = new JTextField(20);
    private final JTextField campoAno = new JTextField(20);

    public TelaCadastroLivro(JFrame pai, Runnable aoSalvar) {

        super(pai, "Cadastrar novo livro", true);

        setSize(400, 300);
        setLocationRelativeTo(pai);
        setLayout(new BorderLayout(10, 10));

        JPanel formulario = new JPanel(new GridLayout(3, 2, 10, 15));
        formulario.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 10, 20)
        );

        formulario.add(new JLabel("Título:"));
        formulario.add(campoTitulo);

        formulario.add(new JLabel("Autor:"));
        formulario.add(campoAutor);

        formulario.add(new JLabel("Ano:"));
        formulario.add(campoAno);

        JButton salvar = new JButton("Salvar");
        JButton cancelar = new JButton("Cancelar");

        JPanel botoes = new JPanel();
        botoes.add(salvar);
        botoes.add(cancelar);

        add(formulario, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);

        salvar.addActionListener(e -> {
            salvarLivro(aoSalvar);
        });

        cancelar.addActionListener(e -> dispose());
    }

    private void salvarLivro(Runnable aoSalvar) {
String titulo = campoTitulo.getText().trim();
String autor = campoAutor.getText().trim();

if (titulo.isBlank()) {
    JOptionPane.showMessageDialog(this, "O título é obrigatório.");
    return;
}

if (autor.isBlank()) {
    JOptionPane.showMessageDialog(this, "O autor é obrigatório.");
    return;
}

try {
    int ano = Integer.parseInt(campoAno.getText().trim());

            boolean salvo = dao.adicionarLivro(titulo, autor, ano);

            if (salvo) {
                JOptionPane.showMessageDialog(
                    this,
                    "Livro cadastrado com sucesso!"
                );

                aoSalvar.run();
                dispose();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível cadastrar o livro."
                );
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                "Informe um ano numérico válido."
            );

        } catch (LivroInvalidoException | PersistenciaException e) {
            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Erro no cadastro",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
