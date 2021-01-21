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
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.transcriptor.TranscriptionGmshToMesh;
import br.ufmg.dees.insane.parser.transcriptor.XmlWritterGmshToMesh;
import br.ufmg.dees.insane.persistence.heds.HedsPersistence;
import br.ufmg.dees.insane.ui.rich.attributes.GeneralInternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.NewAnalysisModelDialog;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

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
    
    File meshFile = new File(fileName);
    
    this.parent = new InternalInterfacePlaneMesh();
    this.parent.setOwner(owner);
    
    if (this.isWithAssistent()) {
      
      Combinable newCombinable = this.newAnalysisModel();
      
      this.parent = new GeneralInternalInterfaceAttributes();
      this.parent.setOwner(owner);
      this.parent.setPath(gmshFile.getParent());
      this.parent.setModelName(meshFile.getName().replaceFirst(".imesh", ""));
      newCombinable = Combinable.getInstance(newCombinable.getLabel(), newCombinable.getAnalysisModelLabel());
      ArrayList<Shape> shapeList = new ArrayList<>();
      shapeList.add(new T3());
      shapeList.add(new Q4());
      newCombinable.setShapeList(shapeList);
      this.parent.setCombinable(newCombinable);
      this.parent.validate();
      
      OpenAttributesAssistentCommand attrAssistent = new OpenAttributesAssistentCommand((InternalInterfaceAttributes) parent, transcriptor);
      attrAssistent.execute();
      
      if (parent.getCombinable().getAnalysisModel() == null) {
        JOptionPane.showMessageDialog(owner,
            "Can't proceed without setting an Analysis Model", "Error Message",
            JOptionPane.ERROR_MESSAGE);
        return;
      
      }
    } else {
//      XmlWritterGmshToMesh writter = new XmlWritterGmshToMesh(fileName);
//      writter.setModel(transcriptor.getMesh());
//      
//      try {
//        writter.fillXmlFromMesh();
//      } catch (IOException e1) {
//        e1.printStackTrace();
//      }


      
      
//      HedsPersistence hedsP = new HedsPersistence();
//      System.out.println("Começa a montar heds");
//      heds = hedsP.fillInsaneFromFile(meshFile);

      heds = transcriptor.getMesh().getHalfEdgeDataStructure();
      this.owner.addInternalFrame(parent);
      this.parent.setPath(meshFile.getParent());
      this.parent.setModelName(meshFile.getName().replaceFirst(".imesh", ""));
      System.out.println("ComeçaIView");
      ((InternalInterfacePlaneMesh) parent).setMeshModel(heds);
//      (((IView) parent.getView()).getController()).setModel(heds);
//      System.out.println("fit");
//      (((IView) parent.getView()).getController()).fit();
//      System.out.println("recompose");
//      ((IView) parent.getView()).getDrawingArea().recompose();
//      System.out.println("dsplay");
//      ((IView) parent.getView()).getDrawingArea().display();
//      System.out.println("End");
    }

  }


  private Boolean isWithAssistent() {
    Object[] options = {"YES", "NO"};
    
    int option = JOptionPane.showOptionDialog(parent, "Open Attributes Assistent?", "Attributes Assistent",
        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
            null, options, options[0]);
    
    if (option == 0) {
      return true;
    } else {
      return false;
    }
  }


  private Combinable newAnalysisModel() {
    NewAnalysisModelDialog anDIalog = new NewAnalysisModelDialog(parent);
    anDIalog.setVisible(true);
    return anDIalog.getCombinable();

    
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
