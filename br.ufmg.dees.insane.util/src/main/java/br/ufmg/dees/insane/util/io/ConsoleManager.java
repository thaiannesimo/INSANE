package br.ufmg.dees.insane.util.io;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Output multiple console.
 * 
 * @author Túlio Roberto Eládio Marques
 *
 */

public class ConsoleManager {
  
  public static final Map<String, ConsoleManager> consoles = new HashMap<>();
  private JTextArea textArea;
  private JFrame frame;

  // Construtor
  public ConsoleManager(String title) {
      if (consoles.containsKey(title)) {
          throw new IllegalArgumentException("Já existe um console com o título: " + title);
      }

      // Criar a janela do console
      
      
      frame = new JFrame(title);
      
      ////////////////
      Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
      frame.setIconImage(ico);
      ///////////
      
      textArea = new JTextArea();
      textArea.setEditable(false);
      JScrollPane scrollPane = new JScrollPane(textArea);

      // Configuração da janela
      frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
      frame.setSize(500, 300);
      frame.setLayout(new BorderLayout());
      frame.add(scrollPane, BorderLayout.CENTER);
      frame.setVisible(true);

      // Adicionar o console à lista global
      consoles.put(title, this);
  }

  // Método para imprimir mensagens no console
  public void println(String message) {
      textArea.append(message + "\n");
  }

  // Método para acessar um console existente pelo título
  public static ConsoleManager getConsole(String title) {
      return consoles.get(title);
  }

}
