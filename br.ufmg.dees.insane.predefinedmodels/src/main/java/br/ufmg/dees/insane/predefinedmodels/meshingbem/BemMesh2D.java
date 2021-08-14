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
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.LineMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;

import java.util.ArrayList;

/**
 * BemMesh2D class.
 **/
public class BemMesh2D extends BemMesh {

  /**
   * Constructor.
   * @param model A BemModel.
   * @param overallDiscretizationFactor A Integer.
   * @param cornersGeometry An ArrayList of GeometryCorner.
   * @param edgesGeometry An ArrayList of GeometryElement.
   */
  public BemMesh2D(BemModel model, int overallDiscretizationFactor, ArrayList<GeometryCorner> cornersGeometry, ArrayList<GeometryEdge> edgesGeometry) {
    setModel(model);
    setOverallFactor(overallDiscretizationFactor);
    setCornersGeometry(cornersGeometry);
    setEdgesGeometry(edgesGeometry);
    setSurfaceGeometry(new ArrayList<GeometrySurface>());
    Mesh.init();
  }

  /**
   * Constructor.
   * @param model A BemModel.
   * @param overallDiscretizationFactor A Integer.
   * @param cornersGeometry An ArrayList of GeometryCorner.
   * @param edgesGeometry An ArrayList of GeometryElement.
   * @param surfacesGeometry An ArrayList of GeometrySurface.
   */
  public BemMesh2D(BemModel model, int overallDiscretizationFactor, ArrayList<GeometryCorner> cornersGeometry, ArrayList<GeometryEdge> edgesGeometry, ArrayList<GeometrySurface> surfacesGeometry) {
    setModel(model);
    setOverallFactor(overallDiscretizationFactor);
    setCornersGeometry(cornersGeometry);
    setEdgesGeometry(edgesGeometry);
    setSurfaceGeometry(surfacesGeometry);
    Mesh.init();
  }

  @Override
  public void createBoundaryNodesAndElements() {

    LineMeshing.createCornersNodes(getModel(), getCornersGeometry(), getEdgesGeometry(), Geometry.BOUNDARY);
    LineMeshing.createEdgesNodes(getModel(), getEdgesGeometry(), getOverallFactor(), Geometry.BOUNDARY);
    LineMeshing.createEdgesElements(getModel(), getEdgesGeometry(), getOverallFactor(), Geometry.BOUNDARY);

  }

  @Override
  public void createDomainNodesAndElements() {

    int numBoundaryNodes = this.getModel().getNodesList().size();
    
    LineMeshing.createCornersNodes(getModel(), getCornersGeometry(), getEdgesGeometry(), Geometry.DOMAIN);
    LineMeshing.createEdgesNodes(getModel(), getEdgesGeometry(), getOverallFactor(), Geometry.DOMAIN);
    LineMeshing.createEdgesElements(getModel(), getEdgesGeometry(), getOverallFactor(), Geometry.DOMAIN);

    boolean nodesinternal = true;
    boolean nodesactive = true;
    boolean elementsinternal = true;
    boolean elementsactive = true;

    AreaMeshing.createSurfaceMesh(getModel(), getSurfaceGeometry(), nodesinternal, nodesactive, elementsinternal, elementsactive);

    for (int i = numBoundaryNodes; i < this.getModel().getNodesList().size(); i++) {
      BooleanPointValues aux = new BooleanPointValues();                  //@ inserida condição de restrição nula em ponto interno, para
      aux.addPointValue(false);                                           //@ tentar eliminar problema na extrapolação de valores para os 
      aux.addPointValue(false);                                           //@ nós geométricos em elem. constantes (03nov20)
      this.getModel().getNodesList().get(i).setNodeValues(Node.RESTRAINTS, aux);
    }
    
  }

  @Override
  public void setImposedElementDiscontinuities() {

    BemModel model = getModel();

    LineMeshing.setImposedElementDiscontinuities(model);
    AreaMeshing.setImposedElementDiscontinuities(model);

  }

  @Override
  public double locateAllNodesOnPerimeter(double previousAccumlatedPerimeter) {

    ArrayList<GeometryEdge> edgesGeometry = getEdgesGeometry();

    return LineMeshing.locateAllNodesOnPerimeter(edgesGeometry, previousAccumlatedPerimeter);

  }

  /**
   * createSquareBoundary.
   * @param model temp.
   * @param bemMesh temp.
   * @param center temp.
   * @param length temp.
   * @param oneSideNumberOfElements temp.
   * @param bpv temp.
   * @param discretizationFactor temp.
   */
  public static void createSquareBoundary(BemModel model, ArrayList<BemMesh> bemMesh, IPoint3d center, double length, int oneSideNumberOfElements, BooleanPointValues bpv, int discretizationFactor) {

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();

    GeometryCorner cNe = new GeometryCorner("cNE", bpv, new IPoint3d(+0.5 * length + center.getX(), +0.5 * length + center.getY()));
    GeometryCorner cSe = new GeometryCorner("cSE", bpv, new IPoint3d(+0.5 * length + center.getX(), -0.5 * length + center.getY()));
    GeometryCorner cSw = new GeometryCorner("cSW", bpv, new IPoint3d(-0.5 * length + center.getX(), -0.5 * length + center.getY()));
    GeometryCorner cNw = new GeometryCorner("cNW", bpv, new IPoint3d(-0.5 * length + center.getX(), +0.5 * length + center.getY()));

    cornersGeometry.add(cNe);
    cornersGeometry.add(cSe);
    cornersGeometry.add(cSw);
    cornersGeometry.add(cNw);

    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    edgesGeometry.add(new GeometryLine("sS", bpv, cNe, cSe, oneSideNumberOfElements, Shapes.LINEAR));
    edgesGeometry.add(new GeometryLine("sE", bpv, cSe, cSw, oneSideNumberOfElements, Shapes.LINEAR));
    edgesGeometry.add(new GeometryLine("sN", bpv, cSw, cNw, oneSideNumberOfElements, Shapes.LINEAR));
    edgesGeometry.add(new GeometryLine("sW", bpv, cNw, cNe, oneSideNumberOfElements, Shapes.LINEAR));

    BemMesh boundary = new BemMesh2D(model, discretizationFactor, cornersGeometry, edgesGeometry);

    bemMesh.add(boundary);

  }

  /**
   * createCircularBoundary.
   * @param model temp.
   * @param bemMesh temp.
   * @param center temp.
   * @param radius temp.
   * @param oneFourthNumberOfElements temp.
   * @param bpv temp.
   * @param discretizationFactor temp.
   */
  public static void createCircularBoundary(BemModel model, ArrayList<BemMesh> bemMesh, IPoint3d center, double radius, int oneFourthNumberOfElements, BooleanPointValues bpv,
      int discretizationFactor) {

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();

    GeometryCorner cn = new GeometryCorner("cn", bpv, new IPoint3d(center.getX(), center.getY() + radius));
    GeometryCorner ce = new GeometryCorner("ce", bpv, new IPoint3d(center.getX() + radius, center.getY()));
    GeometryCorner cs = new GeometryCorner("cs", bpv, new IPoint3d(center.getX(), center.getY() - radius));
    GeometryCorner cw = new GeometryCorner("cw", bpv, new IPoint3d(center.getX() - radius, center.getY()));

    cornersGeometry.add(cn);
    cornersGeometry.add(ce);
    cornersGeometry.add(cs);
    cornersGeometry.add(cw);

    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    edgesGeometry.add(new GeometryCircle("NE", bpv, cn, ce, radius, center, +Math.PI / 2.0, 0.0, oneFourthNumberOfElements, Shapes.QUADRATIC));
    edgesGeometry.add(new GeometryCircle("SE", bpv, ce, cs, radius, center, 0.0, -Math.PI / 2.0, oneFourthNumberOfElements, Shapes.QUADRATIC));
    edgesGeometry.add(new GeometryCircle("SW", bpv, cs, cw, radius, center, -Math.PI / 2.0, -Math.PI, oneFourthNumberOfElements, Shapes.QUADRATIC));
    edgesGeometry.add(new GeometryCircle("NW", bpv, cw, cn, radius, center, Math.PI, Math.PI / 2.0, oneFourthNumberOfElements, Shapes.QUADRATIC));

    BemMesh boundary = new BemMesh2D(model, discretizationFactor, cornersGeometry, edgesGeometry);

    bemMesh.add(boundary);

  }

}
