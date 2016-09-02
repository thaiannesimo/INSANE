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

package br.ufmg.dees.insane.ui.rich.postp.view.command;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SetPathLoadingFilesCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.persistence.PersistenceHalfEdgeAsXML;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;

import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo. Its "execute" method fills the current fem model with the data
 * from a XML file in a given file.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since 19/10/2008
 */
public class ImportPostpXMLCommand implements Command {

  private InsaneInterface owner;
  private JFileChooser fileChooser = new JFileChooser();
  private ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "xml" },
      "INSANE Files");
  // private PostpModel postpModelMesh;
  private boolean validFile;
  private SetPathLoadingFilesCommand setPath;

  /**
   * Creates new ImportXMLCommand and sets the FileFilter of FileChooser.
   * 
   * @param parent The JFrame parent.
   */
  public ImportPostpXMLCommand(InsaneInterface parent) {
    this.owner = parent;
    fileChooser.setFileFilter(filter);
    setPath = new SetPathLoadingFilesCommand(owner);
  }

  /**
   * The constructor of this class.
   * 
   * @param parent prent
   * @param path path
   * @param modelName model label.
   */
  public ImportPostpXMLCommand(InsaneInterface parent, String path, String modelName) {
    this.owner = parent;
    this.fileChooser.setFileFilter(filter);
    setPath = new SetPathLoadingFilesCommand(owner);
  }

  /**
   * Calls the file chooser an encode the fem model as a XML file.
   * 
   * @throws Exception
   */
  public void execute() {
    validFile = false;
    while (!validFile) {
      fileChooser.setCurrentDirectory(new File(getPath()));
      int retVal = fileChooser.showOpenDialog(owner);
      if (retVal == JFileChooser.APPROVE_OPTION) {
        // Checks if the file exists and is readable
        File file = fileChooser.getSelectedFile();
        if (file.exists() && file.isFile() && file.canRead()) {
          validFile = true;
        } else {
          JOptionPane.showMessageDialog(owner,
              "File \"" + fileChooser.getSelectedFile().getPath() + "\" doesn't exist.",
              "Error Message", JOptionPane.ERROR_MESSAGE);
        }
      } else {
        return;
      }
    }

    PersistenceHalfEdgeAsXML p = new PersistenceHalfEdgeAsXML();
    HalfEdgeDataStructure hemodel = new HalfEdgeDataStructure();
    String pathFile = "";
    try {
      pathFile = fileChooser.getSelectedFile().getAbsolutePath();
      p.fillInsaneFromFile(pathFile);
      hemodel = p.getHeModel();
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    setPath.setLastFolderPath(pathFile);
    setPath.execute();

    GeneralInternalInterfacePostp intFrame = new GeneralInternalInterfacePostp();
    intFrame.setPath(fileChooser.getSelectedFile().getPath());
    intFrame.setModelName(fileChooser.getSelectedFile().getName());
    intFrame.validate();
    PostpModel postpModel = new PostpModel();
    StepPostp step = new StepPostp();
    step.setLabel(fileChooser.getSelectedFile().getName());
    step.setModel(hemodel);
    postpModel.getModelList().add(step);
    intFrame.setPostpModel(postpModel);
    intFrame.setModel(hemodel);
    intFrame.setTitle(hemodel.getId());
    this.owner.addInternalFrame(intFrame);
    this.owner.getItemSave().setVisible(true);
    this.owner.getItemSaveAs().setVisible(true);
    intFrame.toFront();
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
