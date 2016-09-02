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
import br.ufmg.dees.insane.parser.combinations.PlateStaticLinearAnalysis;
import br.ufmg.dees.insane.parser.transcriptor.TranscriptionAbaqusToModelData;
import br.ufmg.dees.insane.parser.transcriptor.XMLWritterAbaqusToFemModel;
import br.ufmg.dees.insane.persistence.PersistenceHalfEdgeAsXML;
import br.ufmg.dees.insane.ui.rich.attributes.GFEMInternalInterfaceAttributes;

import java.io.File;
import java.io.IOException;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo. Its "execute" method fills the current fem model with the data
 * from a XML file in a given file.
 * 
 * @author Samuel Penna, Roque Pitangueira, Mohammad Malekan
 * @since 19/10/2008
 */

public class ImportAbaqusFilesCommand implements Command {

  private InsaneInterface owner;
  private JFileChooser fileChooser = new JFileChooser();
  private ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "xml" },
      "INSANE Files");
  // private PostpModel postpModelMesh;
  private boolean validFile;

  /**
   * Creates new ImportXMLCommand and sets the FileFilter of FileChooser.
   * 
   * @param parent The JFrame parent.
   */
  public ImportAbaqusFilesCommand(InsaneInterface parent) {
    this.owner = parent;
    fileChooser.setFileFilter(filter);
  }

  /**
   * The constructor of this class.
   * 
   * @param parent prent
   * @param path path
   * @param modelName model label.
   */
  public ImportAbaqusFilesCommand(InsaneInterface parent, String path, String modelName) {
    this.owner = parent;
    this.fileChooser.setFileFilter(filter);
  }

  /**
   * Calls the file chooser an encode the fem model as a XML file.
   * 
   * @throws Exception
   */

  public void execute() {
    File[] files = new File[5];
    String path = "";
    validFile = false;
    while (!validFile) {
      fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
      int retVal = fileChooser.showOpenDialog(owner);
      if (retVal == JFileChooser.APPROVE_OPTION) {
        // Checks if the file exists and is readable
        path = fileChooser.getSelectedFile().getPath();

        files[0] = new File(path + File.separator + "ElementTypeList.lis");
        files[1] = new File(path + File.separator + "MaterPropList.lis");
        files[2] = new File(path + File.separator + "NodeList.lis");
        files[3] = new File(path + File.separator + "BoundCondList.lis");
        files[4] = new File(path + File.separator + "ElementList.lis");
        // files[5] = new File(path + File.separator + "FLIST.lis");

        for (int i = 0; i < files.length; i++) {
          File file = files[i];
          if (file.exists() && file.isFile() && file.canRead()) {
            validFile = true;
          } else {
            JOptionPane.showMessageDialog(owner, "File \"" + file.getPath() + "\" doesn't exist.",
                "Error Message", JOptionPane.ERROR_MESSAGE);
          }
        }
      } else {
        return;
      }
    }

    String name = "Abaqus-to-FemXML";
    String fileName = path + File.separator + name + ".xml";
    String elementTypeFile = files[0].getPath();
    String materialListFile = files[1].getPath();
    String nodeListFile = files[2].getPath();
    String restraintsListFile = files[3].getPath();
    String elementListFile = files[4].getPath();
    // String loadingListFile = files[5].getPath();

    TranscriptionAbaqusToModelData transcriptor = new TranscriptionAbaqusToModelData();
    transcriptor.setElementTypeFile(elementTypeFile);
    transcriptor.setElementListFile(elementListFile);
    transcriptor.setMaterialListFile(materialListFile);
    transcriptor.setNodeListFile(nodeListFile);
    transcriptor.setRestraintsListFile(restraintsListFile);
    // transcriptor.setLoadingListFile(loadingListFile);

    try {
      transcriptor.fillModelFromAbaqus();
    } catch (IOException e1) {
      e1.printStackTrace();
    }

    XMLWritterAbaqusToFemModel writter = new XMLWritterAbaqusToFemModel(fileName);
    writter.setModel(transcriptor.getModel());
    try {
      writter.fillXMLFromModelData();
    } catch (IOException e1) {
      e1.printStackTrace();
    }

    PersistenceHalfEdgeAsXML p = new PersistenceHalfEdgeAsXML();
    HalfEdgeDataStructure hemodel = new HalfEdgeDataStructure();
    try {
      p.fillInsaneFromFile(fileName);
      hemodel = p.getHeModel();
    } catch (Exception e) {
      e.printStackTrace();
    }

    GFEMInternalInterfaceAttributes intFrame = new GFEMInternalInterfaceAttributes();
    intFrame.setPath(path);
    intFrame.setModelName(name);
    intFrame.validate();

    PlateStaticLinearAnalysis combinable = new PlateStaticLinearAnalysis();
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
  }

  /**
   * Impossible to redo - not implemented.
   */
  public void redo() {
  }

}