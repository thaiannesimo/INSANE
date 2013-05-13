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
import br.ufmg.dees.insane.materialMedia.material.MazarsDamage;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.HardeningLawLinear;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.preDefinedModels.geometry.Geometry;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCircle;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCorner;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryLine;
import br.ufmg.dees.insane.preDefinedModels.loadings.BEMLoadings;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.meshing.LineMeshing;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.preDefinedModels.meshing.StrayNodes;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.preDefinedModels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**  */
public abstract class BEM_PerfuratedStrip2  extends BEMModelInstance {

    private static double a = 1000.0;

    // ----------------------------------------------

    private static double dE = 70000.0;
    private static double dNu = 0.2;

    // ----------------------------------------------

    private static Double halfbase = 10.0 * a;
    private static Double halfheight = 18.0 * a;
    private static Double radius = 5.0 * a;

    // ----------------------------------------------

    private static int numberElementsSemiCircle = 3;
    private static int numberElementsBase = 1;
    private static int numberElementsHeightRight = 3;
    private static int numberElementsHalfHeightLeft = 1;

    // ----------------------------------------------

    @Override
    public void setModelIdentification(BemModel model) {

        model.setLabel(model.getLabel() + "_"
                + "b" + halfbase.intValue()
                + "h" + halfheight.intValue()
                + "r" + getRadius().intValue());

        setFactorLessCode("" + numberElementsSemiCircle + numberElementsBase
                + numberElementsHeightRight + numberElementsHalfHeightLeft);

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
            model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.YIELDING, 243.0);
            model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS, 0.032 * dE);

            HardeningLawLinear vlinear = new HardeningLawLinear();
            vlinear.setInelaticModulus(0.032 * dE);
            ((ElastoPlasticMaterial) model.getMaterialsList().get(0)).setInelasticLaw(vlinear);

            return true;
        }

        if (Solver.MATERIAL.equals(MaterialSelector.M_MAZARS)) {
            model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
            model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
            model.getMaterialsList().get(0).setMaterialValues(MazarsDamage.E0, dE);
            model.getMaterialsList().get(0).setMaterialValues(MazarsDamage.ALPHA_T, 0.5);
            model.getMaterialsList().get(0).setMaterialValues(MazarsDamage.BETHA_T, 10.0);
            model.getMaterialsList().get(0).setMaterialValues(MazarsDamage.ALPHA_C, 0.5);
            model.getMaterialsList().get(0).setMaterialValues(MazarsDamage.BETHA_C, 3.0);
            model.getMaterialsList().get(0).setMaterialValues(MazarsDamage.KAPPA_0, 0.005);
            return true;
        }

        return false;

    }

    @Override
    public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

        Integer sizeFactor = getSizeFactor();

        // ------------------------------------

        ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

        IPoint3d center = new IPoint3d(0.0, 0.0);

        GeometryCorner a = new GeometryCorner("a", Mesh.BPV_TF, new IPoint3d(0.0, -halfheight * sizeFactor));
        GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FF, new IPoint3d(halfbase * sizeFactor, -halfheight * sizeFactor));
        GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(halfbase * sizeFactor,  halfheight * sizeFactor));
        GeometryCorner d = new GeometryCorner("d", Mesh.BPV_TF, new IPoint3d(0.0,  halfheight * sizeFactor));
        GeometryCorner e = new GeometryCorner("e", Mesh.BPV_TF, new IPoint3d(0.0,  getRadius()));
        GeometryCorner f = new GeometryCorner("f", Mesh.BPV_TF, new IPoint3d(0.0, -getRadius()));

        cornersGeometryI.add(a);
        cornersGeometryI.add(b);
        cornersGeometryI.add(c);
        cornersGeometryI.add(d);
        cornersGeometryI.add(e);
        cornersGeometryI.add(f);

        ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

        edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_FF, b, c, numberElementsHeightRight * sizeFactor, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryLine("B", Mesh.BPV_FF, c, d, numberElementsBase * sizeFactor, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_TF, d, e, numberElementsHalfHeightLeft * sizeFactor, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryCircle("D", Mesh.BPV_FF, e, f, getRadius(), center, Math.PI / 2.0, -Math.PI / 2.0, numberElementsSemiCircle, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryLine("E", Mesh.BPV_TF, f, a, numberElementsHalfHeightLeft * sizeFactor, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("F", Mesh.BPV_FF, a, b, numberElementsBase * sizeFactor, Shapes.LINEAR));

        BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

        // ------------------------------------

        bemMesh.add(boundaryI);

    }

    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

        BemModel model = bemMesh.get(0).getModel();
        ArrayList<GeometryEdge> boundaryGeometry = bemMesh.get(0).getEdgesGeometry();

        // ------------------------------------

        double[] dLoad1 = new double[] {0.0, 0.47 * 243.0};
        BEMLoadings.dLoad(dLoad1,  Geometry.getGeometryEdge("B", boundaryGeometry), model);

        double[] dLoad2 = new double[] {0.0, -0.47 * 243.0};
        BEMLoadings.dLoad(dLoad2,  Geometry.getGeometryEdge("F", boundaryGeometry), model);

        // ------------------------------------

    }

    @Override
    public void setUpInternalControlNodesForTests(BemModel model) {

        ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

        IPoint3d a = new IPoint3d(getRadius(),  0.0);
        IPoint3d b = new IPoint3d(halfbase, 0.0);

        double alpha = Math.PI / 4.0;
        IPoint3d r = new IPoint3d(getRadius() * Math.cos(alpha), getRadius() * Math.sin(alpha));
        IPoint3d s = new IPoint3d(2.5 * getRadius() * Math.cos(alpha), 2.5 * getRadius() * Math.sin(alpha));

        internalNodesGeometricElements.add(new GeometryLine("H", a, b));
        internalNodesGeometricElements.add(new GeometryLine("P", r, s));

        StrayNodes.meshGeometricElementsForInternalControlPoints(3, 10, model, internalNodesGeometricElements);

    }

    @Override
    public void setModelParticularDiscontinuity(ArrayList<BemMesh> boundaryMesh) {

        ArrayList<GeometryEdge> edgesGeometryI = boundaryMesh.get(0).getEdgesGeometry();

        LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("B", edgesGeometryI), 1.0, Solver.LAMBDA, 1.0);
        LineMeshing.setEdgeElementsLambdas(Geometry.getGeometryEdge("F", edgesGeometryI), 1.0, Solver.LAMBDA, 1.0);

    }

    @Override
    public void setParticularBoundaryConditions(ArrayList<BemMesh> boundaryMesh) {

        BemMesh boundaryI = boundaryMesh.get(0);
        BemModel model = boundaryI.getModel();
        Integer sizeFactor = getSizeFactor();

        IPoint3d p = new IPoint3d(halfbase * sizeFactor,  0.0);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, p, Mesh.BPV_FT);

    }

    @Override
    public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

        if (Solver.ITERATIVE_STRATEGY.equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
            double dispTotalFactor = 47.70441488582542;
            String nodeControl = "4";
            int directionControl = 2;
            IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(dispTotalFactor, nodeControl, directionControl, solution);
            return true;
        }

        return false;
    }


    @Override
    public boolean setIterativeStrategyElasticJumpStartParameters(StaticEquilibriumPath solution) {

        if (Solver.ITERATIVE_STRATEGY.equals(IterativeStrategySelector.LOAD_CONTROL)) {
            double elasticLoadFactor = 0.45;
            IterativeStrategySelector.setUpJumpStartValue(elasticLoadFactor, solution);
            return true;
        }

        return false;
    }

    /** @return the radius. */
    public static Double getRadius() { return radius; }

    /** @param radius the radius to set. */
    public static void setRadius(Double radius) { BEM_PerfuratedStrip2.radius = radius; }

}
