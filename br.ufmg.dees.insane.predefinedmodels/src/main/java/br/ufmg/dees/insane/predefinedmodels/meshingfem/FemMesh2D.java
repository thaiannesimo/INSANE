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

package br.ufmg.dees.insane.predefinedmodels.meshingfem;


import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;

import java.util.ArrayList;

/**  */
public class FemMesh2D extends FemMesh {

    //-----------------------------------------------------------------------------------------------------------------------------------------------------

    /**@param model A BemModel.
     * @param overallDiscretizationFactor A Integer.
     * @param cornersGeometry An ArrayList<GeometryCorner>. *
     * @param edgesGeometry An ArrayList<GeometryElement>.
     * @param surfacesGeometry An ArrayList<GeometrySurface>. */
    public FemMesh2D(Model model, int overallDiscretizationFactor, ArrayList<GeometryCorner> cornersGeometry, ArrayList<GeometryEdge> edgesGeometry, ArrayList<GeometrySurface> surfacesGeometry) {
        setModel(model);
        setOverallFactor(overallDiscretizationFactor);
        setCornersGeometry(cornersGeometry);
        setEdgesGeometry(edgesGeometry);
        setSurfaceGeometry(surfacesGeometry);
        Mesh.init();
    }

    @Override
    public void createDomainNodesAndElements() {

        LineMeshing.createCornersNodes(getModel(), getCornersGeometry(), getEdgesGeometry(), Geometry.BOUNDARY);
        LineMeshing.createEdgesNodes(getModel(), getEdgesGeometry(), getOverallFactor(), Geometry.BOUNDARY);
        LineMeshing.createEdgesElements(getModel(), getEdgesGeometry(), getOverallFactor(), Geometry.BOUNDARY);

        LineMeshing.createCornersNodes(getModel(), getCornersGeometry(), getEdgesGeometry(), Geometry.DOMAIN);
        LineMeshing.createEdgesNodes(getModel(), getEdgesGeometry(), getOverallFactor(), Geometry.DOMAIN);
        LineMeshing.createEdgesElements(getModel(), getEdgesGeometry(), getOverallFactor(), Geometry.DOMAIN);

        getModel().getElementsList().clear();

        boolean nodesinternal = true;
        boolean nodesactive = true;
        boolean elementsinternal = true;
        boolean elementsactive = true;

        AreaMeshing.createSurfaceMesh(getModel(), getSurfaceGeometry(), nodesinternal, nodesactive, elementsinternal, elementsactive);



    }


}
