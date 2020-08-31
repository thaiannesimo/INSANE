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

package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**  */
public class AreaMeshingType3 extends AreaMeshing {

  private AreaMeshingLayer rightLayer;
  private AreaMeshingLayer finalLayer;
  private AreaMeshingLayer leftLayer;

  /**  */
  public AreaMeshingType3() {
  }

  /**
   * @param initialLayer A AreaMeshLayer.
   * @param rightLayer A AreaMeshLayer.
   * @param finalLayer A AreaMeshLayer.
   * @param leftLayer A AreaMeshLayer.
   */
  public AreaMeshingType3(AreaMeshingLayer initialLayer, AreaMeshingLayer rightLayer, AreaMeshingLayer finalLayer,
      AreaMeshingLayer leftLayer) {

    setLayersForElements(new ArrayList<AreaMeshingLayer>());
    getLayersForElements().add(initialLayer);

    this.rightLayer = rightLayer;
    this.finalLayer = finalLayer;
    this.leftLayer = leftLayer;

  }

  // ----------------------------------------------------------------------------------------------
  // ----------------------------------------------------------------------------------------------
  // ----------------------------------------------------------------------------------------------

  /** @param surfaceGeometry An ArrayList<GeometrySurface>. */
  private void init(GeometrySurface surfaceGeometry) {

    if (getLayersForElements() == null) {

      ArrayList<GeometryEdge> sBoundaries = surfaceGeometry.getSurfaceBoundaries();

      AreaMeshingLayer initialLayer = new AreaMeshingLayer(sBoundaries.get(0).getElementsList());
      rightLayer = new AreaMeshingLayer(sBoundaries.get(1).getElementsList());  //@ pega os elem
      finalLayer = new AreaMeshingLayer(sBoundaries.get(2).getElementsList());  //@ de cada linha
      leftLayer = new AreaMeshingLayer(sBoundaries.get(3).getElementsList());   //@ dos lados

      if (surfaceGeometry.getSurfaceBoundariesDirectionSign().get(0) == -1) {
        initialLayer.reverse();                           //@ inverte as direções para garantir
      }                                                   //@ que a normal apontará para fora
      if (surfaceGeometry.getSurfaceBoundariesDirectionSign().get(1) == -1) {
        rightLayer.reverse();
      }
      if (surfaceGeometry.getSurfaceBoundariesDirectionSign().get(2) == -1) {
        finalLayer.reverse();
      }
      if (surfaceGeometry.getSurfaceBoundariesDirectionSign().get(3) == -1) {
        leftLayer.reverse();
      }

      ArrayList<AreaMeshingLayer> layersForElements = new ArrayList<AreaMeshingLayer>();
      layersForElements.add(initialLayer);
      setLayersForElements(layersForElements);

    }

  }

  @Override
  public void createSurfaceMesh(Model model, GeometrySurface surfaceGeometry, boolean nodesinternal,
      boolean nodesactive, boolean elementsinternal, boolean elementsactive) {

    init(surfaceGeometry);

    AreaMeshingLayer initialRow = getLayersForElements().get(0); //@ linha inicial, da geometria
    Integer numberOfRows = rightLayer.getElementsList().size(); //@ n. divisões= n. elem. à direita
    int r = 1;

    while (r <= numberOfRows) {     //@ divis. internas: n. elem. linha direita

      AreaMeshingLayer previousRow = getLayersForElements().get(r - 1);
      AreaMeshingLayer row = new AreaMeshingLayer();      //@ cria a nova layer de divisão
      if (!initialRow.hasOpenSides()) {   
        row.setOpenSides(false);
      }
      getLayersForElements().add(row);      //@  acrescenta espaço nessa ArrayList

      createNodesForGivenRow(model, surfaceGeometry, getLayersForElements(), rightLayer,
          finalLayer, leftLayer, nodesinternal, nodesactive, previousRow, row);
      
//      if (!surfaceGeometry.isInternal()) {
        createElementsForGivenRow(model, surfaceGeometry, elementsinternal, elementsactive,
            previousRow, row);
//      }

      r++;

    }

  }

  /**
   * @param model A BemModel.
   * @param surfaceGeometry An ArrayList<GeometrySurface>.
   * @param layersForCells An ArrayList<AreaMeshLayer>.
   * @param rightLayer A AreaMeshLayer.
   * @param finalLayer A AreaMeshLayer.
   * @param leftLayer A AreaMeshLayer.
   * @param internal A boolean.
   * @param active A boolean.
   * @param previousRow A CellMeshingLayer.
   * @param row A CellMeshingLayer.
   */
  private static void createNodesForGivenRow(Model model, GeometrySurface surfaceGeometry,
      ArrayList<AreaMeshingLayer> layersForCells, AreaMeshingLayer rightLayer, 
      AreaMeshingLayer finalLayer, AreaMeshingLayer leftLayer, boolean internal, boolean active,
      AreaMeshingLayer previousRow, AreaMeshingLayer row) {

    AreaMeshingLayer initialRow = layersForCells.get(0);
    int nodesCount = model.getNodesList().size();
    int numberOfNodes = initialRow.getNodesList().size();     //@ num. de nós da linha inicial

    String elementType = Shapes.get2DElementType(surfaceGeometry.getElementType());    //@ tipo de elemento: const., linear, quadrático

    Integer numberOfRows = rightLayer.getElementsList().size();     //@ num. de divisões depende do num de elem. da linha da direita
    int rowIndex = layersForCells.indexOf(row);
    
    if (surfaceGeometry.isInternal()) {     //@ -- acrescentado para tratamendo diferente para nós
      internal = true;                      //@    em superf. que delimitam volume (não p/ modelo)
    }                                       //@    checar se causa problema em análise 2D e FEM (?)

    for (Integer nodeIndex = 0; nodeIndex < numberOfNodes; nodeIndex++) {   //@ para cada nó da nova linha virtual

      int index = 0;

      if (nodeIndex == 0) { // (* First node of a row. *)

        if (elementType.equals(Shapes.LINEAR) || elementType.equals(Shapes.CONSTANT)
            || elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT)) {
          index = numberOfRows - rowIndex;
        }
        if (elementType.equals(Shapes.QUADRATIC)) {
          index = (numberOfRows - rowIndex) * 2;
        }
        row.add(leftLayer.getNodesList().get(index));     //@ põe nó da linha esquerda como primeiro nó da linha de divisão

      } else if (nodeIndex == numberOfNodes - 1) { // (* Last node of a row. *)
        if (elementType.equals(Shapes.LINEAR) || elementType.equals(Shapes.CONSTANT)
            || elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT)) {
          index = rowIndex;
        }
        if (elementType.equals(Shapes.QUADRATIC)) {
          index = rowIndex * 2;
        }
        row.add(rightLayer.getNodesList().get(index));    //@ põe nó da linha direita como último nó da linha de divisão

      } else { // (* Middle nodes node of a row. *)
        if (rowIndex < numberOfRows) {
          double[] coords = AreaMeshing.getCoordsByline(layersForCells.get(0), finalLayer, 
              nodeIndex, layersForCells.indexOf(row), numberOfRows, 0.0);  //@ acha coords de pto sobre linha que liga nós de layer inicial e final
          nodesCount++;

          Node n = null;

          if (model instanceof BemModel) {      //@ cria nó com as coordenadas obtidas
            n = new BemNode(new IPoint3d(coords[0], coords[1], coords[2]));
            n.setLabel("" + nodesCount);
            ((BemNode) n).setInternal(internal);
            ((BemNode) n).setActive(active);
            if (!internal) {                 
              n.setNodeValues(Node.RESTRAINTS, surfaceGeometry.displacementPrescribed());
            }
          }

          if (model instanceof FemModel) {
            n = new Node(new IPoint3d(coords[0], coords[1], coords[2]));
            n.setLabel("" + nodesCount);
            n.setNodeValues(Node.RESTRAINTS, surfaceGeometry.displacementPrescribed());
          }

          row.add(n);
          surfaceGeometry.add(n);

//          if (!internal) {          //@ --- acrescentado: se nó interno, não adicionar ao modelo
            model.add(n);
//          }                         //@    checar se causará problemas em análises 2D e FEM (?)
          
        } else {
          row.add(finalLayer.getNodesList().get(numberOfNodes - 1 - nodeIndex));
        }
      }
    }

    int aux = 0;
    if (!row.hasOpenSides()) {        
      aux = -1;
    }

    //@ acrescenta nós entre os primeiros nós gerados para a linha de divisão, para ser quadrático.
    if (elementType.equals(Shapes.QUADRATIC)) {
      for (Integer nodeIndex = 0; nodeIndex < numberOfNodes + aux; nodeIndex++) {
        if (nodeIndex % 2 == 0) {

          if (nodeIndex == 0) { // (* First node of a row. *)
            row.add(leftLayer.getNodesList().get((numberOfRows - rowIndex) * 2 + 1));

          } else if (nodeIndex == numberOfNodes - 1) { // (* Last node of a row.// *)
            row.add(rightLayer.getNodesList().get((rowIndex) * 2 - 1));

          } else { // (* Middle nodes node of a row. *)
            double[] coords = AreaMeshing.getCoordsByline(layersForCells.get(0), finalLayer,
                nodeIndex, layersForCells.indexOf(row), numberOfRows, -0.5);
            nodesCount++;

            Node n = null;

            if (model instanceof BemModel) {
              n = new BemNode(new IPoint3d(coords[0], coords[1], coords[2]));
              n.setLabel("" + nodesCount);
              ((BemNode) n).setInternal(internal);
              ((BemNode) n).setActive(active);
              if (!internal) {
                n.setNodeValues(Node.RESTRAINTS, surfaceGeometry.displacementPrescribed());
              }
            }

            if (model instanceof FemModel) {
              n = new Node(new IPoint3d(coords[0], coords[1], coords[2]));
              n.setLabel("" + nodesCount);
              n.setNodeValues(Node.RESTRAINTS, surfaceGeometry.displacementPrescribed());
            }

            model.add(n);
            row.add(n);
            surfaceGeometry.add(n);

          }
        }
      }
    }
  }

  /**
   * @param layersForCells An ArrayList<AreaMeshLayer>.
   * @param rightLayer A AreaMeshLayer.
   * @param finalLayer A AreaMeshLayer.
   * @param leftLayer A AreaMeshLayer.
   * @return A boolean.
   */
  public static boolean consistencyChecks(ArrayList<AreaMeshingLayer> layersForCells, 
      AreaMeshingLayer rightLayer, AreaMeshingLayer finalLayer, AreaMeshingLayer leftLayer) {

    if (layersForCells.get(0).getNodesList().size() != finalLayer.getNodesList().size()) {
      System.out.print("\nWrong paramenters for domain discretization. \n\n");
      throw new UnsupportedOperationException();
    }

    if (rightLayer.getNodesList().size() != leftLayer.getNodesList().size()) {
      System.out.print("\nWrong paramenters for domain discretization. \n\n");
      throw new UnsupportedOperationException();
    }

    if ((layersForCells.get(0).getElementsList().get(0).getShape().getClass() 
          != finalLayer.getElementsList().get(0).getShape().getClass())
        || (rightLayer.getElementsList().get(0).getShape().getClass() 
          != leftLayer.getElementsList().get(0).getShape().getClass())
        || (rightLayer.getElementsList().get(0).getShape().getClass() 
          != finalLayer.getElementsList().get(0).getShape().getClass())) {
      System.out.print("\nWrong paramenters for domain discretization. \n\n");
      throw new UnsupportedOperationException();
    }

    if (!(layersForCells.size() > 0)) {
      return false;
    }

    if (!(layersForCells.get(0).getNodesList().size() > 0)) {
      return false;
    }

    return true;

  }

}
