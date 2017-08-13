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
import br.ufmg.dees.insane.persistence.PersistenceHalfEdgeAsXml;
import br.ufmg.dees.insane.ui.rich.attributes.GfemInternalInterfaceAttributes;

import java.io.File;
import java.io.IOException;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo. Its "execute" method fills the current fem model with the data
 * from a XML file in a given file.
 * 
 * @author Kelson Wolff, Roque Pitangueira
 * @since 19/07/2017
 */
public class ImportVtkFilesCommand implements Command {
  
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
    File[] files = new File[3];
    String path = "";
    validFile = false;
    while (!validFile) {
      fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
      int retVal = fileChooser.showOpenDialog(owner);
      if (retVal == JFileChooser.APPROVE_OPTION) {
        // Checks if the file exists and is readable
        path = fileChooser.getSelectedFile().getPath();

        files[0] = new File(path + File.separator + "FEMDATA.txt");
        files[1] = new File(path + File.separator + "SOLID3D.vtk");
        files[2] = new File(path + File.separator + "CRACK2D.vtk"); 

        for (int i = 0; i < files.length; i++) {
          File file = files[i];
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

    String femDataFile = files[0].getPath();
    String solid3DFile = files[1].getPath();
    String crack2DFile = files[2].getPath();

    TranscriptionVtkToModelData transcriptor = new TranscriptionVtkToModelData();
    transcriptor.setFemDataFile(femDataFile); 
    transcriptor.setSolid3DFile(solid3DFile);
    transcriptor.setCrack2DFile(crack2DFile);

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

}
