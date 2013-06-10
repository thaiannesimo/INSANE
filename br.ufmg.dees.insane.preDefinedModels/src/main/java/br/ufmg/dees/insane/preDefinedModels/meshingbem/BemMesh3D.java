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


package br.ufmg.dees.insane.preDefinedModels.meshingbem;


import java.util.ArrayList;

import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.preDefinedModels.geometry.Geometry;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCorner;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometrySurface;
import br.ufmg.dees.insane.preDefinedModels.meshing.AreaMeshingTypeIII;
import br.ufmg.dees.insane.preDefinedModels.meshing.LineMeshing;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;

/**  */
public class BemMesh3D extends BemMesh {

    /**@param model A BemModel.
     * @param overallDiscretizationFactor A Integer.
     * @param cornersGeometry A ArrayList with IPoint3d.
     * @param edgesGeometry A ArrayList with GeometryElements.
     * @param surfaceGeometry A ArrayList with GeometryElements. */
    public BemMesh3D(BemModel model, int overallDiscretizationFactor, ArrayList<GeometryCorner> cornersGeometry, ArrayList<GeometryEdge> edgesGeometry, ArrayList<GeometrySurface> surfaceGeometry) {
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

        LineMeshing.createCornersNodes(model, cornersGeometry, edgesGeometry, Geometry.BOUNDARY);
        LineMeshing.createEdgesNodes(model, edgesGeometry, overallDiscretizationFactor, Geometry.BOUNDARY);
        LineMeshing.createEdgesElements(model, edgesGeometry, overallDiscretizationFactor, Geometry.BOUNDARY);

        model.getElementsList().clear();

        boolean nodesinternal = false;
        boolean nodesactive = true;
        boolean elementsinternal = false;
        boolean elementsactive = true;

        AreaMeshingTypeIII.createSurfaceMesh(model, surfaceGeometry, nodesinternal, nodesactive, elementsinternal, elementsactive);

    }

    @Override
    public void createDomainNodesAndElements() {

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
