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

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.geometricproperties.DomainDiscretizedGeometricProperties;
import br.ufmg.dees.insane.util.geometricproperties.IGeometricPoint;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IVolume;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * This is the model of a dicretized cross section.
 * 
 * @author Debora Cordeiro
 * @since 2008
 */
public class DiscreteCrossSectionModel implements Serializable {

  private static final long serialVersionUID = 1L;
  private String label;
  private HalfEdgeDataStructure discreteDataStructure = new HalfEdgeDataStructure();
  private IPoint3d centroid;
  private HashMap<String, Object> map = new HashMap<String, Object>();
  private ArrayList<Material> materialsList = new ArrayList<Material>();

  /**
   * The Constructor method for this class.
   */
  public DiscreteCrossSectionModel() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param discreteDataStructure the {@link HalfEdgeDataStructure}.
   */
  public DiscreteCrossSectionModel(HalfEdgeDataStructure discreteDataStructure) {
    this.discreteDataStructure = discreteDataStructure;
  }

  /**
   * @return the discreteDataStructure
   */
  public HalfEdgeDataStructure getDiscreteDataStructure() {
    return discreteDataStructure;
  }

  /**
   * @param discreteDataStructure the discreteDataStructure to set
   */
  public void setDiscreteDataStructure(HalfEdgeDataStructure discreteDataStructure) {
    this.discreteDataStructure = discreteDataStructure;
  }

  /**
   * @return the centroid
   */
  public IPoint3d getCentroid() {
    return centroid;
  }

  /**
   * @param centroid the centroid to set
   */
  public void setCentroid(IPoint3d centroid) {
    this.centroid = centroid;
  }

  /**
   * @return the map
   */
  public HashMap<String, Object> getMap() {
    return map;
  }

  /**
   * @param map the map to set
   */
  public void setMap(HashMap<String, Object> map) {
    this.map = map;
  }

  /**
   * @return the materialsList
   */
  public ArrayList<Material> getMaterialsList() {
    return materialsList;
  }

  /**
   * @param materialsList the materialsList to set
   */
  public void setMaterialsList(ArrayList<Material> materialsList) {
    this.materialsList = materialsList;
  }

  /**
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * @return heds
   */
  public HalfEdgeDataStructure getTranslatedDataStructure() {
    this.setCentroid();
    HalfEdgeDataStructure data = discreteDataStructure;

    for (int i = 0; i < data.getVerticesList().size(); i++) {
      Vertex v = data.getVerticesList().get(i);
      IPoint3d p = v.getCoords();

      // System.out.println("p: " + v.getId() + " x:" + p.getX() + " y:"+
      // p.getY() + " z:" + p.getZ());

      IPoint3d pt = new IPoint3d(p.getX() - this.centroid.getX(), p.getY() - this.centroid.getY(),
          p.getZ() - this.centroid.getZ());
      v.setCoords(pt);

      // System.out.println("v: " + v.getId() + " x:" + pt.getX() + " y:"+
      // pt.getY() + " z:" + pt.getZ());
    }

    for (int i = 0; i < data.getFacesList().size(); i++) {
      Face f = data.getFacesList().get(i);
      IPoint3d p = (IPoint3d) f.getValue("point");

      IPoint3d pt = new IPoint3d(p.getX() - this.centroid.getX(), p.getY() - this.centroid.getY(),
          p.getZ() - this.centroid.getZ());
      f.setValue("point", pt);

    }
    // System.out.println("_________________________________________");

    return data;
  }

  /**
   * Set centroid.
   */
  public void setCentroid() {

    HalfEdgeDataStructure data = this.getDiscreteDataStructure();

    ArrayList<IGeometricPoint> newGeoPoints = new ArrayList<IGeometricPoint>();

    for (int i = 0; i < data.getFacesList().size(); i++) {
      Face face = data.getFacesList().get(i);
      IPoint3d p = (IPoint3d) face.getValue("point");
      double dx = (Double) face.getValue("dx");
      double dy = (Double) face.getValue("dy");
      double dz = (Double) face.getValue("dz");

      IGeometricPoint newGeoP = new IGeometricPoint(new IPoint3d(-p.getZ(), p.getY(), -p.getX()),
          new IVolume(dz, dy, dx));

      newGeoPoints.add(newGeoP);

    }

    DomainDiscretizedGeometricProperties domainDiscretizedGeoProp = new DomainDiscretizedGeometricProperties(
        newGeoPoints);

    double a = domainDiscretizedGeoProp.getArea();
    double dA = (Double) data.getFacesList().get(0).getValue("dx")
        * (Double) data.getFacesList().get(0).getValue("dy");
    double auxQy = 0.0;
    double auxQx = 0.0;

    for (int i = 0; i < data.getFacesList().size(); i++) {
      double x = ((IPoint3d) data.getFacesList().get(i).getValue("point")).getX();
      double y = ((IPoint3d) data.getFacesList().get(i).getValue("point")).getY();

      auxQy += dA * x;
      auxQx += dA * y;

    }

    double xC = auxQy / a;
    double yC = auxQx / a;

    this.setCentroid(new IPoint3d(xC, yC, 0.0));

  }
}
