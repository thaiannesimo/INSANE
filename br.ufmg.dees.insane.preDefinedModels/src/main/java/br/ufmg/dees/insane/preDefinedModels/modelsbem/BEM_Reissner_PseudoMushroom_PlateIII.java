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
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometrySurface;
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
public class BEM_Reissner_PseudoMushroom_PlateIII  extends BEMModelInstance {

    private static double a = 1000.0;

    // ----------------------------------------------

    private static double dE = 70000.0;
    private static double dNu = 0.2;

    // ----------------------------------------------

    private static Double halfbase = 10.0 * a;
    private static Double halfheight = 18.0 * a;

    private static Double halfBaseSupport = 0.05 * halfbase;
    private static Double halfHeightSupport = 0.8 * halfheight;

    private static double thickness = 0.1 * a;

    // ----------------------------------------------

    private static int numberElementsA = 1;
    private static int numberElementsB = 2;
    private static int numberElementsC = 4;
    private static int numberElementsD = 10;

    // ----------------------------------------------

    @Override
    public void setModelIdentification(BemModel model) {

        model.setLabel(model.getLabel() + "_"
                + "b" + halfbase.intValue()
                + "h" + halfheight.intValue());

        setFactorLessCode("" + numberElementsA + numberElementsB + numberElementsC + numberElementsD);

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
        GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FFF, new IPoint3d(-halfBaseSupport, -halfheight));
        GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FFF, new IPoint3d(+halfBaseSupport, -halfheight));
        GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FFF, new IPoint3d(+halfbase, -halfheight));
        GeometryCorner e = new GeometryCorner("e", Mesh.BPV_FFF, new IPoint3d(+halfbase, -halfHeightSupport));
        GeometryCorner f = new GeometryCorner("f", Mesh.BPV_FFF, new IPoint3d(+halfbase, +halfHeightSupport));
        GeometryCorner g = new GeometryCorner("g", Mesh.BPV_FFF, new IPoint3d(+halfbase, +halfheight));
        GeometryCorner h = new GeometryCorner("h", Mesh.BPV_FFF, new IPoint3d(+halfBaseSupport, +halfheight));
        GeometryCorner i = new GeometryCorner("i", Mesh.BPV_FFF, new IPoint3d(-halfBaseSupport, +halfheight));
        GeometryCorner j = new GeometryCorner("j", Mesh.BPV_FFF, new IPoint3d(-halfbase, +halfheight));
        GeometryCorner k = new GeometryCorner("k", Mesh.BPV_FFF, new IPoint3d(-halfbase, +halfHeightSupport));
        GeometryCorner l = new GeometryCorner("l", Mesh.BPV_FFF, new IPoint3d(-halfbase, -halfHeightSupport));

        GeometryCorner ia = new GeometryCorner("ia", Mesh.BPV_TTT, new IPoint3d(-halfBaseSupport, -halfHeightSupport));
        GeometryCorner ib = new GeometryCorner("ib", Mesh.BPV_TTT, new IPoint3d(+halfBaseSupport, -halfHeightSupport));
        GeometryCorner ic = new GeometryCorner("ic", Mesh.BPV_TTT, new IPoint3d(+halfBaseSupport, +halfHeightSupport));
        GeometryCorner id = new GeometryCorner("id", Mesh.BPV_TTT, new IPoint3d(-halfBaseSupport, +halfHeightSupport));

        cornersGeometryI.add(a);
        cornersGeometryI.add(b);
        cornersGeometryI.add(c);
        cornersGeometryI.add(d);
        cornersGeometryI.add(e);
        cornersGeometryI.add(f);
        cornersGeometryI.add(g);
        cornersGeometryI.add(h);
        cornersGeometryI.add(i);
        cornersGeometryI.add(j);
        cornersGeometryI.add(k);
        cornersGeometryI.add(l);

        cornersGeometryI.add(ia);
        cornersGeometryI.add(ib);
        cornersGeometryI.add(ic);
        cornersGeometryI.add(id);

        ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

        GeometryLine edgeAB = new GeometryLine("AB", Mesh.BPV_FFF, a, b, numberElementsC , Shapes.QUADRATIC);
        GeometryLine edgeBC = new GeometryLine("BC", Mesh.BPV_FFF, b, c, numberElementsA, Shapes.QUADRATIC);
        GeometryLine edgeCD = new GeometryLine("CD", Mesh.BPV_FFF, c, d, numberElementsC, Shapes.QUADRATIC);
        GeometryLine edgeDE = new GeometryLine("DE", Mesh.BPV_FFF, d, e, numberElementsB, Shapes.QUADRATIC);
        GeometryLine edgeEF = new GeometryLine("EF", Mesh.BPV_FFF, e, f, numberElementsD, Shapes.QUADRATIC);
        GeometryLine edgeFG = new GeometryLine("FG", Mesh.BPV_FFF, f, g, numberElementsB, Shapes.QUADRATIC);
        GeometryLine edgeGH = new GeometryLine("GH", Mesh.BPV_FFF, g, h, numberElementsC, Shapes.QUADRATIC);
        GeometryLine edgeHI = new GeometryLine("HI", Mesh.BPV_FFF, h, i, numberElementsA, Shapes.QUADRATIC);
        GeometryLine edgeIJ = new GeometryLine("IJ", Mesh.BPV_FFF, i, j, numberElementsC, Shapes.QUADRATIC);
        GeometryLine edgeJK = new GeometryLine("JK", Mesh.BPV_FFF, j, k, numberElementsB, Shapes.QUADRATIC);
        GeometryLine edgeKL = new GeometryLine("KL", Mesh.BPV_FFF, k, l, numberElementsD, Shapes.QUADRATIC);
        GeometryLine edgeLA = new GeometryLine("LA", Mesh.BPV_FFF, l, a, numberElementsB, Shapes.QUADRATIC);

        GeometryLine edgeiAiD = new GeometryLine("iAiD", Mesh.BPV_TTT, ia, id, numberElementsD, Shapes.QUADRATIC);
        GeometryLine edgeiDiC = new GeometryLine("iDiC", Mesh.BPV_TTT, id, ic, numberElementsA, Shapes.QUADRATIC);
        GeometryLine edgeiCiB = new GeometryLine("iCiB", Mesh.BPV_TTT, ic, ib, numberElementsD, Shapes.QUADRATIC);
        GeometryLine edgeiBiA = new GeometryLine("iBiA", Mesh.BPV_TTT, ib, ia, numberElementsA, Shapes.QUADRATIC);

        GeometryLine internalEdgeBiA = new GeometryLine("edgeBiA", b, ia, numberElementsB, Shapes.QUADRATIC);
        GeometryLine internalEdgeCiB = new GeometryLine("edgeCiB", c, ib, numberElementsB, Shapes.QUADRATIC);
        GeometryLine internalEdgeEiB = new GeometryLine("edgeEiB", e, ib, numberElementsC, Shapes.QUADRATIC);
        GeometryLine internalEdgeFiC = new GeometryLine("edgeFiC", f, ic, numberElementsC, Shapes.QUADRATIC);
        GeometryLine internalEdgeHiC = new GeometryLine("edgeHiC", h, ic, numberElementsB, Shapes.QUADRATIC);
        GeometryLine internalEdgeIiD = new GeometryLine("edgeIiD", i, id, numberElementsB, Shapes.QUADRATIC);
        GeometryLine internalEdgeKiD = new GeometryLine("edgeKiD", k, id, numberElementsC, Shapes.QUADRATIC);
        GeometryLine internalEdgeLiA = new GeometryLine("edgeLiA", l, ia, numberElementsC, Shapes.QUADRATIC);


        edgesGeometryI.add(edgeAB);
        edgesGeometryI.add(edgeBC);
        edgesGeometryI.add(edgeCD);
        edgesGeometryI.add(edgeDE);
        edgesGeometryI.add(edgeEF);
        edgesGeometryI.add(edgeFG);
        edgesGeometryI.add(edgeGH);
        edgesGeometryI.add(edgeHI);
        edgesGeometryI.add(edgeIJ);
        edgesGeometryI.add(edgeJK);
        edgesGeometryI.add(edgeKL);
        edgesGeometryI.add(edgeLA);

        edgesGeometryI.add(edgeiAiD);
        edgesGeometryI.add(edgeiDiC);
        edgesGeometryI.add(edgeiCiB);
        edgesGeometryI.add(edgeiBiA);

        edgesGeometryI.add(internalEdgeBiA);
        edgesGeometryI.add(internalEdgeCiB);
        edgesGeometryI.add(internalEdgeEiB);
        edgesGeometryI.add(internalEdgeFiC);
        edgesGeometryI.add(internalEdgeHiC);
        edgesGeometryI.add(internalEdgeIiD);
        edgesGeometryI.add(internalEdgeKiD);
        edgesGeometryI.add(internalEdgeLiA);

        ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

        GeometrySurface internalFaceABiAL = new GeometrySurface("ABiAL", edgeLA, edgeAB, internalEdgeBiA, internalEdgeLiA, +1, +1, +1, -1);
        GeometrySurface internalFaceCDEiB = new GeometrySurface("CDEiB", edgeCD, edgeDE, internalEdgeEiB, internalEdgeCiB, +1, +1, +1, -1);
        GeometrySurface internalFaceFGHiC = new GeometrySurface("FGHiC", edgeFG, edgeGH, internalEdgeHiC, internalEdgeFiC, +1, +1, +1, -1);
        GeometrySurface internalFaceIJKiD = new GeometrySurface("IJKiD", edgeIJ, edgeJK, internalEdgeKiD, internalEdgeIiD, +1, +1, +1, -1);
        GeometrySurface internalFaceBCiBiA = new GeometrySurface("BCiBiA", edgeBC, internalEdgeCiB, edgeiBiA, internalEdgeBiA, +1, +1, +1, -1);
        GeometrySurface internalFaceHIiDiC = new GeometrySurface("HIiDiC", edgeHI, internalEdgeIiD, edgeiDiC, internalEdgeHiC, +1, +1, +1, -1);
        GeometrySurface internalFaceEFiCiB = new GeometrySurface("EFiCiB", edgeEF, internalEdgeFiC, edgeiCiB, internalEdgeEiB, +1, +1, +1, -1);
        GeometrySurface internalFaceKLiAiD = new GeometrySurface("KLiAiD", edgeKL, internalEdgeLiA, edgeiAiD, internalEdgeKiD, +1, +1, +1, -1);

        surfacesGeometryI.add(internalFaceABiAL);
        surfacesGeometryI.add(internalFaceCDEiB);
        surfacesGeometryI.add(internalFaceFGHiC);
        surfacesGeometryI.add(internalFaceIJKiD);
        surfacesGeometryI.add(internalFaceBCiBiA);
        surfacesGeometryI.add(internalFaceHIiDiC);
        surfacesGeometryI.add(internalFaceEFiCiB);
        surfacesGeometryI.add(internalFaceKLiAiD);

        BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);

        bemMesh.add(boundaryI);

        // ------------------------------------

    }

    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

        BemModel model = bemMesh.get(0).getModel();

        // ------------------------------------

        double [] pLoad = new double[] { 0.0, 0.0, -1E-2 };
        BEMLoadings.intConstLoad(pLoad, model, BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD);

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
