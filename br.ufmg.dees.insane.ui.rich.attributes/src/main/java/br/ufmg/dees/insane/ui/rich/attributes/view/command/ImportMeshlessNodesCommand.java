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
import br.ufmg.dees.insane.parser.transcriptor.TranscriptionNastranToModelData;
import br.ufmg.dees.insane.parser.transcriptor.XmlWritterNastranToMeshlessModel;
import br.ufmg.dees.insane.persistence.PersistenceHalfEdgeAsXML;
import br.ufmg.dees.insane.ui.rich.attributes.GfemInternalInterfaceAttributes;

import java.io.File;
import java.io.IOException;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 * @author frederico
 *
 */
public class ImportMeshlessNodesCommand implements Command {

  private InsaneInterface owner;
  private JFileChooser fileChooser = new JFileChooser();
  private ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "nas" }, "Nastran Files");
  private boolean validFile;

  /**
   * @param parent parentinterface
   */
  public ImportMeshlessNodesCommand(InsaneInterface parent) {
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
  public ImportMeshlessNodesCommand(InsaneInterface parent, String path, String modelName) {
    this.owner = parent;
    this.fileChooser.setFileFilter(filter);
  }

  /**
   * The choose file be imported.
   * 
   */
  public void execute() {
    // TODO Auto-generated method stub
    File infile = null;
    String path = "";
    validFile = false;
    while (!validFile) {
      fileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
      int retVal = fileChooser.showOpenDialog(owner);
      if (retVal == JFileChooser.APPROVE_OPTION) {
        // Checks if the file exists and is readable
        path = fileChooser.getCurrentDirectory().getPath();
        infile = new File(fileChooser.getSelectedFile().getPath());

        if (infile.exists() && infile.isFile() && infile.canRead()) {
          validFile = true;
        } else {
          JOptionPane.showMessageDialog(owner, "File \"" + infile.getPath() + "\" doesn't exist.", "Error Message",
              JOptionPane.ERROR_MESSAGE);
        }

      } else {
        return;
      }
    }
    String name = "Nastran-Insane";
    String fileName = path + File.separator + name + ".xml";
    String infilename = infile.getPath();

    TranscriptionNastranToModelData transcriptor = new TranscriptionNastranToModelData();

    try {
      transcriptor.fillModelFromNastran(infilename);
    } catch (IOException e1) {
      e1.printStackTrace();
    }

    XmlWritterNastranToMeshlessModel writter = new XmlWritterNastranToMeshlessModel(fileName);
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
   * @see br.ufmg.dees.insane.commons.command.Command#undo()
   */
  public void undo() {
    // TODO Auto-generated method stub

  }

  /**
   * @see br.ufmg.dees.insane.commons.command.Command#redo()
   */
  public void redo() {
    // TODO Auto-generated method stub

  }

}
