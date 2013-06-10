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
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCircle;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCorner;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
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
public class BEM_ICircularTunnelRegionSwelling  extends BEMModelInstance {

    private static double dE = 1000.0;
    private static double dNu = 0.0;

    // ----------------------------------------------

    private static Double radiusI = 1.0;
    private static Double radiusII = 1.0;

    private static Double lql = 2.0 * radiusI;
    private static Double hql = 0.5 * radiusI;

    // ----------------------------------------------

    private static int numberElementsRadius = 1;

    // ----------------------------------------------

    @Override
    public void setModelIdentification(BemModel model) {

        model.setLabel(model.getLabel() + "_"
                + "r" + radiusI.intValue()
                + "r" + radiusII.intValue());

        setFactorLessCode("" + numberElementsRadius);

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

        double cIx = 0.0;
        double cIy = -0.5 * hql - 2.0 * radiusI;

        IPoint3d centerI = new IPoint3d(cIx, cIy);

        GeometryCorner cnI = new GeometryCorner("cnI", Mesh.BPV_FF, new IPoint3d(cIx, cIy + radiusI));
        GeometryCorner ceI = new GeometryCorner("ceI", Mesh.BPV_FF, new IPoint3d(cIx + radiusI, cIy));
        GeometryCorner csI = new GeometryCorner("csI", Mesh.BPV_FF, new IPoint3d(cIx, cIy - radiusI));
        GeometryCorner cwI = new GeometryCorner("cwI", Mesh.BPV_FF, new IPoint3d(cIx - radiusI, cIy));

        cornersGeometryI.add(cnI);
        cornersGeometryI.add(ceI);
        cornersGeometryI.add(csI);
        cornersGeometryI.add(cwI);

        ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

        edgesGeometryI.add(new GeometryCircle("NE", Mesh.BPV_FF, cnI, ceI, radiusI, centerI, +Math.PI / 2.0, 0.0, numberElementsRadius, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryCircle("SE", Mesh.BPV_FF, ceI, csI, radiusI, centerI, 0.0, -Math.PI / 2.0, numberElementsRadius, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryCircle("SW", Mesh.BPV_FF, csI, cwI, radiusI, centerI, -Math.PI / 2.0, -Math.PI, numberElementsRadius, Shapes.QUADRATIC));
        edgesGeometryI.add(new GeometryCircle("NW", Mesh.BPV_FF, cwI, cnI, radiusI, centerI,  Math.PI, Math.PI / 2.0, numberElementsRadius, Shapes.QUADRATIC));

        BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI);

        // ------------------------------------

        ArrayList<GeometryCorner> cornersGeometryII = new ArrayList<GeometryCorner>();

        double cIIx = 0.0;
        double cIIy = +0.5 * hql + 2.0 * radiusII;

        IPoint3d centerII = new IPoint3d(cIIx, cIIy);

        GeometryCorner cnII = new GeometryCorner("cnII", Mesh.BPV_FF, new IPoint3d(cIIx, cIIy + radiusII));
        GeometryCorner ceII = new GeometryCorner("ceII", Mesh.BPV_FF, new IPoint3d(cIIx + radiusII, cIIy));
        GeometryCorner csII = new GeometryCorner("csII", Mesh.BPV_FF, new IPoint3d(cIIx, cIIy - radiusII));
        GeometryCorner cwII = new GeometryCorner("cwII", Mesh.BPV_FF, new IPoint3d(cIIx - radiusII, cIIy));

        cornersGeometryII.add(cnII);
        cornersGeometryII.add(ceII);
        cornersGeometryII.add(csII);
        cornersGeometryII.add(cwII);

        ArrayList<GeometryEdge> edgesGeometryII = new ArrayList<GeometryEdge>();

        edgesGeometryII.add(new GeometryCircle("NE", Mesh.BPV_FF, cnII, ceII, radiusII, centerII, +Math.PI / 2.0, 0.0, numberElementsRadius, Shapes.QUADRATIC));
        edgesGeometryII.add(new GeometryCircle("SE", Mesh.BPV_FF, ceII, csII, radiusII, centerII, 0.0, -Math.PI / 2.0, numberElementsRadius, Shapes.QUADRATIC));
        edgesGeometryII.add(new GeometryCircle("SW", Mesh.BPV_FF, csII, cwII, radiusII, centerII, -Math.PI / 2.0, -Math.PI, numberElementsRadius, Shapes.QUADRATIC));
        edgesGeometryII.add(new GeometryCircle("NW", Mesh.BPV_FF, cwII, cnII, radiusII, centerII,  Math.PI, Math.PI / 2.0, numberElementsRadius, Shapes.QUADRATIC));

        BemMesh boundaryII = new BemMesh2D(model, discretizationFactor, cornersGeometryII, edgesGeometryII);

        // ------------------------------------

        bemMesh.add(boundaryI);
        bemMesh.add(boundaryII);

    }

    @Override
    public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

        BemModel model = bemMesh.get(0).getModel();

        // ------------------------------------

        double xCenterCoord = 0.0;
        double yCenterCoord = 0.0;

        double [] qlLoad = new double[] { 0.0, 0.1, 0.0};
        double [][] qlLoads = new double [][] { qlLoad, qlLoad, qlLoad, qlLoad };

        IPoint3d qlp1 = new IPoint3d(xCenterCoord - lql / 2.0, yCenterCoord - hql / 2.0);
        IPoint3d qlp2 = new IPoint3d(xCenterCoord + lql / 2.0, yCenterCoord - hql / 2.0);
        IPoint3d qlp3 = new IPoint3d(xCenterCoord + lql / 2.0, yCenterCoord + hql / 2.0);
        IPoint3d qlp4 = new IPoint3d(xCenterCoord - lql / 2.0, yCenterCoord + hql / 2.0);
        IPoint3d[] qlCoords = new IPoint3d[] {qlp1, qlp2, qlp3, qlp4};

        BEMLoadings.intLoad(qlLoads, qlCoords, model, BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD, true);

        // ------------------------------------

    }

    @Override
    public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {

        ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
        ArrayList<GeometryEdge> edgesGeometryII = bemMesh.get(1).getEdgesGeometry();
        ArrayList<GeometrySurface> surfacesGeometryI = bemMesh.get(0).getSurfaceGeometry();

        // ------------------------------------

        double domainDiscretizationLengthI = 0.5 * radiusI;
        double lambdaFactorI = 0.9;

        AreaMeshingLayer initialLayerI = new AreaMeshingLayer();
        initialLayerI.addNodesFromElements(edgesGeometryI);
        initialLayerI.setOpenSides(false);

        GeometrySurface faceIA = new GeometrySurface("sI", initialLayerI, domainDiscretizationLengthI, lambdaFactorI, edgesGeometryI.get(0).getElementType());

        surfacesGeometryI.add(faceIA);

        // ------------------------------------

        double domainDiscretizationLengthII = 0.5 * radiusII;
        double lambdaFactorII = 0.9;

        AreaMeshingLayer initialLayerII = new AreaMeshingLayer();
        initialLayerII.addNodesFromElements(edgesGeometryII);
        initialLayerII.setOpenSides(false);

        GeometrySurface faceIIA = new GeometrySurface("sII", initialLayerII, domainDiscretizationLengthII, lambdaFactorII, edgesGeometryII.get(0).getElementType());

        surfacesGeometryI.add(faceIIA);

        // ------------------------------------

    }

}
