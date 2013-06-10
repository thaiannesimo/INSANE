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
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCircle;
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
public class BEM_TensionTestSpecimen4  extends BEMModelInstance {

    private static double a = 1.0;

    // ----------------------------------------------

    private static double dE = 70000.0;
    private static double dNu = 0.2;

    // ----------------------------------------------

    private static Double b1 = 10.0 * a;
    private static Double b2 = 5.0 * a;
    private static Double h1 = 30.0 * a;
    private static Double r = 50.0 * a;

    // ----------------------------------------------

    private static int numberElementsBase = 1;
    private static int numberElementsHeight = 1;
    private static int numberElementsCircle = 2;

    // ----------------------------------------------

    @Override
    public void setModelIdentification(BemModel model) {

        model.setLabel(model.getLabel() + "_"
                + "b" + b1.intValue() + b2.intValue()
                + "h" + h1.intValue()
                + "r" + r.intValue());

        setFactorLessCode("" + numberElementsBase + numberElementsHeight + numberElementsCircle);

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

        double theta = Math.acos((r - (b1 - b2)) / r);

        double cyfy = r * Math.sin(theta);

        IPoint3d center = new IPoint3d(b2 + r, 0.0);

        ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

        GeometryCorner a = new GeometryCorner("a", Mesh.BPV_TT, new IPoint3d(0.0, 0.0));
        GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FT, new IPoint3d(b2, 0.0));
        GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(b1, cyfy));
        GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(b1, h1));
        GeometryCorner e = new GeometryCorner("e", Mesh.BPV_TF, new IPoint3d(0.0, h1));
        GeometryCorner f = new GeometryCorner("f", Mesh.BPV_TF, new IPoint3d(0.0, cyfy));

        cornersGeometryI.add(a);
        cornersGeometryI.add(b);
        cornersGeometryI.add(c);
        cornersGeometryI.add(d);
        cornersGeometryI.add(e);
        cornersGeometryI.add(f);

        ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

        GeometryEdge edgeAB = new GeometryLine("edgeAB", Mesh.BPV_FT, a, b, numberElementsBase, Shapes.LINEAR);
        GeometryEdge edgeBC = new GeometryCircle("edgeBC", Mesh.BPV_FF, b, c, r, center, Math.PI, Math.PI - theta, numberElementsCircle, Shapes.LINEAR);
        GeometryEdge edgeCD = new GeometryLine("edgeCD", Mesh.BPV_FF, c, d, numberElementsHeight, Shapes.LINEAR);
        GeometryEdge edgeDE = new GeometryLine("edgeDE", Mesh.BPV_FF, d, e, numberElementsBase, Shapes.LINEAR);
        GeometryEdge edgeEF = new GeometryLine("edgeEF", Mesh.BPV_TF, e, f, numberElementsHeight, Shapes.LINEAR);
        GeometryEdge edgeFA = new GeometryLine("edgeFG", Mesh.BPV_TF, f, a, numberElementsCircle, Shapes.LINEAR);

        edgesGeometryI.add(edgeAB);
        edgesGeometryI.add(edgeBC);
        edgesGeometryI.add(edgeCD);
        edgesGeometryI.add(edgeDE);
        edgesGeometryI.add(edgeEF);
        edgesGeometryI.add(edgeFA);

        BemMesh2D boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

        bemMesh.add(boundaryI);

    }

    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

        BemModel model = bemMesh.get(0).getModel();

        // ------------------------------------

        double[] dLoad1 = new double[] {0.0, 20.0};
        BEMLoadings.dLoad(dLoad1, Geometry.getGeometryEdge("edgeDE", bemMesh.get(0).getEdgesGeometry()), model);

        // ------------------------------------

    }

}
