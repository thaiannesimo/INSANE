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
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.persistence.pdfreport.PdfReport;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;

import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 * A command to break edges into smaller edges.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 17 fev 2009
 */
public class GenerateReportCommand implements Command {

  private InternalInterface intFrame;
  private final JFileChooser fileChooser = new JFileChooser();
  private final ExtensionFileFilter filter = new ExtensionFileFilter("pdf", "INSANE-REPORT Files");
  private boolean validFile;
  private HalfEdgeDataStructure dataStructure;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   */
  public GenerateReportCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.fileChooser.setFileFilter(filter);

  }

  /**
   * The execute method.<br>
   */
  public void execute() {
    String path = "";
    dataStructure = ((IView) ((GeneralInternalInterfacePostp) intFrame).getView()).getController().getModel();
    if (intFrame instanceof GeneralInternalInterfacePostp) {
      if (dataStructure != null) {
        validFile = false;
        while (!validFile) {
          fileChooser.setDialogTitle("Save Report");
          int retVal = fileChooser.showSaveDialog(intFrame);
          if (retVal == JFileChooser.APPROVE_OPTION) {
            // Getting the file name
            String s = fileChooser.getSelectedFile().getName();
            // Getting the file extension
            String ext = new String();
            int i = s.lastIndexOf('.');
            if (i > 0 && i < s.length() - 1) {
              ext = s.substring(i + 1).toLowerCase();
            }
            // Comparing the extension
            if (!ext.equals("pdf")) {
              s = s + ".pdf";
              File file = fileChooser.getSelectedFile();
              // Changing the file in case of no good extensions
              fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
            }
            // Checks if the file exists
            if (fileChooser.getSelectedFile().exists()) {
              if (((GeneralInternalInterfacePostp) intFrame).getPath()
                  .equals(fileChooser.getSelectedFile().getPath())) {
                validFile = true;
              } else {
                int value = 10;
                value = JOptionPane.showConfirmDialog(intFrame,
                    "File \"" + fileChooser.getSelectedFile().getPath() + "\" exists.\nDo you want to replace it?",
                    "Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (value == JOptionPane.YES_OPTION) {
                  validFile = true;
                }
              }
            } else {
              validFile = true;
            }
          } else {
            return;
          }
        }
        path = fileChooser.getSelectedFile().getPath();
      }
    }

    /*******************************************************************************/
    String xmlFile = ((GeneralInternalInterfacePostp) intFrame).getPath();

    // Teste da classe BarDiagramsFromXML
    // BarDiagramsFromXML bd = new BarDiagramsFromXML(XMLFile);
    //
    // HashMap<String, ArrayList<IPoint3d>> forceDiagrams =
    // bd.getForceDiagram("1", 0.1);
    // HashMap<String, ArrayList<IPoint3d>> dispDiagrams =
    // bd.getDisplacementDiagram("1", forceDiagrams);
    // Increment deformada = bd.getDeformedShape("1", dispDiagrams);

    PdfReport report = PdfReport.createInstance(xmlFile);
    report.setPdfFile(path);
    report.setPrintAll(true);
    File file = fileChooser.getSelectedFile();
    try {
      report.create();
      // File tempFile = new
      // File(path.split(path.split("/")[path.split("/").length -
      // 1].split(".pdf")[0])[0] + path.split("/")[path.split("/").length -
      // 1].split(".pdf")[0] + "-temp.pdf");
      File tempFile = new File(path + "-temp.pdf");
      tempFile.delete();
    } catch (Exception e) {
      System.out.println("ERROR: REPORT NOT GENERATED!");
      file.delete();
      e.printStackTrace();
    }

    /*******************************************************************************/
  }

  /** Impossible to undo - not implemented. */
  public void undo() {
  }

  /** Impossible to redo - not implemented. */
  public void redo() {
  }

} // end of this class
