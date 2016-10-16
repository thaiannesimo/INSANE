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
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesJOGLFile;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.ResourceBundle;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo. Its "execute" opens a stored model calling a file chooser to
 * get the file.
 * 
 * @author Samuel Penna, Flavio Fonseca, Roque Pitangueira, Carlos Belem, Debora
 *         Cordeiro
 * @since 5 August 2009
 */
public class OpenAttributesCommand implements Command {

  private /* General */InternalInterfaceAttributes parent;
  private JFileChooser fileChooser = new JFileChooser();
  private ExtensionFileFilter filter = new ExtensionFileFilter("iatt", "INSANE-ATTRIBUTES Files");
  private boolean validFile;
  private ResourceBundle bundle;

  /**
   * Creates new OpenCommand and sets the FileFilter do FileChooser.
   * 
   * @param parent The JFrame parent.
   */
  public OpenAttributesCommand(/* General */InternalInterfaceAttributes parent) {
    this.parent = parent;
    fileChooser.setFileFilter(filter);
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.mesh.langpack.UiRichMeshJOGL",
        parent.getLocale());
  }

  /**
   * Calls the file chooser and opens a stored model.
   * 
   * @see gui.command.Command#execute()
   */
  public void execute() {
    validFile = false;
    while (!validFile) {
      int retVal = fileChooser.showOpenDialog(parent);
      if (retVal == JFileChooser.APPROVE_OPTION) {
        // Checks if the file exists and is readable
        File file = fileChooser.getSelectedFile();
        if (file.exists() && file.isFile() && file.canRead()) {
          validFile = true;
        } else {
          JOptionPane.showMessageDialog(parent,
              bundle.getString("file") + " \"" + fileChooser.getSelectedFile().getPath() + "\" "
                  + bundle.getString("doesntExist") + ".",
              bundle.getString("errorMessage"), JOptionPane.ERROR_MESSAGE);
        }
      } else {
        return;
      }
    }
    Object objAux = new Object();
    try {
      ObjectInputStream stream = new ObjectInputStream(
          new FileInputStream(fileChooser.getSelectedFile()));
      objAux = stream.readObject();
      stream.close();
    } catch (Exception exc) {
      Toolkit.getDefaultToolkit().beep();
      JOptionPane.showMessageDialog(parent, bundle.getString("openError"),
          bundle.getString("errorMessage"), JOptionPane.ERROR_MESSAGE);
    }

    if (objAux instanceof AttributesJOGLFile) {
      AttributesJOGLFile file = (AttributesJOGLFile) objAux;

      HalfEdgeDataStructure dataStructure = file.getDataStructure();

      dataStructure.setId(fileChooser.getSelectedFile().getName().replaceAll(".iatt", ""));

      if (ModelList.getModelList().containsKey(dataStructure.getId())) {
        ModelList.getModelList().remove(dataStructure.getId());
        ModelList.getModelList().put(dataStructure.getId(), dataStructure);
        InternalInterfaceAttributes intFrame = InternalInterfaceAttributes
            .createInstance(file.getCombinable());
        intFrame.setInitialInterface();
        intFrame.validate();
        intFrame.setCombinable(file.getCombinable());
        ((IView) intFrame.getView()).setViewState(file.getViewState());
        ((IView) intFrame.getView()).getController().setModel(dataStructure);

        // for (int i = 0; i <
        // file.getCombinable().getLoadCombinations().size(); i++) {
        // ArrayList<String> list = new ArrayList<String>();
        // for (int j = 0; j <
        // file.getCombinable().getLoadCombinations().get(i).getLoadCasesList().size();
        // j++) {
        // list.add(file.getCombinable().getLoadCombinations().get(i).getLoadCasesList().get(j).getLabel());
        // }
        //
        // ((AttributesViewState)((IViewJOGL)
        // intFrame.getView()).getViewStateJOGL()).getVisibleLoads().put(file.getCombinable().getLoadCombinations().get(i).getLabel(),
        // list);
        // }

        (((IView) (/* (GeneralInternalInterfaceAttributes) */ intFrame).getView()).getController())
            .init();
        parent.getOwner().addInternalFrame(intFrame);
        intFrame.toFront();
        // ((IViewJOGL) intFrame.getView()).getControllerJOGL().fit();

        String message = bundle.getString("fileOverrided");
        JOptionPane.showMessageDialog(intFrame.getOwner(), message, bundle.getString("warning"),
            JOptionPane.INFORMATION_MESSAGE);

      } else {
        dataStructure.setId(fileChooser.getSelectedFile().getName().replaceAll(".iatt", ""));
        ModelList.getModelList().put(dataStructure.getId(), dataStructure);
        InternalInterfaceAttributes intFrame = InternalInterfaceAttributes
            .createInstance(file.getCombinable());
        intFrame.setInitialInterface();
        intFrame.validate();
        intFrame.setCombinable(file.getCombinable());
        ((IView) intFrame.getView()).setViewState(file.getViewState());
        ((IView) intFrame.getView()).getController().setModel(dataStructure);

        (((IView) (/* (GeneralInternalInterfaceAttributes) */ intFrame).getView()).getController())
            .init();
        intFrame.setTitle(dataStructure.getId());
        parent.getOwner().addInternalFrame(intFrame);
        intFrame.toFront();
        // intFrame.getView().getController().fit();
      }

    }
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
