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
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.parser.transcriptor.TranscriptionGmshToMesh;
import br.ufmg.dees.insane.parser.transcriptor.XmlWritterGmshToMesh;
import br.ufmg.dees.insane.persistence.heds.HedsPersistence;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;
import java.io.File;
import java.io.IOException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 * This class imports a Gmsh mesh file. It creates a .imesh file and opens it in the 
 * Insane "mesh" windows.
 * @author Lapo Gori & Rafael Bayao
 * @since august 2018
 *
 */
public class ImportGmshMeshFileCommand implements Command {
  private InsaneInterface owner;
  private JFileChooser fileChooser = new JFileChooser();
  private ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "msh" }, "Gmsh mesh file");
  private HalfEdgeDataStructure heds;
  private InsaneInternalInterface parent;
  
  /**
   * The constructor of this class.
   * @param owner owner
   */
  public ImportGmshMeshFileCommand(InsaneInterface owner) {
    this.owner = owner;
    fileChooser.setFileFilter(filter);
  }


  @Override
  public void execute() {
    fileChooser.showOpenDialog(owner);

    File gmshFile = fileChooser.getSelectedFile();
    String gmshFilePath = gmshFile.getPath();
    
    String name = gmshFile.getName().split("\\.")[0];
    
    TranscriptionGmshToMesh transcriptor = new TranscriptionGmshToMesh(name);
    
    transcriptor.setGmshFile(gmshFilePath);
    
    boolean transcripted = false;
    
    try {
      transcripted = transcriptor.fillMeshFromGmsh();
      
      // Check if transcription was successful. If Not return.
      if (!transcripted) {
        JOptionPane.showMessageDialog(owner,
            "Error in File Reading", "Error Message",
            JOptionPane.ERROR_MESSAGE);
        return;
      }
    } catch (IOException e1) {
      e1.printStackTrace();
    }
    
    String fileName = gmshFile.getParent() + File.separator + name + ".imesh";
    
    XmlWritterGmshToMesh writter = new XmlWritterGmshToMesh(fileName);
    writter.setModel(transcriptor.getMesh());
    
    try {
      writter.fillXmlFromMesh();
    } catch (IOException e1) {
      e1.printStackTrace();
    }
    
    
    File meshFile = new File(fileName);
    
    
    HedsPersistence hedsP = new HedsPersistence();
    heds = hedsP.fillInsaneFromFile(meshFile);

    this.parent = new InternalInterfacePlaneMesh();
    this.owner.addInternalFrame(parent);
    this.parent.setPath(meshFile.getParent());
    this.parent.setModelName(meshFile.getName().replaceFirst(".imesh", ""));
    (((IView) parent.getView()).getController()).setModel(heds);
    (((IView) parent.getView()).getController()).fit();
    ((IView) parent.getView()).getDrawingArea().recompose();
    ((IView) parent.getView()).getDrawingArea().display();

  }

  @Override
  public void undo() {
    // TODO Auto-generated method stub

  }

  @Override
  public void redo() {
    // TODO Auto-generated method stub

  }

}
