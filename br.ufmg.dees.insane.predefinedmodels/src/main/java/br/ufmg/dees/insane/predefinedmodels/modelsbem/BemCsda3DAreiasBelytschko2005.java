package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import br.ufmg.dees.insane.analysismodel.BemSolidElasticity;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin3D;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.Bem3dCellWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.CellActivatorCriteria;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryVolume;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh3D;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import java.util.ArrayList;

/** This class reproduces the wedge splitting model presented as an example
 *  of numerical results by Areias and Belytschko (2005), where they used X-FEM.
 *  Original reference of experimental tests, for dam concrete are from Trunk (1999).  
 * Reference1: P.M.A.Areias and T. Belytschko (2005), "Analysis of three-dimensional
 *  crack initiation and propagation using the extended finite element method". 
 * Reference2: Trunk, Bernhard Günter (1999): "Einfluss der Bauteilgrösse auf die 
 *  Bruchenergie von Beton", Eidgenössischen Technischen Hochschule Zürich,
 *  Doctoral Thesis (in Germany)
 * */
public class BemCsda3DAreiasBelytschko2005 extends BemModelInstance {

  private static double dE = 28300.0;  //  N/mm^2
  private static double dNu = 0.2;
  private static double ft = 1.59;      //  N/mm^2
  private static double gf = 0.196;     //  N/mm

  private static Double lx = 3200.0;    // -- length X direction
  private static Double ly = 3200.0;    // -- length Y direction
  private static Double lz = 400.0;     // -- thickness Z direction
  private static Double span = 100.0;   // -- central top square span
  private static Double notchY = 1575.0 - 0.5 * span;  // -- notch depth
  private static Double notchW = 30.0;                  // -- notch width (unavailable mesaure)
  private static Double bottonGap = 60.0;               // -- distance from without cells
  private static Double loadW = 20.0;                   // -- load area: length y
  
  private static int nCellsY = 10;     //-- num. cells dir. y
  private static int ndivNotchY = 3;   //-- num. divisions along notch length
  private static int ndivXcenter = 2;  //-- num. vertical divisions far from notch
  private static int ndivXout = 2;     //-- num. vertical divisions close from notch
  private static int neZ = 4;          //-- num. cells dir. z = num. b.elem. dir. z
  
  private static Double[] dispCtrlParameters = new Double[] { 49., 1., +4.0 };  //taken from paper results curve

  private static Double f = 1000.0;  //-- 1 kN (Areias and Belytschko results lies between 0-160kN) 
  
  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "x" + lx.intValue() + "y" + ly.intValue() + "z" + lz.intValue());
    setFactorLessCode("" + nCellsY);
  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Kelvin3D());
    model.setGlobalAnalysisModel(new BemSolidElasticity());
    model.setLabel(this.getClass().getSimpleName());
    model.setCellGenCrit(new CellActivatorCriteria());
  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_MAZARS)) {
      MaterialSelector.setMazars(model, 0, dE, dNu, new double[] { 0.0001, 0.95, 10000.0, 1.0, 3000.0 });
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT) || SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      // params[0] = Gf, params[1] = ro, params[2] = k, params[3] = beta.
      // If sd = true, strong discontinuity regime directly begins after
      // the elastic regime and no bifurcation analysis is performed.
      boolean sd = true;
      double[] param = new double[] { gf, (ft / Math.sqrt(dE)), 0.01, 0.9 };
      MaterialSelector.setExponentialForCsdaSimoJu(model, 0, dE, dNu, param, sd);
      return true;
    }
    return false;
  }


  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // -- Origin of cartesian system: center of length x; top of notch y; center of transversal length z

    // ------------------------- corner points (vertices)

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();

    GeometryCorner vR1a = new GeometryCorner("vR1a", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, -ly + span, 0.5 * lz));
    GeometryCorner vR2a = new GeometryCorner("vR2a", Mesh.BPV_FFF, new IPoint3d(-0.25 * lx, -ly + span, 0.5 * lz));
    GeometryCorner vR3a = new GeometryCorner("vR3a", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, -ly + span, 0.5 * lz));
    GeometryCorner vR4a = new GeometryCorner("vR4a", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, -ly + span, 0.5 * lz));
    GeometryCorner vR5a = new GeometryCorner("vR5a", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, -ly + span, 0.5 * lz));
    GeometryCorner vR6a = new GeometryCorner("vR6a", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, -ly + span, 0.5 * lz));
    GeometryCorner vR7a = new GeometryCorner("vR7a", Mesh.BPV_FFF, new IPoint3d(+0.25 * lx, -ly + span, 0.5 * lz));
    GeometryCorner vR8a = new GeometryCorner("vR8a", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, -ly + span, 0.5 * lz));
    GeometryCorner vR1b = new GeometryCorner("vR1b", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, -ly + span + bottonGap, 0.5 * lz));
    GeometryCorner vR2b = new GeometryCorner("vR2b", Mesh.BPV_FFF, new IPoint3d(-0.1 * lx, -ly + span + bottonGap, 0.5 * lz));
    GeometryCorner vR3b = new GeometryCorner("vR3b", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, -ly + span + bottonGap, 0.5 * lz));
    GeometryCorner vR4b = new GeometryCorner("vR4b", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, -ly + span + bottonGap, 0.5 * lz));
    GeometryCorner vR5b = new GeometryCorner("vR5b", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, -ly + span + bottonGap, 0.5 * lz));
    GeometryCorner vR6b = new GeometryCorner("vR6b", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, -ly + span + bottonGap, 0.5 * lz));
    GeometryCorner vR7b = new GeometryCorner("vR7b", Mesh.BPV_FFF, new IPoint3d(+0.1 * lx, -ly + span + bottonGap, 0.5 * lz));
    GeometryCorner vR8b = new GeometryCorner("vR8b", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, -ly + span + bottonGap, 0.5 * lz));
    GeometryCorner vR1c = new GeometryCorner("vR1c", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, -notchY, 0.5 * lz));
    GeometryCorner vR2c = new GeometryCorner("vR2c", Mesh.BPV_FFF, new IPoint3d(-0.1 * lx, -notchY, 0.5 * lz));
    GeometryCorner vR3c = new GeometryCorner("vR3c", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, -notchY, 0.5 * lz));
    GeometryCorner vR4c = new GeometryCorner("vR4c", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, -notchY, 0.5 * lz));
    GeometryCorner vR5c = new GeometryCorner("vR5c", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, -notchY, 0.5 * lz));
    GeometryCorner vR6c = new GeometryCorner("vR6c", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, -notchY, 0.5 * lz));
    GeometryCorner vR7c = new GeometryCorner("vR7c", Mesh.BPV_FFF, new IPoint3d(+0.1 * lx, -notchY, 0.5 * lz));
    GeometryCorner vR8c = new GeometryCorner("vR8c", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, -notchY, 0.5 * lz));
    GeometryCorner vR1d = new GeometryCorner("vR1d", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, -span, 0.5 * lz));
    GeometryCorner vR2d = new GeometryCorner("vR2d", Mesh.BPV_FFF, new IPoint3d(-0.1 * lx, -span, 0.5 * lz));
    GeometryCorner vR3d = new GeometryCorner("vR3d", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, -span, 0.5 * lz));
    GeometryCorner vR4d = new GeometryCorner("vR4d", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, -span, 0.5 * lz));
    GeometryCorner vR5d = new GeometryCorner("vR5d", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, -span, 0.5 * lz));
    GeometryCorner vR6d = new GeometryCorner("vR6d", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, -span, 0.5 * lz));
    GeometryCorner vR7d = new GeometryCorner("vR7d", Mesh.BPV_FFF, new IPoint3d(+0.1 * lx, -span, 0.5 * lz));
    GeometryCorner vR8d = new GeometryCorner("vR8d", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, -span, 0.5 * lz));
    GeometryCorner vR1e = new GeometryCorner("vR1e", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, 0.0, 0.5 * lz));
    GeometryCorner vR2e = new GeometryCorner("vR2e", Mesh.BPV_FFF, new IPoint3d(-2.0 * span, 0.0, 0.5 * lz));
    GeometryCorner vR3e = new GeometryCorner("vR3e", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, 0.0, 0.5 * lz));
    GeometryCorner vR4e = new GeometryCorner("vR4e", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, 0.0, 0.5 * lz));
    GeometryCorner vR5e = new GeometryCorner("vR5e", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, 0.0, 0.5 * lz));
    GeometryCorner vR6e = new GeometryCorner("vR6e", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, 0.0, 0.5 * lz));
    GeometryCorner vR7e = new GeometryCorner("vR7e", Mesh.BPV_FFF, new IPoint3d(+2.0 * span, 0.0, 0.5 * lz));
    GeometryCorner vR8e = new GeometryCorner("vR8e", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, 0.0, 0.5 * lz));
    GeometryCorner vR1f = new GeometryCorner("vR1f", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, +span, 0.5 * lz));
    GeometryCorner vR2f = new GeometryCorner("vR2f", Mesh.BPV_FFF, new IPoint3d(-2.0 * span, +span, 0.5 * lz));
    GeometryCorner vR3f = new GeometryCorner("vR3f", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, +span, 0.5 * lz));
    GeometryCorner vR6f = new GeometryCorner("vR6f", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, +span, 0.5 * lz));
    GeometryCorner vR7f = new GeometryCorner("vR7f", Mesh.BPV_FFF, new IPoint3d(+2.0 * span, +span, 0.5 * lz));
    GeometryCorner vR8f = new GeometryCorner("vR8f", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, +span, 0.5 * lz));
    GeometryCorner vR3g = new GeometryCorner("vR3g", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, +0.5 * (span - loadW), 0.5 * lz));
    GeometryCorner vR3h = new GeometryCorner("vR3h", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, +0.5 * (span + loadW), 0.5 * lz));
    GeometryCorner vR6g = new GeometryCorner("vR6g", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, +0.5 * (span - loadW), 0.5 * lz));
    GeometryCorner vR6h = new GeometryCorner("vR6h", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, +0.5 * (span + loadW), 0.5 * lz));
    GeometryCorner vR21g = new GeometryCorner("vR21g", Mesh.BPV_FFF, new IPoint3d(-span - 1.5 * notchW, +0.5 * (span - loadW), 0.5 * lz));
    GeometryCorner vR21h = new GeometryCorner("vR21h", Mesh.BPV_FFF, new IPoint3d(-span - 1.5 * notchW, +0.5 * (span + loadW), 0.5 * lz));
    GeometryCorner vR61g = new GeometryCorner("vR61g", Mesh.BPV_FFF, new IPoint3d(+span + 1.5 * notchW, +0.5 * (span - loadW), 0.5 * lz));
    GeometryCorner vR61h = new GeometryCorner("vR61h", Mesh.BPV_FFF, new IPoint3d(+span + 1.5 * notchW, +0.5 * (span + loadW), 0.5 * lz));
    cornersGeometry.add(vR1a);
    cornersGeometry.add(vR2a);
    cornersGeometry.add(vR3a);
    cornersGeometry.add(vR4a);
    cornersGeometry.add(vR5a);
    cornersGeometry.add(vR6a);
    cornersGeometry.add(vR7a);
    cornersGeometry.add(vR8a);
    cornersGeometry.add(vR1b);
    cornersGeometry.add(vR2b);
    cornersGeometry.add(vR3b);
    cornersGeometry.add(vR4b);
    cornersGeometry.add(vR5b);
    cornersGeometry.add(vR6b);
    cornersGeometry.add(vR7b);
    cornersGeometry.add(vR8b);
    cornersGeometry.add(vR1c);
    cornersGeometry.add(vR2c);
    cornersGeometry.add(vR3c);
    cornersGeometry.add(vR4c);
    cornersGeometry.add(vR5c);
    cornersGeometry.add(vR6c);
    cornersGeometry.add(vR7c);
    cornersGeometry.add(vR8c);
    cornersGeometry.add(vR1d);
    cornersGeometry.add(vR2d);
    cornersGeometry.add(vR3d);
    cornersGeometry.add(vR4d);
    cornersGeometry.add(vR5d);
    cornersGeometry.add(vR6d);
    cornersGeometry.add(vR7d);
    cornersGeometry.add(vR8d);
    cornersGeometry.add(vR1e);
    cornersGeometry.add(vR2e);
    cornersGeometry.add(vR3e);
    cornersGeometry.add(vR4e);
    cornersGeometry.add(vR5e);
    cornersGeometry.add(vR6e);
    cornersGeometry.add(vR7e);
    cornersGeometry.add(vR8e);
    cornersGeometry.add(vR1f);
    cornersGeometry.add(vR2f);
    cornersGeometry.add(vR3f);
    cornersGeometry.add(vR6f);
    cornersGeometry.add(vR7f);
    cornersGeometry.add(vR8f);
    cornersGeometry.add(vR3g);
    cornersGeometry.add(vR3h);
    cornersGeometry.add(vR6g);
    cornersGeometry.add(vR6h);
    cornersGeometry.add(vR21g);
    cornersGeometry.add(vR21h);
    cornersGeometry.add(vR61g);
    cornersGeometry.add(vR61h);
    GeometryCorner vL1a = new GeometryCorner("vL1a", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, -ly + span, -0.5 * lz));
    GeometryCorner vL2a = new GeometryCorner("vL2a", Mesh.BPV_FFF, new IPoint3d(-0.25 * lx, -ly + span, -0.5 * lz));
    GeometryCorner vL3a = new GeometryCorner("vL3a", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, -ly + span, -0.5 * lz));
    GeometryCorner vL4a = new GeometryCorner("vL4a", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, -ly + span, -0.5 * lz));
    GeometryCorner vL5a = new GeometryCorner("vL5a", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, -ly + span, -0.5 * lz));
    GeometryCorner vL6a = new GeometryCorner("vL6a", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, -ly + span, -0.5 * lz));
    GeometryCorner vL7a = new GeometryCorner("vL7a", Mesh.BPV_FFF, new IPoint3d(+0.25 * lx, -ly + span, -0.5 * lz));
    GeometryCorner vL8a = new GeometryCorner("vL8a", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, -ly + span, -0.5 * lz));
    GeometryCorner vL1b = new GeometryCorner("vL1b", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, -ly + span + bottonGap, -0.5 * lz));
    GeometryCorner vL2b = new GeometryCorner("vL2b", Mesh.BPV_FFF, new IPoint3d(-0.1 * lx, -ly + span + bottonGap, -0.5 * lz));
    GeometryCorner vL3b = new GeometryCorner("vL3b", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, -ly + span + bottonGap, -0.5 * lz));
    GeometryCorner vL4b = new GeometryCorner("vL4b", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, -ly + span + bottonGap, -0.5 * lz));
    GeometryCorner vL5b = new GeometryCorner("vL5b", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, -ly + span + bottonGap, -0.5 * lz));
    GeometryCorner vL6b = new GeometryCorner("vL6b", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, -ly + span + bottonGap, -0.5 * lz));
    GeometryCorner vL7b = new GeometryCorner("vL7b", Mesh.BPV_FFF, new IPoint3d(+0.1 * lx, -ly + span + bottonGap, -0.5 * lz));
    GeometryCorner vL8b = new GeometryCorner("vL8b", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, -ly + span + bottonGap, -0.5 * lz));
    GeometryCorner vL1c = new GeometryCorner("vL1c", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, -notchY, -0.5 * lz));
    GeometryCorner vL2c = new GeometryCorner("vL2c", Mesh.BPV_FFF, new IPoint3d(-0.1 * lx, -notchY, -0.5 * lz));
    GeometryCorner vL3c = new GeometryCorner("vL3c", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, -notchY, -0.5 * lz));
    GeometryCorner vL4c = new GeometryCorner("vL4c", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, -notchY, -0.5 * lz));
    GeometryCorner vL5c = new GeometryCorner("vL5c", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, -notchY, -0.5 * lz));
    GeometryCorner vL6c = new GeometryCorner("vL6c", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, -notchY, -0.5 * lz));
    GeometryCorner vL7c = new GeometryCorner("vL7c", Mesh.BPV_FFF, new IPoint3d(+0.1 * lx, -notchY, -0.5 * lz));
    GeometryCorner vL8c = new GeometryCorner("vL8c", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, -notchY, -0.5 * lz));
    GeometryCorner vL1d = new GeometryCorner("vL1d", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, -span, -0.5 * lz));
    GeometryCorner vL2d = new GeometryCorner("vL2d", Mesh.BPV_FFF, new IPoint3d(-0.1 * lx, -span, -0.5 * lz));
    GeometryCorner vL3d = new GeometryCorner("vL3d", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, -span, -0.5 * lz));
    GeometryCorner vL4d = new GeometryCorner("vL4d", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, -span, -0.5 * lz));
    GeometryCorner vL5d = new GeometryCorner("vL5d", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, -span, -0.5 * lz));
    GeometryCorner vL6d = new GeometryCorner("vL6d", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, -span, -0.5 * lz));
    GeometryCorner vL7d = new GeometryCorner("vL7d", Mesh.BPV_FFF, new IPoint3d(+0.1 * lx, -span, -0.5 * lz));
    GeometryCorner vL8d = new GeometryCorner("vL8d", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, -span, -0.5 * lz));
    GeometryCorner vL1e = new GeometryCorner("vL1e", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, 0.0, -0.5 * lz));
    GeometryCorner vL2e = new GeometryCorner("vL2e", Mesh.BPV_FFF, new IPoint3d(-2.0 * span, 0.0, -0.5 * lz));
    GeometryCorner vL3e = new GeometryCorner("vL3e", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, 0.0, -0.5 * lz));
    GeometryCorner vL4e = new GeometryCorner("vL4e", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, 0.0, -0.5 * lz));
    GeometryCorner vL5e = new GeometryCorner("vL5e", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, 0.0, -0.5 * lz));
    GeometryCorner vL6e = new GeometryCorner("vL6e", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, 0.0, -0.5 * lz));
    GeometryCorner vL7e = new GeometryCorner("vL7e", Mesh.BPV_FFF, new IPoint3d(+2.0 * span, 0.0, -0.5 * lz));
    GeometryCorner vL8e = new GeometryCorner("vL8e", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, 0.0, -0.5 * lz));
    GeometryCorner vL1f = new GeometryCorner("vL1f", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, +span, -0.5 * lz));
    GeometryCorner vL2f = new GeometryCorner("vL2f", Mesh.BPV_FFF, new IPoint3d(-2.0 * span, +span, -0.5 * lz));
    GeometryCorner vL3f = new GeometryCorner("vL3f", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, +span, -0.5 * lz));
    GeometryCorner vL6f = new GeometryCorner("vL6f", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, +span, -0.5 * lz));
    GeometryCorner vL7f = new GeometryCorner("vL7f", Mesh.BPV_FFF, new IPoint3d(+2.0 * span, +span, -0.5 * lz));
    GeometryCorner vL8f = new GeometryCorner("vL8f", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, +span, -0.5 * lz));
    GeometryCorner vL3g = new GeometryCorner("vL2g", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, +0.5 * (span - loadW), -0.5 * lz));
    GeometryCorner vL3h = new GeometryCorner("vL2h", Mesh.BPV_FFF, new IPoint3d(-0.5 * span, +0.5 * (span + loadW), -0.5 * lz));
    GeometryCorner vL6g = new GeometryCorner("vL3g", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, +0.5 * (span - loadW), -0.5 * lz));
    GeometryCorner vL6h = new GeometryCorner("vL3h", Mesh.BPV_FFF, new IPoint3d(+0.5 * span, +0.5 * (span + loadW), -0.5 * lz));
    GeometryCorner vL21g = new GeometryCorner("vL1g", Mesh.BPV_FFF, new IPoint3d(-span - 1.5 * notchW, +0.5 * (span - loadW), -0.5 * lz));
    GeometryCorner vL21h = new GeometryCorner("vL1h", Mesh.BPV_FFF, new IPoint3d(-span - 1.5 * notchW, +0.5 * (span + loadW), -0.5 * lz));
    GeometryCorner vL61g = new GeometryCorner("vL4g", Mesh.BPV_FFF, new IPoint3d(+span + 1.5 * notchW, +0.5 * (span - loadW), -0.5 * lz));
    GeometryCorner vL61h = new GeometryCorner("vL4h", Mesh.BPV_FFF, new IPoint3d(+span + 1.5 * notchW, +0.5 * (span + loadW), -0.5 * lz));
    cornersGeometry.add(vL1a);
    cornersGeometry.add(vL2a);
    cornersGeometry.add(vL3a);
    cornersGeometry.add(vL4a);
    cornersGeometry.add(vL5a);
    cornersGeometry.add(vL6a);
    cornersGeometry.add(vL7a);
    cornersGeometry.add(vL8a);
    cornersGeometry.add(vL1b);
    cornersGeometry.add(vL2b);
    cornersGeometry.add(vL3b);
    cornersGeometry.add(vL4b);
    cornersGeometry.add(vL5b);
    cornersGeometry.add(vL6b);
    cornersGeometry.add(vL7b);
    cornersGeometry.add(vL8b);
    cornersGeometry.add(vL1c);
    cornersGeometry.add(vL2c);
    cornersGeometry.add(vL3c);
    cornersGeometry.add(vL4c);
    cornersGeometry.add(vL5c);
    cornersGeometry.add(vL6c);
    cornersGeometry.add(vL7c);
    cornersGeometry.add(vL8c);
    cornersGeometry.add(vL1d);
    cornersGeometry.add(vL2d);
    cornersGeometry.add(vL3d);
    cornersGeometry.add(vL4d);
    cornersGeometry.add(vL5d);
    cornersGeometry.add(vL6d);
    cornersGeometry.add(vL7d);
    cornersGeometry.add(vL8d);
    cornersGeometry.add(vL1e);
    cornersGeometry.add(vL2e);
    cornersGeometry.add(vL3e);
    cornersGeometry.add(vL4e);
    cornersGeometry.add(vL5e);
    cornersGeometry.add(vL6e);
    cornersGeometry.add(vL7e);
    cornersGeometry.add(vL8e);
    cornersGeometry.add(vL1f);
    cornersGeometry.add(vL2f);
    cornersGeometry.add(vL3f);
    cornersGeometry.add(vL6f);
    cornersGeometry.add(vL7f);
    cornersGeometry.add(vL8f);
    cornersGeometry.add(vL3g);
    cornersGeometry.add(vL3h);
    cornersGeometry.add(vL6g);
    cornersGeometry.add(vL6h);
    cornersGeometry.add(vL21g);
    cornersGeometry.add(vL21h);
    cornersGeometry.add(vL61g);
    cornersGeometry.add(vL61h);

    // ------------------------- edges lines

    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    GeometryEdge eLR1a = new GeometryLine("eLR1a", Mesh.BPV_FFF, vL1a, vR1a, neZ, Shapes.LINEAR);
    GeometryEdge eLR2a = new GeometryLine("eLR2a", Mesh.BPV_FFF, vL2a, vR2a, neZ, Shapes.LINEAR);
    GeometryEdge eLR3a = new GeometryLine("eLR3a", Mesh.BPV_FFF, vL3a, vR3a, neZ, Shapes.LINEAR);
    GeometryEdge eLR4a = new GeometryLine("eLR4a", Mesh.BPV_FFF, vL4a, vR4a, neZ, Shapes.LINEAR);
    GeometryEdge eLR5a = new GeometryLine("eLR5a", Mesh.BPV_FFF, vL5a, vR5a, neZ, Shapes.LINEAR);
    GeometryEdge eLR6a = new GeometryLine("eLR6a", Mesh.BPV_FFF, vL6a, vR6a, neZ, Shapes.LINEAR);
    GeometryEdge eLR7a = new GeometryLine("eLR7a", Mesh.BPV_FFF, vL7a, vR7a, neZ, Shapes.LINEAR);
    GeometryEdge eLR8a = new GeometryLine("eLR8a", Mesh.BPV_FFF, vL8a, vR8a, neZ, Shapes.LINEAR);
    GeometryEdge eLR1b = new GeometryLine("eLR1b", Mesh.BPV_FFF, vL1b, vR1b, neZ, Shapes.LINEAR);
    GeometryEdge eLR2b = new GeometryLine("eLR2b", Mesh.BPV_FFF, vL2b, vR2b, neZ, Shapes.LINEAR);
    GeometryEdge eLR3b = new GeometryLine("eLR3b", Mesh.BPV_FFF, vL3b, vR3b, neZ, Shapes.LINEAR);
    GeometryEdge eLR4b = new GeometryLine("eLR4b", vL4b, vR4b, neZ, Shapes.LINEAR);
    GeometryEdge eLR5b = new GeometryLine("eLR5b", vL5b, vR5b, neZ, Shapes.LINEAR);
    GeometryEdge eLR6b = new GeometryLine("eLR6b", Mesh.BPV_FFF, vL6b, vR6b, neZ, Shapes.LINEAR);
    GeometryEdge eLR7b = new GeometryLine("eLR7b", Mesh.BPV_FFF, vL7b, vR7b, neZ, Shapes.LINEAR);
    GeometryEdge eLR8b = new GeometryLine("eLR8b", Mesh.BPV_FFF, vL8b, vR8b, neZ, Shapes.LINEAR);
    GeometryEdge eLR1c = new GeometryLine("eLR1c", Mesh.BPV_FFF, vL1c, vR1c, neZ, Shapes.LINEAR);
    GeometryEdge eLR2c = new GeometryLine("eLR2c", Mesh.BPV_FFF, vL2c, vR2c, neZ, Shapes.LINEAR);
    GeometryEdge eLR3c = new GeometryLine("eLR3c", Mesh.BPV_FFF, vL3c, vR3c, neZ, Shapes.LINEAR);
    GeometryEdge eLR4c = new GeometryLine("eLR4c", Mesh.BPV_FFF, vL4c, vR4c, neZ, Shapes.LINEAR);
    GeometryEdge eLR5c = new GeometryLine("eLR5c", Mesh.BPV_FFF, vL5c, vR5c, neZ, Shapes.LINEAR);
    GeometryEdge eLR6c = new GeometryLine("eLR6c", Mesh.BPV_FFF, vL6c, vR6c, neZ, Shapes.LINEAR);
    GeometryEdge eLR7c = new GeometryLine("eLR7c", Mesh.BPV_FFF, vL7c, vR7c, neZ, Shapes.LINEAR);
    GeometryEdge eLR8c = new GeometryLine("eLR8c", Mesh.BPV_FFF, vL8c, vR8c, neZ, Shapes.LINEAR);
    GeometryEdge eLR1d = new GeometryLine("eLR1d", Mesh.BPV_FFF, vL1d, vR1d, neZ, Shapes.LINEAR);
    GeometryEdge eLR2d = new GeometryLine("eLR2d", Mesh.BPV_FFF, vL2d, vR2d, neZ, Shapes.LINEAR);
    GeometryEdge eLR3d = new GeometryLine("eLR3d", Mesh.BPV_FFF, vL3d, vR3d, neZ, Shapes.LINEAR);
    GeometryEdge eLR4d = new GeometryLine("eLR4d", Mesh.BPV_FFF, vL4d, vR4d, neZ, Shapes.LINEAR);
    GeometryEdge eLR5d = new GeometryLine("eLR5d", Mesh.BPV_FFF, vL5d, vR5d, neZ, Shapes.LINEAR);
    GeometryEdge eLR6d = new GeometryLine("eLR6d", Mesh.BPV_FFF, vL6d, vR6d, neZ, Shapes.LINEAR);
    GeometryEdge eLR7d = new GeometryLine("eLR7d", Mesh.BPV_FFF, vL7d, vR7d, neZ, Shapes.LINEAR);
    GeometryEdge eLR8d = new GeometryLine("eLR8d", Mesh.BPV_FFF, vL8d, vR8d, neZ, Shapes.LINEAR);
    GeometryEdge eLR1e = new GeometryLine("eLR1e", Mesh.BPV_FFF, vL1e, vR1e, neZ, Shapes.LINEAR);
    GeometryEdge eLR2e = new GeometryLine("eLR2e", Mesh.BPV_FFF, vL2e, vR2e, neZ, Shapes.LINEAR);
    GeometryEdge eLR3e = new GeometryLine("eLR3e", Mesh.BPV_FFF, vL3e, vR3e, neZ, Shapes.LINEAR);
    GeometryEdge eLR4e = new GeometryLine("eLR4e", Mesh.BPV_FFF, vL4e, vR4e, neZ, Shapes.LINEAR);
    GeometryEdge eLR5e = new GeometryLine("eLR5e", Mesh.BPV_FFF, vL5e, vR5e, neZ, Shapes.LINEAR);
    GeometryEdge eLR6e = new GeometryLine("eLR6e", Mesh.BPV_FFF, vL6e, vR6e, neZ, Shapes.LINEAR);
    GeometryEdge eLR7e = new GeometryLine("eLR7e", Mesh.BPV_FFF, vL7e, vR7e, neZ, Shapes.LINEAR);
    GeometryEdge eLR8e = new GeometryLine("eLR8e", Mesh.BPV_FFF, vL8e, vR8e, neZ, Shapes.LINEAR);
    GeometryEdge eLR1f = new GeometryLine("eLR1f", Mesh.BPV_FFF, vL1f, vR1f, neZ, Shapes.LINEAR);
    GeometryEdge eLR2f = new GeometryLine("eLR2f", Mesh.BPV_FFF, vL2f, vR2f, neZ, Shapes.LINEAR);
    GeometryEdge eLR3f = new GeometryLine("eLR3f", Mesh.BPV_FFF, vL3f, vR3f, neZ, Shapes.LINEAR);
    GeometryEdge eLR6f = new GeometryLine("eLR6f", Mesh.BPV_FFF, vL6f, vR6f, neZ, Shapes.LINEAR);
    GeometryEdge eLR7f = new GeometryLine("eLR7f", Mesh.BPV_FFF, vL7f, vR7f, neZ, Shapes.LINEAR);
    GeometryEdge eLR8f = new GeometryLine("eLR8f", Mesh.BPV_FFF, vL8f, vR8f, neZ, Shapes.LINEAR);
    GeometryEdge eLR3g = new GeometryLine("eLR3g", Mesh.BPV_FFF, vL3g, vR3g, neZ, Shapes.LINEAR);
    GeometryEdge eLR6g = new GeometryLine("eLR6g", Mesh.BPV_FFF, vL6g, vR6g, neZ, Shapes.LINEAR);
    GeometryEdge eLR21g = new GeometryLine("eLR21g", Mesh.BPV_FFF, vL21g, vR21g, neZ, Shapes.LINEAR);
    GeometryEdge eLR61g = new GeometryLine("eLR61g", Mesh.BPV_FFF, vL61g, vR61g, neZ, Shapes.LINEAR);
    GeometryEdge eLR3h = new GeometryLine("eLR3h", Mesh.BPV_FFF, vL3h, vR3h, neZ, Shapes.LINEAR);
    GeometryEdge eLR6h = new GeometryLine("eLR6h", Mesh.BPV_FFF, vL6h, vR6h, neZ, Shapes.LINEAR);
    GeometryEdge eLR21h = new GeometryLine("eLR21h", Mesh.BPV_FFF, vL21h, vR21h, neZ, Shapes.LINEAR);
    GeometryEdge eLR61h = new GeometryLine("eLR61h", Mesh.BPV_FFF, vL61h, vR61h, neZ, Shapes.LINEAR);
    edgesGeometry.add(eLR1a);
    edgesGeometry.add(eLR2a);
    edgesGeometry.add(eLR3a);
    edgesGeometry.add(eLR4a);
    edgesGeometry.add(eLR5a);
    edgesGeometry.add(eLR6a);
    edgesGeometry.add(eLR7a);
    edgesGeometry.add(eLR8a);
    edgesGeometry.add(eLR1b);
    edgesGeometry.add(eLR2b);
    edgesGeometry.add(eLR3b);
    edgesGeometry.add(eLR4b);
    edgesGeometry.add(eLR5b);
    edgesGeometry.add(eLR6b);
    edgesGeometry.add(eLR7b);
    edgesGeometry.add(eLR8b);
    edgesGeometry.add(eLR1c);
    edgesGeometry.add(eLR2c);
    edgesGeometry.add(eLR3c);
    edgesGeometry.add(eLR4c);
    edgesGeometry.add(eLR5c);
    edgesGeometry.add(eLR6c);
    edgesGeometry.add(eLR7c);
    edgesGeometry.add(eLR8c);
    edgesGeometry.add(eLR1d);
    edgesGeometry.add(eLR2d);
    edgesGeometry.add(eLR3d);
    edgesGeometry.add(eLR4d);
    edgesGeometry.add(eLR5d);
    edgesGeometry.add(eLR6d);
    edgesGeometry.add(eLR7d);
    edgesGeometry.add(eLR8d);
    edgesGeometry.add(eLR1e);
    edgesGeometry.add(eLR2e);
    edgesGeometry.add(eLR3e);
    edgesGeometry.add(eLR4e);
    edgesGeometry.add(eLR5e);
    edgesGeometry.add(eLR6e);
    edgesGeometry.add(eLR7e);
    edgesGeometry.add(eLR8e);
    edgesGeometry.add(eLR1f);
    edgesGeometry.add(eLR2f);
    edgesGeometry.add(eLR3f);
    edgesGeometry.add(eLR6f);
    edgesGeometry.add(eLR7f);
    edgesGeometry.add(eLR8f);
    edgesGeometry.add(eLR3g);
    edgesGeometry.add(eLR6g);
    edgesGeometry.add(eLR3h);
    edgesGeometry.add(eLR6h);
    edgesGeometry.add(eLR21g);
    edgesGeometry.add(eLR61g);    
    edgesGeometry.add(eLR21h);
    edgesGeometry.add(eLR61h); 
    
    GeometryEdge eLa12 = new GeometryLine("eLa12", Mesh.BPV_FFF, vL1a, vL2a, ndivXout, Shapes.LINEAR);
    GeometryEdge eLa23 = new GeometryLine("eLa23", Mesh.BPV_FFF, vL2a, vL3a, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLa34 = new GeometryLine("eLa34", Mesh.BPV_FFF, vL3a, vL4a, 1, Shapes.LINEAR);
    GeometryEdge eLa45 = new GeometryLine("eLa45", Mesh.BPV_FFF, vL4a, vL5a, 1, Shapes.LINEAR);
    GeometryEdge eLa56 = new GeometryLine("eLa56", Mesh.BPV_FFF, vL5a, vL6a, 1, Shapes.LINEAR);
    GeometryEdge eLa67 = new GeometryLine("eLa67", Mesh.BPV_FFF, vL6a, vL7a, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLa78 = new GeometryLine("eLa78", Mesh.BPV_FFF, vL7a, vL8a, ndivXout, Shapes.LINEAR);
    GeometryEdge eLb12 = new GeometryLine("eLb12", Mesh.BPV_FFF, vL1b, vL2b, ndivXout, Shapes.LINEAR);
    GeometryEdge eLb23 = new GeometryLine("eLb23", Mesh.BPV_FFF, vL2b, vL3b, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLb34 = new GeometryLine("eLb34", Mesh.BPV_FFF, vL3b, vL4b, 1, Shapes.LINEAR);
    GeometryEdge eLb45 = new GeometryLine("eLb45", Mesh.BPV_FFF, vL4b, vL5b, 1, Shapes.LINEAR);
    GeometryEdge eLb56 = new GeometryLine("eLb56", Mesh.BPV_FFF, vL5b, vL6b, 1, Shapes.LINEAR);
    GeometryEdge eLb67 = new GeometryLine("eLb67", Mesh.BPV_FFF, vL6b, vL7b, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLb78 = new GeometryLine("eLb78", Mesh.BPV_FFF, vL7b, vL8b, ndivXout, Shapes.LINEAR);
    GeometryEdge eLc12 = new GeometryLine("eLc12", Mesh.BPV_FFF, vL1c, vL2c, ndivXout, Shapes.LINEAR);
    GeometryEdge eLc23 = new GeometryLine("eLc23", Mesh.BPV_FFF, vL2c, vL3c, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLc34 = new GeometryLine("eLc34", Mesh.BPV_FFF, vL3c, vL4c, 1, Shapes.LINEAR);
    GeometryEdge eLc45 = new GeometryLine("eLc45", Mesh.BPV_FFF, vL4c, vL5c, 1, Shapes.LINEAR);
    GeometryEdge eLc56 = new GeometryLine("eLc56", Mesh.BPV_FFF, vL5c, vL6c, 1, Shapes.LINEAR);
    GeometryEdge eLc67 = new GeometryLine("eLc67", Mesh.BPV_FFF, vL6c, vL7c, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLc78 = new GeometryLine("eLc78", Mesh.BPV_FFF, vL7c, vL8c, ndivXout, Shapes.LINEAR);
    GeometryEdge eLd12 = new GeometryLine("eLd12", Mesh.BPV_FFF, vL1d, vL2d, ndivXout, Shapes.LINEAR);
    GeometryEdge eLd23 = new GeometryLine("eLd23", Mesh.BPV_FFF, vL2d, vL3d, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLd34 = new GeometryLine("eLd34", Mesh.BPV_FFF, vL3d, vL4d, 1, Shapes.LINEAR);
    GeometryEdge eLd45 = new GeometryLine("eLd45", Mesh.BPV_FFF, vL4d, vL5d, 1, Shapes.LINEAR);
    GeometryEdge eLd56 = new GeometryLine("eLd56", Mesh.BPV_FFF, vL5d, vL6d, 1, Shapes.LINEAR);
    GeometryEdge eLd67 = new GeometryLine("eLd67", Mesh.BPV_FFF, vL6d, vL7d, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLd78 = new GeometryLine("eLd78", Mesh.BPV_FFF, vL7d, vL8d, ndivXout, Shapes.LINEAR);
    GeometryEdge eLe12 = new GeometryLine("eLe12", Mesh.BPV_FFF, vL1e, vL2e, ndivXout, Shapes.LINEAR);
    GeometryEdge eLe23 = new GeometryLine("eLe23", Mesh.BPV_FFF, vL2e, vL3e, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLe34 = new GeometryLine("eLe34", Mesh.BPV_FFF, vL3e, vL4e, 1, Shapes.LINEAR);
    GeometryEdge eLe45 = new GeometryLine("eLe45", Mesh.BPV_FFF, vL4e, vL5e, 1, Shapes.LINEAR);
    GeometryEdge eLe56 = new GeometryLine("eLe56", Mesh.BPV_FFF, vL5e, vL6e, 1, Shapes.LINEAR);
    GeometryEdge eLe67 = new GeometryLine("eLe67", Mesh.BPV_FFF, vL6e, vL7e, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLe78 = new GeometryLine("eLe78", Mesh.BPV_FFF, vL7e, vL8e, ndivXout, Shapes.LINEAR);
    GeometryEdge eLf12 = new GeometryLine("eLf12", Mesh.BPV_FFF, vL1f, vL2f, ndivXout, Shapes.LINEAR);
    GeometryEdge eLf23 = new GeometryLine("eLf23", Mesh.BPV_FFF, vL2f, vL3f, ndivXout, Shapes.LINEAR);
    GeometryEdge eLf67 = new GeometryLine("eLf67", Mesh.BPV_FFF, vL6f, vL7f, ndivXout, Shapes.LINEAR);
    GeometryEdge eLf78 = new GeometryLine("eLf78", Mesh.BPV_FFF, vL7f, vL8f, ndivXout, Shapes.LINEAR);
    GeometryEdge eLde2 = new GeometryLine("eLde2", Mesh.BPV_FFF, vL2d, vL2e, 1, Shapes.LINEAR);
    GeometryEdge eLed7 = new GeometryLine("eLed7", Mesh.BPV_FFF, vL7e, vL7d, 1, Shapes.LINEAR);
    edgesGeometry.add(eLa12);
    edgesGeometry.add(eLa23);
    edgesGeometry.add(eLa34);
    edgesGeometry.add(eLa45);
    edgesGeometry.add(eLa56);
    edgesGeometry.add(eLa67);
    edgesGeometry.add(eLa78);
    edgesGeometry.add(eLb12);
    edgesGeometry.add(eLb23);
    edgesGeometry.add(eLb34);
    edgesGeometry.add(eLb45);
    edgesGeometry.add(eLb56);
    edgesGeometry.add(eLb67);
    edgesGeometry.add(eLb78);
    edgesGeometry.add(eLc12);
    edgesGeometry.add(eLc23);
    edgesGeometry.add(eLc34);
    edgesGeometry.add(eLc45);
    edgesGeometry.add(eLc56);
    edgesGeometry.add(eLc67);
    edgesGeometry.add(eLc78);
    edgesGeometry.add(eLd12);
    edgesGeometry.add(eLd23);
    edgesGeometry.add(eLd34);
    edgesGeometry.add(eLd45);
    edgesGeometry.add(eLd56);
    edgesGeometry.add(eLd67);
    edgesGeometry.add(eLd78);
    edgesGeometry.add(eLe12);
    edgesGeometry.add(eLe23);
    edgesGeometry.add(eLe34);
    edgesGeometry.add(eLe45);
    edgesGeometry.add(eLe56);
    edgesGeometry.add(eLe67);
    edgesGeometry.add(eLe78);
    edgesGeometry.add(eLf12);
    edgesGeometry.add(eLf23);
    edgesGeometry.add(eLf67);
    edgesGeometry.add(eLf78);
    edgesGeometry.add(eLde2);
    edgesGeometry.add(eLed7);
    GeometryEdge eLeg21 = new GeometryLine("eLeg21", Mesh.BPV_FFF, vL2e, vL21g, 1, Shapes.LINEAR);
    GeometryEdge eLg213 = new GeometryLine("eLg213", Mesh.BPV_FFF, vL21g, vL3g, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLgh21 = new GeometryLine("eLgh21", Mesh.BPV_FFF, vL21g, vL21h, 1, Shapes.LINEAR);
    GeometryEdge eLh213 = new GeometryLine("eLh213", Mesh.BPV_FFF, vL21h, vL3h, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLhf21 = new GeometryLine("eLhf21", Mesh.BPV_FFF, vL21h, vL2f, 1, Shapes.LINEAR);
    GeometryEdge eLeg61 = new GeometryLine("eLeg61", Mesh.BPV_FFF, vL7e, vL61g, 1, Shapes.LINEAR);
    GeometryEdge eLg661 = new GeometryLine("eLg661", Mesh.BPV_FFF, vL6g, vL61g, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLgh61 = new GeometryLine("eLgh61", Mesh.BPV_FFF, vL61g, vL61h, 1, Shapes.LINEAR);
    GeometryEdge eLh661 = new GeometryLine("eLh661", Mesh.BPV_FFF, vL6h, vL61h, ndivXcenter, Shapes.LINEAR);
    GeometryEdge eLhf61 = new GeometryLine("eLhf61", Mesh.BPV_FFF, vL61h, vL7f, 1, Shapes.LINEAR);
    edgesGeometry.add(eLeg21);
    edgesGeometry.add(eLg213);
    edgesGeometry.add(eLgh21);
    edgesGeometry.add(eLh213);
    edgesGeometry.add(eLhf21);
    edgesGeometry.add(eLeg61);
    edgesGeometry.add(eLg661);
    edgesGeometry.add(eLgh61);
    edgesGeometry.add(eLh661);
    edgesGeometry.add(eLhf61);
    GeometryEdge eL1ab = new GeometryLine("eL1ab", Mesh.BPV_FFF, vL1a, vL1b, 1, Shapes.LINEAR);
    GeometryEdge eL1bc = new GeometryLine("eL1bc", Mesh.BPV_FFF, vL1b, vL1c, nCellsY, Shapes.LINEAR);
    GeometryEdge eL1cd = new GeometryLine("eL1cd", Mesh.BPV_FFF, vL1c, vL1d, ndivNotchY, Shapes.LINEAR);
    GeometryEdge eL1de = new GeometryLine("eL1de", Mesh.BPV_FFF, vL1d, vL1e, 1, Shapes.LINEAR);
    GeometryEdge eL1ef = new GeometryLine("eL1ef", Mesh.BPV_FFF, vL1e, vL1f, 1, Shapes.LINEAR);
    GeometryEdge eL2ab = new GeometryLine("eL2ab", Mesh.BPV_FFF, vL2a, vL2b, 1, Shapes.LINEAR);
    GeometryEdge eL2bc = new GeometryLine("eL2bc", Mesh.BPV_FFF, vL2b, vL2c, nCellsY, Shapes.LINEAR);
    GeometryEdge eL2cd = new GeometryLine("eL2cd", Mesh.BPV_FFF, vL2c, vL2d, ndivNotchY, Shapes.LINEAR);
    GeometryEdge eL2de = new GeometryLine("eL2de", Mesh.BPV_FFF, vL2d, vL2e, 1, Shapes.LINEAR);
    GeometryEdge eL2ef = new GeometryLine("eL2ef", Mesh.BPV_FFF, vL2e, vL2f, 1, Shapes.LINEAR);
    GeometryEdge eL3ab = new GeometryLine("eL3ab", Mesh.BPV_FFF, vL3a, vL3b, 1, Shapes.LINEAR);
    GeometryEdge eL3bc = new GeometryLine("eL3bc", Mesh.BPV_FFF, vL3b, vL3c, nCellsY, Shapes.LINEAR);
    GeometryEdge eL3cd = new GeometryLine("eL3cd", Mesh.BPV_FFF, vL3c, vL3d, ndivNotchY, Shapes.LINEAR);
    GeometryEdge eL3de = new GeometryLine("eL3de", Mesh.BPV_FFF, vL3d, vL3e, 1, Shapes.LINEAR);
    GeometryEdge eL3eg = new GeometryLine("eL3eg", Mesh.BPV_FFF, vL3e, vL3g, 1, Shapes.LINEAR);
    GeometryEdge eL3gh = new GeometryLine("eL3gh", Mesh.BPV_FFF, vL3g, vL3h, 1, Shapes.LINEAR);
    GeometryEdge eL3hf = new GeometryLine("eL3hf", Mesh.BPV_FFF, vL3h, vL3f, 1, Shapes.LINEAR);
    GeometryEdge eL4ab = new GeometryLine("eL4ab", Mesh.BPV_FFF, vL4a, vL4b, 1, Shapes.LINEAR);
    GeometryEdge eL4bc = new GeometryLine("eL4bc", Mesh.BPV_FFF, vL4b, vL4c, nCellsY, Shapes.LINEAR);
    GeometryEdge eL4cd = new GeometryLine("eL4cd", Mesh.BPV_FFF, vL4c, vL4d, ndivNotchY, Shapes.LINEAR);
    GeometryEdge eL4de = new GeometryLine("eL4de", Mesh.BPV_FFF, vL4d, vL4e, 1, Shapes.LINEAR);
    GeometryEdge eL5ab = new GeometryLine("eL5ab", Mesh.BPV_FFF, vL5a, vL5b, 1, Shapes.LINEAR);
    GeometryEdge eL5bc = new GeometryLine("eL5bc", Mesh.BPV_FFF, vL5b, vL5c, nCellsY, Shapes.LINEAR);
    GeometryEdge eL5cd = new GeometryLine("eL5cd", Mesh.BPV_FFF, vL5c, vL5d, ndivNotchY, Shapes.LINEAR);
    GeometryEdge eL5de = new GeometryLine("eL5de", Mesh.BPV_FFF, vL5d, vL5e, 1, Shapes.LINEAR);
    GeometryEdge eL6ab = new GeometryLine("eL6ab", Mesh.BPV_FFF, vL6a, vL6b, 1, Shapes.LINEAR);
    GeometryEdge eL6bc = new GeometryLine("eL6bc", Mesh.BPV_FFF, vL6b, vL6c, nCellsY, Shapes.LINEAR);
    GeometryEdge eL6cd = new GeometryLine("eL6cd", Mesh.BPV_FFF, vL6c, vL6d, ndivNotchY, Shapes.LINEAR);
    GeometryEdge eL6de = new GeometryLine("eL6de", Mesh.BPV_FFF, vL6d, vL6e, 1, Shapes.LINEAR);
    GeometryEdge eL6eg = new GeometryLine("eL6eg", Mesh.BPV_FFF, vL6e, vL6g, 1, Shapes.LINEAR);
    GeometryEdge eL6gh = new GeometryLine("eL6gh", Mesh.BPV_FFF, vL6g, vL6h, 1, Shapes.LINEAR);
    GeometryEdge eL6hf = new GeometryLine("eL6hf", Mesh.BPV_FFF, vL6h, vL6f, 1, Shapes.LINEAR);
    GeometryEdge eL7ab = new GeometryLine("eL7ab", Mesh.BPV_FFF, vL7a, vL7b, 1, Shapes.LINEAR);
    GeometryEdge eL7bc = new GeometryLine("eL7bc", Mesh.BPV_FFF, vL7b, vL7c, nCellsY, Shapes.LINEAR);
    GeometryEdge eL7cd = new GeometryLine("eL7cd", Mesh.BPV_FFF, vL7c, vL7d, ndivNotchY, Shapes.LINEAR);
    GeometryEdge eL7de = new GeometryLine("eL7de", Mesh.BPV_FFF, vL7d, vL7e, 1, Shapes.LINEAR);
    GeometryEdge eL7ef = new GeometryLine("eL7ef", Mesh.BPV_FFF, vL7e, vL7f, 1, Shapes.LINEAR);
    GeometryEdge eL8ab = new GeometryLine("eL8ab", Mesh.BPV_FFF, vL8a, vL8b, 1, Shapes.LINEAR);
    GeometryEdge eL8bc = new GeometryLine("eL8bc", Mesh.BPV_FFF, vL8b, vL8c, nCellsY, Shapes.LINEAR);
    GeometryEdge eL8cd = new GeometryLine("eL8cd", Mesh.BPV_FFF, vL8c, vL8d, ndivNotchY, Shapes.LINEAR);
    GeometryEdge eL8de = new GeometryLine("eL8de", Mesh.BPV_FFF, vL8d, vL8e, 1, Shapes.LINEAR);
    GeometryEdge eL8ef = new GeometryLine("eL8ef", Mesh.BPV_FFF, vL8e, vL8f, 1, Shapes.LINEAR);
    edgesGeometry.add(eL1ab);
    edgesGeometry.add(eL1bc);
    edgesGeometry.add(eL1cd);
    edgesGeometry.add(eL1de);
    edgesGeometry.add(eL1ef);
    edgesGeometry.add(eL2ab);
    edgesGeometry.add(eL2bc);
    edgesGeometry.add(eL2cd);
    edgesGeometry.add(eL2de);
    edgesGeometry.add(eL2ef);
    edgesGeometry.add(eL3ab);
    edgesGeometry.add(eL3bc);
    edgesGeometry.add(eL3cd);
    edgesGeometry.add(eL3de);
    edgesGeometry.add(eL3eg);
    edgesGeometry.add(eL3gh);
    edgesGeometry.add(eL3hf);
    edgesGeometry.add(eL4ab);
    edgesGeometry.add(eL4bc);
    edgesGeometry.add(eL4cd);
    edgesGeometry.add(eL4de);
    edgesGeometry.add(eL5ab);
    edgesGeometry.add(eL5bc);
    edgesGeometry.add(eL5cd);
    edgesGeometry.add(eL5de);
    edgesGeometry.add(eL6ab);
    edgesGeometry.add(eL6bc);
    edgesGeometry.add(eL6cd);
    edgesGeometry.add(eL6de);
    edgesGeometry.add(eL6eg);
    edgesGeometry.add(eL6gh);
    edgesGeometry.add(eL6hf);
    edgesGeometry.add(eL7ab);
    edgesGeometry.add(eL7bc);
    edgesGeometry.add(eL7cd);
    edgesGeometry.add(eL7de);
    edgesGeometry.add(eL7ef);
    edgesGeometry.add(eL8ab);
    edgesGeometry.add(eL8bc);
    edgesGeometry.add(eL8cd);
    edgesGeometry.add(eL8de);
    edgesGeometry.add(eL8ef);

   GeometryEdge eRa12 = new GeometryLine("eRa12", Mesh.BPV_FFF, vR1a, vR2a, ndivXout, Shapes.LINEAR);
   GeometryEdge eRa23 = new GeometryLine("eRa23", Mesh.BPV_FFF, vR2a, vR3a, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRa34 = new GeometryLine("eRa34", Mesh.BPV_FFF, vR3a, vR4a, 1, Shapes.LINEAR);
   GeometryEdge eRa45 = new GeometryLine("eRa45", Mesh.BPV_FFF, vR4a, vR5a, 1, Shapes.LINEAR);
   GeometryEdge eRa56 = new GeometryLine("eRa56", Mesh.BPV_FFF, vR5a, vR6a, 1, Shapes.LINEAR);
   GeometryEdge eRa67 = new GeometryLine("eRa67", Mesh.BPV_FFF, vR6a, vR7a, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRa78 = new GeometryLine("eRa78", Mesh.BPV_FFF, vR7a, vR8a, ndivXout, Shapes.LINEAR);
   GeometryEdge eRb12 = new GeometryLine("eRb12", Mesh.BPV_FFF, vR1b, vR2b, ndivXout, Shapes.LINEAR);
   GeometryEdge eRb23 = new GeometryLine("eRb23", Mesh.BPV_FFF, vR2b, vR3b, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRb34 = new GeometryLine("eRb34", Mesh.BPV_FFF, vR3b, vR4b, 1, Shapes.LINEAR);
   GeometryEdge eRb45 = new GeometryLine("eRb45", Mesh.BPV_FFF, vR4b, vR5b, 1, Shapes.LINEAR);
   GeometryEdge eRb56 = new GeometryLine("eRb56", Mesh.BPV_FFF, vR5b, vR6b, 1, Shapes.LINEAR);
   GeometryEdge eRb67 = new GeometryLine("eRb67", Mesh.BPV_FFF, vR6b, vR7b, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRb78 = new GeometryLine("eRb78", Mesh.BPV_FFF, vR7b, vR8b, ndivXout, Shapes.LINEAR);
   GeometryEdge eRc12 = new GeometryLine("eRc12", Mesh.BPV_FFF, vR1c, vR2c, ndivXout, Shapes.LINEAR);
   GeometryEdge eRc23 = new GeometryLine("eRc23", Mesh.BPV_FFF, vR2c, vR3c, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRc34 = new GeometryLine("eRc34", Mesh.BPV_FFF, vR3c, vR4c, 1, Shapes.LINEAR);
   GeometryEdge eRc45 = new GeometryLine("eRc45", Mesh.BPV_FFF, vR4c, vR5c, 1, Shapes.LINEAR);
   GeometryEdge eRc56 = new GeometryLine("eRc56", Mesh.BPV_FFF, vR5c, vR6c, 1, Shapes.LINEAR);
   GeometryEdge eRc67 = new GeometryLine("eRc67", Mesh.BPV_FFF, vR6c, vR7c, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRc78 = new GeometryLine("eRc78", Mesh.BPV_FFF, vR7c, vR8c, ndivXout, Shapes.LINEAR);
   GeometryEdge eRd12 = new GeometryLine("eRd12", Mesh.BPV_FFF, vR1d, vR2d, ndivXout, Shapes.LINEAR);
   GeometryEdge eRd23 = new GeometryLine("eRd23", Mesh.BPV_FFF, vR2d, vR3d, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRd34 = new GeometryLine("eRd34", Mesh.BPV_FFF, vR3d, vR4d, 1, Shapes.LINEAR);
   GeometryEdge eRd45 = new GeometryLine("eRd45", Mesh.BPV_FFF, vR4d, vR5d, 1, Shapes.LINEAR);
   GeometryEdge eRd56 = new GeometryLine("eRd56", Mesh.BPV_FFF, vR5d, vR6d, 1, Shapes.LINEAR);
   GeometryEdge eRd67 = new GeometryLine("eRd67", Mesh.BPV_FFF, vR6d, vR7d, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRd78 = new GeometryLine("eRd78", Mesh.BPV_FFF, vR7d, vR8d, ndivXout, Shapes.LINEAR);
   GeometryEdge eRe12 = new GeometryLine("eRe12", Mesh.BPV_FFF, vR1e, vR2e, ndivXout, Shapes.LINEAR);
   GeometryEdge eRe23 = new GeometryLine("eRe23", Mesh.BPV_FFF, vR2e, vR3e, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRe34 = new GeometryLine("eRe34", Mesh.BPV_FFF, vR3e, vR4e, 1, Shapes.LINEAR);
   GeometryEdge eRe45 = new GeometryLine("eRe45", Mesh.BPV_FFF, vR4e, vR5e, 1, Shapes.LINEAR);
   GeometryEdge eRe56 = new GeometryLine("eRe56", Mesh.BPV_FFF, vR5e, vR6e, 1, Shapes.LINEAR);
   GeometryEdge eRe67 = new GeometryLine("eRe67", Mesh.BPV_FFF, vR6e, vR7e, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRe78 = new GeometryLine("eRe78", Mesh.BPV_FFF, vR7e, vR8e, ndivXout, Shapes.LINEAR);
   GeometryEdge eRf12 = new GeometryLine("eRf12", Mesh.BPV_FFF, vR1f, vR2f, ndivXout, Shapes.LINEAR);
   GeometryEdge eRf23 = new GeometryLine("eRf23", Mesh.BPV_FFF, vR2f, vR3f, ndivXout, Shapes.LINEAR);
   GeometryEdge eRf67 = new GeometryLine("eRf67", Mesh.BPV_FFF, vR6f, vR7f, ndivXout, Shapes.LINEAR);
   GeometryEdge eRf78 = new GeometryLine("eRf78", Mesh.BPV_FFF, vR7f, vR8f, ndivXout, Shapes.LINEAR);
   GeometryEdge eRde2 = new GeometryLine("eRde2", Mesh.BPV_FFF, vR2d, vR2e, 1, Shapes.LINEAR);
   GeometryEdge eRed7 = new GeometryLine("eRed7", Mesh.BPV_FFF, vR7e, vR7d, 1, Shapes.LINEAR);
   edgesGeometry.add(eRa12);
   edgesGeometry.add(eRa23);
   edgesGeometry.add(eRa34);
   edgesGeometry.add(eRa45);
   edgesGeometry.add(eRa56);
   edgesGeometry.add(eRa67);
   edgesGeometry.add(eRa78);
   edgesGeometry.add(eRb12);
   edgesGeometry.add(eRb23);
   edgesGeometry.add(eRb34);
   edgesGeometry.add(eRb45);
   edgesGeometry.add(eRb56);
   edgesGeometry.add(eRb67);
   edgesGeometry.add(eRb78);
   edgesGeometry.add(eRc12);
   edgesGeometry.add(eRc23);
   edgesGeometry.add(eRc34);
   edgesGeometry.add(eRc45);
   edgesGeometry.add(eRc56);
   edgesGeometry.add(eRc67);
   edgesGeometry.add(eRc78);
   edgesGeometry.add(eRd12);
   edgesGeometry.add(eRd23);
   edgesGeometry.add(eRd34);
   edgesGeometry.add(eRd45);
   edgesGeometry.add(eRd56);
   edgesGeometry.add(eRd67);
   edgesGeometry.add(eRd78);
   edgesGeometry.add(eRe12);
   edgesGeometry.add(eRe23);
   edgesGeometry.add(eRe34);
   edgesGeometry.add(eRe45);
   edgesGeometry.add(eRe56);
   edgesGeometry.add(eRe67);
   edgesGeometry.add(eRe78);
   edgesGeometry.add(eRf12);
   edgesGeometry.add(eRf23);
   edgesGeometry.add(eRf67);
   edgesGeometry.add(eRf78);
   edgesGeometry.add(eRde2);
   edgesGeometry.add(eRed7);
   GeometryEdge eReg21 = new GeometryLine("eReg21", Mesh.BPV_FFF, vR2e, vR21g, 1, Shapes.LINEAR);
   GeometryEdge eRg213 = new GeometryLine("eRg213", Mesh.BPV_FFF, vR21g, vR3g, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRgh21 = new GeometryLine("eRgh21", Mesh.BPV_FFF, vR21g, vR21h, 1, Shapes.LINEAR);
   GeometryEdge eRh213 = new GeometryLine("eRh213", Mesh.BPV_FFF, vR21h, vR3h, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRhf21 = new GeometryLine("eRhf21", Mesh.BPV_FFF, vR21h, vR2f, 1, Shapes.LINEAR);
   GeometryEdge eReg61 = new GeometryLine("eReg61", Mesh.BPV_FFF, vR7e, vR61g, 1, Shapes.LINEAR);
   GeometryEdge eRg661 = new GeometryLine("eRg661", Mesh.BPV_FFF, vR6g, vR61g, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRgh61 = new GeometryLine("eRgh61", Mesh.BPV_FFF, vR61g, vR61h, 1, Shapes.LINEAR);
   GeometryEdge eRh661 = new GeometryLine("eRh661", Mesh.BPV_FFF, vR6h, vR61h, ndivXcenter, Shapes.LINEAR);
   GeometryEdge eRhf61 = new GeometryLine("eRhf61", Mesh.BPV_FFF, vR61h, vR7f, 1, Shapes.LINEAR);
   edgesGeometry.add(eReg21);
   edgesGeometry.add(eRg213);
   edgesGeometry.add(eRgh21);
   edgesGeometry.add(eRh213);
   edgesGeometry.add(eRhf21);
   edgesGeometry.add(eReg61);
   edgesGeometry.add(eRg661);
   edgesGeometry.add(eRgh61);
   edgesGeometry.add(eRh661);
   edgesGeometry.add(eRhf61);
   GeometryEdge eR1ab = new GeometryLine("eR1ab", Mesh.BPV_FFF, vR1a, vR1b, 1, Shapes.LINEAR);
   GeometryEdge eR1bc = new GeometryLine("eR1bc", Mesh.BPV_FFF, vR1b, vR1c, nCellsY, Shapes.LINEAR);
   GeometryEdge eR1cd = new GeometryLine("eR1cd", Mesh.BPV_FFF, vR1c, vR1d, ndivNotchY, Shapes.LINEAR);
   GeometryEdge eR1de = new GeometryLine("eR1de", Mesh.BPV_FFF, vR1d, vR1e, 1, Shapes.LINEAR);
   GeometryEdge eR1ef = new GeometryLine("eR1ef", Mesh.BPV_FFF, vR1e, vR1f, 1, Shapes.LINEAR);
   GeometryEdge eR2ab = new GeometryLine("eR2ab", Mesh.BPV_FFF, vR2a, vR2b, 1, Shapes.LINEAR);
   GeometryEdge eR2bc = new GeometryLine("eR2bc", Mesh.BPV_FFF, vR2b, vR2c, nCellsY, Shapes.LINEAR);
   GeometryEdge eR2cd = new GeometryLine("eR2cd", Mesh.BPV_FFF, vR2c, vR2d, ndivNotchY, Shapes.LINEAR);
   GeometryEdge eR2de = new GeometryLine("eR2de", Mesh.BPV_FFF, vR2d, vR2e, 1, Shapes.LINEAR);
   GeometryEdge eR2ef = new GeometryLine("eR2ef", Mesh.BPV_FFF, vR2e, vR2f, 1, Shapes.LINEAR);
   GeometryEdge eR3ab = new GeometryLine("eR3ab", Mesh.BPV_FFF, vR3a, vR3b, 1, Shapes.LINEAR);
   GeometryEdge eR3bc = new GeometryLine("eR3bc", Mesh.BPV_FFF, vR3b, vR3c, nCellsY, Shapes.LINEAR);
   GeometryEdge eR3cd = new GeometryLine("eR3cd", Mesh.BPV_FFF, vR3c, vR3d, ndivNotchY, Shapes.LINEAR);
   GeometryEdge eR3de = new GeometryLine("eR3de", Mesh.BPV_FFF, vR3d, vR3e, 1, Shapes.LINEAR);
   GeometryEdge eR3eg = new GeometryLine("eR3eg", Mesh.BPV_FFF, vR3e, vR3g, 1, Shapes.LINEAR);
   GeometryEdge eR3gh = new GeometryLine("eR3gh", Mesh.BPV_FFF, vR3g, vR3h, 1, Shapes.LINEAR);
   GeometryEdge eR3hf = new GeometryLine("eR3hf", Mesh.BPV_FFF, vR3h, vR3f, 1, Shapes.LINEAR);
   GeometryEdge eR4ab = new GeometryLine("eR4ab", Mesh.BPV_FFF, vR4a, vR4b, 1, Shapes.LINEAR);
   GeometryEdge eR4bc = new GeometryLine("eR4bc", Mesh.BPV_FFF, vR4b, vR4c, nCellsY, Shapes.LINEAR);
   GeometryEdge eR4cd = new GeometryLine("eR4cd", Mesh.BPV_FFF, vR4c, vR4d, ndivNotchY, Shapes.LINEAR);
   GeometryEdge eR4de = new GeometryLine("eR4de", Mesh.BPV_FFF, vR4d, vR4e, 1, Shapes.LINEAR);
   GeometryEdge eR5ab = new GeometryLine("eR5ab", Mesh.BPV_FFF, vR5a, vR5b, 1, Shapes.LINEAR);
   GeometryEdge eR5bc = new GeometryLine("eR5bc", Mesh.BPV_FFF, vR5b, vR5c, nCellsY, Shapes.LINEAR);
   GeometryEdge eR5cd = new GeometryLine("eR5cd", Mesh.BPV_FFF, vR5c, vR5d, ndivNotchY, Shapes.LINEAR);
   GeometryEdge eR5de = new GeometryLine("eR5de", Mesh.BPV_FFF, vR5d, vR5e, 1, Shapes.LINEAR);
   GeometryEdge eR6ab = new GeometryLine("eR6ab", Mesh.BPV_FFF, vR6a, vR6b, 1, Shapes.LINEAR);
   GeometryEdge eR6bc = new GeometryLine("eR6bc", Mesh.BPV_FFF, vR6b, vR6c, nCellsY, Shapes.LINEAR);
   GeometryEdge eR6cd = new GeometryLine("eR6cd", Mesh.BPV_FFF, vR6c, vR6d, ndivNotchY, Shapes.LINEAR);
   GeometryEdge eR6de = new GeometryLine("eR6de", Mesh.BPV_FFF, vR6d, vR6e, 1, Shapes.LINEAR);
   GeometryEdge eR6eg = new GeometryLine("eR6eg", Mesh.BPV_FFF, vR6e, vR6g, 1, Shapes.LINEAR);
   GeometryEdge eR6gh = new GeometryLine("eR6gh", Mesh.BPV_FFF, vR6g, vR6h, 1, Shapes.LINEAR);
   GeometryEdge eR6hf = new GeometryLine("eR6hf", Mesh.BPV_FFF, vR6h, vR6f, 1, Shapes.LINEAR);
   GeometryEdge eR7ab = new GeometryLine("eR7ab", Mesh.BPV_FFF, vR7a, vR7b, 1, Shapes.LINEAR);
   GeometryEdge eR7bc = new GeometryLine("eR7bc", Mesh.BPV_FFF, vR7b, vR7c, nCellsY, Shapes.LINEAR);
   GeometryEdge eR7cd = new GeometryLine("eR7cd", Mesh.BPV_FFF, vR7c, vR7d, ndivNotchY, Shapes.LINEAR);
   GeometryEdge eR7de = new GeometryLine("eR7de", Mesh.BPV_FFF, vR7d, vR7e, 1, Shapes.LINEAR);
   GeometryEdge eR7ef = new GeometryLine("eR7ef", Mesh.BPV_FFF, vR7e, vR7f, 1, Shapes.LINEAR);
   GeometryEdge eR8ab = new GeometryLine("eR8ab", Mesh.BPV_FFF, vR8a, vR8b, 1, Shapes.LINEAR);
   GeometryEdge eR8bc = new GeometryLine("eR8bc", Mesh.BPV_FFF, vR8b, vR8c, nCellsY, Shapes.LINEAR);
   GeometryEdge eR8cd = new GeometryLine("eR8cd", Mesh.BPV_FFF, vR8c, vR8d, ndivNotchY, Shapes.LINEAR);
   GeometryEdge eR8de = new GeometryLine("eR8de", Mesh.BPV_FFF, vR8d, vR8e, 1, Shapes.LINEAR);
   GeometryEdge eR8ef = new GeometryLine("eR8ef", Mesh.BPV_FFF, vR8e, vR8f, 1, Shapes.LINEAR);
   edgesGeometry.add(eR1ab);
   edgesGeometry.add(eR1bc);
   edgesGeometry.add(eR1cd);
   edgesGeometry.add(eR1de);
   edgesGeometry.add(eR1ef);
   edgesGeometry.add(eR2ab);
   edgesGeometry.add(eR2bc);
   edgesGeometry.add(eR2cd);
   edgesGeometry.add(eR2de);
   edgesGeometry.add(eR2ef);
   edgesGeometry.add(eR3ab);
   edgesGeometry.add(eR3bc);
   edgesGeometry.add(eR3cd);
   edgesGeometry.add(eR3de);
   edgesGeometry.add(eR3eg);
   edgesGeometry.add(eR3gh);
   edgesGeometry.add(eR3hf);
   edgesGeometry.add(eR4ab);
   edgesGeometry.add(eR4bc);
   edgesGeometry.add(eR4cd);
   edgesGeometry.add(eR4de);
   edgesGeometry.add(eR5ab);
   edgesGeometry.add(eR5bc);
   edgesGeometry.add(eR5cd);
   edgesGeometry.add(eR5de);
   edgesGeometry.add(eR6ab);
   edgesGeometry.add(eR6bc);
   edgesGeometry.add(eR6cd);
   edgesGeometry.add(eR6de);
   edgesGeometry.add(eR6eg);
   edgesGeometry.add(eR6gh);
   edgesGeometry.add(eR6hf);
   edgesGeometry.add(eR7ab);
   edgesGeometry.add(eR7bc);
   edgesGeometry.add(eR7cd);
   edgesGeometry.add(eR7de);
   edgesGeometry.add(eR7ef);
   edgesGeometry.add(eR8ab);
   edgesGeometry.add(eR8bc);
   edgesGeometry.add(eR8cd);
   edgesGeometry.add(eR8de);
   edgesGeometry.add(eR8ef);


    // ------------------------- boundary surfaces

    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();

    GeometrySurface sLab1 = new GeometrySurface("sLab1", Mesh.BPV_TTT, eLa12, eL1ab, eLb12, eL2ab, -1, +1, +1, -1);
    GeometrySurface sLab2 = new GeometrySurface("sLab2", Mesh.BPV_TTT, eLa23, eL2ab, eLb23, eL3ab, -1, +1, +1, -1);
    GeometrySurface sLab3 = new GeometrySurface("sLab3", Mesh.BPV_TTT, eLa34, eL3ab, eLb34, eL4ab, -1, +1, +1, -1);
    GeometrySurface sLab4 = new GeometrySurface("sLab4", Mesh.BPV_TTT, eLa45, eL4ab, eLb45, eL5ab, -1, +1, +1, -1);
    GeometrySurface sLab5 = new GeometrySurface("sLab5", Mesh.BPV_TTT, eLa56, eL5ab, eLb56, eL6ab, -1, +1, +1, -1);
    GeometrySurface sLab6 = new GeometrySurface("sLab6", Mesh.BPV_TTT, eLa67, eL6ab, eLb67, eL7ab, -1, +1, +1, -1);
    GeometrySurface sLab7 = new GeometrySurface("sLab7", Mesh.BPV_TTT, eLa78, eL7ab, eLb78, eL8ab, -1, +1, +1, -1);
    GeometrySurface sLbc1 = new GeometrySurface("sLbc1", Mesh.BPV_FFF, eLb12, eL1bc, eLc12, eL2bc, -1, +1, +1, -1);
    GeometrySurface sLbc2 = new GeometrySurface("sLbc2", Mesh.BPV_FFF, eLb23, eL2bc, eLc23, eL3bc, -1, +1, +1, -1);
    GeometrySurface sLbc3 = new GeometrySurface("sLbc3", Mesh.BPV_FFF, eLb34, eL3bc, eLc34, eL4bc, -1, +1, +1, -1);
    GeometrySurface sLbc4 = new GeometrySurface("sLbc4", Mesh.BPV_FFF, eLb45, eL4bc, eLc45, eL5bc, -1, +1, +1, -1);
    GeometrySurface sLbc5 = new GeometrySurface("sLbc5", Mesh.BPV_FFF, eLb56, eL5bc, eLc56, eL6bc, -1, +1, +1, -1);
    GeometrySurface sLbc6 = new GeometrySurface("sLbc6", Mesh.BPV_FFF, eLb67, eL6bc, eLc67, eL7bc, -1, +1, +1, -1);
    GeometrySurface sLbc7 = new GeometrySurface("sLbc7", Mesh.BPV_FFF, eLb78, eL7bc, eLc78, eL8bc, -1, +1, +1, -1);
    GeometrySurface sLcd1 = new GeometrySurface("sLcd1", Mesh.BPV_FFF, eLc12, eL1cd, eLd12, eL2cd, -1, +1, +1, -1);
    GeometrySurface sLcd2 = new GeometrySurface("sLcd2", Mesh.BPV_FFF, eLc23, eL2cd, eLd23, eL3cd, -1, +1, +1, -1);
    GeometrySurface sLcd3 = new GeometrySurface("sLcd3", Mesh.BPV_FFF, eLc34, eL3cd, eLd34, eL4cd, -1, +1, +1, -1);
    GeometrySurface sLcd5 = new GeometrySurface("sLcd5", Mesh.BPV_FFF, eLc56, eL5cd, eLd56, eL6cd, -1, +1, +1, -1);
    GeometrySurface sLcd6 = new GeometrySurface("sLcd6", Mesh.BPV_FFF, eLc67, eL6cd, eLd67, eL7cd, -1, +1, +1, -1);
    GeometrySurface sLcd7 = new GeometrySurface("sLcd7", Mesh.BPV_FFF, eLc78, eL7cd, eLd78, eL8cd, -1, +1, +1, -1);
    GeometrySurface sLde1 = new GeometrySurface("sLde1", Mesh.BPV_FFF, eLd12, eL1de, eLe12, eL2de, -1, +1, +1, -1);
    GeometrySurface sLde2 = new GeometrySurface("sLde2", Mesh.BPV_FFF, eLd23, eL2de, eLe23, eL3de, -1, +1, +1, -1);
    GeometrySurface sLde3 = new GeometrySurface("sLde3", Mesh.BPV_FFF, eLd34, eL3de, eLe34, eL4de, -1, +1, +1, -1);
    GeometrySurface sLde5 = new GeometrySurface("sLde5", Mesh.BPV_FFF, eLd56, eL5de, eLe56, eL6de, -1, +1, +1, -1);
    GeometrySurface sLde6 = new GeometrySurface("sLde6", Mesh.BPV_FFF, eLd67, eL6de, eLe67, eL7de, -1, +1, +1, -1);
    GeometrySurface sLde7 = new GeometrySurface("sLde7", Mesh.BPV_FFF, eLd78, eL7de, eLe78, eL8de, -1, +1, +1, -1);
    GeometrySurface sLef1 = new GeometrySurface("sLef1", Mesh.BPV_FFF, eLe12, eL1ef, eLf12, eL2ef, -1, +1, +1, -1);
    GeometrySurface sLef7 = new GeometrySurface("sLef7", Mesh.BPV_FFF, eLe78, eL7ef, eLf78, eL8ef, -1, +1, +1, -1);
    GeometrySurface sL21ef = new GeometrySurface("sL21ef", Mesh.BPV_FFF, eLeg21, eL2ef, eLhf21, eLgh21, -1, +1, -1, -1);
    GeometrySurface sL21eg = new GeometrySurface("sL21eg", Mesh.BPV_FFF, eLe23, eLeg21, eLg213, eL3eg, -1, +1, +1, -1);
    GeometrySurface sL21gh = new GeometrySurface("sL21gh", Mesh.BPV_FFF, eLg213, eLgh21, eLh213, eL3gh, -1, +1, +1, -1);
    GeometrySurface sL21hf = new GeometrySurface("sL21hf", Mesh.BPV_FFF, eLh213, eLhf21, eLf23, eL3hf, -1, +1, +1, -1);
    GeometrySurface sL61ef = new GeometrySurface("sL61ef", Mesh.BPV_FFF, eLeg61, eLgh61, eLhf61, eL7ef, +1, +1, +1, -1);
    GeometrySurface sL61eg = new GeometrySurface("sL61eg", Mesh.BPV_FFF, eLe67, eL6eg, eLg661, eLeg61, -1, +1, +1, -1);
    GeometrySurface sL61gh = new GeometrySurface("sL61gh", Mesh.BPV_FFF, eLg661, eL6gh, eLh661, eLgh61, -1, +1, +1, -1);
    GeometrySurface sL61hf = new GeometrySurface("sL61hf", Mesh.BPV_FFF, eLh661, eL6hf, eLf67, eLhf61, -1, +1, +1, -1);
    surfaceGeometry.add(sLab1);
    surfaceGeometry.add(sLab2);
    surfaceGeometry.add(sLab3);
    surfaceGeometry.add(sLab4);
    surfaceGeometry.add(sLab5);
    surfaceGeometry.add(sLab6);
    surfaceGeometry.add(sLab7);
    surfaceGeometry.add(sLbc1);
    surfaceGeometry.add(sLbc2);
    surfaceGeometry.add(sLbc3);
    surfaceGeometry.add(sLbc4);
    surfaceGeometry.add(sLbc5);
    surfaceGeometry.add(sLbc6);
    surfaceGeometry.add(sLbc7);
    surfaceGeometry.add(sLcd1);
    surfaceGeometry.add(sLcd2);
    surfaceGeometry.add(sLcd3);
    surfaceGeometry.add(sLcd5);
    surfaceGeometry.add(sLcd6);
    surfaceGeometry.add(sLcd7);
    surfaceGeometry.add(sLde1);
    surfaceGeometry.add(sLde2);
    surfaceGeometry.add(sLde3);
    surfaceGeometry.add(sLde5);
    surfaceGeometry.add(sLde6);
    surfaceGeometry.add(sLde7);
    surfaceGeometry.add(sLef1);
    surfaceGeometry.add(sLef7);
    surfaceGeometry.add(sL21ef);
    surfaceGeometry.add(sL21eg);
    surfaceGeometry.add(sL21gh);
    surfaceGeometry.add(sL21hf);
    surfaceGeometry.add(sL61ef);
    surfaceGeometry.add(sL61eg);
    surfaceGeometry.add(sL61gh);
    surfaceGeometry.add(sL61hf);
    
    GeometrySurface sRab1 = new GeometrySurface("sRab1", Mesh.BPV_FFF, eRa12, eR2ab, eRb12, eR1ab, +1, +1, -1, -1);
    GeometrySurface sRab2 = new GeometrySurface("sRab2", Mesh.BPV_FFF, eRa23, eR3ab, eRb23, eR2ab, +1, +1, -1, -1);
    GeometrySurface sRab3 = new GeometrySurface("sRab3", Mesh.BPV_FFF, eRa34, eR4ab, eRb34, eR3ab, +1, +1, -1, -1);
    GeometrySurface sRab4 = new GeometrySurface("sRab4", Mesh.BPV_FFF, eRa45, eR5ab, eRb45, eR4ab, +1, +1, -1, -1);
    GeometrySurface sRab5 = new GeometrySurface("sRab5", Mesh.BPV_FFF, eRa56, eR6ab, eRb56, eR5ab, +1, +1, -1, -1);
    GeometrySurface sRab6 = new GeometrySurface("sRab6", Mesh.BPV_FFF, eRa67, eR7ab, eRb67, eR6ab, +1, +1, -1, -1);
    GeometrySurface sRab7 = new GeometrySurface("sRab7", Mesh.BPV_FFF, eRa78, eR8ab, eRb78, eR7ab, +1, +1, -1, -1);
    GeometrySurface sRbc1 = new GeometrySurface("sRbc1", Mesh.BPV_FFF, eRb12, eR2bc, eRc12, eR1bc, +1, +1, -1, -1);
    GeometrySurface sRbc2 = new GeometrySurface("sRbc2", Mesh.BPV_FFF, eRb23, eR3bc, eRc23, eR2bc, +1, +1, -1, -1);
    GeometrySurface sRbc3 = new GeometrySurface("sRbc3", Mesh.BPV_FFF, eRb34, eR4bc, eRc34, eR3bc, +1, +1, -1, -1);
    GeometrySurface sRbc4 = new GeometrySurface("sRbc4", Mesh.BPV_FFF, eRb45, eR5bc, eRc45, eR4bc, +1, +1, -1, -1);
    GeometrySurface sRbc5 = new GeometrySurface("sRbc5", Mesh.BPV_FFF, eRb56, eR6bc, eRc56, eR5bc, +1, +1, -1, -1);
    GeometrySurface sRbc6 = new GeometrySurface("sRbc6", Mesh.BPV_FFF, eRb67, eR7bc, eRc67, eR6bc, +1, +1, -1, -1);
    GeometrySurface sRbc7 = new GeometrySurface("sRbc7", Mesh.BPV_FFF, eRb78, eR8bc, eRc78, eR7bc, +1, +1, -1, -1);
    GeometrySurface sRcd1 = new GeometrySurface("sRcd1", Mesh.BPV_FFF, eRc12, eR2cd, eRd12, eR1cd, +1, +1, -1, -1);
    GeometrySurface sRcd2 = new GeometrySurface("sRcd2", Mesh.BPV_FFF, eRc23, eR3cd, eRd23, eR2cd, +1, +1, -1, -1);
    GeometrySurface sRcd3 = new GeometrySurface("sRcd3", Mesh.BPV_FFF, eRc34, eR4cd, eRd34, eR3cd, +1, +1, -1, -1);
    GeometrySurface sRcd5 = new GeometrySurface("sRcd5", Mesh.BPV_FFF, eRc56, eR6cd, eRd56, eR5cd, +1, +1, -1, -1);
    GeometrySurface sRcd6 = new GeometrySurface("sRcd6", Mesh.BPV_FFF, eRc67, eR7cd, eRd67, eR6cd, +1, +1, -1, -1);
    GeometrySurface sRcd7 = new GeometrySurface("sRcd7", Mesh.BPV_FFF, eRc78, eR8cd, eRd78, eR7cd, +1, +1, -1, -1);
    GeometrySurface sRde1 = new GeometrySurface("sRde1", Mesh.BPV_FFF, eRd12, eR2de, eRe12, eR1de, +1, +1, -1, -1);
    GeometrySurface sRde2 = new GeometrySurface("sRde2", Mesh.BPV_FFF, eRd23, eR3de, eRe23, eR2de, +1, +1, -1, -1);
    GeometrySurface sRde3 = new GeometrySurface("sRde3", Mesh.BPV_FFF, eRd34, eR4de, eRe34, eR3de, +1, +1, -1, -1);
    GeometrySurface sRde5 = new GeometrySurface("sRde5", Mesh.BPV_FFF, eRd56, eR6de, eRe56, eR5de, +1, +1, -1, -1);
    GeometrySurface sRde6 = new GeometrySurface("sRde6", Mesh.BPV_FFF, eRd67, eR7de, eRe67, eR6de, +1, +1, -1, -1);
    GeometrySurface sRde7 = new GeometrySurface("sRde7", Mesh.BPV_FFF, eRd78, eR8de, eRe78, eR7de, +1, +1, -1, -1);
    GeometrySurface sRef1 = new GeometrySurface("sRef1", Mesh.BPV_FFF, eRe12, eR2ef, eRf12, eR1ef, +1, +1, -1, -1);
    GeometrySurface sRef7 = new GeometrySurface("sRef7", Mesh.BPV_FFF, eRe78, eR8ef, eRf78, eR7ef, +1, +1, -1, -1);
    GeometrySurface sR21ef = new GeometrySurface("sR21ef", Mesh.BPV_FFF, eReg21, eRgh21, eRhf21, eR2ef, +1, +1, +1, -1);
    GeometrySurface sR21eg = new GeometrySurface("sR21eg", Mesh.BPV_FFF, eRe23, eR3eg, eRg213, eReg21, +1, +1, -1, -1);
    GeometrySurface sR21gh = new GeometrySurface("sR21gh", Mesh.BPV_FFF, eRg213, eR3gh, eRh213, eRgh21, +1, +1, -1, -1);
    GeometrySurface sR21hf = new GeometrySurface("sR21hf", Mesh.BPV_FFF, eRh213, eR3hf, eRf23, eRhf21, +1, +1, -1, -1);
    GeometrySurface sR61ef = new GeometrySurface("sR61ef", Mesh.BPV_FFF, eReg61, eR7ef, eRhf61, eRgh61, -1, +1, -1, -1);
    GeometrySurface sR61eg = new GeometrySurface("sR61eg", Mesh.BPV_FFF, eRe67, eReg61, eRg661, eR6eg, +1, +1, -1, -1);
    GeometrySurface sR61gh = new GeometrySurface("sR61gh", Mesh.BPV_FFF, eRg661, eRgh61, eRh661, eR6gh, +1, +1, -1, -1);
    GeometrySurface sR61hf = new GeometrySurface("sR61hf", Mesh.BPV_FFF, eRh661, eRhf61, eRf67, eR6hf, +1, +1, -1, -1);
    surfaceGeometry.add(sRab1);
    surfaceGeometry.add(sRab2);
    surfaceGeometry.add(sRab3);
    surfaceGeometry.add(sRab4);
    surfaceGeometry.add(sRab5);
    surfaceGeometry.add(sRab6);
    surfaceGeometry.add(sRab7);
    surfaceGeometry.add(sRbc1);
    surfaceGeometry.add(sRbc2);
    surfaceGeometry.add(sRbc3);
    surfaceGeometry.add(sRbc4);
    surfaceGeometry.add(sRbc5);
    surfaceGeometry.add(sRbc6);
    surfaceGeometry.add(sRbc7);
    surfaceGeometry.add(sRcd1);
    surfaceGeometry.add(sRcd2);
    surfaceGeometry.add(sRcd3);
    surfaceGeometry.add(sRcd5);
    surfaceGeometry.add(sRcd6);
    surfaceGeometry.add(sRcd7);
    surfaceGeometry.add(sRde1);
    surfaceGeometry.add(sRde2);
    surfaceGeometry.add(sRde3);
    surfaceGeometry.add(sRde5);
    surfaceGeometry.add(sRde6);
    surfaceGeometry.add(sRde7);
    surfaceGeometry.add(sRef1);
    surfaceGeometry.add(sRef7);
    surfaceGeometry.add(sR21ef);
    surfaceGeometry.add(sR21eg);
    surfaceGeometry.add(sR21gh);
    surfaceGeometry.add(sR21hf);
    surfaceGeometry.add(sR61ef);
    surfaceGeometry.add(sR61eg);
    surfaceGeometry.add(sR61gh);
    surfaceGeometry.add(sR61hf);
    
    GeometrySurface sLR1ab = new GeometrySurface("sLR1ab", Mesh.BPV_FFF, eLR1a, eR1ab, eLR1b, eL1ab, +1, +1, -1, -1);
    GeometrySurface sLR1bc = new GeometrySurface("sLR1bc", Mesh.BPV_FFF, eLR1b, eR1bc, eLR1c, eL1bc, +1, +1, -1, -1);
    GeometrySurface sLR1cd = new GeometrySurface("sLR1cd", Mesh.BPV_FFF, eLR1c, eR1cd, eLR1d, eL1cd, +1, +1, -1, -1);
    GeometrySurface sLR1de = new GeometrySurface("sLR1de", Mesh.BPV_FFF, eLR1d, eR1de, eLR1e, eL1de, +1, +1, -1, -1);
    GeometrySurface sLR1ef = new GeometrySurface("sLR1ef", Mesh.BPV_FFF, eLR1e, eR1ef, eLR1f, eL1ef, +1, +1, -1, -1);
    GeometrySurface sLR8ab = new GeometrySurface("sLR8ab", Mesh.BPV_FFF, eLR8a, eL8ab, eLR8b, eR8ab, -1, +1, +1, -1);
    GeometrySurface sLR8bc = new GeometrySurface("sLR8bc", Mesh.BPV_FFF, eLR8b, eL8bc, eLR8c, eR8bc, -1, +1, +1, -1);
    GeometrySurface sLR8cd = new GeometrySurface("sLR8cd", Mesh.BPV_FFF, eLR8c, eL8cd, eLR8d, eR8cd, -1, +1, +1, -1);
    GeometrySurface sLR8de = new GeometrySurface("sLR8de", Mesh.BPV_FFF, eLR8d, eL8de, eLR8e, eR8de, -1, +1, +1, -1);
    GeometrySurface sLR8ef = new GeometrySurface("sLR8ef", Mesh.BPV_FFF, eLR8e, eL8ef, eLR8f, eR8ef, -1, +1, +1, -1);
    surfaceGeometry.add(sLR1ab);
    surfaceGeometry.add(sLR1bc);
    surfaceGeometry.add(sLR1cd);
    surfaceGeometry.add(sLR1de);
    surfaceGeometry.add(sLR1ef);
    surfaceGeometry.add(sLR8ab);
    surfaceGeometry.add(sLR8bc);
    surfaceGeometry.add(sLR8cd);
    surfaceGeometry.add(sLR8de);
    surfaceGeometry.add(sLR8ef);
    GeometrySurface sLR3hf = new GeometrySurface("sLR3hf", Mesh.BPV_FFF, eLR3h, eL3hf, eLR3f, eR3hf, -1, +1, +1, -1);
    GeometrySurface sLR3gh = new GeometrySurface("sLR3gh", Mesh.BPV_FFF, eLR3g, eL3gh, eLR3h, eR3gh, -1, +1, +1, -1);
    GeometrySurface sLR3eg = new GeometrySurface("sLR3eg", Mesh.BPV_FFF, eLR3e, eL3eg, eLR3g, eR3eg, -1, +1, +1, -1);
    GeometrySurface sLR3de = new GeometrySurface("sLR3de", Mesh.BPV_FFF, eLR3d, eL3de, eLR3e, eR3de, -1, +1, +1, -1);
    GeometrySurface sLR3cd = new GeometrySurface("sLR3cd", Mesh.BPV_FFF, eLR3c, eL3cd, eLR3d, eR3cd, -1, +1, +1, -1);
    GeometrySurface sLR6hf = new GeometrySurface("sLR6hf", Mesh.BPV_FFF, eLR6h, eR6hf, eLR6f, eL6hf, +1, +1, -1, -1);
    GeometrySurface sLR6gh = new GeometrySurface("sLR6gh", Mesh.BPV_FFF, eLR6g, eR6gh, eLR6h, eL6gh, +1, +1, -1, -1);
    GeometrySurface sLR6eg = new GeometrySurface("sLR6eg", Mesh.BPV_FFF, eLR6e, eR6eg, eLR6g, eL6eg, +1, +1, -1, -1);
    GeometrySurface sLR6de = new GeometrySurface("sLR6de", Mesh.BPV_FFF, eLR6d, eR6de, eLR6e, eL6de, +1, +1, -1, -1);
    GeometrySurface sLR6cd = new GeometrySurface("sLR6cd", Mesh.BPV_FFF, eLR6c, eR6cd, eLR6d, eL6cd, +1, +1, -1, -1);
    surfaceGeometry.add(sLR3hf);
    surfaceGeometry.add(sLR3gh);
    surfaceGeometry.add(sLR3eg);
    surfaceGeometry.add(sLR3de);
    surfaceGeometry.add(sLR3cd);
    surfaceGeometry.add(sLR6hf);
    surfaceGeometry.add(sLR6gh);
    surfaceGeometry.add(sLR6eg);
    surfaceGeometry.add(sLR6de);
    surfaceGeometry.add(sLR6cd);
    GeometrySurface sLR4de = new GeometrySurface("sLR4de", Mesh.BPV_FFF, eLR4d, eL4de, eLR4e, eR4de, -1, +1, +1, -1);
    GeometrySurface sLR4cd = new GeometrySurface("sLR4cd", Mesh.BPV_FFF, eLR4c, eL4cd, eLR4d, eR4cd, -1, +1, +1, -1);
    GeometrySurface sLR5de = new GeometrySurface("sLR5de", Mesh.BPV_FFF, eLR5d, eR5de, eLR5e, eL5de, +1, +1, -1, -1);
    GeometrySurface sLR5cd = new GeometrySurface("sLR5cd", Mesh.BPV_FFF, eLR5c, eR5cd, eLR5d, eL5cd, +1, +1, -1, -1);
    surfaceGeometry.add(sLR4de);
    surfaceGeometry.add(sLR4cd);
    surfaceGeometry.add(sLR5de);
    surfaceGeometry.add(sLR5cd);
    GeometrySurface sLRa12 = new GeometrySurface("sLRa12", Mesh.BPV_FFF, eLR1a, eLa12, eLR2a, eRa12, -1, +1, +1, -1);
    GeometrySurface sLRa23 = new GeometrySurface("sLRa23", Mesh.BPV_FFF, eLR2a, eLa23, eLR3a, eRa23, -1, +1, +1, -1);
    GeometrySurface sLRa34 = new GeometrySurface("sLRa34", Mesh.BPV_FFF, eLR3a, eLa34, eLR4a, eRa34, -1, +1, +1, -1);
    GeometrySurface sLRa45 = new GeometrySurface("sLRa45", Mesh.BPV_FFF, eLR4a, eLa45, eLR5a, eRa45, -1, +1, +1, -1);
    GeometrySurface sLRa56 = new GeometrySurface("sLRa56", Mesh.BPV_FFF, eLR5a, eLa56, eLR6a, eRa56, -1, +1, +1, -1);
    GeometrySurface sLRa67 = new GeometrySurface("sLRa67", Mesh.BPV_FFF, eLR6a, eLa67, eLR7a, eRa67, -1, +1, +1, -1);
    GeometrySurface sLRa78 = new GeometrySurface("sLRa78", Mesh.BPV_FFF, eLR7a, eLa78, eLR8a, eRa78, -1, +1, +1, -1);
    surfaceGeometry.add(sLRa12);
    surfaceGeometry.add(sLRa23);
    surfaceGeometry.add(sLRa34);
    surfaceGeometry.add(sLRa45);
    surfaceGeometry.add(sLRa56);
    surfaceGeometry.add(sLRa67);
    surfaceGeometry.add(sLRa78);
    GeometrySurface sLRf12 = new GeometrySurface("sLRf12", Mesh.BPV_FFF, eLR1f, eRf12, eLR2f, eLf12, +1, +1, -1, -1);
    GeometrySurface sLRf23 = new GeometrySurface("sLRf23", Mesh.BPV_FFF, eLR2f, eRf23, eLR3f, eLf23, +1, +1, -1, -1);
    GeometrySurface sLRf67 = new GeometrySurface("sLRf67", Mesh.BPV_FFF, eLR6f, eRf67, eLR7f, eLf67, +1, +1, -1, -1);
    GeometrySurface sLRf78 = new GeometrySurface("sLRf78", Mesh.BPV_FFF, eLR7f, eRf78, eLR8f, eLf78, +1, +1, -1, -1);
    GeometrySurface sLRe34 = new GeometrySurface("sLRe34", Mesh.BPV_FFF, eLR3e, eRe34, eLR4e, eLe34, +1, +1, -1, -1);
    GeometrySurface sLRe56 = new GeometrySurface("sLRe56", Mesh.BPV_FFF, eLR5e, eRe56, eLR6e, eLe56, +1, +1, -1, -1);
    GeometrySurface sLRc45 = new GeometrySurface("sLRc45", Mesh.BPV_FFF, eLR4c, eRc45, eLR5c, eLc45, +1, +1, -1, -1);
    surfaceGeometry.add(sLRf12);
    surfaceGeometry.add(sLRf23);
    surfaceGeometry.add(sLRf67);
    surfaceGeometry.add(sLRf78);
    surfaceGeometry.add(sLRe34);
    surfaceGeometry.add(sLRe56);
    surfaceGeometry.add(sLRc45);


    // ------------------------- internal surfaces that delimit a volume
    String internal = new String();
    GeometrySurface si4bc = new GeometrySurface("si4bc", eLR4b, eR4bc, eLR4c, eL4bc, +1, +1, -1, -1, internal);
    GeometrySurface si5bc = new GeometrySurface("si5bc", eLR5b, eL5bc, eLR5c, eR5bc, -1, +1, +1, -1, internal);
    GeometrySurface sib45 = new GeometrySurface("sib45", eLR4b, eLb45, eLR5b, eRb45, -1, +1, +1, -1, internal);
    surfaceGeometry.add(si4bc);
    surfaceGeometry.add(si5bc);
    surfaceGeometry.add(sib45);

    // ------------------------- volumes (to be discretized in cells) : a surface followed by its opposite

    ArrayList<GeometryVolume> volumeGeometry = new ArrayList<GeometryVolume>();
    GeometryVolume volumA = new GeometryVolume("volumA", si5bc, si4bc, sib45, sLRc45, sRbc4, sLbc4);

    volumeGeometry.add(volumA);
    // -------------------------

    BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry, volumeGeometry);
    bemMesh.add(boundaryI);

  } // ------------------------- end of:  setUpGeometryAndDiscretizationParameters
                                                  

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometrySurface> surfaceGeometry = bemMesh.get(0).getSurfaceGeometry();
    double force = f / (loadW * lz);
    double[] dload1 = new double[] { +1.0 * force, 0.0, 0.0 };
    double[] dload2 = new double[] { -1.0 * force, 0.0, 0.0 };
    BemLoadings.applyConstantLoad(dload1, Geometry.getGeometrySurface("sLR6gh", surfaceGeometry), model);
    BemLoadings.applyConstantLoad(dload2, Geometry.getGeometrySurface("sLR3gh", surfaceGeometry), model);

  }  // ------------------------ end setUpLoadings


  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    BemMesh.setParticularNodeBoundaryConditionAlongArbitraryLine(model, new IPoint3d(-0.25 * lx, -ly + span, 0.5 * lz),
        new IPoint3d(-0.25 * lx, -ly + span, -0.5 * lz), Mesh.BPV_TTF);
    BemMesh.setParticularNodeBoundaryConditionAlongArbitraryLine(model, new IPoint3d(+0.25 * lx, -ly + span, 0.5 * lz),
        new IPoint3d(+0.25 * lx, -ly + span, -0.5 * lz), Mesh.BPV_FTF);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-0.25 * lx, -ly + span, -0.5 * lz), Mesh.BPV_TTT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(+0.25 * lx, -ly + span, -0.5 * lz), Mesh.BPV_FTT);

  }  // ------------------------- end setParticularBoundaryConditions

  @Override
  public void activateParticularCells(BemModel model) {

    if (SolverPreDefinedModel.getProgressiveCellActivation()) {      //-- for progressive activation of cells

      //-- start region
      double tol = 0.001;
      double x1 = -0.5 * notchW - tol;
      double x2 = +0.5 * notchW + tol;
      double y1 = notchY - tol;
      double y2 = notchY + tol;
      double z1 = -0.5 * lz - tol;
      double z2 = +0.5 * lz + tol;

      for (int i = 0; i < model.getElementsList().size(); i++) {
        BemElement elem = (BemElement) model.getElementsList().get(i);

        if (elem.isInternal() && elem instanceof Bem3dCellWithEmbeddedDiscont) {
          int count = 0;
          ArrayList<ElementNode> initDiscontElemFace = new ArrayList<ElementNode>();

          for (int j = 0; j < elem.getIncidence().size(); j++) {
            IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();
            if (pt.getX() > x1 && pt.getX() < x2 && pt.getY() > y1 && pt.getY() < y2 && pt.getZ() > z1 && pt.getZ() < z2) {
              count++;
              initDiscontElemFace.add(elem.getIncidence().get(j));
            }

            if (count > 3) {    // min. 4 points to compose a face of hexahedral cell
              elem.setActive(true);
              for (int k = 0; k < elem.getIncidence().size(); k++) {
                ((BemNode) elem.getIncidence().get(k).getNode()).setActive(true);
              }
              ((Bem3dCellWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialFace(initDiscontElemFace);
              initDiscontElemFace.clear();
            }
          }
        }
      }
      
    } else {         //-- for activation of all cells non progressively

      for (int i = 0; i < model.getElementsList().size(); i++) {
        BemElement elem = (BemElement) model.getElementsList().get(i);

        if (elem.isInternal() && elem instanceof Bem3dCellWithEmbeddedDiscont) {
          int count = 0;
          ArrayList<ElementNode> initDiscontElemFace = new ArrayList<ElementNode>();

          double bottonZCoord = 1E+100;
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            if (elem.getIncidence().get(j).getNode().getPoint().getY() < bottonZCoord) {
              bottonZCoord = elem.getIncidence().get(j).getNode().getPoint().getY();
            }
          }

          for (int j = 0; j < elem.getIncidence().size(); j++) {
            IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();

            if ((pt.getY() > bottonZCoord - 0.00001) && (pt.getY() < bottonZCoord + 0.00001) ) {
              count++;
              initDiscontElemFace.add(elem.getIncidence().get(j));
            }

            if (count > 3) {    // min. 4 points to compose a face of hexahedral cell
              elem.setActive(true);
              for (int k = 0; k < elem.getIncidence().size(); k++) {
                ((BemNode) elem.getIncidence().get(k).getNode()).setActive(true);
              }
              ((Bem3dCellWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialFace(initDiscontElemFace);
              initDiscontElemFace.clear();
            }
          }
        }
      }
    }  // -- end if-else
    
  }  // ------------------------- end activateParticularCells


  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }
    return false;
  }

  
}  // ======================================================================  end of class BemCsda3DAreiasBelytschko2005
