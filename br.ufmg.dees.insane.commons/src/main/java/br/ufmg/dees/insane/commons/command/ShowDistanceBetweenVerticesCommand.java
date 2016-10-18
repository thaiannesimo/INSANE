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

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * A command to show the distance between two vertices.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 17 mar 2009
 */
public class ShowDistanceBetweenVerticesCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterface
   */
  public ShowDistanceBetweenVerticesCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getLocale());
  }

  /**
   * The execute method.
   */
  public void execute() {
    boolean v = controller.getSelectedVerticesList().size() == 0;

    da.removeAllCommands();

    if (v) {
      new ShowDistanceBetweenVerticesNoneSelectedCommand(intFrame).execute();
    } else {
      if ((controller.getSelectedVerticesList().size() == 2)) {
        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
        numberFormat.setMaximumFractionDigits(4);
        numberFormat.setMinimumFractionDigits(4);

        IPoint3d p1 = controller.getSelectedVerticesList().get(0).getCoords();
        IPoint3d p2 = controller.getSelectedVerticesList().get(1).getCoords();

        double distX = Math.sqrt((p1.getX() - p2.getX()) * (p1.getX() - p2.getX()));
        double distY = Math.sqrt((p1.getY() - p2.getY()) * (p1.getY() - p2.getY()));
        double distZ = Math.sqrt((p1.getZ() - p2.getZ()) * (p1.getZ() - p2.getZ()));
        double dist = Math.sqrt(distX * distX + distY * distY + distZ * distZ);

        String dist1, dist2, dist3, dist4;
        dist1 = "";
        dist2 = "";
        dist3 = "";
        dist4 = "";
        if (distX < 0.001) {
          if (distX == 0) {
            dist1 = "0.000";
          } else {
            double d = distX;
            Integer p = 0;
            while (d < 1) {
              p = p + 1;
              d = d * 10;
            }
            DecimalFormat fmt1 = new DecimalFormat("0.0000");
            String string1 = fmt1.format(d);
            String[] part1 = string1.split("[,]");
            dist1 = part1[0] + "." + part1[1] + "E-" + p;
          }
        }
        if (distY < 0.001) {
          if (distY == 0) {
            dist2 = "0.0000";
          } else {
            double d = distY;
            Integer p = 0;
            while (d < 1) {
              p = p + 1;
              d = d * 10;
            }
            DecimalFormat fmt1 = new DecimalFormat("0.0000");
            String string1 = fmt1.format(d);
            String[] part1 = string1.split("[,]");
            dist2 = part1[0] + "." + part1[1] + "E-" + p;
          }
        }
        if (distZ < 0.001) {
          if (distZ == 0) {
            dist3 = "0.0000";
          } else {
            double d = distZ;
            Integer p = 0;
            while (d < 1) {
              p = p + 1;
              d = d * 10;
            }
            DecimalFormat fmt1 = new DecimalFormat("0.0000");
            String string1 = fmt1.format(d);
            String[] part1 = string1.split("[,]");
            dist3 = part1[0] + "." + part1[1] + "E-" + p;
          }
        }
        if (dist < 0.001) {
          if (dist == 0) {
            dist4 = "0.0000";
          } else {
            double d = dist;
            Integer p = 0;
            while (d < 1) {
              p = p + 1;
              d = d * 10;
            }
            DecimalFormat fmt1 = new DecimalFormat("0.0000");
            String string1 = fmt1.format(d);
            String[] part1 = string1.split("[,]");
            dist4 = part1[0] + "." + part1[1] + "E-" + p;
          }
        }

        if (distX > 100) {
          double d = distX;
          Integer p = 0;
          while (d > 10) {
            p = p + 1;
            d = d / 10;
          }
          DecimalFormat fmt1 = new DecimalFormat("0.0000");
          String string1 = fmt1.format(d);
          String[] part1 = string1.split("[,]");
          dist1 = part1[0] + "." + part1[1] + "E" + p;
        }
        if (distY > 100) {
          double d = distY;
          Integer p = 0;
          while (d > 10) {
            p = p + 1;
            d = d / 10;
          }
          DecimalFormat fmt1 = new DecimalFormat("0.0000");
          String string1 = fmt1.format(d);
          String[] part1 = string1.split("[,]");
          dist2 = part1[0] + "." + part1[1] + "E" + p;
        }
        if (distZ > 100) {
          double d = distZ;
          Integer p = 0;
          while (d > 10) {
            p = p + 1;
            d = d / 10;
          }
          DecimalFormat fmt1 = new DecimalFormat("0.0000");
          String string1 = fmt1.format(d);
          String[] part1 = string1.split("[,]");
          dist3 = part1[0] + "." + part1[1] + "E" + p;
        }
        if (dist > 100) {
          double d = dist;
          Integer p = 0;
          while (d > 10) {
            p = p + 1;
            d = d / 10;
          }
          DecimalFormat fmt1 = new DecimalFormat("0.0000");
          String string1 = fmt1.format(d);
          String[] part1 = string1.split("[,]");
          dist4 = part1[0] + "." + part1[1] + "E" + p;
        }

        if ((distX <= 100) & (distX >= 0.001)) {
          DecimalFormat fmt1 = new DecimalFormat("0.0000");
          String string1 = fmt1.format(distX);
          String[] part1 = string1.split("[,]");
          dist1 = part1[0] + "." + part1[1];
        }
        if ((distY <= 100) & (distY >= 0.001)) {
          DecimalFormat fmt1 = new DecimalFormat("0.0000");
          String string1 = fmt1.format(distY);
          String[] part1 = string1.split("[,]");
          dist2 = part1[0] + "." + part1[1];
        }
        if ((distZ <= 100) & (distZ >= 0.001)) {
          DecimalFormat fmt1 = new DecimalFormat("0.0000");
          String string1 = fmt1.format(distZ);
          String[] part1 = string1.split("[,]");
          dist3 = part1[0] + "." + part1[1];
        }
        if ((dist <= 100) & (dist >= 0.001)) {
          DecimalFormat fmt1 = new DecimalFormat("0.0000");
          String string1 = fmt1.format(dist);
          String[] part1 = string1.split("[,]");
          dist4 = part1[0] + "." + part1[1];
        }

        JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdSDMsg2") + "  X: " + dist1 + "      Y: " + dist2
            + "      Z: " + dist3 + "  \n" + bundle.getString("cmdSDMsg3") + dist4, bundle.getString("cmdSDMsg3"), 2);
      } else {
        new ShowDistanceBetweenVerticesNoneSelectedCommand(intFrame).execute2();
      }
    }

    da.setRightClickedCommand(new CancelCommand(intFrame));
    da.setCursor();
    da.setShape(null);
    da.setMovedCommand(new DoesNothingCommand());
  }

  /** Impossible to undo - not implemented. */
  public void undo() {
  }

  /** Impossible to redo - not implemented. */
  public void redo() {
  }

} // end of this class
