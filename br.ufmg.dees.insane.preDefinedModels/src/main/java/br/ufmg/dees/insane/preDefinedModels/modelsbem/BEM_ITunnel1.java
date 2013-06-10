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

import br.ufmg.dees.insane.analysisModel.BemPlaneStrain;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStrain;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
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
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**  */
public class BEM_ITunnel1  extends BEMModelInstance {

    private static double dE = 73000.0;
    private static double dNu = 0.33;

    // ----------------------------------------------

    private static Double inferiorRadius = 100.0;
    private static Double superiorRadius = 300.0;

    private static Double height = 500.0;

    // ----------------------------------------------

    private static int numberElementsInferiorRadius = 2;
    private static int numberElementsSuperiorRadius = 10;

    private static int numberElementsSubLenght = 3;
    private static int numberElementsSubHeight = 1;

    // ----------------------------------------------

    @Override
    public void setModelIdentification(BemModel model) {

        model.setLabel(model.getLabel() + "_"
                + "r" + inferiorRadius.intValue()
                + "r" + superiorRadius.intValue()
                + "h" + height.intValue());

        setFactorLessCode("" + numberElementsInferiorRadius + numberElementsSuperiorRadius
                + numberElementsSubLenght + numberElementsSubHeight);

    }

    @Override
    public void setUpModelParameters(BemModel model) {

        BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
        pd.setFundamentalSolution(new Kelvin2DPlaneStrain());
        model.setGlobalAnalysisModel(new BemPlaneStrain());

        model.setInfiniteDomain(true);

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

        double c1y = height - inferiorRadius - superiorRadius;
        double c2x = -(superiorRadius - inferiorRadius);
        double c3x = +(superiorRadius - inferiorRadius);

        IPoint3d c1 = new IPoint3d(0.0, c1y);
        IPoint3d c2 = new IPoint3d(c2x, 0.0);
        IPoint3d c3 = new IPoint3d(c3x, 0.0);

        GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FF, new IPoint3d(c3x, -inferiorRadius));
        GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FF, new IPoint3d(c2x, -inferiorRadius));
        GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(-superiorRadius, 0.0));
        GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(-superiorRadius, c1y));
        GeometryCorner e = new GeometryCorner("e", Mesh.BPV_FF, new IPoint3d(superiorRadius, c1y));
        GeometryCorner f = new GeometryCorner("f", Mesh.BPV_FF, new IPoint3d(superiorRadius, 0.0));

        cornersGeometryI.add(a);
        cornersGeometryI.add(b);
        cornersGeometryI.add(c);
        cornersGeometryI.add(d);
        cornersGeometryI.add(e);
        cornersGeometryI.add(f);

        ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

        edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_FF, a, b, numberElementsSubLenght, Shapes.LINEAR));

        edgesGeometryI.add(new GeometryCircle("B", Mesh.BPV_FF, b, c, inferiorRadius, c2, -Math.PI / 2.0, -Math.PI, numberElementsInferiorRadius, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_FF, c, d, numberElementsSubHeight, Shapes.LINEAR));

        edgesGeometryI.add(new GeometryCircle("D", Mesh.BPV_FF, d, e, superiorRadius, c1, Math.PI, 0.0, numberElementsSuperiorRadius, Shapes.QUADRATIC));

        edgesGeometryI.add(new GeometryLine("E", Mesh.BPV_FF, e, f, numberElementsSubHeight, Shapes.LINEAR));
        edgesGeometryI.add(new GeometryCircle("F", Mesh.BPV_FF, f, a, inferiorRadius, c3, 0.0, -Math.PI / 2.0, numberElementsInferiorRadius, Shapes.QUADRATIC));

        BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

        // ------------------------------------

        bemMesh.add(boundaryI);

    }

    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

        BemModel model = bemMesh.get(0).getModel();
        ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();

        // ------------------------------------

        IMatrix dStress1 = new IMatrix(2, 2);

        dStress1.setElement(0, 0, 90.0);
        dStress1.setElement(1, 1, 220.0);

        BEMLoadings.dTractionStress(dStress1, edgesGeometryI, model);

        // ------------------------------------

    }

    @Override
    public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {

        ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
        ArrayList<GeometrySurface> surfacesGeometryI = bemMesh.get(0).getSurfaceGeometry();

        // ------------------------------------

        double domainDiscretizationLength = 0.5 * height;
        double lambdaFactor = 1.2;

        AreaMeshingLayer initialLayer = new AreaMeshingLayer();
        initialLayer.addNodesFromElements(edgesGeometryI);
        initialLayer.setOpenSides(false);

        GeometrySurface faceA = new GeometrySurface("sI", initialLayer, domainDiscretizationLength, lambdaFactor, edgesGeometryI.get(0).getElementType());

        surfacesGeometryI.add(faceA);

        // ------------------------------------

    }

}
