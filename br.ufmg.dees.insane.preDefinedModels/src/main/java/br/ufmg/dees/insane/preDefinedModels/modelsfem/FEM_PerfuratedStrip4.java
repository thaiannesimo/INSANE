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

package br.ufmg.dees.insane.preDefinedModels.modelsfem;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.materialMedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MazarsDamage;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.HardeningLawLinear;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.preDefinedModels.geometry.Geometry;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCircle;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryCorner;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryLine;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometrySurface;
import br.ufmg.dees.insane.preDefinedModels.loadings.FEMLoadings;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.preDefinedModels.meshingfem.FemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingfem.FemMesh2D;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**  */
public class FEM_PerfuratedStrip4  extends FEMModelInstance {

    private static double a = 1000.0;

    // ----------------------------------------------

    private static double dE = 70000.0;
    private static double dNu = 0.2;

    // ----------------------------------------------

    private static Double halfbase = 10.0 * a;
    private static Double halfheight = 18.0 * a;
    private static Double radius = 5.0 * a;

    // ----------------------------------------------

    private static int numberElementsSemiCircle = 2;
    private static int numberElementsBase = 1;
    private static int numberElementsHalfHeightRight = 1;
    private static int numberElementsHalfHeightLeft = 1;

    // ----------------------------------------------

    @Override
    public void setModelIdentification(Model model) {

        model.setLabel(model.getLabel() + "_"
                + "b" + halfbase.intValue()
                + "h" + halfheight.intValue()
                + "r" + radius.intValue());

        setFactorLessCode("" + numberElementsSemiCircle + numberElementsBase
                + numberElementsHalfHeightRight + numberElementsHalfHeightLeft);

    }

    @Override
    public void setUpModelParameters(Model model) {

        model.setGlobalAnalysisModel(new PlaneStress());

        model.setLabel(this.getClass().getSimpleName());

    }

    @Override
    public boolean setUpMaterialParameters(Model model) {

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
    public void setUpGeometryAndDiscretizationParameters(Model model, ArrayList<FemMesh> femMesh, Integer discretizationFactor) {

        if (halfheight > halfbase && numberElementsSemiCircle >= 2 && numberElementsSemiCircle % 2 == 0) {

            IPoint3d center = new IPoint3d(0.0, 0.0);

            ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

            GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FT, new IPoint3d(radius, 0.0));
            GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FT, new IPoint3d(halfbase, 0.0));
            GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(halfbase, halfbase));
            GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(halfbase, halfheight));
            GeometryCorner e = new GeometryCorner("e", Mesh.BPV_TF, new IPoint3d(0.0,  halfheight));
            GeometryCorner f = new GeometryCorner("f", Mesh.BPV_TF, new IPoint3d(0.0,  halfbase));
            GeometryCorner g = new GeometryCorner("g", Mesh.BPV_TF, new IPoint3d(0.0,  radius));
            GeometryCorner h = new GeometryCorner("h", Mesh.BPV_FF, new IPoint3d(radius * Math.cos(Math.PI / 4.0),  radius * Math.sin(Math.PI / 4.0)));

            cornersGeometryI.add(a);
            cornersGeometryI.add(b);
            cornersGeometryI.add(c);
            cornersGeometryI.add(d);
            cornersGeometryI.add(e);
            cornersGeometryI.add(f);
            cornersGeometryI.add(g);
            cornersGeometryI.add(h);

            ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

            GeometryEdge edgeAB = new GeometryLine("edgeAB", Mesh.BPV_FT, a, b, numberElementsBase, Shapes.LINEAR);
            GeometryEdge edgeBC = new GeometryLine("edgeBC", Mesh.BPV_FF, b, c, numberElementsSemiCircle / 2, Shapes.LINEAR);
            GeometryEdge edgeCD = new GeometryLine("edgeCD", Mesh.BPV_FF, c, d, numberElementsHalfHeightRight, Shapes.LINEAR);
            GeometryEdge edgeDE = new GeometryLine("edgeDE", Mesh.BPV_FF, d, e, numberElementsSemiCircle / 2, Shapes.LINEAR);
            GeometryEdge edgeEF = new GeometryLine("edgeEF", Mesh.BPV_TF, e, f, numberElementsHalfHeightLeft, Shapes.LINEAR);
            GeometryEdge edgeFG = new GeometryLine("edgeFG", Mesh.BPV_TF, f, g, numberElementsBase, Shapes.LINEAR);
            GeometryEdge edgeGH = new GeometryCircle("edgeGH", Mesh.BPV_FF, g, h, radius, center, Math.PI / 2.0, Math.PI / 4.0, numberElementsSemiCircle / 2, Shapes.LINEAR);
            GeometryEdge edgeHA = new GeometryCircle("edgeHA", Mesh.BPV_FF, h, a, radius, center, Math.PI / 4.0, 0.0, numberElementsSemiCircle / 2, Shapes.LINEAR);

            GeometryEdge internalEdgeCF = new GeometryLine("edgeCF", Mesh.BPV_FF, c, f, numberElementsSemiCircle / 2, Shapes.LINEAR);
            GeometryEdge internalEdgeCH = new GeometryLine("edgeCH", Mesh.BPV_FF, c, h, numberElementsBase, Shapes.LINEAR);

            edgesGeometryI.add(edgeAB);
            edgesGeometryI.add(edgeBC);
            edgesGeometryI.add(edgeCD);
            edgesGeometryI.add(edgeDE);
            edgesGeometryI.add(edgeEF);
            edgesGeometryI.add(edgeFG);
            edgesGeometryI.add(edgeGH);
            edgesGeometryI.add(edgeHA);

            edgesGeometryI.add(internalEdgeCF);
            edgesGeometryI.add(internalEdgeCH);

            ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

            GeometrySurface internalFaceHABC = new GeometrySurface("faceHABC", Mesh.BPV_FF, edgeHA, edgeAB, edgeBC, internalEdgeCH, +1, +1, +1, +1);
            GeometrySurface internalFaceCDEF = new GeometrySurface("faceCDEF", Mesh.BPV_FF, edgeCD, edgeDE, edgeEF, internalEdgeCF, +1, +1, +1, -1);
            GeometrySurface internalFaceCFGH = new GeometrySurface("faceCFGH", Mesh.BPV_FF, internalEdgeCF, edgeFG, edgeGH, internalEdgeCH, +1, +1, +1, -1);

            surfacesGeometryI.add(internalFaceHABC);
            surfacesGeometryI.add(internalFaceCDEF);
            surfacesGeometryI.add(internalFaceCFGH);

            FemMesh boundaryI = new FemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);

            femMesh.add(boundaryI);

        }

    }

    @Override
    public void setUpLoadings(ArrayList<FemMesh> femMesh) {

        Model model = femMesh.get(0).getModel();

        // ------------------------------------

        double[] dLoad = new double[] {0.0, 0.47 * 243.0};
        FEMLoadings.dConstantLoad(dLoad, Geometry.getGeometryEdge("edgeDE", femMesh.get(0).getEdgesGeometry()), model);

        // ------------------------------------

    }

}
