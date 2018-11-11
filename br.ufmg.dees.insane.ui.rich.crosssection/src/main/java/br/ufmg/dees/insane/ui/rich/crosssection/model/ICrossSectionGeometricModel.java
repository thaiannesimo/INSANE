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

package br.ufmg.dees.insane.ui.rich.crosssection.model;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.Serializable;

/**
 * The geometric model for the Universal Beam Cross Section.
 * 
 * @author Débora Cordeiro
 * @since 2008
 */
public class ICrossSectionGeometricModel extends CrossSectionGeometricModel implements Serializable {

  private static final long serialVersionUID = 1L;
  // web thickness
  private double wThic;
  // flange thickness
  private double fThic;
  // web length
  private double wLen;
  // flange length
  private double fLen;

  /**
   * The Constructor method for this class.
   */
  public ICrossSectionGeometricModel() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param wThic the web thickness
   * @param fThic the flange thickness
   * @param wLen the web length
   * @param fLen the flange length
   */
  public ICrossSectionGeometricModel(double wThic, double fThic, double wLen, double fLen) {

    this.wThic = wThic;
    this.fThic = fThic;
    this.wLen = wLen;
    this.fLen = fLen;
    super.setDataStructure(new HalfEdgeDataStructure());

    computePoints();
  }

  /**
   * This method computes the I beam points & creates it's
   * {@link HalfEdgeDataStructure}.
   */
  public void computePoints() {

    IPoint3d p0 = new IPoint3d(-wThic / 2, -wLen / 2, 0.0);
    IPoint3d p1 = new IPoint3d(-fLen / 2, -wLen / 2, 0.0);
    IPoint3d p2 = new IPoint3d(-fLen / 2, -(wLen / 2) - fThic, 0.0);

    IPoint3d p3 = new IPoint3d(fLen / 2, -(wLen / 2) - fThic, 0.0);
    IPoint3d p4 = new IPoint3d(fLen / 2, -wLen / 2, 0);
    IPoint3d p5 = new IPoint3d(wThic / 2, -wLen / 2, 0);

    IPoint3d p6 = new IPoint3d(wThic / 2, wLen / 2, 0);
    IPoint3d p7 = new IPoint3d(fLen / 2, wLen / 2, 0);
    IPoint3d p8 = new IPoint3d(fLen / 2, (wLen / 2) + fThic, 0.0);

    IPoint3d p9 = new IPoint3d(-fLen / 2, (wLen / 2) + fThic, 0.0);
    IPoint3d p10 = new IPoint3d(-fLen / 2, wLen / 2, 0.0);
    IPoint3d p11 = new IPoint3d(-wThic / 2, wLen / 2, 0.0);

    ConstructVertex mv = new ConstructVertex(this.getDataStructure());
    mv.addVertex(p0);
    mv.addVertex(p1);
    mv.addVertex(p2);
    mv.addVertex(p3);
    mv.addVertex(p4);
    mv.addVertex(p5);
    mv.addVertex(p6);
    mv.addVertex(p7);
    mv.addVertex(p8);
    mv.addVertex(p9);
    mv.addVertex(p10);
    mv.addVertex(p11);

    this.createEdges();
    this.createsFace();

  }

  /**
   * Returns the wThic.
   * @return the wThic
   */
  public double getWThic() {
    return wThic;
  }

  /**
   * Sets the wThic.
   * @param thic the wThic to set
   */
  public void setWThic(double thic) {
    wThic = thic;
  }

  /**
   * Returns the fThic.
   * @return the fThic
   */
  public double getFThic() {
    return fThic;
  }

  /**
   * Sets the fThic.
   * @param thic the fThic to set
   */
  public void setFThic(double thic) {
    fThic = thic;
  }

  /**
   * Returns the wLen.
   * @return the wLen
   */
  public double getWLen() {
    return wLen;
  }

  /**
   * Sets the wLen.
   * @param len the wLen to set
   */
  public void setWLen(double len) {
    wLen = len;
  }

  /**
   * Returns the fLen.
   * @return the fLen
   */
  public double getFLen() {
    return fLen;
  }

  /**
   * Sets the fLen.
   * @param len the fLen to set
   */
  public void setFLen(double len) {
    fLen = len;
  }

}
