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

package br.ufmg.dees.insane.xyzplot.view;

import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.xyzplot.controller.XyzPlotController;

import com.jogamp.opengl.GLCapabilities;
import com.jogamp.opengl.GLProfile;

import java.io.Serializable;

import javax.swing.JInternalFrame;

/**
 * XYPlotView.
 * 
 * @author Samuel Penna, Roque Pitangueira
 */
public class XyzPlotView extends IView implements Serializable {

  private static final long serialVersionUID = 1L;

  private InternalInterfaceXyzPlot parent;

  /**
   * The constructor of this class.
   * 
   * @param parent the interface that contain this view.
   */
  public XyzPlotView(InternalInterfaceXyzPlot parent) {
    this.parent = parent;
    super.setViewState(new XyzPlotViewState());

    // Get the default OpenGL profile, reflecting the best for your running
    // platform
    GLProfile glp = GLProfile.getDefault();
    // Specifies a set of OpenGL capabilities, based on your profile.
    GLCapabilities caps = new GLCapabilities(glp);
    caps.setDoubleBuffered(true);
    caps.setHardwareAccelerated(true);

    DrawingArea canvas = new DrawingArea(this, caps);

    super.setDrawingArea(canvas);
    super.setController(new XyzPlotController(this));
  }

  /**
   * Returns parent interface.
   * 
   * @return parent interface
   */
  public JInternalFrame getInterface() {
    return this.parent;
  }

  /**
   * Sets parente interface.
   * 
   * @param par parent inteface
   */
  public void setInterface(JInternalFrame par) {
    this.parent = (InternalInterfaceXyzPlot) par;
  }

  /**
   * Sets message.
   * 
   * @param message message
   */
  public void setMessage(String message) {
  }

  /**
   * Coordinates.
   * @param xcoord coord x
   * @param ycoord coord y
   * @param zcoord coord z
   */
  public void setCoord(String xcoord, String ycoord, String zcoord) {
    this.parent.setCoord(xcoord, ycoord, zcoord);
  }

}
