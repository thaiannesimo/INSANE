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

package br.ufmg.dees.insane.preDefinedModels.modelsbem;


import java.util.ArrayList;

import br.ufmg.dees.insane.analysisModel.BemPlaneStrain;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStrain;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCircle;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCorner;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryLine;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometrySurface;
import br.ufmg.dees.insane.preDefinedModels.loadings.BEMLoadings;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.meshing.AreaMeshingLayer;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.preDefinedModels.meshing.StrayNodes;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**  */
public class BEM_ICircularTunnel  extends BEMModelInstance {

    private static double dE = 10000000.0;
    private static double dNu = 0.0;

    // ----------------------------------------------

    private static Double radius = 1000.0;

    // ----------------------------------------------

    private static int numberElementsRadius = 1;

    // ----------------------------------------------

    @Override
    public void setModelIdentification(BemModel model) {

        model.setLabel(model.getLabel() + "_"
                + "r" + radius.intValue());

        setFactorLessCode("" + numberElementsRadius);

    }

    @Override
    public void setUpModelParameters(BemModel model) {

        BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
        pd.setFundamentalSolution(new Kelvin2DPlaneStrain());
        model.setGlobalAnalysisModel(new BemPlaneStrain());

        model.setInfiniteDomain(true);

        model.setLabel(this.getClass().getSimpleName());

    }

    @Override
    public boolean setUpMaterialParameters(BemModel model) {

        if (Solver.MATERIAL.equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
            model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
            model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
            return true;
        }

        return false;

    }

    @Override
    public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

        // ------------------------------------

        ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

        double cIx = 0.0;
        double cIy = 0.0;

        IPoint3d centerI = new IPoint3d(cIx, cIy);

        GeometryCorner cn = new GeometryCorner("cn", Mesh.BPV_FF, new IPoint3d(cIx, cIy + radius));
        GeometryCorner ce = new GeometryCorner("ce", Mesh.BPV_FF, new IPoint3d(cIx + radius, cIy));
        GeometryCorner cs = new GeometryCorner("cs", Mesh.BPV_FF, new IPoint3d(cIx, cIy - radius));
        GeometryCorner cw = new GeometryCorner("cw", Mesh.BPV_FF, new IPoint3d(cIx - radius, cIy));

        cornersGeometryI.add(cn);
        cornersGeometryI.add(ce);
        cornersGeometryI.add(cs);
        cornersGeometryI.add(cw);

        ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

        edgesGeometryI.add(new GeometryCircle("NE", Mesh.BPV_FF, cn, ce, radius, centerI, +Math.PI / 2.0, 0.0, numberElementsRadius, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryCircle("SE", Mesh.BPV_FF, ce, cs, radius, centerI, 0.0, -Math.PI / 2.0, numberElementsRadius, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryCircle("SW", Mesh.BPV_FF, cs, cw, radius, centerI, -Math.PI / 2.0, -Math.PI, numberElementsRadius, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryCircle("NW", Mesh.BPV_FF, cw, cn, radius, centerI,  Math.PI, Math.PI / 2.0, numberElementsRadius, Shapes.QUADRATIC));

        BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

        // ------------------------------------

        bemMesh.add(boundaryI);

    }

    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

        BemModel model = bemMesh.get(0).getModel();
        ArrayList<GeometryEdge> boundaryGeometry = bemMesh.get(0).getEdgesGeometry();

        // ------------------------------------

        IMatrix dStress1 = new IMatrix(2, 2);

        dStress1.setElement(1, 1, 3.0);

        BEMLoadings.dTractionStress(dStress1, boundaryGeometry, model);

        // ------------------------------------

    }

    @Override
    public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {

        ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
        ArrayList<GeometrySurface> surfacesGeometryI = bemMesh.get(0).getSurfaceGeometry();

        // ------------------------------------

        double domainDiscretizationLength = radius;
        double lambdaFactor = 1.0;

        AreaMeshingLayer initialLayer = new AreaMeshingLayer();
        initialLayer.addNodesFromElements(edgesGeometryI);
        initialLayer.setOpenSides(false);

        GeometrySurface faceA = new GeometrySurface("sI", initialLayer, domainDiscretizationLength, lambdaFactor, edgesGeometryI.get(0).getElementType());

        surfacesGeometryI.add(faceA);

        // ------------------------------------

    }

    @Override
    public void setUpInternalControlNodesForTests(BemModel model) {

        ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

        IPoint3d al = new IPoint3d(radius, 0.0);
        IPoint3d ar = new IPoint3d(3.0 * radius, 0.0);

        IPoint3d rd = new IPoint3d(0.0, -radius);
        IPoint3d ru = new IPoint3d(0.0, 3.0 * -radius);

        internalNodesGeometricElements.add(new GeometryLine("HR", al, ar));
        internalNodesGeometricElements.add(new GeometryLine("VD", rd, ru));

        StrayNodes.meshGeometricElementsForInternalControlPoints(3, 10, model, internalNodesGeometricElements);

    }

}
