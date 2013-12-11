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
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.preDefinedModels.geometry.Geometry;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCorner;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryLine;
import br.ufmg.dees.insane.preDefinedModels.loadings.BEMLoadings;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**  */
public class BEM_ModelIX  extends BEMModelInstance {

    private static double dE = 73000.0;
    private static double dNu = 0.33;

    // ----------------------------------------------

    private static Double inc1 = 5.0;
    
    private static Double hor1 = 20.0;
    private static Double hor2 = 20.0;

    private static Double ver1 = 40.0;
    private static Double ver3 = 150.0;

    // ----------------------------------------------

    private static int numberElementsRound1 = 1;
    private static int numberElementsRound2 = 2;

    private static int numberElementsHor = 2;

    private static int numberElementsVer1 = 2;
    private static int numberElementsVer2 = 3;
    private static int numberElementsVer3 = 4;

    // ----------------------------------------------

    @Override
    public void setModelIdentification(BemModel model) {

        model.setLabel(model.getLabel() + "_"
                + "i" + inc1.intValue()
                + "h" + hor1.intValue()
                + "h" + hor2.intValue()
                + "v" + ver1.intValue()
                + "v" + ver3.intValue());

        setFactorLessCode("" + numberElementsRound1 + numberElementsRound2
                + numberElementsHor + numberElementsVer1
                + numberElementsVer2 + numberElementsVer3);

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

        GeometryCorner a = new GeometryCorner("a", Mesh.BPV_TT, new IPoint3d(0.0, -ver1 / 2.0));
        GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FF, new IPoint3d(hor1, -ver1 / 2.0));
        GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(hor1 + inc1, -ver1 / 2.0 - inc1));
        GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(hor1 + inc1, -ver3 / 2.0 + hor2 / 2.0));
        GeometryCorner e = new GeometryCorner("e", Mesh.BPV_FF, new IPoint3d(hor1 + inc1 + hor2,  -ver3 / 2.0 + hor2 / 2.0));

        GeometryCorner f = new GeometryCorner("f", Mesh.BPV_FF, new IPoint3d(hor1 + inc1 + hor2,  +ver3 / 2.0 - hor2 / 2.0));
        GeometryCorner g = new GeometryCorner("g", Mesh.BPV_FF, new IPoint3d(hor1 + inc1, ver3 / 2.0 - hor2 / 2.0));
        GeometryCorner h = new GeometryCorner("h", Mesh.BPV_FF, new IPoint3d(hor1 + inc1, ver1 / 2.0 + inc1));
        GeometryCorner i = new GeometryCorner("i", Mesh.BPV_FF, new IPoint3d(hor1, ver1 / 2.0));
        GeometryCorner j = new GeometryCorner("j", Mesh.BPV_TT, new IPoint3d(0.0, ver1 / 2.0));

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

        ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

        edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_TT, j, a, numberElementsVer1, Shapes.QUADRATIC));

        edgesGeometryI.add(new GeometryLine("B", Mesh.BPV_FF, a, b, numberElementsHor, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_FF, b, c, numberElementsRound1, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryLine("D", Mesh.BPV_FF, c, d, numberElementsVer2, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryLine("E", Mesh.BPV_FF, d, e, numberElementsRound1, Shapes.QUADRATIC));

        edgesGeometryI.add(new GeometryLine("F", Mesh.BPV_FF, e, f, numberElementsVer3, Shapes.QUADRATIC));

        edgesGeometryI.add(new GeometryLine("G", Mesh.BPV_FF, f, g, numberElementsRound1, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryLine("H", Mesh.BPV_FF, g, h, numberElementsVer2, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryLine("I", Mesh.BPV_FF, h, i, numberElementsRound1, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryLine("J", Mesh.BPV_FF, i, j, numberElementsHor, Shapes.QUADRATIC));

        BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

        // ------------------------------------

        bemMesh.add(boundaryI);

    }

    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

        BemModel model = bemMesh.get(0).getModel();
        ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

        // ------------------------------------

        double[] dLoad1 = new double[] { +1E1, 0.0};
        BEMLoadings.dLoad(dLoad1, Geometry.getGeometryEdge("F", edgesGeometryI), model);

    }


}
