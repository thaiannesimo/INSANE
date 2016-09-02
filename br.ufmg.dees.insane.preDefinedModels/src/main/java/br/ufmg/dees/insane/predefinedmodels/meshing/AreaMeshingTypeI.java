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
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**  */
public class AreaMeshingTypeI extends AreaMeshing {

    private Double lambdaFactor = 1.0;

    private boolean fixedLength = true;
    private Double initialLength = 0.0;
    private Double accumulatedLength = 0.0;
    private Double domainDiscretizationLength = 0.0;

    private String direction;
    private double[] fixedDirection;

    public static final String INITIAL_NODE_INWARD_NORMAL = "INITIAL_NODE_INWARD_NORMAL";
    public static final String CONSTANT_GIVEN_DIRECTION = "CONSTANT_GIVEN_DIRECTION";


    /**@param initialI A AreaMeshLayer.
     * @param domainDiscretizationLength A double.
     * @param lambdaFactor A double. */
    public AreaMeshingTypeI(AreaMeshingLayer initialI, double domainDiscretizationLength, double lambdaFactor) {

        setLayersForElements(new ArrayList<AreaMeshingLayer>());
        getLayersForElements().add(initialI);

        this.domainDiscretizationLength = domainDiscretizationLength;
        this.lambdaFactor = lambdaFactor;

        direction = AreaMeshingTypeI.INITIAL_NODE_INWARD_NORMAL;

    }

    /**@param initialI A AreaMeshLayer.
     * @param domainDiscretizationLength A Double.
     * @param lambdaFactor A double.
     * @param fixedDirection A double[]. */
    public AreaMeshingTypeI(AreaMeshingLayer initialI, double domainDiscretizationLength, double lambdaFactor, double[] fixedDirection) {

        setLayersForElements(new ArrayList<AreaMeshingLayer>());
        getLayersForElements().add(initialI);

        this.domainDiscretizationLength = domainDiscretizationLength;
        this.lambdaFactor = lambdaFactor;

        direction = AreaMeshingTypeI.CONSTANT_GIVEN_DIRECTION;
        this.fixedDirection = fixedDirection;

    }

    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------

    @Override
    public void createSurfaceMesh(Model model, GeometrySurface surfaceGeometry, boolean nodesinternal, boolean nodesactive, boolean elementsinternal, boolean elementsactive) {

        if (consistencyChecks()) {

            AreaMeshingLayer initialRow = getLayersForElements().get(0);
            int r = 1;

            while (accumulatedLength < domainDiscretizationLength) {

                AreaMeshingLayer previousRow = getLayersForElements().get(r - 1);
                AreaMeshingLayer row = new AreaMeshingLayer();
                if (!initialRow.hasOpenSides()) { row.setOpenSides(false); }

                double clength = getAvgSideLengthOfARow(previousRow);
                createInternalNodesForGivenRow((BemModel) model, surfaceGeometry, initialRow, previousRow, row, clength, nodesinternal, nodesactive);
                createElementsForGivenRow((BemModel) model, surfaceGeometry, elementsinternal, elementsactive, previousRow, row);

                getLayersForElements().add(row);
                accumulatedLength += clength;

                r++;

            }
        }
    }

    /**@param model A BemModel.
     * @param surfaceGeometry A GeometrySurface.
     * @param initialRow A CellMeshingLayer.
     * @param previousRow A CellMeshingLayer.
     * @param row A CellMeshingLayer.
     * @param clength A double.
     * @param nodesinternal A boolean.
     * @param nodesactive A boolean. */
    private void createInternalNodesForGivenRow(BemModel model, GeometrySurface surfaceGeometry, AreaMeshingLayer initialRow, AreaMeshingLayer previousRow, AreaMeshingLayer row, double clength, boolean nodesinternal, boolean nodesactive) {

        String elementType = Shapes.get2DElementType(surfaceGeometry.getElementType());

        int nodesCount = model.getNodesList().size();
        int numberOfNodes = initialRow.getNodesList().size();

        for (Integer i = 0; i < numberOfNodes; i++) {
            double[] coords = getCoords(model, initialRow, previousRow, 1.0, clength, i);
            nodesCount++;
            BemNode n = new BemNode(new IPoint3d(coords[0], coords[1])); n.setLabel("" + nodesCount); n.setInternal(nodesinternal); model.add(n);
            row.add(n);
        }

        int aux = 0;
        if (!row.hasOpenSides()) { aux = -1; }

        if (elementType.equals(Shapes.QUADRATIC)) {
            for (Integer i = 0; i < numberOfNodes + aux; i++) {
                if (i % 2 == 0) {
                    double[] coords = getCoords(model, initialRow, previousRow, 0.5, clength, i);
                    nodesCount++;
                    BemNode n = new BemNode(new IPoint3d(coords[0], coords[1])); n.setLabel("" + nodesCount); n.setInternal(nodesinternal); model.add(n);
                    row.add(n);
                }
            }
        }
    }

    /**@param model A BemModel.
     * @param initialRow A CellMeshLayer.
     * @param previousRow A CellMeshLayer.
     * @param factor A double.
     * @param clength A double.
     * @param i A int.
     * @return The new node coordinate. */
    private double[] getCoords(BemModel model, AreaMeshingLayer initialRow, AreaMeshingLayer previousRow, double factor, double clength, int i) {

        double[] coords = new double[2];

        BemNode initialNode = (BemNode) initialRow.getNodesList().get(i);
        BemNode previousNode = (BemNode) previousRow.getNodesList().get(i);

        IVector vInwardDirectionUnitVector = getInwardDirectionVector(model, initialNode);

        coords[0] = previousNode.getPoint().getX() + vInwardDirectionUnitVector.getElement(0) * clength * factor;
        coords[1] = previousNode.getPoint().getY() + vInwardDirectionUnitVector.getElement(1) * clength * factor;

        return coords;

    }


    /**@param model A BemModel.
     * @param initialNode A BemNode.
     * @return The inward direction vector. */
    protected IVector getInwardDirectionVector(BemModel model, BemNode initialNode) {

        if (direction.equals(CONSTANT_GIVEN_DIRECTION)) {

            IVector vDirection = new IVector(2);
            for (int k = 0; k < fixedDirection.length; k++) {
                vDirection.setElement(k, fixedDirection[k]);
            }
            vDirection.scale(1.0 / vDirection.norm());
            return vDirection;

        }

        if (direction.equals(INITIAL_NODE_INWARD_NORMAL)) {

            IVector vDirection = new IVector(2);
            ArrayList<BemElement> initialNodeElements = model.getNodeBoundaryElements(initialNode);
            for (int k = 0; k < initialNodeElements.size(); k++) {
                vDirection.add(initialNodeElements.get(k).getNodeNormal(initialNode));
            }
            vDirection.scale(-1.0 / vDirection.norm());
            return vDirection;

        }

        System.out.print("\nError defining the inward direction to create domain node.\n\n");

        throw new UnsupportedOperationException();

    }

    /**@param previousRow A CellMeshingLayer.
     * @return The sideLength. */
    @Override
    protected double getAvgSideLengthOfARow(AreaMeshingLayer previousRow) {

        if (fixedLength && initialLength != 0) { return initialLength; }

        double avgSideLength = lambdaFactor * super.getAvgSideLengthOfARow(previousRow);

        if (fixedLength) { initialLength = avgSideLength; }

        return avgSideLength;

    }

    /**@return A boolean */
    public boolean consistencyChecks() {

        if (!(getLayersForElements().size() > 0)) {
            return false;
        }

        if (!(getLayersForElements().get(0).getNodesList().size() > 0)) {
            return false;
        }

        return true;

    }

}
