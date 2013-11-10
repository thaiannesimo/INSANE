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

import br.ufmg.dees.insane.analysisModel.BemPlateReissnerMindlin;
import br.ufmg.dees.insane.fundamentalSolution.ReissnerMindlinPlate;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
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
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**  */
public class BEM_Reissner_PseudoMushroom_PlateII  extends BEMModelInstance {

    private static double a = 1000.0;

    // ----------------------------------------------

    private static double dE = 70000.0;
    private static double dNu = 0.2;

    // ----------------------------------------------

    private static Double halfbase = 10.0 * a;
    private static Double halfheight = 18.0 * a;
    private static Double radius = 0.05 * a;
    private static double thickness = 0.1 * a;

    // ----------------------------------------------

    private static int numberElementsFourthCircle = 1;
    private static int numberElementsBase = 2;
    private static int numberElementsHeight = 3;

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
        pd.setFundamentalSolution(new ReissnerMindlinPlate());
        model.setGlobalAnalysisModel(new BemPlateReissnerMindlin());

        model.setLabel(this.getClass().getSimpleName());

    }

    @Override
    public boolean setUpMaterialParameters(BemModel model) {

        if (Solver.MATERIAL.equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
            model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
            model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
            model.getMaterialsList().get(0).setMaterialValues("THICKNESS", thickness);
            return true;
        }

        return false;

    }

    @Override
    public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

        // ------------------------------------

        ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

        GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FFF, new IPoint3d(-halfbase, -halfheight));
        GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FFF, new IPoint3d(+halfbase, -halfheight));
        GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FFF, new IPoint3d(+halfbase, +halfheight));
        GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FFF, new IPoint3d(-halfbase, +halfheight));

        cornersGeometryI.add(a);
        cornersGeometryI.add(b);
        cornersGeometryI.add(c);
        cornersGeometryI.add(d);

        ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

        edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_FFF, a, b, numberElementsBase , Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryLine("B", Mesh.BPV_FFF, b, c, numberElementsHeight, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_FFF, c, d, numberElementsBase, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryLine("D", Mesh.BPV_FFF, d, a, numberElementsHeight, Shapes.QUADRATIC));

        BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

        bemMesh.add(boundaryI);

        // ------------------------------------

        ArrayList<GeometryCorner> cornersGeometryII = new ArrayList<GeometryCorner>();

        GeometryCorner ia = new GeometryCorner("ia", Mesh.BPV_TTT, new IPoint3d(0.05 * -halfbase, 0.8 * +halfheight));
        GeometryCorner ib = new GeometryCorner("ib", Mesh.BPV_TTT, new IPoint3d(0.05 * +halfbase, 0.8 * +halfheight));
        GeometryCorner ic = new GeometryCorner("ic", Mesh.BPV_TTT, new IPoint3d(0.05 * +halfbase, 0.8 * -halfheight));
        GeometryCorner id = new GeometryCorner("id", Mesh.BPV_TTT, new IPoint3d(0.05 * -halfbase, 0.8 * -halfheight));

        cornersGeometryII.add(ia);
        cornersGeometryII.add(ib);
        cornersGeometryII.add(ic);
        cornersGeometryII.add(id);

        ArrayList<GeometryEdge> edgesGeometryII = new ArrayList<GeometryEdge>();

        edgesGeometryII.add(new GeometryLine("iA", Mesh.BPV_TTT, ia, ib, 1, Shapes.QUADRATIC));
        edgesGeometryII.add(new GeometryLine("iB", Mesh.BPV_TTT, ib, ic, 7, Shapes.QUADRATIC));
        edgesGeometryII.add(new GeometryLine("iC", Mesh.BPV_TTT, ic, id, 1, Shapes.QUADRATIC));
        edgesGeometryII.add(new GeometryLine("iD", Mesh.BPV_TTT, id, ia, 7, Shapes.QUADRATIC));

        BemMesh boundaryII = new BemMesh2D(model, 2, cornersGeometryII, edgesGeometryII);

        bemMesh.add(boundaryII);

        // ------------------------------------

    }

    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

        BemModel model = bemMesh.get(0).getModel();

        // ------------------------------------

        double [] pLoad = new double[] { 0.0, 0.0, -1E2 };
        double [][] pLoads = new double [][] {pLoad, pLoad, pLoad};

        IPoint3d[] pCoords1 = new IPoint3d[] {
                new IPoint3d(+0.7 * halfbase, +0.8 * halfheight),
                new IPoint3d(+0.7 * halfbase, -0.8 * halfheight),
                new IPoint3d(+0.7 * halfbase, 0.0)};

        IPoint3d[] pCoords2 = new IPoint3d[] {
                new IPoint3d(-0.7 * halfbase, +0.8 * halfheight),
                new IPoint3d(-0.7 * halfbase, -0.8 * halfheight),
                new IPoint3d(-0.7 * halfbase, 0.0)};

        BEMLoadings.intLoad(pLoads, pCoords1, model, BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD, false);
        BEMLoadings.intLoad(pLoads, pCoords2, model, BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD, false);

        // ------------------------------------

    }

    @Override
    public void setUpInternalControlNodesForTests(BemModel model) {

        ArrayList<GeometryEdge> internalNodesGeometricElements = new ArrayList<GeometryEdge>();

        IPoint3d al = new IPoint3d(0.4 * halfbase,  -halfheight * 0.9);
        IPoint3d bm = new IPoint3d(0.4 * halfbase, 0.0);
        IPoint3d ar = new IPoint3d(0.4 * halfbase,  halfheight * 0.9);

        internalNodesGeometricElements.add(new GeometryLine("HL", al, bm));
        internalNodesGeometricElements.add(new GeometryLine("HR", ar, bm));

        IPoint3d al2 = new IPoint3d(0.4 * -halfbase,  -halfheight * 0.9);
        IPoint3d bm2 = new IPoint3d(0.4 * -halfbase, 0.0);
        IPoint3d ar2 = new IPoint3d(0.4 * -halfbase,  halfheight * 0.9);

        internalNodesGeometricElements.add(new GeometryLine("HL", al2, bm2));
        internalNodesGeometricElements.add(new GeometryLine("HR", ar2, bm2));

        StrayNodes.meshGeometricElementsForInternalControlPointsEvenly(20, model, internalNodesGeometricElements);

    }

    @Override
    public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> bemMesh) {

        ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
        LineMeshing.setEdgeElementsLambdas(edgesGeometryI, Solver.BOUNDARY_LAMBDA);

    }

}
