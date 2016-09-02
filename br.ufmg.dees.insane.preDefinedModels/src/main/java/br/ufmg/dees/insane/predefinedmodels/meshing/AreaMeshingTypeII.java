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
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**  */
public class AreaMeshingTypeII extends AreaMeshing {

    private Double lambdaFactor = 1.0;

    private AreaMeshingLayer finalLayer;

    /**@param initialLayer A AreaMeshLayer.
     * @param finalLayer A AreaMeshLayer.
     * @param lambdaFactor A double. */
    public AreaMeshingTypeII(AreaMeshingLayer initialLayer, AreaMeshingLayer finalLayer, double lambdaFactor) {

        setLayersForElements(new ArrayList<AreaMeshingLayer>());
        getLayersForElements().add(initialLayer);

        this.lambdaFactor = lambdaFactor;
        this.finalLayer = finalLayer;

    }

    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------

    @Override
    public void createSurfaceMesh(Model model, GeometrySurface surfaceGeometry, boolean nodesinternal, boolean nodesactive, boolean elementsinternal, boolean elementsactive) {

        if (consistencyChecks(surfaceGeometry, getLayersForElements(), finalLayer)) {

            AreaMeshingLayer initialRow = getLayersForElements().get(0);
            int numberOfRows = evaluateNumberofRows(getLayersForElements(), finalLayer, lambdaFactor);
            int r = 1;

            while (r <= numberOfRows) {

                AreaMeshingLayer previousRow = getLayersForElements().get(r - 1);
                AreaMeshingLayer row = new AreaMeshingLayer();
                if (!initialRow.hasOpenSides()) { row.setOpenSides(false); }
                getLayersForElements().add(row);

                createInternalNodesForGivenRow(model, surfaceGeometry, getLayersForElements(),  finalLayer,  previousRow,  row,  numberOfRows, nodesinternal, nodesactive);
                createElementsForGivenRow(model, surfaceGeometry, elementsinternal, elementsactive, previousRow, row);

                r++;

            }

        }
    }

    /**@param model A BemModel.
     * @param surfaceGeometry An ArrayList<GeometrySurface>.
     * @param layersForCells An ArrayList<AreaMeshLayer>.
     * @param finalLayer A AreaMeshLayer.
     * @param previousRow A CellMeshingLayer.
     * @param row A CellMeshingLayer.
     * @param numberOfRows An int.
     * @param nodesinternal A boolean.
     * @param nodesactive A boolean. */
    private void createInternalNodesForGivenRow(Model model, GeometrySurface surfaceGeometry,
            ArrayList<AreaMeshingLayer> layersForCells, AreaMeshingLayer finalLayer, AreaMeshingLayer previousRow, AreaMeshingLayer row, int numberOfRows,
            boolean nodesinternal, boolean nodesactive) {

        int nodesCount = model.getNodesList().size();
        AreaMeshingLayer initialRow = layersForCells.get(0);
        int numberOfNodes = initialRow.getNodesList().size();

        String elementType = Shapes.get2DElementType(surfaceGeometry.getElementType());

        if (layersForCells.indexOf(row) < numberOfRows) {

            for (Integer nodeIndex = 0; nodeIndex < numberOfNodes; nodeIndex++) {
                double[] coords = getCoordsByline(layersForCells.get(0), finalLayer, nodeIndex, layersForCells.indexOf(row), numberOfRows, 0.0);
                nodesCount++;
                BemNode n = new BemNode(new IPoint3d(coords[0], coords[1])); n.setLabel("" + nodesCount); n.setInternal(nodesinternal);
                model.add(n);
                row.add(n);
                surfaceGeometry.add(n);
            }

        } else {
            for (int i = 0; i < finalLayer.getNodesList().size(); i++) {
                row.add(finalLayer.getNodesList().get(finalLayer.getNodesList().size() - 1 - i));
            }
        }

        int aux = 0;
        if (!row.hasOpenSides()) { aux = -1; }

        if (elementType.equals(Shapes.QUADRATIC)) {
            for (Integer nodeIndex = 0; nodeIndex < numberOfNodes + aux; nodeIndex++) {
                if (nodeIndex % 2 == 0) {
                    double[] coords = getCoordsByline(layersForCells.get(0), finalLayer, nodeIndex, layersForCells.indexOf(row), numberOfRows, -0.5);
                    nodesCount++;
                    BemNode n = new BemNode(new IPoint3d(coords[0], coords[1])); n.setLabel("" + nodesCount); n.setInternal(nodesinternal);
                    model.add(n);
                    row.add(n);
                    surfaceGeometry.add(n);
                }
            }
        }
    }

    /**@param layersForCells An ArrayList<AreaMeshLayer>.
     * @param finalLayer A AreaMeshLayer.
     * @param lambdaFactor A double.
     * @return A int. */
    private Integer evaluateNumberofRows(ArrayList<AreaMeshingLayer> layersForCells, AreaMeshingLayer finalLayer, double lambdaFactor) {

        int nodeIndex = (layersForCells.get(0).getNodesList().size() - 1) / 2;
        Node n1 = layersForCells.get(0).getNodesList().get(nodeIndex);
        Node n2 = finalLayer.getNodesList().get(nodeIndex);

        double d = n1.getPoint().distance(n2.getPoint());
        double avgLength = lambdaFactor * (getAvgSideLengthOfARow(layersForCells.get(0)) + getAvgSideLengthOfARow(finalLayer)) / 2.0;

        if (avgLength > d) {
            return 1;
        } else {
            return (int) (d / avgLength);
        }

    }

    /**@param s A GeometrySurface.
     * @param layersForCells An ArrayList<AreaMeshLayer>.
     * @param finalLayer A AreaMeshLayer.
     * @return A boolean. */
    public boolean consistencyChecks(GeometrySurface s, ArrayList<AreaMeshingLayer> layersForCells, AreaMeshingLayer finalLayer) {

        if (layersForCells.get(0).getNodesList().size() != finalLayer.getNodesList().size()) {
            System.out.print("\nWrong paramenters for domain discretization. \n\n");
            throw new UnsupportedOperationException();
        }

        if (layersForCells.get(0).getElementsList().size() == 0) {
            System.out.print("\nNo elements were created to start domain mesh upon. (You can try raising the overall discretization factor.) \n\n");
            throw new UnsupportedOperationException();
        }

        if ((layersForCells.get(0).getElementsList().get(0).getShape().getClass() != finalLayer.getElementsList().get(0).getShape().getClass())) {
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
