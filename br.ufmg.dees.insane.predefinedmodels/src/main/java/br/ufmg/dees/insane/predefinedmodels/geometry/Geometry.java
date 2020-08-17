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

package br.ufmg.dees.insane.predefinedmodels.geometry;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;

import java.util.ArrayList;

/**  */
public abstract class Geometry {

  public static final String BOUNDARY = "BOUNDARY";
  public static final String DOMAIN = "DOMAIN";

  private String label = "";

  private String elementType;
  private String elementGeometry;
  private int nunFactorlessElements;
  private BooleanPointValues bpv;

  private boolean internal;

  private ArrayList<Node> nodesList;
  private ArrayList<Element> elementsList;

  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

  /** @return The elementType. */
  public String getElementType() {
    return elementType;
  }

  /** @return The elementGeometry. */
  public String getElementGeometry() {
    return elementGeometry;
  }

  /** @return The nunFactorlessElements. */
  public int getFactorlessNumberOfLinearElements() {
    return nunFactorlessElements;
  }

  /** @return The bpv. */
  public BooleanPointValues displacementPrescribed() {
    return bpv;
  }

  /** @return If is a internal. */
  public boolean isInternal() {
    return internal;
  }

  /** @return The label. */
  public String getLabel() {
    return label;
  }

  /** @return The nodesList. */
  public ArrayList<Node> getNodesList() {
    return nodesList;
  }

  /** @return The elementsList. */
  public ArrayList<Element> getElementsList() {
    return elementsList;
  }

  /** @param elementType The elementType to be set. */
  public void setElementType(String elementType) {
    this.elementType = elementType;
  }

  /** @param elementGeometry The elementGeometry to be set. */
  public void setElementGeometry(String elementGeometry) {
    this.elementGeometry = elementGeometry;
  }

  /** @param nunFactorlessElements The nunFactorlessElements to be set. */
  public void setNunOfFactorlessElements(int nunFactorlessElements) {
    this.nunFactorlessElements = nunFactorlessElements;
  }

  /** @param bpv The bpv to be set. */
  public void setPrescribedDisplacement(BooleanPointValues bpv) {
    this.bpv = bpv;
  }

  /** @param internal The internal status. */
  public void setInternal(boolean internal) {
    this.internal = internal;
  }

  /** @param label The label to be set. */
  public void setLabel(String label) {
    this.label = label;
  }

  /** @param nodesList The nodesList to be set. */
  public void setNodesList(ArrayList<Node> nodesList) {
    this.nodesList = nodesList;
  }

  /** @param elementsList The elementsList to be set. */
  public void setElementsList(ArrayList<Element> elementsList) {
    this.elementsList = elementsList;
  }

  /** @param a A BemNode to be added. */
  public void add(Node a) {
    nodesList.add(a);
  }

  /** @param a A BemElement to be added. */
  public void add(Element a) {
    elementsList.add(a);
  }

  /**
   * @param label A String.
   * @param array An ArrayList<GeometryCorner>.
   * @return A GeometryCorner.
   */
  public static GeometryCorner getGeometryCorner(String label, ArrayList<GeometryCorner> array) {
    for (int i = 0; i < array.size(); i++) {
      if (array.get(i).getLabel().equals(label)) {
        return array.get(i);
      }
    }
    return null;
  }

  /**
   * @param label A String.
   * @param array An ArrayList<GeometryEdge>.
   * @return A GeometryEdge.
   */
  public static GeometryEdge getGeometryEdge(String label, ArrayList<GeometryEdge> array) {
    for (int i = 0; i < array.size(); i++) {
      if (array.get(i).getLabel().equals(label)) {
        return array.get(i);
      }
    }
    return null;
  }

  /**
   * @param c A GeometryCorner.
   * @param edges An ArrayList<GeometryElement>.
   * @return A GeometryEdge[].
   */
  public static GeometryEdge[] getGeometryEdgesByCorner(GeometryCorner c, ArrayList<GeometryEdge> edges) {

    GeometryEdge[] ge = new GeometryEdge[edges.size()];

    int iEdge = 0;

    for (int i = 0; i < edges.size(); i++) {

      GeometryEdge g = edges.get(i);

      if (g.getPi() == c || g.getPf() == c) {
        ge[iEdge] = g;
        iEdge++;
      }

    }

    return ge;
  }

  /**
   * @param label A String.
   * @param array An ArrayList<GeometrySurface>.
   * @return A GeometrySurface.
   */
  public static Geometry getGeometrySurface(String label, ArrayList<GeometrySurface> array) {
    for (int i = 0; i < array.size(); i++) {
      if (array.get(i).getLabel().equals(label)) {
        return array.get(i);
      }
    }
    return null;
  }

  /** .
   * @param label A string.
   * @param array An ArrayList.
   * @return A GeometryVolume.
   */
  public static Geometry getGeometryVolume(String label, ArrayList<GeometryVolume> array) {
    for (int i = 0; i < array.size(); i++) {
      if (array.get(i).getLabel().equals(label)) {
        return array.get(i);
      }
    }
    return null;
  }
  
  
  
  
  
  
  
}
