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

import br.ufmg.dees.insane.analysisModel.BemHeatTransfer2D;
import br.ufmg.dees.insane.fundamentalSolution.Potential2D;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.preDefinedModels.geometry.Geometry;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCorner;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryLine;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometrySurface;
import br.ufmg.dees.insane.preDefinedModels.loadings.BEMLoadings;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.meshing.AreaMeshingLayer;
import br.ufmg.dees.insane.preDefinedModels.meshing.LineMeshing;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.preDefinedModels.meshing.StrayNodes;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**  */
public class BEM_Potential_RectangularStrip  extends BEMModelInstance {

    private static double dC = 10.0;

    // ----------------------------------------------

    private static Double length = 200.0;
    private static Double height = 100.0;

    // ----------------------------------------------

    private static int nunFactorlessElementsLength = 2;
    private static int nunFactorlessElementsHeight = 1;

    // ----------------------------------------------

    @Override
    public void setModelIdentification(BemModel model) {

        model.setLabel(model.getLabel() + "_"
                + "b" + length.intValue()
                + "h" + height.intValue());

        setFactorLessCode("" + nunFactorlessElementsLength + nunFactorlessElementsHeight);

    }

    @Override
    public void setUpModelParameters(BemModel model) {

        BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
        pd.setFundamentalSolution(new Potential2D());
        model.setGlobalAnalysisModel(new BemHeatTransfer2D());

        model.setLabel(this.getClass().getSimpleName());

    }

    @Override
    public boolean setUpMaterialParameters(BemModel model) {

        if (Solver.MATERIAL.equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
            model.getMaterialsList().get(0).setMaterialValues(Material.CONDUCTIVITY, dC);
            return true;
        }

        return false;

    }

    @Override
    public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

        // ------------------------------------

        ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

        GeometryCorner a = new GeometryCorner("a", Mesh.BPV_T, new IPoint3d(0.0, 0.0));
        GeometryCorner b = new GeometryCorner("b", Mesh.BPV_F, new IPoint3d(length, 0.0));
        GeometryCorner c = new GeometryCorner("c", Mesh.BPV_F, new IPoint3d(length, height));
        GeometryCorner d = new GeometryCorner("d", Mesh.BPV_T, new IPoint3d(0.0, height));

        cornersGeometryI.add(a);
        cornersGeometryI.add(b);
        cornersGeometryI.add(c);
        cornersGeometryI.add(d);

        ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

        edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_T, d, a, nunFactorlessElementsHeight, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("B", Mesh.BPV_F, a, b, nunFactorlessElementsLength, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_F, b, c, nunFactorlessElementsHeight, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("D", Mesh.BPV_F, c, d, nunFactorlessElementsLength, Shapes.LINEAR));

        BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

        // ------------------------------------

        bemMesh.add(boundaryI);

    }

    @Override
    public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> boundaryMesh) {

        ArrayList<GeometryEdge> edgesGeometryI = boundaryMesh.get(0).getEdgesGeometry();

        LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("B", edgesGeometryI), 1.0, Solver.BOUNDARY_LAMBDA, 1.0);
        LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("D", edgesGeometryI), 1.0, Solver.BOUNDARY_LAMBDA, 1.0);

    }

    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

        BemModel model = bemMesh.get(0).getModel();
        ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

        // ------------------------------------

        double[] dLoad1 = new double[] {50.0};
        BEMLoadings.dLoad(dLoad1, Geometry.getGeometryEdge("C", edgesGeometryI), model);

        // ------------------------------------

    }

    @Override
    public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {

        ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
        ArrayList<GeometrySurface> surfacesGeometryI = bemMesh.get(0).getSurfaceGeometry();

        // ------------------------------------

        GeometryEdge rA = Geometry.getGeometryEdge("A", edgesGeometryI);
        GeometryEdge rB = Geometry.getGeometryEdge("B", edgesGeometryI);
        GeometryEdge rC = Geometry.getGeometryEdge("C", edgesGeometryI);
        GeometryEdge rD = Geometry.getGeometryEdge("D", edgesGeometryI);

        AreaMeshingLayer initialLayer = new AreaMeshingLayer(rD.getElementsList());
        AreaMeshingLayer rightLayer = new AreaMeshingLayer(rA.getElementsList());
        AreaMeshingLayer finalLayer = new AreaMeshingLayer(rB.getElementsList());
        AreaMeshingLayer leftLayer = new AreaMeshingLayer(rC.getElementsList());

        GeometrySurface faceA = new GeometrySurface("sA", initialLayer, rightLayer, finalLayer, leftLayer, rA.getElementType());

        surfacesGeometryI.add(faceA);

        // ------------------------------------

    }

    @Override
    public void setUpInternalControlNodesForTests(BemModel model) {

        ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

        IPoint3d al = new IPoint3d(0.0,  height / 2.0);
        IPoint3d bm = new IPoint3d(length / 2.0, height / 2.0);
        IPoint3d ar = new IPoint3d(length,  height / 2.0);

        IPoint3d rd = new IPoint3d(length / 2.0, 0.0);
        IPoint3d sm = new IPoint3d(length / 2.0, height / 2.0);
        IPoint3d ru = new IPoint3d(length / 2.0, height);

        internalNodesGeometricElements.add(new GeometryLine("HL", al, bm));
        internalNodesGeometricElements.add(new GeometryLine("HR", ar, bm));
        internalNodesGeometricElements.add(new GeometryLine("VD", rd, sm));
        internalNodesGeometricElements.add(new GeometryLine("VU", ru, sm));

        StrayNodes.meshGeometricElementsForInternalControlPoints(3, 10, model, internalNodesGeometricElements);

    }

}
