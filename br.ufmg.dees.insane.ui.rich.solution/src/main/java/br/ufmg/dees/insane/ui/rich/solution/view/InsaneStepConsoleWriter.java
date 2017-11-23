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

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Observable;
import java.util.Observer;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.analysismodel.ThermoStructuralAm;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.DynamicEquilibriumPath;
import br.ufmg.dees.insane.solution.DynamicNonLinearSolution;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.ThermalEquilibriumPath;

/**
 * A class representing InsaneStepConsoleWriter.
 * 
 * @author Samuel Penna, Flavio Fonseca
 * @since 2006, last modified May 2008
 */
public class InsaneStepConsoleWriter extends JFrame implements Observer {

  private static final long serialVersionUID = 1L;
  private JButton closeButton;
  private JLabel jLabel1;
  private JPanel jPanel1;
  private JScrollPane textAreaScrollPane;
  private JTextArea textArea;
  private int cont;
  private final Interface parent;
  private ResourceBundle bundle;
  private Thread currentThread;

  /**
   * The method return the getCurrentThread.
   * 
   * @return the currentThread
   */
  public Thread getCurrentThread() {
    return currentThread;
  }

  /**
   * The method sets the Thread.
   * 
   * @param currentThread the currentThread to set
   */
  public void setCurrentThread(Thread currentThread) {
    this.currentThread = currentThread;
  }

  /**
   * Creates new form ConsoleWriter.
   * 
   * @param parent The parent interface
   */
  public InsaneStepConsoleWriter(Interface parent) {
    this.parent = parent;
    initComponents();
    cont = 0;
  }

  /**
   * This method is called from within the constructor to initialize the form.
   */
  private void initComponents() {

    bundle = ResourceBundle.getBundle("UiRichSolution", parent.getCurrentLocale());
    
    this.setTitle(bundle.getString("swConsoleWriter"));
    Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    this.setSize(new Dimension(655, 340));
    this.setMaximumSize(new Dimension(655, 340));
    this.setMinimumSize(new Dimension(655, 340));
    this.setPreferredSize(new Dimension(655, 340));
    this.setResizable(false);
    this.toFront();

    jPanel1 = new JPanel();
    textAreaScrollPane = new JScrollPane();
    textArea = new JTextArea();
    closeButton = new JButton();
    jLabel1 = new JLabel();

    getContentPane().setLayout(null);

    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    jPanel1.setLayout(new GridLayout());

    jPanel1.setBorder(BorderFactory.createTitledBorder(bundle.getString("swConsole")));
    textAreaScrollPane.setBackground(new Color(0, 0, 0));
    textAreaScrollPane.setForeground(new Color(0, 255, 0));

    textArea.setBackground(new Color(0, 0, 0));
    textArea.setColumns(20);
    textArea.setForeground(new Color(0, 255, 0));
    textArea.setRows(5);
    textAreaScrollPane.setViewportView(textArea);

    jPanel1.add(textAreaScrollPane);

    getContentPane().add(jPanel1);
    jPanel1.setBounds(10, 25, 635, 250);

    closeButton.setText(bundle.getString("siClose"));
    closeButton.setFont(new Font("Arial", 0, 14));
    getContentPane().add(closeButton);
    closeButton.setBounds(280, 280, 70, 23);
    closeButton.addActionListener(new ActionListener() {
      @SuppressWarnings("deprecation")
      public void actionPerformed(ActionEvent event) {
        close(event);
        currentThread.stop();
      }
    });

    jLabel1.setFont(new Font("Arial", 0, 14));
    jLabel1.setForeground(new Color(51, 51, 51));
    jLabel1.setText(bundle.getString("swStepWriter"));
    getContentPane().add(jLabel1);
    jLabel1.setBounds(420, 5, 190, 14);

  }

  /**
   * Closes window.
   * 
   * @param event ActionEvent
   */
  public void close(ActionEvent event) {
    this.dispose();
  }

  @Override
  public void update(Observable o, Object arg) {
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.000000000E00");
    DecimalFormat fmt2 = new DecimalFormat();
    fmt2.applyPattern("000");

    String s = "";

    if (arg instanceof StaticEquilibriumPath) {
      String nbStep = String.valueOf(fmt2.format(((StaticEquilibriumPath) arg).getStep().getLabel()));

      s = "";
      // double startStepTime = 0.0;
      if (cont == 0) {
        // startStepTime = System.currentTimeMillis();
        s += bundle.getString("swStaticEqPath") + " \n\n";
      }

      if (((StaticEquilibriumPath) arg).getStep().getLabel() == 0) {
        s += bundle.getString("gmFile") + " \"" + "-STEP-" + nbStep + "\" " + bundle.getString("swSuccessSaved")
            + "\n\n";

        // s += bundle.getString("gmFile") + " \"" +
        // PersistenceAsXML.getFileName() + "-STEP-" + nbStep + "\" " +
        // bundle.getString("swSuccessSaved") + "\n\n";
      }

      s += bundle.getString("swStep") + "-" + nbStep;
      s += "     " + bundle.getString("swLoadFactor") + "="
          + String.valueOf(fmt.format(((StaticEquilibriumPath) arg).getStep().getLoadFactorTotal()));
      s += "     " + bundle.getString("swIteration") + "-"
          + String.valueOf(fmt2.format(((StaticEquilibriumPath) arg).getStep().getCurrentIteration()));
      s += "     " + bundle.getString("swError") + "="
          + String.valueOf(fmt.format(((StaticEquilibriumPath) arg).getStep().getCurrentError()));
      s += "\n";

      if (((StaticEquilibriumPath) arg).getStep().getConvergence()) {
        // double endStepTime = System.currentTimeMillis();
        // double stepTime = endStepTime-startStepTime;
        s += "*** " + bundle.getString("swConvergence") + " ***\n";
        s += bundle.getString("gmFile") + " \"" + "STEP-" + nbStep + "\" " + bundle.getString("swSuccessSaved")
            + "\n\n";
        // + " Time: "+stepTime+"\n\n";
        // s += bundle.getString("gmFile") + " \"" +
        // PersistenceAsXML.getFileName() + "-STEP-" + nbStep + "\" " +
        // bundle.getString("swSuccessSaved") + "\n\n";
      }

      this.textAreaScrollPane.getVerticalScrollBar().setValue(textArea.getHeight() + 50);
      this.textArea.append(s);
      cont++;

      try {
        Thread.sleep(25);
      } catch (InterruptedException e) {
        e.printStackTrace();
      }

    } else if (arg instanceof DynamicNonLinearSolution) {
      String nbStep = String.valueOf(fmt2.format(((DynamicEquilibriumPath) arg).getCurrentStep()));
      String nbLc = ((DynamicEquilibriumPath) arg).getLoadCombination().getLabel();

      s = "";
      if (cont == 0) {
        s += bundle.getString("swNonLinearDynamicEqPath") + " \n\n";
      }

      if (((DynamicEquilibriumPath) arg).getCurrentStep() == 0) {
        s += bundle.getString("gmFile") + " \"" + "STEP-" + nbStep + "\" " + bundle.getString("swSuccessSaved")
            + "\n\n";

        // s += bundle.getString("gmFile") + " \"" +
        // PersistenceAsXML.getFileName() + "-STEP-" + nbStep + "\" " +
        // bundle.getString("swSuccessSaved") + "\n\n";
      }

      if (((DynamicNonLinearSolution) arg).getCurrentIteration() == 1) {
        s += bundle.getString("swLoadComb") + " " + bundle.getString("swNo") + " " + nbLc;
        s += "\t" + bundle.getString("swStep") + "-" + nbStep;
        s += "\n";
      }

      if (((DynamicNonLinearSolution) arg).getCurrentIteration() != 0) {
        s += bundle.getString("swIteration") + "-"
            + String.valueOf(fmt2.format(((DynamicNonLinearSolution) arg).getCurrentIteration()));
        s += "\t" + bundle.getString("swError") + "="
            + String.valueOf(fmt.format(((DynamicNonLinearSolution) arg).getError()));
        s += "\n";
      }

      if (((DynamicNonLinearSolution) arg).getConvergence()
          && ((DynamicNonLinearSolution) arg).getCurrentIteration() == 0) {
        s += "*** " + bundle.getString("swConvergence") + " ***\n";
        s += bundle.getString("gmFile") + " \"" + "-STEP-" + nbStep + "\" " + bundle.getString("swSuccessSaved")
            + "\n\n";

        // s += bundle.getString("gmFile") + " \"" +
        // PersistenceAsXML.getFileName() + "-STEP-" + nbStep + "\" " +
        // bundle.getString("swSuccessSaved") + "\n\n";
      }

      this.textAreaScrollPane.getVerticalScrollBar().setValue(textArea.getHeight() + 50);
      this.textArea.append(s);
      cont++;

    } else if (arg instanceof DynamicEquilibriumPath) {
      String nbLc = ((DynamicEquilibriumPath) arg).getLoadCombination().getLabel();

      s = "";
      if (cont == 0) {
        s += bundle.getString("swDynamicEqPath") + " \n\n";
      }

      s += bundle.getString("swLoadComb") + " " + bundle.getString("swNo") + " " + nbLc;
      
      String nbStep = String.valueOf(fmt2.format(((DynamicEquilibriumPath) arg).getCurrentStep()));
      s += "\t" + bundle.getString("swStep") + "-" + nbStep;
      s += "\n";
      s += bundle.getString("gmFile") + " \"" + "STEP-" + nbStep + "\" " + bundle.getString("swSuccessSaved") + "\n\n";

      this.textAreaScrollPane.getVerticalScrollBar().setValue(textArea.getHeight() + 50);
      this.textArea.append(s);
      cont++;

    } else if (arg instanceof ThermalEquilibriumPath) {
      String nbLc = ((ThermalEquilibriumPath) arg).getLoadCombination().getLabel();

      s = "";
      if (cont == 0) {
        s += bundle.getString("swThermalEqPath") + " \n\n";
      }

      s += bundle.getString("swLoadComb") + " " + bundle.getString("swNo") + " " + nbLc;
      
      String nbStep = String.valueOf(fmt2.format(((ThermalEquilibriumPath) arg).getCurrentStep()));
      s += "\t" + bundle.getString("swStep") + "-" + nbStep;
      s += "\n";
      s += bundle.getString("gmFile") + " \"" + "STEP-" + nbStep + "\" " + bundle.getString("swSuccessSaved") + "\n\n";

      this.textAreaScrollPane.getVerticalScrollBar().setValue(textArea.getHeight() + 50);
      this.textArea.append(s);
      cont++;
      
      
    } else if (arg instanceof ModalVibration) {
      s = "";
      if (cont == 0) {
        s += bundle.getString("swModalVibration") + " \n";
        s += bundle.getString("swSolvingFor") + " " + ((ModalVibration) arg).getNumberOfModes() + " "
            + bundle.getString("swVibrationModes") + "\n";
      }
      s += bundle.getString("gmFile") + "\"" + "MODE-" + fmt2.format(((ModalVibration) arg).getCurrentMode()) + "\" "
          + bundle.getString("swSuccessSaved") + "\n";

      this.textAreaScrollPane.getVerticalScrollBar().setValue(textArea.getHeight() + 50);
      this.textArea.append(s);
      cont++;

    } else if (o instanceof GFemModel) {
      s = bundle.getString("swSteadyState") + " \n";
      this.textAreaScrollPane.getVerticalScrollBar().setValue(textArea.getHeight() + 50);
      this.textArea.append(s);
      cont++;
    } else if (o instanceof FemModel) {
      FemModel model = (FemModel) o;
      if (model.getGlobalAnalysisModel() instanceof ThermoStructuralAm) {
        ThermoStructuralAm am = (ThermoStructuralAm)model.getGlobalAnalysisModel();
        s = bundle.getString("swSteadyState") + " \n";
        s += bundle.getString("swSolvingFor") + " " + bundle.getString("swLoadComb") + " ";
        if (am.isActivePhysicsThermal()) {
          s += bundle.getString("swThermal") + " \n";
        } else {
          s += bundle.getString("swStructural") + " \n";
        }
      }
      
    } else {
      s = bundle.getString("swSteadyState") + " \n";
      s += bundle.getString("swSolvingFor") + " " + bundle.getString("swLoadComb") + " " + bundle.getString("swNo")
          + " " + ((Model) o).getLoadCombinationsList().get(cont).getLabel() + "\n";
      s += bundle.getString("gmFile") + " \"" + "LoadComb" + ((Model) o).getLoadCombinationsList().get(cont).getLabel()
          + "\" " + bundle.getString("swSuccessSaved") + "\n\n";

      this.textAreaScrollPane.getVerticalScrollBar().setValue(textArea.getHeight() + 50);
      this.textArea.append(s);
      cont++;
    }
  }

  /**
   * .
   * @return the textAreaScrollPane
   */
  public JScrollPane getTextAreaScrollPane() {
    return textAreaScrollPane;
  }

  /**
   * .
   * @param textAreaScrollPane the textAreaScrollPane to set
   */
  public void setTextAreaScrollPane(JScrollPane textAreaScrollPane) {
    this.textAreaScrollPane = textAreaScrollPane;
  }

  /**
   * .
   * @return the textArea
   */
  public JTextArea getTextArea() {
    return textArea;
  }

  /**
   * .
   * @param textArea the textArea to set
   */
  public void setTextArea(JTextArea textArea) {
    this.textArea = textArea;
  }

}
