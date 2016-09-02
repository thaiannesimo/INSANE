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

package br.ufmg.dees.insane.ui.rich.geo.view.command;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.geo.FramedStaticLinearInternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geo.view.GeoJOGLFile;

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
 * @author Samuel Penna, Flavio Fonseca, Roque Pitangueira, Carlos Belem
 * @since 23 July 2009
 * @see gui.command.Command
 */
public class OpenFrameGeoCommand implements Command {

  private FramedStaticLinearInternalInterfaceGeoJOGL parent;
  private JFileChooser fileChooser = new JFileChooser();
  private ExtensionFileFilter filter = new ExtensionFileFilter("igeo", "INSANE-GEOMETRY Files");
  private boolean validFile;
  private ResourceBundle bundle;

  /**
   * Creates new OpenCommand and sets the FileFilter do FileChooser.
   * 
   * @param parent The JFrame parent.
   */
  public OpenFrameGeoCommand(FramedStaticLinearInternalInterfaceGeoJOGL parent) {
    this.parent = parent;
    fileChooser.setFileFilter(filter);
  }

  /**
   * Calls the file chooser and opens a stored model.
   * 
   * @see gui.command.Command#execute()
   */
  public void execute() {
    bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langpack.UiRichPrep",
        parent.getLocale());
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
              bundle.getString("cmdOpenFrameWarning1") + fileChooser.getSelectedFile().getPath()
                  + bundle.getString("cmdOpenFrameWarning2"),
              bundle.getString("cmdOpenFrameWarning"), 2);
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
      JOptionPane.showMessageDialog(parent, bundle.getString("cmdOpenFrameWarning3"),
          bundle.getString("cmdOpenFrameWarning"), 2);
    }

    if (objAux instanceof GeoJOGLFile) {
      GeoJOGLFile file = (GeoJOGLFile) objAux;

      HalfEdgeDataStructure dataStructure = file.getDataStructure();

      dataStructure.setId(fileChooser.getSelectedFile().getName().replaceAll(".igeo", ""));
      if ((dataStructure.getFacesList().size() == 0) || ((dataStructure.getFacesList().size() == 1)
          & dataStructure.getFacesList().get(0) == null)) {

        if (ModelList.getModelList().containsKey(dataStructure.getId())) {

          JOptionPane.showMessageDialog(parent.getOwner(), bundle.getString("dlgExistModel"),
              bundle.getString("cmdOpenFrameWarning"), 2);

        } else {
          dataStructure.setId(fileChooser.getSelectedFile().getName().replaceAll(".igeo", ""));
          ModelList.getModelList().put(dataStructure.getId(), dataStructure);
          String modelName = fileChooser.getSelectedFile().getName();
          String path = fileChooser.getSelectedFile().getPath();
          parent.setPath(path);
          FramedStaticLinearInternalInterfaceGeoJOGL intFrame = new FramedStaticLinearInternalInterfaceGeoJOGL();
          intFrame.setPath(path);
          intFrame.setModelName(modelName);
          intFrame.validate();
          ((IView) intFrame.getView()).getController().setModel(dataStructure);
          // ((IViewJOGL)
          // intFrame.getView()).setViewStateJOGL(file.getViewState());
          intFrame
              .setTitle("INSANE " + InsaneProperties.getVersion() + " - " + dataStructure.getId());
          parent.getOwner().addInternalFrame(intFrame);
          intFrame.toFront();
          ((IView) intFrame.getView()).getController().fit();
        }
      } else {
        JOptionPane.showMessageDialog(parent, bundle.getString("dlgModelName_msg6"),
            bundle.getString("cmdOpenFrameWarning"), 2);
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
