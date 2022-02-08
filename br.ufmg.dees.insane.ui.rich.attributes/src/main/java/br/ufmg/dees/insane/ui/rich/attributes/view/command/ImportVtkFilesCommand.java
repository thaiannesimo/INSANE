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

package br.ufmg.dees.insane.ui.rich.attributes.view.command;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.parser.transcriptor.TranscriptionVtkToModelData;
import br.ufmg.dees.insane.parser.transcriptor.XmlWritterVtkToFemModel;
import br.ufmg.dees.insane.persistence.heds.PersistenceHalfEdgeAsXml;
import br.ufmg.dees.insane.ui.rich.attributes.GfemInternalInterfaceAttributes;

import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo. Its "execute" method fills the current fem model with the data
 * from a XML file in a given file.
 * 
 * @author Kelson Wolff, Roque Pitangueira
 * @since 19/07/2017
 */
public class ImportVtkFilesCommand extends JFrame implements Command, ActionListener {
  
  private static final long serialVersionUID = 1L;
  
  JPanel jPanel = new JPanel();
  JButton jButton = new JButton("Click");
  JTextArea textArea = new JTextArea(5, 100);
  GridBagLayout gridBagLayout1 = new GridBagLayout();
  GridBagLayout gridBagLayout2 = new GridBagLayout();
  private int checkedOption = 0;
  
  private InsaneInterface owner;
  private JFileChooser fileChooser = new JFileChooser();
  private ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "xml" }, "INSANE Files");
  private boolean validFile;

  /**
   * Creates new ImportXMLCommand and sets the FileFilter of FileChooser.
   * 
   * @param parent The JFrame parent.
   */
  public ImportVtkFilesCommand(InsaneInterface parent) {
    this.owner = parent;
    fileChooser.setFileFilter(filter);
  }
  
  /**
   * The constructor of this class.
   * 
   * @param parent parent
   * @param path path
   * @param modelName model label.
   */
  public ImportVtkFilesCommand(InsaneInterface parent, String path, String modelName) {
    this.owner = parent;
    this.fileChooser.setFileFilter(filter);
  }

  /**
   * Calls the file chooser an encode the fem model as a XML file.
   * 
   * @throws Exception exception
   */
  public void execute() {
    
    this.showMultipleInputMessageDialog();
    
    String femDataFile = null;
    String solid3DFile = null;
    String crack2DFile = null;
    String vtkGeo2DFile = null;
    String vtkGeo3DFile = null;
    
    ArrayList<File> files = new ArrayList<File>();
    String path = "";
    validFile = false;
    while (!validFile) {
      fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
      int retVal = fileChooser.showOpenDialog(owner);
      if (retVal == JFileChooser.APPROVE_OPTION) {
        // Checks if the file exists and is readable
        path = fileChooser.getSelectedFile().getPath();
        
        switch (checkedOption) {
          case 1:
            files.add(new File(path + File.separator + "FEMDATA.txt"));
            files.add(new File(path + File.separator + "SOLID3D.vtk"));
            files.add(new File(path + File.separator + "CRACK2D.vtk"));
            femDataFile = files.get(0).getPath();
            solid3DFile = files.get(1).getPath();
            crack2DFile = files.get(2).getPath();
            break;
          case 2:
            files.add(new File(path + File.separator + "FEMDATA.txt"));
            files.add(new File(path + File.separator + "VTKGEO3D.vtk"));
            femDataFile = files.get(0).getPath();
            vtkGeo3DFile = files.get(1).getPath();
            break;
          case 3:
            files.add(new File(path + File.separator + "FEMDATA.txt"));
            files.add(new File(path + File.separator + "VTKGEO2D.vtk"));
            femDataFile = files.get(0).getPath();
            vtkGeo2DFile = files.get(1).getPath();
            break;
          default:
            break;
        }

        ListIterator<File> filesIterator = files.listIterator();
        while (filesIterator.hasNext()) {
          File file = filesIterator.next();
          if (file.exists() && file.isFile() && file.canRead()) {
            validFile = true;
          } else {
            JOptionPane.showMessageDialog(owner, "File \"" + file.getPath() + "\" doesn't exist.", "Error Message",
                JOptionPane.ERROR_MESSAGE);
          }
        }
      } else {
        return;
      }
    }

    TranscriptionVtkToModelData transcriptor = new TranscriptionVtkToModelData();
    transcriptor.setFemDataFile(femDataFile); 
    transcriptor.setSolid3DFile(solid3DFile);
    transcriptor.setCrack2DFile(crack2DFile);
    transcriptor.setVtkGeo3DFile(vtkGeo3DFile);
    transcriptor.setVtkGeo2DFile(vtkGeo2DFile);

    try {
      transcriptor.fillModelFromVtk();
    } catch (IOException e1) {
      e1.printStackTrace();
    }

    String name = "VTK-Insane";
    String fileName = path + File.separator + name + ".xml";
    XmlWritterVtkToFemModel writter = new XmlWritterVtkToFemModel(fileName);
    writter.setModel(transcriptor.getModel());
    try {
      writter.fillXmlFromModelData();
    } catch (IOException e1) {
      e1.printStackTrace();
    }

    PersistenceHalfEdgeAsXml p = new PersistenceHalfEdgeAsXml();
    HalfEdgeDataStructure hemodel = new HalfEdgeDataStructure();
    try {
      p.fillInsaneFromFile(fileName);
      hemodel = p.getHeModel();
    } catch (Exception e) {
      e.printStackTrace();
    }

    GfemInternalInterfaceAttributes intFrame = new GfemInternalInterfaceAttributes();
    intFrame.setPath(path);
    intFrame.setModelName(name);
    intFrame.validate();

    PlaneStaticAnalysis combinable = new PlaneStaticAnalysis();
    combinable.setAnalysisModel("PlaneStress");
    intFrame.setCombinable(combinable);

    intFrame.setModel(hemodel);
    intFrame.setInitialInterface();
    intFrame.setTitle(intFrame.getLabel() + "-" + hemodel.getId());
    this.owner.addInternalFrame(intFrame);
    this.owner.getItemSave().setVisible(true);
    this.owner.getItemSaveAs().setVisible(true);
    intFrame.toFront();
  }

  /**
   * Impossible to undo - not implemented.
   */
  public void undo() {
    // TODO Auto-generated method stub

  }

  /**
   * Impossible to redo - not implemented.
   */
  public void redo() {
    // TODO Auto-generated method stub

  }

  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == jButton) {
      showMultipleInputMessageDialog();
    }
  }
  
  private void showMultipleInputMessageDialog() {

    textArea.setText("");
    final JCheckBox checkBoxA = new JCheckBox();
    final JCheckBox checkBoxB = new JCheckBox();
    final JCheckBox checkBoxC = new JCheckBox();
    
    String text1 = "Check only one option below:" + "\n" + "\n";
    String textA = "Import 3D crack propagation files:" + "\n" + "FEMDATA.txt + SOLID3D.vtk + CRACK2D.vtk";
    String textB = "Import standard 3D vtk file:" + "\n" + "FEMDATA.txt + VTKGEO3D.vtk";
    String textC = "Import standard 2D vtk file:" + "\n" + "FEMDATA.txt + VTKGEO2D.vtk";
    String textError = "You must choose at least one option and no more than one";

    Object[] inputFields = { text1,
        textA, checkBoxA, "\n",
        textB, checkBoxB, "\n",
        textC, checkBoxC, "\n" };

    int option = JOptionPane.showConfirmDialog(this, inputFields, "Import VTK files", JOptionPane.OK_CANCEL_OPTION, JOptionPane.INFORMATION_MESSAGE);

    if (option == JOptionPane.OK_OPTION) {
      String text = "";
      if (checkBoxA.isSelected()) {
        text = textA;
        checkedOption = 1;
      } else if (checkBoxB.isSelected()) {
        text = textB;
        checkedOption = 2;
      } else if (checkBoxC.isSelected()) {
        text = textC;
        checkedOption = 3;
      } else {
        JOptionPane.showMessageDialog(this, textError);
      }
      textArea.setText(text);
    }
  }

}
