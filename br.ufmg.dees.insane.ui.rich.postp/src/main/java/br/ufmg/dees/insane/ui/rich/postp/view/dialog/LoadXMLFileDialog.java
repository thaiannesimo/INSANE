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

package br.ufmg.dees.insane.ui.rich.postp.view.dialog;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.command.SetPathLoadingFilesCommand;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.persistence.PersistenceHalfEdgeAsXML;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.LoadingSplashScreen;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileInputStream;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Properties;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * A class representing creation dialog on screen.<br>
 * 
 * @author Samuel Penna, Flavio Fonseca, Roque Pitangueira
 * @since September 2004, last modified May 2008
 */
public final class LoadXMLFileDialog extends JDialog {

  private static final long serialVersionUID = 1L;
  private InsaneInterface owner;
  private PostpModel postpModel;
  private StepPostp stepPostp;
  private JFileChooser fileChooser = new JFileChooser();
  private ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "xml" }, "XML Files");
  private Container container;
  // private GridBagLayout layout;
  // private GridBagConstraints constraints;
  // private JCheckBox allStepsCheckBox = new JCheckBox("");
  private JCheckBox setStepsCheckBox = new JCheckBox("");
  private DecimalField stepField;
  private DecimalField initialStepField;
  private DecimalField finalStepField;
  private JButton loadButton = new JButton("Load File");
  private JButton okButton;
  private JButton cancelButton;
  private JTextField pathFileField = new JTextField();
  private String path = null;
  private String name = null;
  private NumberFormat numberFormat;
  private PostpViewState viewState;
  private int step = 1;
  private int iniStep = 0;
  private int finStep = 0;
  private LoadXMLFileDialog thisDialog;
  private Combinable combinable;
  private SetPathLoadingFilesCommand setPath;

  /**
   * The constructor of this class.
   * 
   * @param parent The parent interface.
   */
  public LoadXMLFileDialog(InsaneInterface parent) {
    this.owner = parent;
    viewState = new PostpViewState();
    this.thisDialog = this;
    setPath = new SetPathLoadingFilesCommand(owner);
    this.init();
  }

  /**
   * The constructor of this class.
   * 
   * @param parent parent
   * @param path paht
   * @param modelName label.
   */
  public LoadXMLFileDialog(InsaneInterface parent, String path, String modelName) {
    this.owner = parent;
    viewState = new PostpViewState();
    this.thisDialog = this;
    setPath = new SetPathLoadingFilesCommand(owner);
    this.path = path;
    this.name = modelName;
    this.init();
  }

  /**
   * Initialize the dialog.
   */
  public void init() {

    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    setUpFormat();
    this.setTitle("Load XML");
    this.setSize(363, 200);
    // this.setVisible(true);
    this.setLocationRelativeTo(this.owner);

    container = this.getContentPane();
    this.setResizable(false);
    container.setLayout(new GridLayout());

    JPanel mainPanel = new JPanel();
    mainPanel.setLayout(null);

    // ***StepConut panel***
    JPanel stepCountPane = new JPanel();
    stepCountPane.setLayout(null);
    stepCountPane.setBorder(
        BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Step Control"),
            BorderFactory.createEmptyBorder(2, 2, 2, 2)));
    stepCountPane.setBounds(0, 0, 355, 90);
    mainPanel.add(stepCountPane);

    JLabel setSteps = new JLabel("Set Steps:");
    stepCountPane.add(setSteps);
    setSteps.setBounds(10, 20, 60, 25);
    ActionListener setStepsListener = new ChoiceListenerSetSteps();
    setStepsCheckBox.addActionListener(setStepsListener);
    stepCountPane.add(setStepsCheckBox);
    setStepsCheckBox.setBounds(75, 20, 20, 25);

    JLabel ini = new JLabel("Initial:");
    stepCountPane.add(ini);
    ini.setBounds(155, 20, 40, 25);
    initialStepField = new DecimalField(iniStep, 10, numberFormat);
    initialStepField.setMaximumSize(new Dimension(10, 10));
    initialStepField.setPreferredSize(new Dimension(10, 10));
    initialStepField.setMinimumSize(new Dimension(10, 10));
    initialStepField.setSize(new Dimension(10, 10));
    if (setStepsCheckBox.isSelected()) {
      initialStepField.setEnabled(true);
    } else {
      initialStepField.setEnabled(false);
    }
    stepCountPane.add(initialStepField);
    initialStepField.setBounds(195, 20, 50, 25);

    JLabel fin = new JLabel("Final:");
    stepCountPane.add(fin);
    fin.setBounds(255, 20, 40, 25);
    finalStepField = new DecimalField(finStep, 10, numberFormat);
    finalStepField.setMaximumSize(new Dimension(10, 10));
    finalStepField.setPreferredSize(new Dimension(10, 10));
    finalStepField.setMinimumSize(new Dimension(10, 10));
    finalStepField.setSize(new Dimension(10, 10));
    if (setStepsCheckBox.isSelected()) {
      finalStepField.setEnabled(true);
    } else {
      finalStepField.setEnabled(false);
    }
    stepCountPane.add(finalStepField);
    finalStepField.setBounds(295, 20, 50, 25);

    // JLabel allSteps = new JLabel("All Steps");
    // stepCountPane.add(allSteps);
    // allSteps.setBounds(10, 60, 60, 25);
    // ActionListener allStepsListener = new ChoiceListenerAllSteps();
    // allStepsCheckBox.addActionListener(allStepsListener);
    // allStepsCheckBox.setSelected(true);
    // stepCountPane.add(allStepsCheckBox);
    // allStepsCheckBox.setBounds(75, 60, 20, 25);

    JLabel stepCount = new JLabel("Step Gap:");
    stepCountPane.add(stepCount);
    stepCount.setBounds(230, 60, 70, 25);
    stepField = new DecimalField(step, 10, numberFormat);
    stepField.setMaximumSize(new Dimension(10, 10));
    stepField.setPreferredSize(new Dimension(10, 10));
    stepField.setMinimumSize(new Dimension(10, 10));
    stepField.setSize(new Dimension(10, 10));
    stepField.setValue(PersistenceAsXML.getPrintSteps());
    // if (allStepsCheckBox.isSelected()) {
    // stepField.setEnabled(false);
    // } else {
    stepField.setEnabled(true);
    // }
    stepCountPane.add(stepField);
    stepField.setBounds(295, 60, 50, 25);

    /* Load button */
    loadButton = new JButton("Load Files");
    mainPanel.add(loadButton);
    loadButton.setBounds(5, 100, 100, 25);
    loadButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        fileChooser = new JFileChooser();
        fileChooser.setFileFilter(filter);
        fileChooser.setFont(new Font("Arial", Font.PLAIN, 12));

        int width = (int) Toolkit.getDefaultToolkit().getScreenSize().getWidth() * 7 / 10;
        int height = (int) Toolkit.getDefaultToolkit().getScreenSize().getHeight() * 7 / 10;
        fileChooser.setPreferredSize(new Dimension(width, height));
        fileChooser.setCurrentDirectory(new File(getPath()));
        int retVal = fileChooser.showDialog(thisDialog, "Load");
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

        // if (path == null && name == null) {
        if (fileChooser.getSelectedFile() != null) {
          path = fileChooser.getSelectedFile().getParent();
          name = fileChooser.getSelectedFile().getName();
          pathFileField.setText(fileChooser.getSelectedFile().getParent());
        }
        // }

      }
    });

    pathFileField = new JTextField();
    pathFileField.setFont(new Font("Arial", Font.PLAIN, 10));
    pathFileField.setEditable(true);
    mainPanel.add(pathFileField);
    pathFileField.setBounds(115, 100, 240, 25);
    if (path != null && name != null) {
      pathFileField.setText(path + File.separator + name + ".xml");
    }
    fileChooser.setSelectedFile(new File(pathFileField.getText()));

    okButton = new JButton("OK");
    mainPanel.add(okButton);
    okButton.setBounds(85, 140, 95, 25);

    cancelButton = new JButton("Cancel");
    mainPanel.add(cancelButton);
    cancelButton.setBounds(185, 140, 95, 25);

    okButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        if (path == null) {
          pathErrMessage();
        } else {
          if (checkStepFile(name).equals("STEP")) {
            stepsApprovedPerform();
            close();
          } else if (checkStepFile(name).equals("MODE")) {
            modesApprovedPerform();
            close();
          } else if (checkStepFile(name).equals("LOAD_COMBINATION")) {
            loadCombinationApprovedPerform();
            close();
          } else {
            String message = "";
            message += "Couldn't open file!\n";
            message += "There are no STPES to load!\n";
            message += "Use ''import command'' or set STEPS files!";
            JOptionPane.showMessageDialog(owner, message, "Error Message",
                JOptionPane.ERROR_MESSAGE);
            close();
          }
          setPath.setLastFolderPath(path);
          setPath.execute();
        }
      }
    });

    cancelButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    container.add(mainPanel);
  }

  /**
   * Err Message.
   */
  public void pathErrMessage() {
    JOptionPane.showMessageDialog(this, "No path was found!", "Error Message",
        JOptionPane.ERROR_MESSAGE);
  }

  /**
   * Check the step type.
   * 
   * @param s The type.
   * @return the type.
   */
  public String checkStepFile(String s) {
    String contains;
    if (s.contains("-STEP-")) {
      contains = "STEP";
    } else if (s.contains("-MODE-")) {
      contains = "MODE";
    } else if (s.contains("-LOAD_COMBINATION-")) {
      contains = "LOAD_COMBINATION";
    } else {
      contains = null;
    }
    return contains;
  }

  /**
   * Reads the Insane.properties file and returns the specified Locale. If there
   * is an error reading the file, returns the system default Locale.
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
      FileInputStream in = new FileInputStream(new File(insanePath, "Insane.path"));
      Properties p = new Properties();
      p.load(in);
      aux = p.getProperty("LoadingPath");
      if (aux.equals("default") || aux == null) {
        aux = "user.home";
      }

    } catch (Exception e) {
      aux = "user.home";
    }
    return aux;
  }

  /**
   * Close the dialog.
   */
  public void close() {
    this.dispose();
  }

  /**
   * Step action.
   */
  public void loadCombinationApprovedPerform() {
    LoadLCombDialog loadDialog = new LoadLCombDialog();
    Thread dlg = new Thread(loadDialog);
    dlg.start();
  }

  /**
   * Step action.
   */
  public void stepsApprovedPerform() {
    LoadStepsDialog loadDialog = new LoadStepsDialog();
    Thread dlg = new Thread(loadDialog);
    dlg.start();
  }

  /**
   * Modes action.
   */
  public void modesApprovedPerform() {
    LoadModesDialog loadDialog = new LoadModesDialog();
    Thread dlg = new Thread(loadDialog);
    dlg.start();
  }

  /**
   * Sets the number formater.
   */
  private void setUpFormat() {
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
  }

  // /**
  // * Auxiliary class.
  // */
  // private class ChoiceListenerAllSteps implements ActionListener {
  // /** {@inheritDoc} */
  // public void actionPerformed(ActionEvent event) {
  // if (allStepsCheckBox.isSelected()) {
  // setStepsCheckBox.setSelected(false);
  //
  // stepField.setEnabled(false);
  // stepField.setEditable(false);
  // stepField.repaint();
  //
  // initialStepField.setEnabled(false);
  // initialStepField.setEditable(false);
  // initialStepField.repaint();
  //
  // finalStepField.setEnabled(false);
  // finalStepField.setEditable(false);
  // finalStepField.repaint();
  // }
  // if (!allStepsCheckBox.isSelected()) {
  // stepField.setEnabled(true);
  // stepField.setEditable(true);
  // stepField.repaint();
  // }
  // }
  // }

  /**
   * Auxiliary class.
   */
  private class ChoiceListenerSetSteps implements ActionListener {
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent event) {
      if (setStepsCheckBox.isSelected()) {
        // allStepsCheckBox.setSelected(false);

        // stepField.setEnabled(false);
        // stepField.setEditable(false);
        // stepField.repaint();

        initialStepField.setEnabled(true);
        initialStepField.setEditable(true);
        initialStepField.repaint();

        finalStepField.setEnabled(true);
        finalStepField.setEditable(true);
        finalStepField.repaint();
      }
      if (!setStepsCheckBox.isSelected()) {
        // allStepsCheckBox.setSelected(true);

        // stepField.setEnabled(false);
        // stepField.setEditable(false);
        // stepField.repaint();

        initialStepField.setEnabled(false);
        initialStepField.setEditable(false);
        initialStepField.repaint();

        finalStepField.setEnabled(false);
        finalStepField.setEditable(false);
        finalStepField.repaint();
      }
    }
  }

  /**
   * The method return the state.
   * 
   * @return Returns The state.
   */
  public ViewState getViewState() {
    return viewState;
  }

  /**
   * The method set the field state from the parameter state.
   * 
   * @param state The state to set.
   */
  public void setViewState(PostpViewState state) {
    this.viewState = state;
  }

  /**
   * Auxiliary class.
   */
  class LoadLCombDialog implements Runnable {

    private LoadingDialog loadDialog;

    /**
     * @return the loadDialog
     */
    public LoadingDialog getLoadDialog() {
      return loadDialog;
    }

    /**
     * @param loadDialog the loadDialog to set
     */
    public void setLoadDialog(LoadingDialog loadDialog) {
      this.loadDialog = loadDialog;
    }

    /** {@inheritDoc} */
    public void run() {
      loadDialog = new LoadingDialog(owner);
      loadDialog.setVisible(true);

      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");

      int indexName = Integer.parseInt(name.substring(name.indexOf("LOAD_COMBINATION-") + 17,
          name.indexOf("LOAD_COMBINATION-") + 20));
      int cont = Integer.parseInt(name.substring(name.indexOf("LOAD_COMBINATION-") + 17,
          name.indexOf("LOAD_COMBINATION-") + 20));
      int loadCont = Integer.parseInt(name.substring(name.indexOf("LOAD_COMBINATION-") + 17,
          name.indexOf("LOAD_COMBINATION-") + 20));
      postpModel = new PostpModel();
      postpModel.setLabel(name.replaceAll("-LOAD_COMBINATION-" + fmt.format(indexName), ""));

      int contFiles = 0;

      File file = new File("");
      GeneralInternalInterfacePostp intFrame;

      if (!name.contains(".xml")) {
        name += ".xml";
      }
      String aux = name;
      file = fileChooser.getSelectedFile();
      // compute the number of files to load

      int indexInitial = Integer.parseInt(fmt.format(((int) initialStepField.getValue())));
      int indexFinal = Integer.parseInt(fmt.format(((int) finalStepField.getValue())));
      if (setStepsCheckBox.isSelected()) {
        contFiles = indexFinal - indexInitial + 1;
      } else {
        while (fileChooser.getSelectedFile().exists()) {
          file = new File(path + File.separator + aux);
          fileChooser.setSelectedFile(file);
          // if (allStepsCheckBox.isSelected()) {
          // contFiles++;
          // cont++;
          // } else {
          contFiles++;
          cont += (int) stepField.getValue();
          // }
          aux = name.replaceAll(fmt.format(indexName) + "", "" + fmt.format(cont));
        }
      }

      loadDialog.getLoadBar().setProgressCont(contFiles - 1);

      if (setStepsCheckBox.isSelected()) {
        name.replaceAll(fmt.format(indexName) + "", "" + fmt.format(indexInitial));
        loadCont = indexInitial;
        for (int i = 0; i < contFiles; i++) {
          PersistenceHalfEdgeAsXML p = new PersistenceHalfEdgeAsXML();
          this.advanceSplashProgress();
          aux = name.replaceAll(fmt.format(indexName) + "", "" + fmt.format(loadCont));

          try {
            p.fillInsaneFromFile(path + File.separator + aux);
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }

          HalfEdgeDataStructure model = p.getHeModel();
          stepPostp = new StepPostp();
          stepPostp.setLabel("" + loadCont);
          stepPostp.setModel(model);
          postpModel.getModelList().add(stepPostp);

          loadCont = loadCont + PersistenceAsXML.getPrintSteps();

          loadDialog.getScrollPane().getVerticalScrollBar()
              .setValue(loadDialog.getTextArea().getHeight() - 1);
          loadDialog.getTextArea().append("  " + aux + "\n");
          loadDialog.getTextArea().repaint();
        }

      } else {
        for (int i = 0; i < contFiles - 1; i++) {
          PersistenceHalfEdgeAsXML p = new PersistenceHalfEdgeAsXML();
          this.advanceSplashProgress();
          aux = name.replaceAll(fmt.format(indexName) + "", "" + fmt.format(loadCont));

          try {
            p.fillInsaneFromFile(path + File.separator + aux);
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }

          HalfEdgeDataStructure model = p.getHeModel();
          stepPostp = new StepPostp();
          stepPostp.setLabel("" + loadCont);
          stepPostp.setModel(model);
          postpModel.getModelList().add(stepPostp);

          // if (allStepsCheckBox.isSelected()) {
          // loadCont++;
          // } else {
          loadCont += (int) stepField.getValue();
          // }

          loadDialog.getScrollPane().getVerticalScrollBar()
              .setValue(loadDialog.getTextArea().getHeight() - 1);
          loadDialog.getTextArea().append("  " + aux + "\n");
          loadDialog.getTextArea().repaint();
        }

      }
      postpModel
          .setLabel(name.replaceAll("-LOAD_COMBINATION-" + fmt.format(indexName) + ".xml", ""));

      LoadingSplashScreen.getInstance().finish();

      intFrame = new GeneralInternalInterfacePostp();
      intFrame.setCombinable(getCombinable());
      intFrame.validate();
      intFrame.setPostpModel(postpModel);
      intFrame.setModel(postpModel.getModelList().get(0).getModel());
      intFrame.setTitle(postpModel.getLabel());
      owner.addInternalFrame(intFrame);
      intFrame.toFront();

      loadDialog.dispose();

      ((PostpViewState) intFrame.getView().getViewState())
          .setPath(fileChooser.getSelectedFile().getPath());
      ((PostpViewState) intFrame.getView().getViewState()).setStepGap((int) stepField.getValue());

      // check if exists a model with the same name
      if (ModelList.getModelList().containsKey(postpModel.getLabel())) {
        ModelList.getModelList().remove(postpModel.getLabel());
        ModelList.getModelList().put(postpModel.getLabel(), postpModel);
        String message = "A model with same name was found and overrided!";
        JOptionPane.showMessageDialog(owner, message, "Warning", JOptionPane.INFORMATION_MESSAGE);
      } else {
        ModelList.getModelList().put(postpModel.getLabel(), postpModel);
      }

    }

    /**
     * Splash screen.
     */
    public void advanceSplashProgress() {
      if (loadDialog.getLoadBar() != null) {
        loadDialog.getLoadBar().advance();
      }
    }
  }

  /**
   * Auxiliary class.
   */
  class LoadStepsDialog implements Runnable {

    private LoadingDialog loadDialog;

    /**
     * @return the loadDialog
     */
    public LoadingDialog getLoadDialog() {
      return loadDialog;
    }

    /**
     * @param loadDialog the loadDialog to set
     */
    public void setLoadDialog(LoadingDialog loadDialog) {
      this.loadDialog = loadDialog;
    }

    /** {@inheritDoc} */
    public void run() {
      loadDialog = new LoadingDialog(owner);
      loadDialog.setVisible(true);

      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");

      int indexName = Integer
          .parseInt(name.substring(name.indexOf("STEP-") + 5, name.indexOf("STEP-") + 8));
      int cont = Integer
          .parseInt(name.substring(name.indexOf("STEP-") + 5, name.indexOf("STEP-") + 8));
      int loadCont = Integer
          .parseInt(name.substring(name.indexOf("STEP-") + 5, name.indexOf("STEP-") + 8));
      postpModel = new PostpModel();
      postpModel.setLabel(name.replaceAll("-STEP-" + fmt.format(indexName), ""));

      int contFiles = 0;

      File file = new File("");
      GeneralInternalInterfacePostp intFrame;

      if (!name.contains(".xml")) {
        name += ".xml";
      }
      String aux = name;
      file = fileChooser.getSelectedFile();
      // compute the number of files to load

      int indexInitial = Integer.parseInt(fmt.format(((int) initialStepField.getValue())));
      int indexFinal = Integer.parseInt(fmt.format(((int) finalStepField.getValue())));
      if (setStepsCheckBox.isSelected()) {
        contFiles = indexFinal - indexInitial + 1;
      } else {
        while (fileChooser.getSelectedFile().exists()) {
          file = new File(path + File.separator + aux);
          fileChooser.setSelectedFile(file);
          // if (allStepsCheckBox.isSelected()) {
          // contFiles++;
          // cont++;
          // } else {
          contFiles++;
          cont += (int) stepField.getValue();
          // }
          aux = name.replaceAll(fmt.format(indexName) + "", "" + fmt.format(cont));
        }
      }

      loadDialog.getLoadBar().setProgressCont(contFiles - 1);

      if (setStepsCheckBox.isSelected()) {
        name.replaceAll(fmt.format(indexName) + "", "" + fmt.format(indexInitial));
        loadCont = indexInitial;
        for (int i = 0; i < contFiles; i++) {
          PersistenceHalfEdgeAsXML p = new PersistenceHalfEdgeAsXML();
          this.advanceSplashProgress();
          aux = name.replaceAll(fmt.format(indexName) + "", "" + fmt.format(loadCont));

          try {
            p.fillInsaneFromFile(path + File.separator + aux);
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }

          HalfEdgeDataStructure model = p.getHeModel();
          stepPostp = new StepPostp();
          stepPostp.setLabel("" + model.getValue("StepNumber"));
          stepPostp.setModel(model);
          postpModel.getModelList().add(stepPostp);

          loadCont = loadCont + PersistenceAsXML.getPrintSteps();

          loadDialog.getScrollPane().getVerticalScrollBar()
              .setValue(loadDialog.getTextArea().getHeight() - 1);
          loadDialog.getTextArea().append("  " + aux + "\n");
          loadDialog.getTextArea().repaint();
        }

      } else {
        for (int i = 0; i < contFiles - 1; i++) {
          PersistenceHalfEdgeAsXML p = new PersistenceHalfEdgeAsXML();
          this.advanceSplashProgress();
          aux = name.replaceAll(fmt.format(indexName) + "", "" + fmt.format(loadCont));

          try {
            p.fillInsaneFromFile(path + File.separator + aux);
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }

          HalfEdgeDataStructure model = p.getHeModel();
          stepPostp = new StepPostp();
          stepPostp.setLabel("" + model.getValue("StepNumber"));
          stepPostp.setModel(model);
          postpModel.getModelList().add(stepPostp);

          // if (allStepsCheckBox.isSelected()) {
          // loadCont++;
          // } else {
          loadCont += (int) stepField.getValue();
          // }

          loadDialog.getScrollPane().getVerticalScrollBar()
              .setValue(loadDialog.getTextArea().getHeight() - 1);
          loadDialog.getTextArea().append("  " + aux + "\n");
          loadDialog.getTextArea().repaint();
        }

      }
      postpModel.setLabel(name.replaceAll("-STEP-" + fmt.format(indexName) + ".xml", ""));

      LoadingSplashScreen.getInstance().finish();

      intFrame = new GeneralInternalInterfacePostp();
      intFrame.validate();
      intFrame.setPostpModel(postpModel);
      intFrame.setModel(postpModel.getModelList().get(0).getModel());
      intFrame.setTitle(postpModel.getLabel());
      owner.addInternalFrame(intFrame);
      owner.getItemSave().setVisible(true);
      owner.getItemSaveAs().setVisible(true);
      intFrame.toFront();

      loadDialog.dispose();

      ((PostpViewState) intFrame.getView().getViewState())
          .setPath(fileChooser.getSelectedFile().getPath());
      ((PostpViewState) intFrame.getView().getViewState()).setStepGap((int) stepField.getValue());

      // check if exists a model with the same name
      if (ModelList.getModelList().containsKey(postpModel.getLabel())) {
        ModelList.getModelList().remove(postpModel.getLabel());
        ModelList.getModelList().put(postpModel.getLabel(), postpModel);
        String message = "A model with same name was found and overrided!";
        JOptionPane.showMessageDialog(owner, message, "Warning", JOptionPane.INFORMATION_MESSAGE);
      } else {
        ModelList.getModelList().put(postpModel.getLabel(), postpModel);
      }

    }

    /**
     * Splash screen.
     */
    public void advanceSplashProgress() {
      if (loadDialog.getLoadBar() != null) {
        loadDialog.getLoadBar().advance();
      }
    }
  }

  /**
   * @return combinable
   */
  public Combinable getCombinable() {
    return combinable;
  }

  /**
   * @param combinable combinable.
   */
  public void setCombinable(Combinable combinable) {
    this.combinable = combinable;
  }

  /**
   * Auxiliary class.
   */
  class LoadModesDialog implements Runnable {

    private LoadingDialog loadDialog;

    /**
     * @return the loadDialog
     */
    public LoadingDialog getLoadDialog() {
      return loadDialog;
    }

    /**
     * @param loadDialog the loadDialog to set
     */
    public void setLoadDialog(LoadingDialog loadDialog) {
      this.loadDialog = loadDialog;
    }

    /** {@inheritDoc} */
    public void run() {
      loadDialog = new LoadingDialog(owner);
      loadDialog.setVisible(true);

      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");

      int indexName = Integer
          .parseInt(name.substring(name.indexOf("MODE-") + 5, name.indexOf("MODE-") + 8));
      int cont = Integer
          .parseInt(name.substring(name.indexOf("MODE-") + 5, name.indexOf("MODE-") + 8));
      int loadCont = Integer
          .parseInt(name.substring(name.indexOf("MODE-") + 5, name.indexOf("MODE-") + 8));
      postpModel = new PostpModel();
      postpModel.setLabel(name.replaceAll("-MODE-" + fmt.format(indexName), ""));

      int contFiles = 0;

      File file = new File("");
      GeneralInternalInterfacePostp intFrame;

      if (!name.contains(".xml")) {
        name += ".xml";
      }
      String aux = name;
      file = fileChooser.getSelectedFile();
      // compute the number of files to load

      int indexInitial = Integer.parseInt(fmt.format(((int) initialStepField.getValue())));
      int indexFinal = Integer.parseInt(fmt.format(((int) finalStepField.getValue())));
      if (setStepsCheckBox.isSelected()) {
        contFiles = indexFinal - indexInitial + 1;
      } else {
        while (fileChooser.getSelectedFile().exists()) {
          file = new File(path + File.separator + aux);
          fileChooser.setSelectedFile(file);
          // if (allStepsCheckBox.isSelected()) {
          // contFiles++;
          // cont++;
          // } else {
          contFiles++;
          cont += (int) stepField.getValue();
          // }
          aux = name.replaceAll(fmt.format(indexName) + "", "" + fmt.format(cont));
        }
      }

      loadDialog.getLoadBar().setProgressCont(contFiles - 1);

      if (setStepsCheckBox.isSelected()) {
        name.replaceAll(fmt.format(indexName) + "", "" + fmt.format(indexInitial));
        loadCont = indexInitial;
        for (int i = 0; i < contFiles; i++) {
          PersistenceHalfEdgeAsXML p = new PersistenceHalfEdgeAsXML();
          this.advanceSplashProgress();
          aux = name.replaceAll(fmt.format(indexName) + "", "" + fmt.format(loadCont));

          try {
            p.fillInsaneFromFile(path + File.separator + aux);
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }

          HalfEdgeDataStructure model = p.getHeModel();
          stepPostp = new StepPostp();
          stepPostp.setLabel("" + model.getValue("StepNumber"));
          stepPostp.setModel(model);
          postpModel.getModelList().add(stepPostp);

          loadCont = loadCont + PersistenceAsXML.getPrintSteps();

          loadDialog.getScrollPane().getVerticalScrollBar()
              .setValue(loadDialog.getTextArea().getHeight() - 1);
          loadDialog.getTextArea().append("  " + aux + "\n");
          loadDialog.getTextArea().repaint();
        }

      } else {
        for (int i = 0; i < contFiles - 1; i++) {
          PersistenceHalfEdgeAsXML p = new PersistenceHalfEdgeAsXML();
          this.advanceSplashProgress();
          aux = name.replaceAll(fmt.format(indexName) + "", "" + fmt.format(loadCont));

          try {
            p.fillInsaneFromFile(path + File.separator + aux);
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }

          HalfEdgeDataStructure model = p.getHeModel();
          stepPostp = new StepPostp();
          stepPostp.setLabel("" + model.getValue("StepNumber"));
          stepPostp.setModel(model);
          postpModel.getModelList().add(stepPostp);

          // if (allStepsCheckBox.isSelected()) {
          // loadCont++;
          // } else {
          loadCont += (int) stepField.getValue();
          // }

          loadDialog.getScrollPane().getVerticalScrollBar()
              .setValue(loadDialog.getTextArea().getHeight() - 1);
          loadDialog.getTextArea().append("  " + aux + "\n");
          loadDialog.getTextArea().repaint();
        }

      }
      postpModel.setLabel(name.replaceAll("-MODE-" + fmt.format(indexName) + ".xml", ""));

      LoadingSplashScreen.getInstance().finish();

      intFrame = new GeneralInternalInterfacePostp();
      intFrame.validate();
      intFrame.setPostpModel(postpModel);
      intFrame.setModel(postpModel.getModelList().get(0).getModel());
      intFrame.setTitle(postpModel.getLabel());
      owner.addInternalFrame(intFrame);
      owner.getItemSave().setVisible(true);
      owner.getItemSaveAs().setVisible(true);
      intFrame.toFront();

      loadDialog.dispose();

      ((PostpViewState) intFrame.getView().getViewState())
          .setPath(fileChooser.getSelectedFile().getPath());
      ((PostpViewState) intFrame.getView().getViewState()).setStepGap((int) stepField.getValue());

      // check if exists a model with the same name
      if (ModelList.getModelList().containsKey(postpModel.getLabel())) {
        ModelList.getModelList().remove(postpModel.getLabel());
        ModelList.getModelList().put(postpModel.getLabel(), postpModel);
        String message = "A model with same name was found and overrided!";
        JOptionPane.showMessageDialog(owner, message, "Warning", JOptionPane.INFORMATION_MESSAGE);
      } else {
        ModelList.getModelList().put(postpModel.getLabel(), postpModel);
      }

    }

    /**
     * Splash screen.
     */
    public void advanceSplashProgress() {
      if (loadDialog.getLoadBar() != null) {
        loadDialog.getLoadBar().advance();
      }
    }
  }
}
