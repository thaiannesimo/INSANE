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

/**  */
public class BEM_PerfuratedStrip1  extends BEMModelInstance {

    private static double a = 1000.0;

    // ----------------------------------------------

    private static double dE = 70000.0;
    private static double dNu = 0.2;

    // ----------------------------------------------

    private static Double halfbase = 10.0 * a;
    private static Double halfheight = 18.0 * a;
    private static Double radius = 5.0 * a;

    // ----------------------------------------------

    private static int numberElementsFourthCircle = 1;
    private static int numberElementsBase = 1;
    private static int numberElementsHeight = 2;

    // ----------------------------------------------

    @Override
    public void setModelIdentification(BemModel model) {

        model.setLabel(model.getLabel() + "_"
                + "b" + halfbase.intValue()
                + "h" + halfheight.intValue()
                + "r" + radius.intValue());

        setFactorLessCode("" + numberElementsFourthCircle + numberElementsBase + numberElementsHeight);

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
            model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS, 0.2 * dE);
            return true;
        }

        return false;

    }

    @Override
    public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

        Integer sizeFactor = getSizeFactor();

        // ------------------------------------

        ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

        GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FF, new IPoint3d(-halfbase * sizeFactor, -halfheight * sizeFactor));
        GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FF, new IPoint3d(+halfbase * sizeFactor, -halfheight * sizeFactor));
        GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(+halfbase * sizeFactor, +halfheight * sizeFactor));
        GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(-halfbase * sizeFactor, +halfheight * sizeFactor));

        cornersGeometryI.add(a);
        cornersGeometryI.add(b);
        cornersGeometryI.add(c);
        cornersGeometryI.add(d);

        ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

        edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_FF, a, b, numberElementsBase * sizeFactor, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("B", Mesh.BPV_FF, b, c, numberElementsHeight * sizeFactor, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_FF, c, d, numberElementsBase * sizeFactor, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("D", Mesh.BPV_FF, d, a, numberElementsHeight * sizeFactor, Shapes.QUADRATIC));

        BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

        // ------------------------------------

        ArrayList<GeometryCorner> cornersGeometryII = new ArrayList<GeometryCorner>();

        IPoint3d center = new IPoint3d(0.0, 0.0);

        GeometryCorner cn = new GeometryCorner("cn", Mesh.BPV_FF, new IPoint3d(0.0, +radius));
        GeometryCorner ce = new GeometryCorner("ce", Mesh.BPV_FF, new IPoint3d(+radius, 0.0));
        GeometryCorner cs = new GeometryCorner("cs", Mesh.BPV_FF, new IPoint3d(0.0, -radius));
        GeometryCorner cw = new GeometryCorner("cw", Mesh.BPV_FF, new IPoint3d(-radius, 0.0));

        cornersGeometryII.add(cn);
        cornersGeometryII.add(ce);
        cornersGeometryII.add(cs);
        cornersGeometryII.add(cw);

        ArrayList<GeometryEdge> edgesGeometryII = new ArrayList<GeometryEdge>();

        edgesGeometryII.add(new GeometryCircle("NE", Mesh.BPV_FF, cn, ce, radius, center, +Math.PI / 2.0, 0.0, numberElementsFourthCircle, Shapes.QUADRATIC));
        edgesGeometryII.add(new GeometryCircle("SE", Mesh.BPV_FF, ce, cs, radius, center, 0.0, -Math.PI / 2.0, numberElementsFourthCircle, Shapes.QUADRATIC));
        edgesGeometryII.add(new GeometryCircle("SW", Mesh.BPV_FF, cs, cw, radius, center, -Math.PI / 2.0, -Math.PI, numberElementsFourthCircle, Shapes.QUADRATIC));
        edgesGeometryII.add(new GeometryCircle("NW", Mesh.BPV_FF, cw, cn, radius, center,  Math.PI, Math.PI / 2.0, numberElementsFourthCircle, Shapes.QUADRATIC));

        BemMesh boundaryII = new BemMesh2D(model, discretizationFactor, cornersGeometryII, edgesGeometryII);

        // ------------------------------------

        bemMesh.add(boundaryI);
        bemMesh.add(boundaryII);

    }

    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

        BemModel model = bemMesh.get(0).getModel();
        ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

        // ------------------------------------

        double[] dLoad1 = new double[] {0.0, -120.00};
        BEMLoadings.dLoad(dLoad1, Geometry.getGeometryEdge("A", edgesGeometryI), model);

        double[] dLoad2 = new double[] {0.0, 120.00};
        BEMLoadings.dLoad(dLoad2, Geometry.getGeometryEdge("C", edgesGeometryI), model);

        // ------------------------------------

    }

    @Override
    public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {

        ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
        ArrayList<GeometryEdge> edgesGeometryII = bemMesh.get(1).getEdgesGeometry();
        ArrayList<GeometrySurface> surfacesGeometryI = bemMesh.get(0).getSurfaceGeometry();

        // ------------------------------------

        double lambdaFactorI = 0.6;

        GeometryEdge rNE = GeometryEdge.getGeometryEdge("NE", edgesGeometryII);
        GeometryEdge rSE = GeometryEdge.getGeometryEdge("SE", edgesGeometryII);
        GeometryEdge rB = GeometryEdge.getGeometryEdge("B", edgesGeometryI);

        AreaMeshingLayer initialLayerI = new AreaMeshingLayer();
        initialLayerI.addNodesFromElements(AreaMeshingLayer.CUT_ONE_QUARTER, rNE.getElementsList(), AreaMeshingLayer.NONE);
        initialLayerI.addNodesFromElements(AreaMeshingLayer.NONE, rSE.getElementsList(), AreaMeshingLayer.CUT_ONE_QUARTER);

        AreaMeshingLayer finalLayerI = new AreaMeshingLayer(AreaMeshingLayer.CUT_ONE_EIGHTH, rB.getElementsList(), AreaMeshingLayer.CUT_ONE_EIGHTH);

        GeometrySurface faceIA = new GeometrySurface("sI", initialLayerI, finalLayerI, lambdaFactorI, rNE.getElementType());

        surfacesGeometryI.add(faceIA);

        // ------------------------------------

        double lambdaFactorII = 0.6;

        GeometryEdge rSW = GeometryEdge.getGeometryEdge("SW", edgesGeometryII);
        GeometryEdge rNW = GeometryEdge.getGeometryEdge("NW", edgesGeometryII);
        GeometryEdge rD = GeometryEdge.getGeometryEdge("D", edgesGeometryI);

        AreaMeshingLayer initialLayerII = new AreaMeshingLayer();
        initialLayerII.addNodesFromElements(AreaMeshingLayer.CUT_ONE_QUARTER, rSW.getElementsList(), AreaMeshingLayer.NONE);
        initialLayerII.addNodesFromElements(AreaMeshingLayer.NONE, rNW.getElementsList(), AreaMeshingLayer.CUT_ONE_QUARTER);

        AreaMeshingLayer finalLayerII = new AreaMeshingLayer(AreaMeshingLayer.CUT_ONE_EIGHTH, rD.getElementsList(), AreaMeshingLayer.CUT_ONE_EIGHTH);

        GeometrySurface faceIIA = new GeometrySurface("sII", initialLayerII, finalLayerII, lambdaFactorII, rD.getElementType());

        surfacesGeometryI.add(faceIIA);

        // ------------------------------------

    }

    @Override
    public void setUpInternalControlNodesForTests(BemModel model) {

        ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

        IPoint3d a = new IPoint3d(radius,  0.0);
        IPoint3d b = new IPoint3d(halfbase, 0.0);

        double alpha = Math.PI / 4.0;
        IPoint3d r = new IPoint3d(radius * Math.cos(alpha), radius * Math.sin(alpha));
        IPoint3d s = new IPoint3d(2.5 * radius * Math.cos(alpha), 2.5 * radius * Math.sin(alpha));

        internalNodesGeometricElements.add(new GeometryLine("H", a, b));
        internalNodesGeometricElements.add(new GeometryLine("P", r, s));

        StrayNodes.meshGeometricElementsForInternalControlPoints(3, 10, model, internalNodesGeometricElements);

    }

    @Override
    public void setParticularBoundaryConditions(ArrayList<BemMesh> boundaryMesh) {

        BemMesh boundaryI = boundaryMesh.get(0);
        BemModel model = boundaryI.getModel();
        Integer sizeFactor = getSizeFactor();

        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0, -halfheight * sizeFactor), Mesh.BPV_TF);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(halfbase * sizeFactor,  0.0), Mesh.BPV_FT);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model,  new IPoint3d(0.0, +halfheight * sizeFactor), Mesh.BPV_TF);
        BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-halfbase * sizeFactor,  0.0), Mesh.BPV_FT);

    }

}
