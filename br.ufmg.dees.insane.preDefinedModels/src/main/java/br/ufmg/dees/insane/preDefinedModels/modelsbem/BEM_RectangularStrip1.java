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

import br.ufmg.dees.insane.analysisModel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.materialMedia.material.ElastoPlasticMaterial;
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
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.preDefinedModels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**  */
public class BEM_RectangularStrip1  extends BEMModelInstance {

    private static double a = 1000.0;

    private static double dE = 100.0 * a;
    private static double dNu = 0.2;

    // ----------------------------------------------

    private static Double length = 1.0 * a;
    private static Double height = 1.0 * a;

    private static Double q = 1.0 * a;

    // ----------------------------------------------

    private static int nunFactorlessElementsL = 1;
    private static int nunFactorlessElementsH = 1;

    // ----------------------------------------------

    @Override
    public void setModelIdentification(BemModel model) {

        model.setLabel(model.getLabel() + "_"
                + "b" + length.intValue()
                + "h" + height.intValue());

        setFactorLessCode("" + nunFactorlessElementsL + nunFactorlessElementsH);

    }

    @Override
    public void setUpModelParameters(BemModel model) {

        BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
        pd.setFundamentalSolution(new Kelvin2DPlaneStress());
        model.setGlobalAnalysisModel(new BemPlaneStress());

        model.setLabel(this.getClass().getSimpleName());

    }

    @Override
    public boolean setUpMaterialParameters(BemModel model) {

        if (Solver.MATERIAL.equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
            model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
            model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
            return true;
        }

        if (Solver.MATERIAL.equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
            model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.ELASTICITY, dE);
            model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.POISSON, dNu);
            model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.YIELDING, 0.5 * a);
            model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS, 0.5 * dE);
            return true;
        }

        return false;

    }

    @Override
    public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

        // ------------------------------------

        ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

        GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FF, new IPoint3d(0.0, 0.0));
        GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FF, new IPoint3d(length, 0.0));
        GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(length, height));
        GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(0.0, height));

        cornersGeometryI.add(a);
        cornersGeometryI.add(b);
        cornersGeometryI.add(c);
        cornersGeometryI.add(d);

        ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

        edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_FF, d, a, nunFactorlessElementsH, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("B", Mesh.BPV_FF, a, b, nunFactorlessElementsL, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_FF, b, c, nunFactorlessElementsH, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("D", Mesh.BPV_FF, c, d, nunFactorlessElementsL, Shapes.LINEAR));

        BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

        // ------------------------------------

        bemMesh.add(boundaryI);

    }

    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

        BemModel model = bemMesh.get(0).getModel();
        ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

        // -----------------------------------------------------------------------------------

        double[] dLoad1 = new double[] {-q, 0.0};
        BEMLoadings.dLoad(dLoad1, Geometry.getGeometryEdge("A", edgesGeometryI), model);

        double[] dLoad2 = new double[] {q, 0.0};
        BEMLoadings.dLoad(dLoad2, Geometry.getGeometryEdge("C", edgesGeometryI), model);

        // -----------------------------------------------------------------------------------

        //double [] qLoad = new double[] { q, 0.0, 0.0};
        //Loadings.intConstLoad(qLoad, model, BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

        // -----------------------------------------------------------------------------------

        //double [] qLoad = new double[] { 1.0, -0.2, 0.0};
        //Loadings.intConstLoad(qLoad, model, BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);

        // -----------------------------------------------------------------------------------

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
    public void setParticularBoundaryConditions(ArrayList<BemMesh> boundaryMesh) {

        BemMesh boundaryI = boundaryMesh.get(0);
        BemModel model = boundaryI.getModel();

        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.5 * length, 0.0), Mesh.BPV_TF);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(length, 0.5 * height), Mesh.BPV_FT);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.5 * length, height), Mesh.BPV_TF);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0, 0.5 * height), Mesh.BPV_FT);

    }

    @Override
    public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

        if (Solver.ITERATIVE_STRATEGY.equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
            double dispTotalFactor = 10.0;
            String nodeControl = "2";
            int directionControl = 1;
            IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(dispTotalFactor, nodeControl, directionControl, solution);
            return true;
        }

        return false;
    }

    @Override
    public boolean setIterativeStrategyElasticJumpStartParameters(StaticEquilibriumPath solution) {

        if (Solver.ITERATIVE_STRATEGY.equals(IterativeStrategySelector.LOAD_CONTROL)) {
            double elasticLoadFactor = 0.5;
            IterativeStrategySelector.setUpJumpStartValue(elasticLoadFactor, solution);
            return true;
        }
        if (Solver.ITERATIVE_STRATEGY.equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
            double elasticDispFactor = 2.5;
            IterativeStrategySelector.setUpJumpStartValue(elasticDispFactor, solution);
            return true;
        }

        return false;
    }

}
