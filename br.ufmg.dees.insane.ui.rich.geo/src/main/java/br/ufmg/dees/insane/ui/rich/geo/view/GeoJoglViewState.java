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

package br.ufmg.dees.insane.ui.rich.geo.view;

import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;

import java.io.Serializable;

/**
 * A class representing the state of the model.
 * 
 * @author Carlos Henrique Belem Vilela
 * @see postp.DesktopPostp
 * @see postp.DrawingArea
 * @since 17 October 2008
 */
public class GeoJoglViewState extends ViewState implements Serializable {

  private VertexVisualizable vertexVisualizable = new VertexVisualizable();
  private EdgeVisualizable edgeVisualizable = new EdgeVisualizable();
  private FaceVisualizable faceVisualizable = new FaceVisualizable();

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  /**
   * The class constructor.
   */
  public GeoJoglViewState() {
    setSnap(false);
    setGrid(false);
    super.setAxisMarkSize(0.5);
    super.setAxisAtBarycenter(true);
    super.setAxisXPosition(0.0);
    super.setAxisYPosition(0.0);
    super.setAxisZPosition(0.0);
  }

  /**
   * Returns the vertexVisualizable.
   * @return the vertexVisualizable
   */
  public VertexVisualizable getVertexVisualizable() {
    return vertexVisualizable;
  }

  /**
   * Sets VertexVisualizable.
   * @param vertexVisualizable the vertexVisualizable to set
   */
  public void setVertexVisualizable(VertexVisualizable vertexVisualizable) {
    this.vertexVisualizable = vertexVisualizable;
  }

  /**
   * Returns the edgeVisualizable.
   * @return the edgeVisualizable
   */
  public EdgeVisualizable getEdgeVisualizable() {
    return edgeVisualizable;
  }

  /**
   * Sets EdgeVisualizable.
   * @param edgeVisualizable the edgeVisualizable to set
   */
  public void setEdgeVisualizable(EdgeVisualizable edgeVisualizable) {
    this.edgeVisualizable = edgeVisualizable;
  }

  /**
   * Returns the faceVisualizable.
   * @return the faceVisualizable
   */
  public FaceVisualizable getFaceVisualizable() {
    return faceVisualizable;
  }

  /**
   * Sets FaceVisualizable.
   * @param faceVisualizable the faceVisualizable to set
   */
  public void setFaceVisualizable(FaceVisualizable faceVisualizable) {
    this.faceVisualizable = faceVisualizable;
  }

}
