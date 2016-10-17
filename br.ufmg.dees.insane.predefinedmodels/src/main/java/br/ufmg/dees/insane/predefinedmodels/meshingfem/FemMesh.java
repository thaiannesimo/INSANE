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

package br.ufmg.dees.insane.predefinedmodels.meshingfem;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;

import java.util.ArrayList;
import java.util.Iterator;

/**  */
public abstract class FemMesh {

  private Model model;

  private ArrayList<GeometryCorner> cornersGeometry;
  private ArrayList<GeometryEdge> edgesGeometry;
  private ArrayList<GeometrySurface> surfaceGeometry;

  private int overallDiscretizationFactor;

  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

  /** @param overallFactor The overallFactor to be set. */
  public void setOverallFactor(int overallFactor) {
    overallDiscretizationFactor = overallFactor;
  }

  /** @param cornersGeometry The cornersGeometry to be set. */
  public void setCornersGeometry(ArrayList<GeometryCorner> cornersGeometry) {
    this.cornersGeometry = cornersGeometry;
  }

  /** @param edgesGeometry The edgesGeometry to be set. */
  public void setEdgesGeometry(ArrayList<GeometryEdge> edgesGeometry) {
    this.edgesGeometry = edgesGeometry;
  }

  /** @param surfaceGeometry The surfaceGeometry to be set. */
  public void setSurfaceGeometry(ArrayList<GeometrySurface> surfaceGeometry) {
    this.surfaceGeometry = surfaceGeometry;
  }

  /** @param model A BemModel. */
  public void setModel(Model model) {
    this.model = model;
  }

  /** @return The overallFactor. */
  public int getOverallFactor() {
    return overallDiscretizationFactor;
  }

  /** @return The cornersGeometry. */
  public ArrayList<GeometryCorner> getCornersGeometry() {
    return cornersGeometry;
  }

  /** @return The edgesGeometry. */
  public ArrayList<GeometryEdge> getEdgesGeometry() {
    return edgesGeometry;
  }

  /** @return The surfaceGeometry. */
  public ArrayList<GeometrySurface> getSurfaceGeometry() {
    return surfaceGeometry;
  }

  /** @return The model. */
  public Model getModel() {
    return model;
  }

  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

  /**  */
  public abstract void createDomainNodesAndElements();

  /**
   * @param model A Model.
   * @param p A IPoint3d.
   * @param bpv A BooleanPointValues.
   */
  public static void setParticularNodeBoundaryConditionAtArbitraryPoint(Model model, IPoint3d p,
      BooleanPointValues bpv) {

    for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
      Node n = nl.next();
      if (n.getPoint().equals(p)) {
        n.setNodeValues(Node.RESTRAINTS, bpv);
        return;
      }
    }

    System.out.print("\nNo node found to apply prescribed particular boundary condition at given point. \n\n");
    throw new UnsupportedOperationException();

  }

  /**
   * @param model A BemModel.
   * @param pi A IPoint3d.
   * @param pf A IPoint3d.
   * @param bpv A BooleanPointValues.
   */
  public static void setParticularNodeBoundaryConditionAlongArbitraryLine(BemModel model, IPoint3d pi, IPoint3d pf,
      BooleanPointValues bpv) {

    boolean consitency = false;

    for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
      BemNode n = (BemNode) nl.next();
      if (doesPointBelongsToArbitraryLine(n.getPoint(), pi, pf)) {
        n.setNodeValues(Node.RESTRAINTS, bpv);
        consitency = true;
      }
    }

    if (!consitency) {
      System.out.print("\nNo node found to apply prescribed particular boundary condition at given line. \n\n");
      throw new UnsupportedOperationException();
    }

  }

  /**
   * @param p A IPoint3d.
   * @param a A IPoint3d.
   * @param b A IPoint3d.
   * @return A boolean.
   */
  public static boolean doesPointBelongsToArbitraryLine(IPoint3d p, IPoint3d a, IPoint3d b) {
    double d1 = a.distance(p);
    double d2 = p.distance(b);
    double d = a.distance(b);
    if (d1 + d2 == d) {
      return true;
    }
    return false;
  }

  /**
   * @param model model
   * @param node node
   * @return The elements which share the given node.
   */
  public static ArrayList<Element> getNodeElements(Model model, Node node) {

    ArrayList<Element> ne = new ArrayList<Element>();

    for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
      Element e = el.next();

      for (int i = 0; i < e.getIncidence().size(); i++) {

        if (e.getIncidence().get(i).getNode().equals(node)) {
          ne.add(e);
        }

      }

    }

    return ne;

  }

}
