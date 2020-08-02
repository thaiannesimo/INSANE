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
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshingType3;
import br.ufmg.dees.insane.predefinedmodels.meshing.LineMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;

import java.util.ArrayList;

/**  */
public class BemMesh3D extends BemMesh {

  /**
   * @param model A BemModel.
   * @param overallDiscretizationFactor A Integer.
   * @param cornersGeometry A ArrayList with IPoint3d.
   * @param edgesGeometry A ArrayList with GeometryElements.
   * @param surfaceGeometry A ArrayList with GeometryElements.
   */
  public BemMesh3D(BemModel model, int overallDiscretizationFactor, ArrayList<GeometryCorner> cornersGeometry,
      ArrayList<GeometryEdge> edgesGeometry, ArrayList<GeometrySurface> surfaceGeometry) {
    setModel(model);
    setOverallFactor(overallDiscretizationFactor);
    setCornersGeometry(cornersGeometry);
    setEdgesGeometry(edgesGeometry);
    setSurfaceGeometry(surfaceGeometry);
    Mesh.init();
  }

  @Override
  public void createBoundaryNodesAndElements() {

    BemModel model = getModel();
    ArrayList<GeometryCorner> cornersGeometry = getCornersGeometry();
    ArrayList<GeometryEdge> edgesGeometry = getEdgesGeometry();
    ArrayList<GeometrySurface> surfaceGeometry = getSurfaceGeometry();
    Integer overallDiscretizationFactor = getOverallFactor();

    LineMeshing.createCornersNodes(model, cornersGeometry, edgesGeometry, Geometry.BOUNDARY);               //@ transforma pontos de vértice em nós
    LineMeshing.createEdgesNodes(model, edgesGeometry, overallDiscretizationFactor, Geometry.BOUNDARY);     //@ cria nós dividindo os lados da geometria
    LineMeshing.createEdgesElements(model, edgesGeometry, overallDiscretizationFactor, Geometry.BOUNDARY);  //@ cria elementos entre ligando os nós

    model.getElementsList().clear();                  //@ descarta lista de elementos, já que não há elementos de linha no modelo 3d

    boolean nodesinternal = false;
    boolean nodesactive = true;
    boolean elementsinternal = false;
    boolean elementsactive = true;

    AreaMeshingType3.createSurfaceMesh(model, surfaceGeometry, nodesinternal, nodesactive, elementsinternal,
        elementsactive);          //@ cria elementos e nós para malha de superfícies

  }

  @Override
  public void createDomainNodesAndElements() {

    
    //@ a implementar
    
  }

  @Override
  public void setImposedElementDiscontinuities() {
    // TODO Auto-generated method stub

  }

  @Override
  public double locateAllNodesOnPerimeter(double accumlatedPerimeter) {
    // TODO Auto-generated method stub
    return accumlatedPerimeter;
  }

}
