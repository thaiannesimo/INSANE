/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.ui.rich.solution.view;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.command.SetPathLoadingSolverFilesCommand;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.persistence.PersistenceAsVtk;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.persistence.datamodelpersistence.DataModelPersistenceAsXml;
import br.ufmg.dees.insane.ui.rich.solution.SolverClass;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * Solver Interface.
 * 
 * @author Samuel Penna, Flavio Fonseca, Roque Pitangueira
 * @since 2005, last modified May 2008
 */
public class SolverInterface extends JFrame {

  private static final long serialVersionUID = 1L;

  private final Interface parent;
  private JButton loadFileButton;
  private JButton loadFileButtonVtk;
  private JButton saveToButton;
  private JButton solveButton;
  private JButton closeButton;
  private JPanel loadPanel;
  private JPanel loadSubPanel;
  private JPanel savePanel;
  private static JTextArea consoleTextArea;
  private JTextField loadPathTextField;
  private JTextField saveToPathTextField;
  private JFileChooser fileChooser = new JFileChooser();
  private final ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "xml", "dtm" }, "XML Files");
  private String path;
  private String parentPath = "";
  private String name;
  private String savePath;
  private String saveName;
  private PersistenceAsXml persistence = new PersistenceAsXml();
  private DataModelPersistenceAsXml dataModelPersistence;
  private boolean isPathSet = false;
  private Thread t2 = new Thread();
  private final SolverInterface solverInterface;
  private final ResourceBundle bundle;
  private SetPathLoadingSolverFilesCommand setPath;

  /**
   * Creates new SolverInterface.
   * 
   * @param parent the parent interface
   */
  public SolverInterface(Interface parent) {
    this.parent = parent;
    this.solverInterface = this;
    bundle = ResourceBundle.getBundle("UiRichSolution", parent.getCurrentLocale());
    setPath = new SetPathLoadingSolverFilesCommand(parent);
    initComponents();
  }

  /**
   * Inits components.
   */
  private void initComponents() {
    this.setSize(new Dimension(800, 200));
    this.setMaximumSize(new Dimension(800, 200));
    this.setMinimumSize(new Dimension(800, 200));
    this.setPreferredSize(new Dimension(800, 200));
    this.setLocation(230, 200);
    this.setResizable(false);
    this.setTitle(bundle.getString("siSolverTitle"));
    this.toFront();

    Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    loadPanel = new JPanel();
    loadSubPanel = new JPanel();
    savePanel = new JPanel();
    loadFileButton = new JButton();
    loadFileButtonVtk = new JButton();
    saveToButton = new JButton();
    loadPathTextField = new JTextField();
    saveToPathTextField = new JTextField();
    solveButton = new JButton();
    consoleTextArea = new JTextArea();
    closeButton = new JButton();

    getContentPane().setLayout(null);
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    // Load Panel
    loadPanel.setLayout(null);
    loadPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 1), bundle.getString("siLoad"), TitledBorder.DEFAULT_JUSTIFICATION,
        TitledBorder.DEFAULT_POSITION, new Font("Arial", Font.PLAIN, 12), new Color(0, 0, 0)));

    loadFileButton.setText(bundle.getString("siLoadFile"));
    loadFileButtonVtk.setText(bundle.getString("siLoadFileVtk"));
    loadFileButton.setFont(new Font("Arial", Font.PLAIN, 12));
    loadPanel.add(loadFileButton);
    loadFileButton.setBounds(10, 20, 90, 23);
    loadFileButtonVtk.setFont(new Font("Arial", Font.PLAIN, 12));
    loadSubPanel.add(loadFileButtonVtk);
    loadSubPanel.setBounds(10, 20, 90, 23);
    loadPanel.add(loadSubPanel, BorderLayout.LINE_START);

    loadFileButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        persistence = new PersistenceAsXml();
        // dataModelPersistence = new DataModelPersistenceAsXml();
        fileChooser = new JFileChooser();
        fileChooser.setFileFilter(filter);
        fileChooser.setFont(new Font("Arial", Font.PLAIN, 12));

        int width = (int) Toolkit.getDefaultToolkit().getScreenSize().getWidth() * 7 / 10;
        int height = (int) Toolkit.getDefaultToolkit().getScreenSize().getHeight() * 7 / 10;
        fileChooser.setPreferredSize(new Dimension(width, height));
        fileChooser.setCurrentDirectory(new File(getPath()));

        if (path != null) {
          fileChooser.setSelectedFile(new File(path));
        }
        
        switch (buttonLabel) {
          
          case "Load file (default)":
            persistence = new PersistenceAsXml();
            retVal = fileChooser.showDialog(solverInterface, bundle.getString("siLoadFile"));
            break;
            
          case "Carregar arquivo (padrão)":
            persistence = new PersistenceAsXml();
            retVal = fileChooser.showDialog(solverInterface, bundle.getString("siLoadFile"));
            break;
            
          case "Load file (VTK)":
            persistence = new PersistenceAsVtk();
            retVal = fileChooser.showDialog(solverInterface, bundle.getString("siLoadFileVtk"));
            break;
            
          case "Carregar arquivo (VTK)":
            persistence = new PersistenceAsVtk();
            retVal = fileChooser.showDialog(solverInterface, bundle.getString("siLoadFileVtk"));
            break;
            
          default:
            persistence = new PersistenceAsXml();
            retVal = fileChooser.showDialog(solverInterface, bundle.getString("siLoadFile"));
            break;
        }
        
        if (retVal == JFileChooser.APPROVE_OPTION) {
          // Getting the file name
          String s = fileChooser.getSelectedFile().getName();

          // Getting the file extension
          String ext = new String();
          int i = s.lastIndexOf('.');
          if (i > 0 && i < s.length() - 1) {
            ext = s.substring(i + 1).toLowerCase();
          }
          // Comparing the extension
          if (!ext.equals("xml") && !ext.equals("dtm")) {
            s = s + ".xml";
            File file = fileChooser.getSelectedFile();
            // Changing the file in case of no good extensions
            fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
          }
        }
        if (fileChooser.getSelectedFile() != null && !fileChooser.getSelectedFile().getName().endsWith(".dtm")) {
          path = fileChooser.getSelectedFile().getAbsolutePath();
          parentPath = fileChooser.getSelectedFile().getParent();
          name = fileChooser.getSelectedFile().getName();
          saveToPathTextField.setText(parentPath);
          loadPathTextField.setText(path);
          try {
            persistence.fillInsaneFromFile(path);
          } catch (Exception e) {
            e.printStackTrace();
          }
        } else if (fileChooser.getSelectedFile() != null && fileChooser.getSelectedFile().getName().endsWith(".dtm")) {
          path = fileChooser.getSelectedFile().getAbsolutePath();
          parentPath = fileChooser.getSelectedFile().getParent();
          name = fileChooser.getSelectedFile().getName();
          saveToPathTextField.setText(parentPath);
          loadPathTextField.setText(path);

          try {
            dataModelPersistence = new DataModelPersistenceAsXml();
            dataModelPersistence.fillDataModelFromFile(path);
          } catch (Exception e) {
            e.printStackTrace();
          }

        }
        // InsaneInterface.setSolverPath(parentPath);
      }
    });
    
    loadFileButton.addActionListener(new MyListener(bundle.getString("siLoadFile"))); 
    loadFileButtonVtk.addActionListener(new MyListener(bundle.getString("siLoadFileVtk")));
    
    loadPathTextField.setText("");
    loadPanel.add(loadPathTextField);
    loadPathTextField.setBounds(110, 20, 615, 25);

    getContentPane().add(loadPanel);
    loadPanel.setBounds(5, 2, 735, 60);

    // Save Panel
    savePanel.setLayout(null);
    savePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 1), bundle.getString("siSave"), TitledBorder.DEFAULT_JUSTIFICATION,
        TitledBorder.DEFAULT_POSITION, new Font("Arial", Font.PLAIN, 12), new Color(0, 0, 0)));

    saveToButton.setText(bundle.getString("siSaveTo"));
    saveToButton.setFont(new Font("Arial", Font.PLAIN, 12));
    savePanel.add(saveToButton);
    saveToButton.setBounds(10, 20, 90, 23);
    saveToButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        fileChooser = new JFileChooser();
        if (name != null) {
          String aux = name.replace(".xml", "");
          fileChooser.setSelectedFile(new File(aux));
        }
        fileChooser.setFont(new Font("Arial", Font.PLAIN, 12));
        int retVal = fileChooser.showDialog(solverInterface, bundle.getString("siSetFile"));
        if (retVal == JFileChooser.APPROVE_OPTION) {
          // Getting the file name
          String s = fileChooser.getSelectedFile().getName();

          // Getting the file extension
          String ext = new String();
          int i = s.lastIndexOf('.');
          if (i > 0 && i < s.length() - 1) {
            ext = s.substring(i + 1).toLowerCase();
          }
          // Comparing the extension
          if (!ext.equals("xml")) {
            s = s + ".xml";
            File file = fileChooser.getSelectedFile();
            // Changing the file in case of no good extensions
            fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
          }
        }
        if (fileChooser.getSelectedFile() != null) {
          savePath = fileChooser.getSelectedFile().getParent();
          saveName = fileChooser.getSelectedFile().getName();
          saveToPathTextField.setText(savePath);
          if (savePath != "") {
            isPathSet = true;
          }
        }
      }
    });

    saveToPathTextField.setText("");
    savePanel.add(saveToPathTextField);
    saveToPathTextField.setBounds(110, 20, 615, 25);

    getContentPane().add(savePanel);
    savePanel.setBounds(5, 60, 735, 60);

    // Buttons Solve and Close
    solveButton.setText(bundle.getString("siSolve"));
    solveButton.setFont(new Font("Arial", Font.PLAIN, 12));
    getContentPane().add(solveButton);
    solveButton.setBounds(272, 130, 100, 23);
    solveButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        if (!isPathSet) {
          savePath = parentPath;
          saveName = name;
        }
        setPath.setLastFolderPath(path);
        setPath.execute();
        solve();
      }
    });

    closeButton.setText(bundle.getString("siClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 12));
    getContentPane().add(closeButton);
    closeButton.setBounds(373, 130, 73, 23);
    closeButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        close(event);
      }
    });
  }

  /**
   * Closes.
   * 
   * @param event ActionEvent
   */
  @SuppressWarnings("deprecation")
  public void close(ActionEvent event) {
    if (t2.isAlive()) {
      t2.stop();
    }
    this.dispose();
  }

  /**
   * Approved perform.
   */
  public void approvedPerform() {
  }

  /**
   * Solves.
   */
  private void solve() {
    if (path != null && !(path.endsWith(".dtm"))) {
      String aux = saveName.replace(".xml", "");
      persistence.setPath(savePath);
      persistence.setSubPath(aux);
      persistence.setFileName(aux);

      // The csv path
      File csvDirectoryPath = new File(persistence.getPath() + File.separator + aux + "-csv-results");
      csvDirectoryPath.mkdir();
      persistence.setCsvPath(csvDirectoryPath.getAbsolutePath());
      persistence.setCsvBaseFileName(aux);
      persistence.fillCsvFilesFromInputData();

      final ShowConsoleWriter console = new ShowConsoleWriter(parent, persistence);
      SolverClass solver = new SolverClass(this.parent, persistence);
      Thread t1 = new Thread(console);
      t2 = new Thread(solver);
      console.setCurrentThread(t2);
      t1.start();
      t2.start();
      Thread n = new Thread() {
        @Override
        public void run() {
          long startTime = System.currentTimeMillis();
          String str = bundle.getString("siStartSolve");
          console.getConsole().getTextArea().append(str + "\n\n");
          while (t2.isAlive()) {
            try {
              sleep(100);
            } catch (InterruptedException e) {
              e.printStackTrace();
            }
          }
          long endTime = System.currentTimeMillis();
          double dif = (endTime - startTime) / 1000.0;
          console.getConsole().getTextArea().append("\n" + bundle.getString("siSolvedIn") + " " + dif + " " + bundle.getString("siSeconds"));
          console.getConsole().getTextArea().append("\n" + bundle.getString("siEndSolve"));
          console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().setValue(console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().getMaximum());
        }
      };
      n.start();
    } else {
      JLabel message = new JLabel();
      message.setFont(new Font("Arial", 0, 12));
      message.setText(bundle.getString("siMustSetFile"));
      JOptionPane.showMessageDialog(this, message, bundle.getString("gmError"), JOptionPane.WARNING_MESSAGE);
    }
  }

  /**
   * Reads the Insane.properties file and returns the specified Locale. If there is an error reading the file, returns the system default Locale.
   * 
   * @return The Locale specified in the properties file.
   */
  public String getPath() {
    String aux = "";
    try {
      String userPath = System.getProperty("user.home");
      File insanePath = new File(userPath, ".insane");
      if (!insanePath.exists()) {
        insanePath.mkdir();
      }
      FileInputStream in = new FileInputStream(new File(insanePath, "Insane.path2"));
      Properties p = new Properties();
      p.load(in);
      aux = p.getProperty("SolverPath");
      if (aux.equals("default") || aux == null) {
        aux = "user.home";
      }

    } catch (Exception e) {
      aux = "user.home";
    }
    return aux;
  }

  /**
   * .
   * @return the savePath
   */
  public String getSavePath() {
    return savePath;
  }

  /**
   * .
   * @param savePath the savePath to set
   */
  public void setSavePath(String savePath) {
    this.savePath = savePath;
  }

  /**
   * .
   * @return the saveName
   */
  public String getSaveName() {
    return saveName;
  }

  /**
   * .
   * @param saveName the saveName to set
   */
  public void setSaveName(String saveName) {
    this.saveName = saveName;
  }

  /**
   * .
   * @return the persistence
   */
  public PersistenceAsXml getPersistence() {
    return persistence;
  }

  /**
   * .
   * @param persistence the persistence to set
   */
  public void setPersistence(PersistenceAsXml persistence) {
    this.persistence = persistence;
  }

  /**
   * .
   * @return the consoleTextArea
   */
  public static JTextArea getConsoleTextArea() {
    return consoleTextArea;
  }

  /**
   * .
   * @param consoleTextArea the consoleTextArea to set
   */
  public static void setConsoleTextArea(JTextArea consoleTextArea) {
    SolverInterface.consoleTextArea = consoleTextArea;
  }

}
