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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.INotePad;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JInternalFrame;


/**
 * A class to show data from selection.
 * 
 * @author Samuel
 * @since october 10th 2019
 */
public class ListDataCrackPathCommand implements Command {

  private final ResourceBundle bundle;
  private GeneralInternalInterfacePostp intFrame;

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface.
   */
  public ListDataCrackPathCommand(JInternalFrame parent) {
    this.intFrame = (GeneralInternalInterfacePostp) parent;

    this.bundle = ResourceBundle.getBundle("UiRichPostp", parent.getLocale());
  }

  @Override
  public void execute() {
    Thread r = new Thread() {
      @SuppressWarnings("unchecked")
      @Override
      public void run() {
        intFrame = ((GeneralInternalInterfacePostp) (intFrame.getOwner()).getDesktop().getSelectedFrame());
        ArrayList<Vertex> vertices = (ArrayList<Vertex>) intFrame.getModel().getValues().get("CrackNodes");
        INotePad window = new INotePad();
        window.getTextArea().setFont(new java.awt.Font("Monospaced", 0, 14));
        window.setCurrentThread(this);
        window.setTitle(bundle.getString("dlgInformationTitle"));
        window.getTextArea().append(getData(vertices));
        window.setVisible(true);
        window.load();
      }
    };
    r.start();
  }

  /**
   * Creating data to write.
   * @param xyPlot the model.
   * @return data.
   */
  private String getData(ArrayList<Vertex> vertices) {
    DecimalFormat numberFormat = new DecimalFormat();
    numberFormat.setDecimalSeparatorAlwaysShown(false);
    numberFormat.setGroupingUsed(true);
    numberFormat.setMaximumFractionDigits(15);
    numberFormat.setMinimumFractionDigits(15);
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator(',');
    numberFormat.setDecimalFormatSymbols(fsym);

    String data = "";

      ArrayList<Vertex> vertexList = vertices;

      // Defining column
      ArrayList<Integer> cols = new ArrayList<Integer>();

      // creating heads
      ArrayList<String> heads = new ArrayList<String>();
      // head NODE
      String key = "NODE";
      heads.add(key);

      cols.add(((vertexList.get(vertexList.size() - 1).getId().length() > 4) ? vertexList.get(vertexList.size() - 1).getId().length() : 4) + 5);
      // head COORD-X
      key = "COORD-X";
      heads.add(key);
      cols.add(key.length() + 9);
      // head COORD-Y
      key = "COORD-Y";
      heads.add(key);
      cols.add(key.length() + 9);
      // head COORD-Z
      key = "COORD-Z";
      heads.add(key);
      cols.add(key.length() + 9);

      String head = "";
      head += alignmentLeft(heads.get(0), cols.get(0));
      head += alignmentLeft(heads.get(1), cols.get(1));
      head += alignmentLeft(heads.get(2), cols.get(2));
      head += alignmentLeft(heads.get(3), cols.get(3));
      // writing heads
      for (int k = 4; k < heads.size(); k++) {
        head += alignmentLeft(heads.get(k), cols.get(k));
      }
      head += "\n";
      data += head;

      DecimalFormat fmtCoords = new DecimalFormat("0.000000000");
      for (int j = 0; j < vertexList.size(); j++) {
        Vertex vertex = vertexList.get(j);
        String text = "";
        text += alignmentLeft(vertex.getId(), cols.get(0));
        text += alignmentLeft(fmtCoords.format(vertex.getCoords().getX()) + "", cols.get(1));
        text += alignmentLeft(fmtCoords.format(vertex.getCoords().getY()) + "", cols.get(2));
        text += alignmentLeft(fmtCoords.format(vertex.getCoords().getZ()) + "", cols.get(3));
        data += text + "\n";
      }

    return data;
  }
  
  protected static String alignmentLeft(String d, int n) {
    char[] aux = d.toCharArray();
    for (int i = aux.length; i < n; i++) {
      d = d + " ";
    }
    return d;
  }

  protected static String alignmentRight(String d, int n) {
    char[] aux = d.toCharArray();
    for (int i = aux.length; i < n; i++) {
      d = " " + d;
    }
    return d;
  }

  @Override
  public void undo() {

  }

  @Override
  public void redo() {

  }

  /**
   * The method return the getIntFrame.
   * 
   * @return the intFrame
   */
  public GeneralInternalInterfacePostp getIntFrame() {
    return intFrame;
  }

  /**
   * The method sets the InternalInterfacePostp.
   * 
   * @param intFrame the intFrame to set
   */
  public void setIntFrame(GeneralInternalInterfacePostp intFrame) {
    this.intFrame = intFrame;
  }

}
