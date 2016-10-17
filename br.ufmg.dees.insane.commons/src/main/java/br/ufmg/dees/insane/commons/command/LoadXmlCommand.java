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

package br.ufmg.dees.insane.commons.command;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.dialogs.XmlDialog;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;

import java.io.File;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.StringTokenizer;

import javax.swing.JFileChooser;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo.
 * 
 * @author Procopio, Carlos & Amorim, Maria & Sales, Gabriel & Dolabela, Mateus
 *         & Bernis, Anna.
 * @since 2015
 */
public class LoadXmlCommand implements Command {

  private InsaneInternalInterface parent;
  private HalfEdgeDataStructure heds;
  private XmlDialog dlg = null;

  private JFileChooser chooser = new JFileChooser();
  private String extension;
  private final ExtensionFileFilter filterDeg = new ExtensionFileFilter(new String[] { "ideg" }, "Degeneration Files");
  private final ExtensionFileFilter filterGeo = new ExtensionFileFilter(new String[] { "igeo" }, "Geometry Files");
  private final ExtensionFileFilter filterMesh = new ExtensionFileFilter(new String[] { "imesh" }, "Mesh Files");
  // private final ExtensionFileFilter filterFrame = new ExtensionFileFilter(new
  // String[] { "iframe" }, "Frame Files");

  /**
   * the {@link Constructor#}.
   * 
   * @param parent the internal interface
   * @param extension the interface corresponding extension
   */
  public LoadXmlCommand(InsaneInternalInterface parent, String extension) {
    this.parent = parent;
    this.extension = extension;
  }

  /**
   * Open and draw the elements described on a XML file.
   */
  public void execute() {

    // Set the file filter for the current interface and the choosable options.
    if (extension == "ideg") {
      chooser.setFileFilter(filterDeg);
      chooser.addChoosableFileFilter(filterMesh);
      chooser.addChoosableFileFilter(filterGeo);
      // chooser.addChoosableFileFilter(filterFrame);
    } else if (extension == "igeo") {
      chooser.setFileFilter(filterGeo);
      chooser.addChoosableFileFilter(filterMesh);
      chooser.addChoosableFileFilter(filterDeg);
      // chooser.addChoosableFileFilter(filterFrame);
    } else if (extension == "imesh") {
      chooser.setFileFilter(filterMesh);
      chooser.addChoosableFileFilter(filterGeo);
      chooser.addChoosableFileFilter(filterDeg);
      // chooser.addChoosableFileFilter(filterFrame);
      // } else if (extension == "iframe") {
      // chooser.setFileFilter(filterFrame);
      // chooser.addChoosableFileFilter(filterGeo);
      // chooser.addChoosableFileFilter(filterDeg);
      // chooser.addChoosableFileFilter(filterMesh);
    }

    int returnVal = chooser.showOpenDialog(parent);
    if (returnVal == JFileChooser.APPROVE_OPTION) {

      String selectedExtension = chooser.getFileFilter().getDescription();

      StringTokenizer st = new StringTokenizer(selectedExtension, ".");
      selectedExtension = st.nextToken();
      selectedExtension = st.nextToken(")");

      boolean extensionBoolean = chooser.getSelectedFile().getAbsolutePath().endsWith(selectedExtension);

      // Tests if the selected file exists.
      File newdirPath = null;
      Path path = FileSystems.getDefault().getPath(chooser.getSelectedFile().getAbsolutePath());
      boolean ifFileExists = Files.exists(path, LinkOption.NOFOLLOW_LINKS);

      if (extensionBoolean) {
        if (ifFileExists) {
          newdirPath = chooser.getSelectedFile();
        } else {
          System.out.println("File does not exist.");
        }
      } else {
        path = FileSystems.getDefault().getPath(chooser.getSelectedFile().getAbsolutePath() + selectedExtension);
        ifFileExists = Files.exists(path, LinkOption.NOFOLLOW_LINKS);

        if (ifFileExists) {
          newdirPath = new File(chooser.getSelectedFile().getAbsolutePath() + selectedExtension);
        } else {
          System.out.println("File does not exist.");
        }
      }

      ProcessingXmlConstructor pxmlc = new ProcessingXmlConstructor(parent, heds);
      pxmlc.setNewdirPath(newdirPath);

      pxmlc.setIsLoad(true);

      Thread threadProcessing = new Thread(pxmlc);

      dlg = new XmlDialog(parent, threadProcessing, false);
      pxmlc.setDlg(dlg);

      threadProcessing.start();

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
