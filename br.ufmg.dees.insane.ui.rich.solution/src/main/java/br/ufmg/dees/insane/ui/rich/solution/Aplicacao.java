package br.ufmg.dees.insane.ui.rich.solution;

import org.hibernate.Session;
import org.hibernate.Transaction;

import javax.swing.*;
import java.awt.*;

public class Aplicacao {
  
  public static void main(String[] args) {
    
    JFrame frame = new JFrame("Configuração do Banco de Dados");
    frame.setSize(300, 120);
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    JPanel panel = new JPanel(new FlowLayout());

    JLabel label = new JLabel("Endereço do BD:");
    JTextField dbPathField = new JTextField(15);
    JButton saveButton = new JButton("Salvar");

    saveButton.addActionListener(e -> {
        String dbPath = dbPathField.getText();

        Session session = HibernateUtil.getSessionFactory(dbPath).openSession();
        Transaction transaction = session.beginTransaction();

        Pessoa pessoa = new Pessoa();
       // pessoa.setNome("João Silva");
        pessoa.setId(10);
        session.save(pessoa);

        transaction.commit();
        
        Pessoa saulo = session.get(Pessoa.class, 10);
        System.out.println("Id da pessoa: " +  saulo.getId());
        session.close();

        JOptionPane.showMessageDialog(frame, "Dados persistidos com sucesso!");

        frame.dispose();
    });

    panel.add(label);
    panel.add(dbPathField);
    panel.add(saveButton);

    frame.add(panel);
    frame.setVisible(true);
}

}
