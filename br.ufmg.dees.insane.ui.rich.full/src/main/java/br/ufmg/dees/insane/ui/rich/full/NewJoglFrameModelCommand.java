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

package br.ufmg.dees.insane.ui.rich.full;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.geo.FramedStaticLinearInternalInterfaceGeoJogl;
import br.ufmg.dees.insane.ui.rich.geo.InternalInterfaceGeoJogl;
import br.ufmg.dees.insane.ui.rich.geo.view.GeoJoglFile;
import br.ufmg.dees.insane.ui.rich.geo.view.GeoJoglViewState;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.util.ResourceBundle;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

/**
 * NewJoglFrameModelCommand class.
 * @author Samuel Silva Penna
 */
public class NewJoglFrameModelCommand implements Command {

  private InsaneInterface parent;
  private JFileChooser fileChooser;
  private ResourceBundle bundle;
  private JFrame frame;
  private boolean hasDialog = false;

  /**
   * Constructor.
   * @param parent The InternalInterface
   */
  public NewJoglFrameModelCommand(InsaneInterface parent) {
    this.parent = parent;
    bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep", parent.getLocale());
  }

  /**
   * Constructor.
   * @param parent The InternalInterface
   * @param frame The frame that calls this command and will be closed
   */
  public NewJoglFrameModelCommand(InsaneInterface parent, JFrame frame) {
    this.parent = parent;
    this.frame = frame;
    this.hasDialog = true;
    bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep", frame.getLocale());
  }

  /**
   * Makes the model.
   */
  public void execute() {

    if (ModelList.getModelList().size() == 0) {
      fileChooser = new JFileChooser();
      String s = bundle.getString("dlgModelName_msg1");
      fileChooser.setSelectedFile(new File(s));
      fileChooser.setFileFilter(new ExtensionFileFilter("igeo", "INSANE-PREP Files"));
      fileChooser.setDialogTitle(bundle.getString("dlgModelName_msg0"));
      fileChooser.setApproveButtonText(bundle.getString("btnOk"));

      int optionButton = fileChooser.showDialog(parent, null);

      if (optionButton == JFileChooser.APPROVE_OPTION) {
        File file = fileChooser.getSelectedFile();
        if (file.exists() && file.isFile() && file.canRead()) {
          JOptionPane.showMessageDialog(parent, bundle.getString("dlgModelName_msg7"), bundle.getString("dlgErrorMsg"),
              JOptionPane.ERROR_MESSAGE);
        } else {
          String modelName = fileChooser.getSelectedFile().getName();
          String path = fileChooser.getSelectedFile().getPath();
          parent.setPath(path);

          FramedStaticLinearInternalInterfaceGeoJogl intFrame = new FramedStaticLinearInternalInterfaceGeoJogl();
          intFrame.setPath(path);
          intFrame.setModelName(modelName);

          parent.addInternalFrame(intFrame);
          ((FramedStaticLinearInternalInterfaceGeoJogl) intFrame).getModel().setId(modelName);
          parent.getItemSave().setVisible(true);
          parent.getItemSaveAs().setVisible(true);

          // Saving the model.
          save(intFrame, path, modelName);

          // Opening a dialog to set the limits.
          // GridSettingsDialog dlg = new GridSettingsDialog(intFrame);
          // dlg.setVisible(true);

          if (hasDialog) {
            this.frame.dispose();
          }
        }
      }
    }
  }

  /**
   * Writes model on disc using a FileOutputStream and an ObjectOutputStream.
   * 
   * @param parent interface
   * @param path path
   * @param label label
   */
  private void save(InternalInterfaceGeoJogl parent, String path, String label) {
    if (parent instanceof FramedStaticLinearInternalInterfaceGeoJogl) {
      try {
        File modelFile = new File(path);
        modelFile.mkdir();

        FileOutputStream serialStream = new FileOutputStream(path + File.separator + label + ".igeo");
        ObjectOutputStream stream = new ObjectOutputStream(serialStream);

        HalfEdgeDataStructure dataStructure = ((IView) parent.getView()).getController().getModel();
        GeoJoglViewState viewState = (GeoJoglViewState) ((IView) parent.getView()).getViewState();
        GeoJoglFile geofile = new GeoJoglFile(dataStructure, viewState);

        stream.writeObject(geofile);
        serialStream.flush();
        parent.setTitle("INSANE " + InsaneProperties.getVersion() + " - " + parent.getModelName());
        stream.close();
      } catch (Exception exc) {
        Toolkit.getDefaultToolkit().beep();
        JOptionPane.showMessageDialog(parent, "Couldn't save file!", "Error Message", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  /**
   * Impossible to undo - Not implemented.
   */
  public void undo() {
  }

  /**
   * Impossible to redo - Not implemented.
   */
  public void redo() {
  }

  /**
   * Sets frame.
   * @param frame the frame to set
   */
  public void setFrame(InsaneInterface frame) {
    this.parent = frame;
  }

}