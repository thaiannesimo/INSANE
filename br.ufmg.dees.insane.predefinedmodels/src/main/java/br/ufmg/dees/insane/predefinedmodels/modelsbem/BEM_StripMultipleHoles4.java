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

package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BEMLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**  */
public class BEM_StripMultipleHoles4 extends BEMModelInstance {

  private static double dE = 73000.0;
  private static double dNu = 0.33;

  // ----------------------------------------------

  private static Double radiusMiddleHole = 12.7 / 2.0;
  private static Double radiusUpperHole = 35.75 / 2.0;
  private static Double radiusOuter = 406.4 / 2.0;

  private static Double upperHoleUpperOffset = 40.4;

  private static Double halfMiddleBase = 35.5 / 2.0;
  private static Double halfUpperBase = 101.6 / 2.0;

  private static Double halfHeight = 334.8 / 2.0;

  // ----------------------------------------------

  private static int numberElementsMiddleHole = 1;
  private static int numberElementsUpperHole = 2;
  private static int numberElementsOuter = 3;

  private static int numberElementsMiddleBase = 1;
  private static int numberElementsUpperBase = 1;

  private static int numberElementsHeightRight = 1;
  private static int numberElementsHeightLeft1 = 1;
  private static int numberElementsHeightLeft2 = 2;

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "r" + radiusMiddleHole.intValue() + "r" + radiusUpperHole.intValue() + "r"
        + radiusOuter.intValue() + "b" + halfMiddleBase.intValue() + "b" + halfUpperBase.intValue() + "h"
        + halfHeight.intValue() + "u" + upperHoleUpperOffset.intValue());

    setFactorLessCode("" + numberElementsMiddleHole + numberElementsUpperHole + numberElementsOuter
        + numberElementsMiddleBase + numberElementsUpperBase + numberElementsHeightRight + numberElementsHeightLeft1
        + numberElementsHeightLeft2);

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

    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }

    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // ------------------------------------

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();
    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();
    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    double theta = Math.acos((radiusOuter - (halfUpperBase - halfMiddleBase)) / radiusOuter);

    double c2y = halfHeight - upperHoleUpperOffset;
    double c3x = halfMiddleBase + radiusOuter;

    IPoint3d c1 = new IPoint3d(0.0, 0.0);
    IPoint3d c2 = new IPoint3d(0.0, c2y);
    IPoint3d c3 = new IPoint3d(c3x, 0.0);

    GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FT, new IPoint3d(radiusMiddleHole, 0.0));
    GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FT, new IPoint3d(halfMiddleBase, 0.0));
    GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(halfUpperBase, radiusOuter * Math.sin(theta)));
    GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(halfUpperBase, halfHeight));
    GeometryCorner e = new GeometryCorner("e", Mesh.BPV_TF, new IPoint3d(0.0, halfHeight));
    GeometryCorner f = new GeometryCorner("f", Mesh.BPV_TF,
        new IPoint3d(0.0, halfHeight - upperHoleUpperOffset + radiusUpperHole));
    GeometryCorner g = new GeometryCorner("g", Mesh.BPV_TF,
        new IPoint3d(0.0, halfHeight - upperHoleUpperOffset - radiusUpperHole));
    GeometryCorner h = new GeometryCorner("h", Mesh.BPV_TF, new IPoint3d(0.0, radiusMiddleHole));

    double domainloadH = halfHeight - (halfHeight - upperHoleUpperOffset + radiusUpperHole);

    GeometryCorner ia = new GeometryCorner("ia",
        new IPoint3d(0.2 * halfUpperBase, halfHeight - (3.0 / 4.0) * domainloadH));
    GeometryCorner ib = new GeometryCorner("ib",
        new IPoint3d(0.8 * halfUpperBase, halfHeight - (3.0 / 4.0) * domainloadH));
    GeometryCorner ic = new GeometryCorner("ic",
        new IPoint3d(0.8 * halfUpperBase, halfHeight - (1.0 / 4.0) * domainloadH));
    GeometryCorner id = new GeometryCorner("id",
        new IPoint3d(0.2 * halfUpperBase, halfHeight - (1.0 / 4.0) * domainloadH));

    cornersGeometryI.add(a);
    cornersGeometryI.add(b);
    cornersGeometryI.add(c);
    cornersGeometryI.add(d);
    cornersGeometryI.add(e);
    cornersGeometryI.add(f);
    cornersGeometryI.add(g);
    cornersGeometryI.add(h);

    cornersGeometryI.add(ia);
    cornersGeometryI.add(ib);
    cornersGeometryI.add(ic);
    cornersGeometryI.add(id);

    // -----------------------------------

    edgesGeometryI.add(new GeometryLine("A", Mesh.BPV_FT, a, b, numberElementsMiddleBase, Shapes.LINEAR));

    edgesGeometryI.add(new GeometryCircle("B", Mesh.BPV_FF, b, c, radiusOuter, c3, Math.PI, Math.PI - theta,
        numberElementsOuter, Shapes.QUADRATIC));

    edgesGeometryI.add(new GeometryLine("C", Mesh.BPV_FF, c, d, numberElementsHeightRight, Shapes.LINEAR));
    edgesGeometryI.add(new GeometryLine("D", Mesh.BPV_FF, d, e, numberElementsUpperBase, Shapes.LINEAR));
    edgesGeometryI.add(new GeometryLine("E", Mesh.BPV_TF, e, f, numberElementsHeightLeft1, Shapes.LINEAR));

    edgesGeometryI.add(new GeometryCircle("F", Mesh.BPV_FF, f, g, radiusUpperHole, c2, Math.PI / 2.0, -Math.PI / 2.0,
        numberElementsUpperHole, Shapes.QUADRATIC));

    edgesGeometryI.add(new GeometryLine("G", Mesh.BPV_TF, g, h, numberElementsHeightLeft2, Shapes.LINEAR));

    edgesGeometryI.add(new GeometryCircle("H", Mesh.BPV_FF, h, a, radiusMiddleHole, c1, Math.PI / 2.0, 0.0,
        numberElementsMiddleHole, Shapes.QUADRATIC));

    GeometryEdge internalEdgeAB = new GeometryLine("internalEdgeAB", ia, ib, numberElementsOuter, Shapes.LINEAR);
    GeometryEdge internalEdgeBC = new GeometryLine("internalEdgeBC", ib, ic, numberElementsUpperHole, Shapes.LINEAR);
    GeometryEdge internalEdgeCD = new GeometryLine("internalEdgeCD", ic, id, numberElementsOuter, Shapes.LINEAR);
    GeometryEdge internalEdgeDA = new GeometryLine("internalEdgeDA", id, ia, numberElementsUpperHole, Shapes.LINEAR);

    edgesGeometryI.add(internalEdgeAB);
    edgesGeometryI.add(internalEdgeBC);
    edgesGeometryI.add(internalEdgeCD);
    edgesGeometryI.add(internalEdgeDA);

    // -----------------------------------

    GeometrySurface internalFaceABCD = new GeometrySurface("ifaceABCD", internalEdgeAB, internalEdgeBC, internalEdgeCD,
        internalEdgeDA, +1, +1, +1, +1);

    surfacesGeometryI.add(internalFaceABCD);

    // -----------------------------------

    BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);

    // ------------------------------------

    bemMesh.add(boundaryI);

    // ------------------------------------

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> boundaryGeometry = bemMesh.get(0).getEdgesGeometry();

    // ------------------------------------

    double[] dLoad1 = new double[] { 0.0, 10.0 };
    BEMLoadings.applyConstantLoad(dLoad1, Geometry.getGeometryEdge("D", boundaryGeometry), model);

    // ------------------------------------

    // double [] qLoad = new double[] { 0.0, +100.0, 0.0};
    // BEMLoadings.intConstLoad(qLoad, model,
    // BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

    // double [] qLoad = new double[] { 0.0, +100.00};
    // BEMLoadings.intConstLoad(qLoad, model,
    // BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD);

  }

}
