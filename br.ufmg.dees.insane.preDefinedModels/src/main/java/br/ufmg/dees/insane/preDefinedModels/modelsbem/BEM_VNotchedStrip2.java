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
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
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
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**  */
public class BEM_VNotchedStrip2  extends BEMModelInstance {

    private static double dE = 210000.0;
    private static double dNu = 0.3;

    // ----------------------------------------------

    private static Double halfbase = 40.0;
    private static Double height = 8.0;
    private static Double da = 5.0;
    private static Double theta = 0.2 * Math.PI;

    // ----------------------------------------------

    private static int numberElementsSemiHeight = 1;
    private static int numberElementsHalfBase = 2;
    private static int numberElementsHeight = 1;
    private static int numberElementsNotch = 1;

    // ----------------------------------------------

    @Override
    public void setModelIdentification(BemModel model) {

        model.setLabel(model.getLabel() + "_"
                + "b" + halfbase.intValue()
                + "h" + height.intValue()
                + "a" + da.intValue());

        setFactorLessCode("" + numberElementsSemiHeight + numberElementsHalfBase + numberElementsHeight + numberElementsNotch);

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

        return false;

    }

    @Override
    public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

        // ------------------------------------

        ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

        GeometryCorner a = new GeometryCorner("a", Mesh.BPV_TF, new IPoint3d(0.0, da));
        GeometryCorner b = new GeometryCorner("b", Mesh.BPV_TF, new IPoint3d(0.0, 0.0));
        GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(halfbase, 0.0));
        GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(halfbase,  height));
        GeometryCorner e = new GeometryCorner("e", Mesh.BPV_FF, new IPoint3d((height - da) * Math.tan(theta),  height));

        cornersGeometryI.add(a);
        cornersGeometryI.add(b);
        cornersGeometryI.add(c);
        cornersGeometryI.add(d);
        cornersGeometryI.add(e);


        ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

        edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_TF, a, b, numberElementsSemiHeight, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("B", Mesh.BPV_FF, b, c, numberElementsHalfBase, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_FF, c, d, numberElementsHeight, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("D", Mesh.BPV_FF, d, e, numberElementsHalfBase, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryLine("E", Mesh.BPV_FF, e, a, numberElementsNotch, Shapes.LINEAR));

        BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

        // ------------------------------------

        bemMesh.add(boundaryI);

    }

    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

        BemModel model = bemMesh.get(0).getModel();
        ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

        // ------------------------------------

        double[] dLoad1 = new double[] {140.0, 0.0};
        BEMLoadings.dLoad(dLoad1, Geometry.getGeometryEdge("C", edgesGeometryI), model);

        // ------------------------------------

    }

    @Override
    public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {

        ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
        ArrayList<GeometrySurface> surfacesGeometryI = bemMesh.get(0).getSurfaceGeometry();

        // ------------------------------------

        double domainDiscretizationLength = 1.0 * da;
        double lambdaFactor = 0.8;
        double[] fixedNormalDirection = new double[] {1.0, 0.0};

        GeometryEdge rE = GeometryEdge.getGeometryEdge("E", edgesGeometryI);
        GeometryEdge rA = GeometryEdge.getGeometryEdge("A", edgesGeometryI);

        AreaMeshingLayer initialLayer = new AreaMeshingLayer();
        initialLayer.addNodesFromElements(AreaMeshingLayer.CUT_ONE_EIGHTH, rE.getElementsList(), AreaMeshingLayer.NONE);
        initialLayer.addNodesFromElements(AreaMeshingLayer.NONE, rA.getElementsList(), AreaMeshingLayer.CUT_ONE_EIGHTH);

        GeometrySurface faceA = new GeometrySurface("sI", initialLayer, domainDiscretizationLength, lambdaFactor, fixedNormalDirection, rE.getElementType());

        surfacesGeometryI.add(faceA);

        // ------------------------------------

    }

    @Override
    public void setParticularBoundaryConditions(ArrayList<BemMesh> boundaryMesh) {

        BemModel model = boundaryMesh.get(0).getModel();
        ArrayList<GeometryEdge> boundaryGeometry = boundaryMesh.get(0).getEdgesGeometry();

        GeometryEdge g = GeometryEdge.getGeometryEdge("A", boundaryGeometry);

        BemNode n = (BemNode) g.getNodesList().get(g.getNodesList().size() - 1);
        n.setNodeValues(Node.RESTRAINTS, Mesh.BPV_TT);

        ArrayList<BemElement> elements = model.getNodeBoundaryElements(n);
        for (int j = 0; j < elements.size(); j++) {
            if (g.getElementsList().contains(elements.get(j))) {
                HashMap<String, Object> hash = new HashMap<String, Object>();
                hash.put(ElementNode.TRACTION_PRESCRIBED, Mesh.BPV_FF);
                elements.get(j).getIncidence().get(elements.get(j).whichNode(n)).setElementNodeValues(hash);
            }
        }

    }

}
