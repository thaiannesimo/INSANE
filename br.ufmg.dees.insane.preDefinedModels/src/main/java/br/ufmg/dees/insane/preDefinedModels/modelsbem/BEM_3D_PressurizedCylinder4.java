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

import br.ufmg.dees.insane.analysisModel.BemSolidElasticity;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin3D;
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
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh3D;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**  */
public class BEM_3D_PressurizedCylinder4  extends BEMModelInstance {

    private static double w = 1000.0;

    private static double dE = 1000.0;
    private static double dNu = 0.2;

    // ----------------------------------------------

    private static Double innerRadius = 1.0 * w;
    private static Double outerRadius = 2.0 * w;
    private static Double lengthz = 2.0 * w;

    private static Double q = 1000.0;

    // ----------------------------------------------

    private static int nunFactorlessElementsR = 1;
    private static int nunFactorlessElementsC = 2;
    private static int nunFactorlessElementsZ = 2;

    // ----------------------------------------------

    @Override
    public void setModelIdentification(BemModel model) {


        model.setLabel(model.getLabel() + "_"
                + "r" + innerRadius.intValue()
                + "r" + outerRadius.intValue()
                + "z" + lengthz.intValue());

        setFactorLessCode("" + nunFactorlessElementsR + nunFactorlessElementsC + nunFactorlessElementsZ);

    }

    @Override
    public void setUpModelParameters(BemModel model) {

        BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
        pd.setFundamentalSolution(new Kelvin3D());
        model.setGlobalAnalysisModel(new BemSolidElasticity());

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

        IPoint3d fc = new IPoint3d(0.0, 0.0, 0.5 * +lengthz);
        IPoint3d bc = new IPoint3d(0.0, 0.0, 0.5 * -lengthz);

        // ------------------------------------

        ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();
        ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();
        ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();

        GeometryCorner fp1 = new GeometryCorner("fp1", Mesh.BPV_FTT, new IPoint3d(innerRadius, 0.0, 0.5 * +lengthz));
        GeometryCorner bp1 = new GeometryCorner("bp1", Mesh.BPV_FTT, new IPoint3d(innerRadius, 0.0, 0.5 * -lengthz));
        GeometryCorner fp2 = new GeometryCorner("fp2", Mesh.BPV_FTT, new IPoint3d(outerRadius, 0.0, 0.5 * +lengthz));
        GeometryCorner bp2 = new GeometryCorner("bp2", Mesh.BPV_FTT, new IPoint3d(outerRadius, 0.0, 0.5 * -lengthz));

        GeometryCorner fp3 = new GeometryCorner("fp3", Mesh.BPV_TFT, new IPoint3d(0.0, outerRadius, 0.5 * +lengthz));
        GeometryCorner bp3 = new GeometryCorner("bp3", Mesh.BPV_TFT, new IPoint3d(0.0, outerRadius, 0.5 * -lengthz));
        GeometryCorner fp4 = new GeometryCorner("fp4", Mesh.BPV_TFT, new IPoint3d(0.0, innerRadius, 0.5 * +lengthz));
        GeometryCorner bp4 = new GeometryCorner("bp4", Mesh.BPV_TFT, new IPoint3d(0.0, innerRadius, 0.5 * -lengthz));

        cornersGeometry.add(fp1); cornersGeometry.add(bp1);
        cornersGeometry.add(fp2); cornersGeometry.add(bp2);
        cornersGeometry.add(fp3); cornersGeometry.add(bp3);
        cornersGeometry.add(fp4); cornersGeometry.add(bp4);

        GeometryEdge fedge12 = new GeometryLine("fedge12", Mesh.BPV_FTT, fp1, fp2, nunFactorlessElementsR, Shapes.QUADRATIC);
        GeometryEdge fedge23 = new GeometryCircle("fedge23", Mesh.BPV_FFT, fp2, fp3, outerRadius, fc, 0.0, Math.PI / 2.0, nunFactorlessElementsC, Shapes.QUADRATIC);
        GeometryEdge fedge34 = new GeometryLine("fedge34", Mesh.BPV_TFT, fp3, fp4, nunFactorlessElementsR, Shapes.QUADRATIC);
        GeometryEdge fedge41 = new GeometryCircle("fedge41", Mesh.BPV_FFT, fp4, fp1, innerRadius, fc, Math.PI / 2.0, 0.0, nunFactorlessElementsC, Shapes.QUADRATIC);

        GeometryEdge bedge12 = new GeometryLine("bedge12", Mesh.BPV_FTT, bp1, bp2, nunFactorlessElementsR, Shapes.QUADRATIC);
        GeometryEdge bedge23 = new GeometryCircle("bedge23", Mesh.BPV_FFT, bp2, bp3, outerRadius, bc, 0.0, Math.PI / 2.0, nunFactorlessElementsC, Shapes.QUADRATIC);
        GeometryEdge bedge34 = new GeometryLine("bedge34", Mesh.BPV_TFT, bp3, bp4, nunFactorlessElementsR, Shapes.QUADRATIC);
        GeometryEdge bedge41 = new GeometryCircle("bedge41", Mesh.BPV_FFT, bp4, bp1, innerRadius, bc, Math.PI / 2.0, 0.0, nunFactorlessElementsC, Shapes.QUADRATIC);

        GeometryEdge sedge1 = new GeometryLine("sedge1", Mesh.BPV_FTF, bp1, fp1, nunFactorlessElementsZ, Shapes.QUADRATIC);
        GeometryEdge sedge2 = new GeometryLine("sedge2", Mesh.BPV_FTF, bp2, fp2, nunFactorlessElementsZ, Shapes.QUADRATIC);
        GeometryEdge sedge3 = new GeometryLine("sedge3", Mesh.BPV_TFF, bp3, fp3, nunFactorlessElementsZ, Shapes.QUADRATIC);
        GeometryEdge sedge4 = new GeometryLine("sedge4", Mesh.BPV_TFF, bp4, fp4, nunFactorlessElementsZ, Shapes.QUADRATIC);

        edgesGeometry.add(fedge12); edgesGeometry.add(bedge12); edgesGeometry.add(sedge1);
        edgesGeometry.add(fedge23); edgesGeometry.add(bedge23); edgesGeometry.add(sedge2);
        edgesGeometry.add(fedge34); edgesGeometry.add(bedge34); edgesGeometry.add(sedge3);
        edgesGeometry.add(fedge41); edgesGeometry.add(bedge41); edgesGeometry.add(sedge4);

        GeometrySurface faceA = new GeometrySurface("faceA", Mesh.BPV_FTF, bedge12, sedge2, fedge12, sedge1, +1, +1, -1, -1);
        GeometrySurface faceB = new GeometrySurface("faceB", Mesh.BPV_FFF, bedge23, sedge3, fedge23, sedge2, +1, +1, -1, -1);
        GeometrySurface faceC = new GeometrySurface("faceC", Mesh.BPV_TFF, bedge34, sedge4, fedge34, sedge3, +1, +1, -1, -1);
        GeometrySurface faceD = new GeometrySurface("faceD", Mesh.BPV_FFF, bedge41, sedge1, fedge41, sedge4, +1, +1, -1, -1);

        GeometrySurface ffaceA = new GeometrySurface("ffaceA", Mesh.BPV_FFT, fedge41, fedge12, fedge23, fedge34, +1, +1, +1, +1);
        GeometrySurface bfaceA = new GeometrySurface("bfaceA", Mesh.BPV_FFT, bedge41, bedge34, bedge23, bedge12, -1, -1, -1, -1);

        surfaceGeometry.add(faceA);
        surfaceGeometry.add(faceB);
        surfaceGeometry.add(faceC);
        surfaceGeometry.add(faceD);
        surfaceGeometry.add(ffaceA);
        surfaceGeometry.add(bfaceA);

        BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry);

        // ------------------------------------

        bemMesh.add(boundaryI);

    }

    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

        BemModel model = bemMesh.get(0).getModel();
        ArrayList<GeometrySurface> surfaceGeometry = bemMesh.get(0).getSurfaceGeometry();

        // -----------------------------------------------------------------------------------

        double[] dLoad1 = new double[] {q, 0.0, 0.0};
        BEMLoadings.dLoad(dLoad1, Geometry.getGeometrySurface("faceB", surfaceGeometry), model);

        // -----------------------------------------------------------------------------------

    }

}
