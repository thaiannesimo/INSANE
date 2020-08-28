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
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryVolume;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshingType3;
import br.ufmg.dees.insane.predefinedmodels.meshing.LineMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import java.util.ArrayList;

/**.
 *   */
public class BemMesh3D extends BemMesh {

  
  //============================
  
  /** BemMesh3D.
   * @param model A BemModel.
   * @param overallDiscretizationFactor A Integer.
   * @param cornersGeometry A ArrayList with IPoint3d.
   * @param edgesGeometry A ArrayList with GeometryElements.
   * @param surfaceGeometry A ArrayList with GeometryElements.
   */
  public BemMesh3D(BemModel model, int overallDiscretizationFactor, ArrayList<GeometryCorner> 
      cornersGeometry,ArrayList<GeometryEdge> edgesGeometry, ArrayList<GeometrySurface> 
      surfaceGeometry) {
    setModel(model);
    setOverallFactor(overallDiscretizationFactor);
    setCornersGeometry(cornersGeometry);
    setEdgesGeometry(edgesGeometry);
    setSurfaceGeometry(surfaceGeometry);
    Mesh.init();
  }
  
  /**.
   * @param model A BemModel.
   * @param overallDiscretizationFactor A Integer.
   * @param cornersGeometry A ArrayList with IPoint3d.
   * @param edgesGeometry A ArrayList with GeometryElements.
   * @param surfaceGeometry A ArrayList with GeometryElements.
   * @param volumeGeometry A ArrayList with GeometryElements (Volume).
   */
  public BemMesh3D(BemModel model, int overallDiscretizationFactor, ArrayList<GeometryCorner>
      cornersGeometry, ArrayList<GeometryEdge> edgesGeometry, ArrayList<GeometrySurface> 
      surfaceGeometry, ArrayList<GeometryVolume> volumeGeometry) {
    setModel(model);
    setOverallFactor(overallDiscretizationFactor);
    setCornersGeometry(cornersGeometry);
    setEdgesGeometry(edgesGeometry);
    setSurfaceGeometry(surfaceGeometry);
    setVolumeGeometry(volumeGeometry);
    Mesh.init();        // set restrictions on corners, edges and/or surfaces
  }
  
  
  //============================ Boundary
  
  @Override
  public void createBoundaryNodesAndElements() {

    BemModel model = getModel();
    ArrayList<GeometryCorner> cornersGeometry = getCornersGeometry();
    ArrayList<GeometryEdge> edgesGeometry = getEdgesGeometry();
    Integer overallDiscretizationFactor = getOverallFactor();

    //@ transforma pontos de vértice em nós
    LineMeshing.createCornersNodes(model, cornersGeometry, edgesGeometry, Geometry.BOUNDARY);
    //@ cria nós dividindo os lados da geometria
    LineMeshing.createEdgesNodes(model, edgesGeometry, overallDiscretizationFactor,
        Geometry.BOUNDARY);
    //@ cria elementos ligando os nós
    LineMeshing.createEdgesElements(model, edgesGeometry, overallDiscretizationFactor,
        Geometry.BOUNDARY);

    //@ descarta elementos de linha do modelo 3d, e mantem elementos apenas nas linhas
    model.getElementsList().clear();

    boolean nodesinternal = false;
    boolean nodesactive = true;
    boolean elementsinternal = false;
    boolean elementsactive = true;

    ArrayList<GeometrySurface> surfaceGeometry = getSurfaceGeometry();
    
    //@ cria elementos e nós para malha de superfícies
    AreaMeshingType3.createSurfaceMesh(model, surfaceGeometry, nodesinternal, nodesactive, 
        elementsinternal, elementsactive);

//    setNodesListFromEdgesToSurfaces();
    
  } // end of:  createBoundaryNodesAndElements ---------------------------------------------------


  
  //============================ Domain
  
  @Override
  public void createDomainNodesAndElements() {

    BemModel model = getModel();
    ArrayList<GeometryCorner> cornersGeometry = getCornersGeometry();
    ArrayList<GeometryEdge> edgesGeometry = getEdgesGeometry();
    Integer overallDiscretizationFactor = getOverallFactor();

    //@------ Similar ao feito para o domínio: cria nós e elem. em linhas internas
    LineMeshing.createCornersNodes(model, cornersGeometry, edgesGeometry, Geometry.DOMAIN);
    LineMeshing.createEdgesNodes(model, edgesGeometry, overallDiscretizationFactor, 
        Geometry.DOMAIN);
    LineMeshing.createEdgesElements(model, edgesGeometry, overallDiscretizationFactor,
        Geometry.DOMAIN);
    //------------------------------------

    setAllNodesAtSurfacesNodeLists();
    
    //@-- Todas as superfícies geométricas já estão com nós internos (se houver), superfícies do 
    //     contorno com nós e elementos, e todas seus vértices com nós e elementos.

    ArrayList<GeometryVolume> volumeGeometry = getVolumeGeometry();

    for (int i = 0; i < volumeGeometry.size(); i++) { //@ ============para cada volume da geometria

      GeometryVolume vol = volumeGeometry.get(i);
      vol.getVolumeMeshing().createVolumeMesh(model, vol);
      
    } //@ ============================================= fim loop: para cada i = volume da geometria
    
    
    
    
    //@ em implementacao  *************************************************************************
    //*********************************************************************************************
    //*********************************************************************************************
    //*********************************************************************************************
    //****************************************************************************************aqui!
        
    
    
  } // end of :    createDomainNodesAndElements   ------------------------------------------------
  
  
  
  @Override
  public void setImposedElementDiscontinuities() {
    // TODO Auto-generated method stub

  }

  @Override
  public double locateAllNodesOnPerimeter(double accumlatedPerimeter) {
    // TODO Auto-generated method stub
    return accumlatedPerimeter;
  }
  
  
  
  /**.
   * a -------------------------------------------------------------------------------------------
   *  (funciona apenas se a ordem dos nós seguir sentido horário ou anti-horário
   */
  public void setNodesListFromEdgesToSurfaces() {
    
    ArrayList<GeometrySurface> surfaceGeometry = getSurfaceGeometry();
    int nunNodesOnEdge = 0;
    
    // para cada superfície i
    for (int i = 0; i < surfaceGeometry.size(); i++) {
      GeometrySurface surfGeometI = surfaceGeometry.get(i);
      // nó inicial inserido na lista da superfície i
      surfGeometI.getNodesList().add(
          0, surfGeometI.getSurfaceBoundaries().get(0).getNodesList().get(0));
      int boundariesCount = surfGeometI.getSurfaceBoundaries().size();
      // para cada uma das bordas da superfície
      for (int j = 0; j < boundariesCount; j++) {
        nunNodesOnEdge = surfGeometI.getSurfaceBoundaries().get(j).getNodesList().size();
        // para cada nó da borda j
        for (int k = 1; k < nunNodesOnEdge; k++) {
          surfGeometI.getNodesList().add(
              surfGeometI.getSurfaceBoundaries().get(j).getNodesList().get(k));
        }
      } //--- end if  (j)
      surfaceGeometry.get(i).getNodesList().remove(
          surfGeometI.getSurfaceBoundaries().get(nunNodesOnEdge).getNodesList().size());
    } //--- end if  (i)
  } //--- end of:   setNodesListFromEdgesToSurfaces ----------------------------------------------
  
  
  
  
  /**.
   * a -------------------------------------------------------------------------------------------
   */
  public void setAllNodesAtSurfacesNodeLists() {
    
    ArrayList<GeometrySurface> surfaceGeometry = getSurfaceGeometry();
    boolean insert = true;
    
    // para cada superfície i
    for (int i = 0; i < surfaceGeometry.size(); i++) {
      surfaceGeometry.get(i).getNodesList().add(
          surfaceGeometry.get(i).getElementsList().get(0).getIncidence().get(0).getNode());

      // para cada elemento j
      for (int j = 0; j < surfaceGeometry.get(i).getElementsList().size(); j++) {   

        // para cada nó do elemento k
        for (int k = 0; 
            k < surfaceGeometry.get(i).getElementsList().get(j).getIncidence().size(); k++) {

          BemNode nodeBem = (BemNode)
              surfaceGeometry.get(i).getElementsList().get(j).getIncidence().get(k).getNode();
          insert = true;
          
          // para cada nó da lista de nós da superfície i
          for (int l = 0; l < surfaceGeometry.get(i).getNodesList().size(); l++) {
            
            // testa se já tem um dentro da lista igual ao nó da vez: node;
            if (surfaceGeometry.get(i).getNodesList().get(l) == nodeBem) {
              insert = false;
              l = surfaceGeometry.get(i).getNodesList().size();
            }
          } //-- end if (l) cada nó da lista de nós da superfície

          if (insert) {
            surfaceGeometry.get(i).getNodesList().add(nodeBem);
          }
        } //-- end for k (cada nó de um elemento)
      }  //-- end for j  (cada elemento da superfície)
    }  //-- end for i  (cada superfície)
  } //-- end of :     setListNodesToCorrepondentSurface ------------------------------------------
  
  

} // ====================================================================== end of class: BemMesh3D
