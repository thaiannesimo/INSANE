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

package br.ufmg.dees.insane.predefinedmodels.meshingbem;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryVolume;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/**  */
public abstract class BemMesh {

  private BemModel model;

  private ArrayList<GeometryCorner> cornersGeometry;
  private ArrayList<GeometryEdge> edgesGeometry;
  private ArrayList<GeometrySurface> surfaceGeometry;
  private ArrayList<GeometryVolume> volumeGeometry;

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
  
  /** @param volumeGeometry The volumeGeometry to be set. */
  public void setVolumeGeometry(ArrayList<GeometryVolume> volumeGeometry) {
    this.volumeGeometry = volumeGeometry;
  }

  /** @param model A BemModel. */
  public void setModel(BemModel model) {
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
  
  /** @return The volumeGeometry. */
  public ArrayList<GeometryVolume> getVolumeGeometry() {
    return volumeGeometry;
  }

  /** @return The model. */
  public BemModel getModel() {
    return model;
  }

  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

  /**  */
  public abstract void createBoundaryNodesAndElements();

  /**  */
  public abstract void createDomainNodesAndElements();

  /**  */
  public abstract void setImposedElementDiscontinuities();

  /**
   * @param accumlatedPerimeter A double.
   * @return A double.
   */
  public abstract double locateAllNodesOnPerimeter(double accumlatedPerimeter);

  /**
   * @param model A BemModel.
   * @param p A IPoint3d.
   * @param bpv A BooleanPointValues.
   */
  public static void setParticularNodeBoundaryConditionAtArbitraryPoint(BemModel model, IPoint3d p,
      BooleanPointValues bpv) {

    for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
      BemNode n = (BemNode) nl.next();
      if (n.getPoint().equals(p)) {
        n.setNodeValues(Node.RESTRAINTS, bpv);
        changeNodeElementsBoundaryCondition(model, n, bpv);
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
        changeNodeElementsBoundaryCondition(model, n, bpv);
        consitency = true;
      }
    }

    if (!consitency) {
      System.out.print("\nNo node found to apply prescribed particular boundary condition at given line. \n\n");
      throw new UnsupportedOperationException();
    }

  }

  /**
   * @param model A BemModel.
   * @param n A BemNode.
   * @param bpv A BooleanPointValues.
   */
  public static void changeNodeElementsBoundaryCondition(BemModel model, BemNode n, BooleanPointValues bpv) {

    ArrayList<BemElement> elements = model.getNodeBoundaryElements(n);

    for (int j = 0; j < elements.size(); j++) {

      HashMap<String, Object> hash = new HashMap<String, Object>();
      hash.put(ElementNode.TRACTION_PRESCRIBED, Mesh.getElementNodeTractionPrescriptonStatus(bpv));
      elements.get(j).getIncidence().get(elements.get(j).coincidesWithWhichIncidence(n)).setElementNodeValues(hash);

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
   * @param g A Geometry.
   * @param bpv A BooleanPointValues.
   */
  public static void setParticularNodeBoundaryConditionAlongGivenGeometry(Geometry g, BooleanPointValues bpv) {

    for (Node n : g.getNodesList()) {
      n.setNodeValues(Node.RESTRAINTS, bpv);
    }

    for (Element e : g.getElementsList()) {
      for (int j = 0; j < e.getIncidence().size(); j++) {
        HashMap<String, Object> hash = new HashMap<String, Object>();
        hash.put(ElementNode.TRACTION_PRESCRIBED, Mesh.getElementNodeTractionPrescriptonStatus(bpv));
        e.getIncidence().get(j).setElementNodeValues(hash);
      }
    }

  }

}
