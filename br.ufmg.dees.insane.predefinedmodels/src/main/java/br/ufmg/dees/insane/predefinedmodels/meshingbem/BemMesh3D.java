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
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryVolume;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshingType3;
import br.ufmg.dees.insane.predefinedmodels.meshing.LineMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.VolumeMeshing;

import java.util.ArrayList;

/**
 * BemMesh3D class.
 **/
public class BemMesh3D extends BemMesh {

  /**
   * BemMesh3D.
   * @param model A BemModel.
   * @param overallDiscretizationFactor A Integer.
   * @param cornersGeometry A ArrayList with IPoint3d.
   * @param edgesGeometry A ArrayList with GeometryElements.
   * @param surfaceGeometry A ArrayList with GeometryElements.
   */
  public BemMesh3D(BemModel model, int overallDiscretizationFactor, ArrayList<GeometryCorner> cornersGeometry, ArrayList<GeometryEdge> edgesGeometry, ArrayList<GeometrySurface> surfaceGeometry) {
    setModel(model);
    setOverallFactor(overallDiscretizationFactor);
    setCornersGeometry(cornersGeometry);
    setEdgesGeometry(edgesGeometry);
    setSurfaceGeometry(surfaceGeometry);
    Mesh.init();
  }

  /**
   * constructor BemMesh3D, with volume.
   * @param model A BemModel.
   * @param overallDiscretizationFactor A Integer.
   * @param cornersGeometry A ArrayList with IPoint3d.
   * @param edgesGeometry A ArrayList with GeometryElements.
   * @param surfaceGeometry A ArrayList with GeometryElements.
   * @param volumeGeometry A ArrayList with GeometryElements (Volume).
   */
  public BemMesh3D(BemModel model, int overallDiscretizationFactor, ArrayList<GeometryCorner> cornersGeometry, ArrayList<GeometryEdge> edgesGeometry, 
      ArrayList<GeometrySurface> surfaceGeometry, ArrayList<GeometryVolume> volumeGeometry) {
    setModel(model);
    setOverallFactor(overallDiscretizationFactor);
    setCornersGeometry(cornersGeometry);
    setEdgesGeometry(edgesGeometry);
    setSurfaceGeometry(surfaceGeometry);
    setVolumeGeometry(volumeGeometry);
    Mesh.init();        // set restrictions on corners, edges and/or surfaces
  }
  
  
  // --------------------------------------------------------------------- BOUNDARY
  @Override
  public void createBoundaryNodesAndElements() {

    BemModel model = getModel();
    ArrayList<GeometryCorner> cornersGeometry = getCornersGeometry();
    ArrayList<GeometryEdge> edgesGeometry = getEdgesGeometry();
    Integer overallDiscretizationFactor = getOverallFactor();

    LineMeshing.createCornersNodes(model, cornersGeometry, edgesGeometry, Geometry.BOUNDARY);
    LineMeshing.createEdgesNodes(model, edgesGeometry, overallDiscretizationFactor, Geometry.BOUNDARY);
    LineMeshing.createEdgesElements(model, edgesGeometry, overallDiscretizationFactor, Geometry.BOUNDARY);

    model.getElementsList().clear();   // -- delete created line elements from 3d model 

    ArrayList<GeometrySurface> surfaceGeometry = getSurfaceGeometry();
    
    AreaMeshingType3.createSurfaceMesh(model, surfaceGeometry);

  }

  // --------------------------------------------------------------------- DOMAIN
  @Override
  public void createDomainNodesAndElements() {

    BemModel model = getModel();
    int numBoundElems = model.getElementsList().size();
    ArrayList<GeometryCorner> cornersGeometry = getCornersGeometry();
    ArrayList<GeometryEdge> edgesGeometry = getEdgesGeometry();
    Integer overallDiscretizationFactor = getOverallFactor();

    //@--- create nodes and elements for internal lines from geometry
    LineMeshing.createCornersNodes(model, cornersGeometry, edgesGeometry, Geometry.DOMAIN);
    LineMeshing.createEdgesNodes(model, edgesGeometry, overallDiscretizationFactor, Geometry.DOMAIN);
    LineMeshing.createEdgesElements(model, edgesGeometry, overallDiscretizationFactor, Geometry.DOMAIN);

    setAllNodesOnSurfacesNodeLists();   // -- associate created nodes to correspondent surfaces
    
    ArrayList<GeometryVolume> volumeGeometry = getVolumeGeometry();

    for (int i = 0; i < volumeGeometry.size(); i++) {    //@ --- for each volume of geometry
      GeometryVolume vol = volumeGeometry.get(i);
      VolumeMeshing volumeMesh = new VolumeMeshing();
      volumeMesh.createVolumeMesh(model, vol, numBoundElems);
      vol.setVolumeMeshing(volumeMesh);
    } 
    
  } // end of :  createDomainNodesAndElements   ----------------------------------


  @Override
  public void setImposedElementDiscontinuities() {
    // TODO Auto-generated method stub

  }

  @Override
  public double locateAllNodesOnPerimeter(double accumlatedPerimeter) {
    // TODO Auto-generated method stub
    return accumlatedPerimeter;
  }

  
  
  /**
   * Associates nodes from created elements, to correspondent surfaces.
   */
  public void setAllNodesOnSurfacesNodeLists() {
    
    ArrayList<GeometrySurface> surfaceGeometry = getSurfaceGeometry();
    boolean insert = true;
    
    for (int i = 0; i < surfaceGeometry.size(); i++) {  // -------------------------------------- each surface i
      surfaceGeometry.get(i).getNodesList().add(
          surfaceGeometry.get(i).getElementsList().get(0).getIncidence().get(0).getNode());

      for (int j = 0; j < surfaceGeometry.get(i).getElementsList().size(); j++) {   // ---------- each element j

        for (int k = 0; k < surfaceGeometry.get(i).getElementsList().get(j).getIncidence().size(); k++) {  // -- each node node k of elem

          BemNode nodeBem = (BemNode) surfaceGeometry.get(i).getElementsList().get(j).getIncidence().get(k).getNode();
          insert = true;
          
          for (int l = 0; l < surfaceGeometry.get(i).getNodesList().size(); l++) {  // --------- each node from node list of surface i
            
            if (surfaceGeometry.get(i).getNodesList().get(l) == nodeBem) {   // --------------- check if there is a node equals to this
              insert = false;
              l = surfaceGeometry.get(i).getNodesList().size();
            }
          } //-- end if (l) each node from node list of surface i

          if (insert) {
            surfaceGeometry.get(i).getNodesList().add(nodeBem);
          }
        } //-- end for k (each node node k of elem)
      }  //-- end for j  (each element of surface)
    }  //-- end for i  (each surface)
    
  } //-- end of :     setListNodesToCorrepondentSurface ------------------------------------------
  
  
  
  
}  // ====================================================================== end of class: BemMesh3D