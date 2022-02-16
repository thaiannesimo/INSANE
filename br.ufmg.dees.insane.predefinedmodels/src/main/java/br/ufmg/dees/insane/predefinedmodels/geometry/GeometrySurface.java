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
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshingLayer;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshingType1;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshingType2;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshingType3;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import java.util.ArrayList;

/**
 * GeometrySurface class.
 **/
public class GeometrySurface extends Geometry {

  private ArrayList<GeometryEdge> surfaceBoundaries;
  private ArrayList<Integer> surfaceBoundariesDirectionSign;

  private AreaMeshing areaMeshing;
  private boolean surface3d;   //@---------------------------------------- used in the creation of 3d cells

  /**
   * getSurfaceBoundaries.
   * @return The surfaceBoundaries.
   **/
  public ArrayList<GeometryEdge> getSurfaceBoundaries() {
    return surfaceBoundaries;
  }

  /**
   * setSurfaceBoundaries.
   * @param surfaceBoundaries The surfaceBoundaries to be set.
   **/
  public void setSurfaceBoundaries(ArrayList<GeometryEdge> surfaceBoundaries) {
    this.surfaceBoundaries = surfaceBoundaries;
  }

  /**
   * getSurfaceBoundariesDirectionSign.
   * @return The surfaceBoundariesDirectionSign.
   **/
  public ArrayList<Integer> getSurfaceBoundariesDirectionSign() {
    return surfaceBoundariesDirectionSign;
  }

  /**
   * setSurfaceBoundariesDirectionSign.
   * @param surfaceBoundariesDirectionSign The surfaceBoundariesDirectionSign to be set.
   */
  public void setSurfaceBoundariesDirectionSign(ArrayList<Integer> surfaceBoundariesDirectionSign) {
    this.surfaceBoundariesDirectionSign = surfaceBoundariesDirectionSign;
  }

  /**
   * getSurfaceAreaMeshing.
   * @return The areaMeshing.
   **/
  public AreaMeshing getSurfaceAreaMeshing() {
    return areaMeshing;
  }

  /**
   * setSurfaceAreaMeshing.
   * @param areaMeshing The areaMeshing to be set.
   **/
  public void setSurfaceAreaMeshing(AreaMeshing areaMeshing) {
    this.areaMeshing = areaMeshing;
  }
  
  /**
   * isSurface3d.
   * @return Boolean
   */
  public boolean isSurface3d() {
    return surface3d;
  }

  /**
   * setSurface3d.
   * @param surface3d A Boolean value.
   */
  public void setSurface3d(boolean surface3d) {
    this.surface3d = surface3d;
  }
  

  /**
   * initInternalArea.
   * @param label A String.
   * @param elementType A String.
   */
  public void initInternalArea(String label, String elementType) {

    setNodesList(new ArrayList<Node>());
    setElementsList(new ArrayList<Element>());

    setLabel(label);
    setElementType(elementType);

    setInternal(true);

  }

  /**
   * Constructor.
   * @param label A String.
   * @param initialI An AreaMeshLayer.
   * @param domainDiscretizationLength A Double.
   * @param lambdaFactor A Double.
   * @param elementType A String.
   */
  public GeometrySurface(String label, AreaMeshingLayer initialI, double domainDiscretizationLength, double lambdaFactor, String elementType) {

    areaMeshing = new AreaMeshingType1(initialI, domainDiscretizationLength, lambdaFactor);
    initInternalArea(label, elementType);

  }

  /**
   * Constructor.
   * @param label A String.
   * @param initialI An AreaMeshLayer.
   * @param domainDiscretizationLength A Double.
   * @param lambdaFactor A Double.
   * @param fixedDirection A double[].
   * @param elementType A String.
   */
  public GeometrySurface(String label, AreaMeshingLayer initialI, double domainDiscretizationLength, double lambdaFactor, double[] fixedDirection, String elementType) {

    areaMeshing = new AreaMeshingType1(initialI, domainDiscretizationLength, lambdaFactor, fixedDirection);
    initInternalArea(label, elementType);

  }

  /**
   * Constructor.
   * @param label A String.
   * @param initialI An AreaMeshLayer.
   * @param finalI An AreaMeshLayer.
   * @param lambdaFactor A Double.
   * @param elementType A String.
   */
  public GeometrySurface(String label, AreaMeshingLayer initialI, AreaMeshingLayer finalI, Double lambdaFactor, String elementType) {

    areaMeshing = new AreaMeshingType2(initialI, finalI, lambdaFactor);
    initInternalArea(label, elementType);

  }

  /**
   * Constructor.
   * @param label A String.
   * @param initialLayer A AreaMeshingLayer.
   * @param rightLayer A AreaMeshingLayer.
   * @param finalLayer A AreaMeshingLayer.
   * @param leftLayer A AreaMeshingLayer.
   * @param elementType A String.
   */
  public GeometrySurface(String label, AreaMeshingLayer initialLayer, AreaMeshingLayer rightLayer, AreaMeshingLayer finalLayer, AreaMeshingLayer leftLayer, String elementType) {

    areaMeshing = new AreaMeshingType3(initialLayer, rightLayer, finalLayer, leftLayer);
    initInternalArea(label, elementType);

  }
  
  /**
   * Constructor.
   * @param label A String.
   * @param bpv A BooleanPointValues
   * @param e1 A GeometryElement.
   * @param e2 A GeometryElement.
   * @param e3 A GeometryElement.
   * @param e4 A GeometryElement.
   * @param s1 An Integer.
   * @param s2 An Integer.
   * @param s3 An Integer.
   * @param s4 An Integer.
   */
  public GeometrySurface(String label, BooleanPointValues bpv, GeometryEdge e1, GeometryEdge e2, GeometryEdge e3, GeometryEdge e4, Integer s1, Integer s2, Integer s3, Integer s4) {

    areaMeshing = new AreaMeshingType3();

    setLabel(label);
    setPrescribedDisplacement(bpv);

    surfaceBoundaries = new ArrayList<GeometryEdge>();
    surfaceBoundaries.add(e1);
    surfaceBoundaries.add(e2);
    surfaceBoundaries.add(e3);
    surfaceBoundaries.add(e4);

    surfaceBoundariesDirectionSign = new ArrayList<Integer>();
    surfaceBoundariesDirectionSign.add(s1);
    surfaceBoundariesDirectionSign.add(s2);
    surfaceBoundariesDirectionSign.add(s3);
    surfaceBoundariesDirectionSign.add(s4);

    setNodesList(new ArrayList<Node>());
    setElementsList(new ArrayList<Element>());
    setSurface3d(true);   //@---------------------------------------- used in the creation of 3d cells
    
  }

  /**
   * Constructor.
   * @param label A String.
   * @param e1 A GeometryElement.
   * @param e2 A GeometryElement.
   * @param e3 A GeometryElement.
   * @param e4 A GeometryElement.
   * @param s1 An Integer.
   * @param s2 An Integer.
   * @param s3 An Integer.
   * @param s4 An Integer.
   */
  public GeometrySurface(String label, GeometryEdge e1, GeometryEdge e2, GeometryEdge e3, GeometryEdge e4, Integer s1, Integer s2, Integer s3, Integer s4) {

    areaMeshing = new AreaMeshingType3();

    setLabel(label);

    surfaceBoundaries = new ArrayList<GeometryEdge>();
    surfaceBoundaries.add(e1);
    surfaceBoundaries.add(e2);
    surfaceBoundaries.add(e3);
    surfaceBoundaries.add(e4);

    surfaceBoundariesDirectionSign = new ArrayList<Integer>();
    surfaceBoundariesDirectionSign.add(s1);
    surfaceBoundariesDirectionSign.add(s2);
    surfaceBoundariesDirectionSign.add(s3);
    surfaceBoundariesDirectionSign.add(s4);

    setNodesList(new ArrayList<Node>());
    setElementsList(new ArrayList<Element>());

    setInternal(true);

  }

  
  /**.
   * Constructor.
   * For surfaces that delimitate an internal volume to be discretized into 3d cells.
   * @param label A String
   * @param e1 A GeometryEdge
   * @param e2 A GeometryEdge
   * @param e3 A GeometryEdge
   * @param e4 A GeometryEdge
   */
  public GeometrySurface(String label, GeometryEdge e1, GeometryEdge e2, GeometryEdge e3,
      GeometryEdge e4, Integer s1, Integer s2, Integer s3, Integer s4, String internal) {

    areaMeshing = new AreaMeshingType3();
    setLabel(label);

    surfaceBoundaries = new ArrayList<GeometryEdge>();
    surfaceBoundaries.add(e1);
    surfaceBoundaries.add(e2);
    surfaceBoundaries.add(e3);
    surfaceBoundaries.add(e4);

    setNodesList(new ArrayList<Node>());
    setElementsList(new ArrayList<Element>());

    surfaceBoundariesDirectionSign = new ArrayList<Integer>();
    surfaceBoundariesDirectionSign.add(s1);
    surfaceBoundariesDirectionSign.add(s2);
    surfaceBoundariesDirectionSign.add(s3);
    surfaceBoundariesDirectionSign.add(s4);
    
    setSurface3d(true);
    setInternal(true);

  }         
  
  public GeometrySurface(String label, GeometryEdge e1, GeometryEdge e2, GeometryEdge e3,
      GeometryEdge e4, Integer s1, Integer s2, Integer s3, Integer s4, String internal, String elemType) {

    areaMeshing = new AreaMeshingType3();
    setLabel(label);
    setElementType(elemType);
    surfaceBoundaries = new ArrayList<GeometryEdge>();
    surfaceBoundaries.add(e1);
    surfaceBoundaries.add(e2);
    surfaceBoundaries.add(e3);
    surfaceBoundaries.add(e4);

    setNodesList(new ArrayList<Node>());
    setElementsList(new ArrayList<Element>());

    surfaceBoundariesDirectionSign = new ArrayList<Integer>();
    surfaceBoundariesDirectionSign.add(s1);
    surfaceBoundariesDirectionSign.add(s2);
    surfaceBoundariesDirectionSign.add(s3);
    surfaceBoundariesDirectionSign.add(s4);
    
    setSurface3d(true);
    setInternal(true);

  }      
  
   
//   /**.
//    * a---------------------------------------------------------------------------------------------
//    * @param face2 A GeometrySurface
//    * @param face3 A GeometrySurface
//    * @return A String (label of common corner)
//    */
//   public String getCornerIntersec3Sufaces(GeometrySurface face2, GeometrySurface face3) {
//     
//     String verticeComum = new String();
//     
//     for (int i = 0; i < this.getSurfaceBoundaries().size(); i++) {
//       for (int j = 0; j < face2.getSurfaceBoundaries().size(); j++) {
//         for (int k = 0; k < face3.getSurfaceBoundaries().size(); k++) {
//           if (this.getSurfaceBoundaries().get(i).equals(face2.getSurfaceBoundaries().get(j))
//               && this.getSurfaceBoundaries().get(i).equals(face3.getSurfaceBoundaries().get(j))) {
//             verticeComum = this.getSurfaceBoundaries().get(i).getLabel();
//           }
//         }
//       }
//     }
//     return verticeComum;
//   }  // --- end of :   getCornerIntersec3Sufaces --------------------------------------------------
   
  /**
   * Returns an edge corespondent to the intersection of the current surface and some other.
   * @param face3 A GeometrySurface whose intersect the current one
   * @return A String (label of common edge)
   */
  public GeometryEdge getEdgeIntsersec2Surfaces(GeometrySurface face3) {

    GeometryEdge edgeComum = null;
    
    for (int i = 0; i < this.getSurfaceBoundaries().size(); i++) {
      for (int j = 0; j < face3.getSurfaceBoundaries().size(); j++) {
        
        if (this.getSurfaceBoundaries().get(i).equals(face3.getSurfaceBoundaries().get(j))) {
          edgeComum = this.getSurfaceBoundaries().get(i);
        }
      }
    }
    return edgeComum;
  }  //-- end of :    getEdgeIntsersec2Surfaces ---------------------------------------------------

  
  
  
//   /**.
//    *  a ------------------------------------------------------------------------------------------
//    * @param face A GeometrySurface
//    * @return A GeometryEdge (the opposite edge of a quadrilateral)
//    */
//   public ArrayList<Node> getOppositeEdge(GeometryEdge edge) {
//     
//     ArrayList<Node> opposite = null;
//     int index;
//     
//     for (int i = 0; i < this.getSurfaceBoundaries().size(); i++) {
//       if (this.getSurfaceBoundaries().get(i).getLabel() == edge.getLabel()) {
//         index = i - 2;
//         if( index > 0 ) {
//           opposite = this.getSurfaceBoundaries().get(index).getNodesList();
//         } else {
//           index = i + 2;
//           opposite = this.getSurfaceBoundaries().get(index).getNodesList();
//         }
//       }
//     }
//     return opposite;
//     
//   }  //-- end of:   getOppositeEdge --------------------------------------------------------------
   
   
   
}