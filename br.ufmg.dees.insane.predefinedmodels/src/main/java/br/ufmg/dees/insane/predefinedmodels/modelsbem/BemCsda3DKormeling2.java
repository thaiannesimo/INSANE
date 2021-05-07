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

/** /** This class represents a three point bending problem of a Notched beam.
 *  Reference: Kormeling, H. A., Reinhardt H. W. (1983) Determination of the 
 *             fracture energy of normal concrete and epoxy modified concrete, 
 *             Tech. Report 5-83-18, Department of Civil Engineering,
 *             Delft University of Technology, Netherland.
 *  OBS: domain discretization NOT in contact with the contour.  
 * */
public class BemCsda3DKormeling2 extends BemModelInstance {

  private static double dE = 20000.0;
  private static double dNu = 0.2;
  private static double ft = 2.40;
  private static double gf = 0.113;

  private static Double lx = 450.0;    // -- total length of beam
  private static Double ly = 100.0;    // -- hight
  private static Double lz = 100.0;    // -- thickness
  private static Double notchToDiv = 50.0;  // -- horizontal distance from notch to subdivision line
  private static Double notchW = 5.0;       // -- central notch width
  private static Double notchA = 50.0;      // -- notch hight
  private static Double loadW = 5.0;        // -- central load width

  private static int nunFactlessElemXborder = 3;   //-- num. elem. dir. x, between border and subdivision line
  private static int nunFactlessElemXcenter = 2;   //-- num. elem. dir. x, between subdivision line and notch
  private static int nunFactorlessElemAlongW = 1;  //-- num. elem. dir. x, in the notch
  private static int nunFactorlessElementsY = 4;   //-- num. elem. dir. y, from notch top to beam top
  private static int nunFactorlessElementsA = 3;   //-- num. elem. dir. y, from notch bottom to notch top
  private static int nunFactorlessElementsZ = 6;  
  private static double lengthYdiv = ly * nunFactorlessElementsA / (nunFactorlessElementsA + nunFactorlessElementsY);

  private static Double strip = 3.0;     //-- central strip width
  private static Double gapYtop = 0.1;  //-- distance between discretized domain and top of the beam > 0.0
  private static Double gapYbot = 0.1;  //-- distance between discretized domain and top of the notch > 0.0
  private static Double gapZ = 0.1;     //-- distance between discretized domain and the lateral of the beam > 0.0
  private static int nCellsY = 14;  
  private static int nCellsZ = 10;
  
  private static Double[] dispCtrlParameters = new Double[] { 22., 2., -0.6 };

  private static Double q = 1.0;
  
  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "x" + lx.intValue() + "y" + ly.intValue() + "z" + lz.intValue());
    setFactorLessCode("" + nunFactlessElemXborder + nunFactlessElemXcenter + nunFactorlessElementsY + nunFactorlessElementsZ);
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

    // ------------------------- corner points (vertices)

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();
    
    GeometryCorner vRB1 = new GeometryCorner("vRB1", Mesh.BPV_FFF, new IPoint3d(0.0, 0.0, 0.5 * +lz));
    GeometryCorner vLB1 = new GeometryCorner("vLB1", Mesh.BPV_FFF, new IPoint3d(0.0, 0.0, 0.5 * -lz));
    GeometryCorner vRT1 = new GeometryCorner("vRT1", Mesh.BPV_FFF, new IPoint3d(0.0, ly, 0.5 * +lz));
    GeometryCorner vLT1 = new GeometryCorner("vLT1", Mesh.BPV_FFF, new IPoint3d(0.0, ly, 0.5 * -lz));
    GeometryCorner vRM1 = new GeometryCorner("vRM1", Mesh.BPV_FFF, new IPoint3d(0.0, lengthYdiv, 0.5 * +lz));
    GeometryCorner vLM1 = new GeometryCorner("vLM1", Mesh.BPV_FFF, new IPoint3d(0.0, lengthYdiv, 0.5 * -lz));

    GeometryCorner vRB2 = new GeometryCorner("vRB2", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx - notchW) - notchToDiv, 0.0, 0.5 * +lz));
    GeometryCorner vLB2 = new GeometryCorner("vLB2", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx - notchW) - notchToDiv, 0.0, 0.5 * -lz));
    GeometryCorner vRT2 = new GeometryCorner("vRT2", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx - notchW) - notchToDiv, ly, 0.5 * +lz));
    GeometryCorner vLT2 = new GeometryCorner("vLT2", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx - notchW) - notchToDiv, ly, 0.5 * -lz));
    GeometryCorner vRM2 = new GeometryCorner("vRM2", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx - notchW) - notchToDiv, lengthYdiv, 0.5 * +lz));
    GeometryCorner vLM2 = new GeometryCorner("vLM2", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx - notchW) - notchToDiv, lengthYdiv, 0.5 * -lz));    
    
    GeometryCorner vRB3 = new GeometryCorner("vRB3", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx - notchW), 0.0, 0.5 * +lz));
    GeometryCorner vLB3 = new GeometryCorner("vLB3", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx - notchW), 0.0, 0.5 * -lz));
    GeometryCorner vRT3 = new GeometryCorner("vRT3", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx - loadW), ly, 0.5 * +lz));
    GeometryCorner vLT3 = new GeometryCorner("vLT3", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx - loadW), ly, 0.5 * -lz));
    GeometryCorner vRM3 = new GeometryCorner("vRM3", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx - notchW), notchA, 0.5 * +lz));
    GeometryCorner vLM3 = new GeometryCorner("vLM3", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx - notchW), notchA, 0.5 * -lz));

    GeometryCorner vRB4 = new GeometryCorner("vRB4", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx + notchW), 0.0, 0.5 * +lz));
    GeometryCorner vLB4 = new GeometryCorner("vLB4", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx + notchW), 0.0, 0.5 * -lz));
    GeometryCorner vRT4 = new GeometryCorner("vRT4", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx + loadW), ly, 0.5 * +lz));
    GeometryCorner vLT4 = new GeometryCorner("vLT4", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx + loadW), ly, 0.5 * -lz));
    GeometryCorner vRM4 = new GeometryCorner("vRM4", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx + notchW), notchA, 0.5 * +lz));
    GeometryCorner vLM4 = new GeometryCorner("vLM4", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx + notchW), notchA, 0.5 * -lz));

    GeometryCorner vRB5 = new GeometryCorner("vRB5", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx + notchW) + notchToDiv, 0.0, 0.5 * +lz));
    GeometryCorner vLB5 = new GeometryCorner("vLB5", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx + notchW) + notchToDiv, 0.0, 0.5 * -lz));
    GeometryCorner vRT5 = new GeometryCorner("vRT5", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx + notchW) + notchToDiv, ly, 0.5 * +lz));
    GeometryCorner vLT5 = new GeometryCorner("vLT5", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx + notchW) + notchToDiv, ly, 0.5 * -lz));
    GeometryCorner vRM5 = new GeometryCorner("vRM5", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx + notchW) + notchToDiv, lengthYdiv, 0.5 * +lz));
    GeometryCorner vLM5 = new GeometryCorner("vLM5", Mesh.BPV_FFF, new IPoint3d(0.5 * (lx + notchW) + notchToDiv, lengthYdiv, 0.5 * -lz));
    
    GeometryCorner vRB6 = new GeometryCorner("vRB6", Mesh.BPV_FFF, new IPoint3d(lx, 0.0, 0.5 * +lz));
    GeometryCorner vLB6 = new GeometryCorner("vLB6", Mesh.BPV_FFF, new IPoint3d(lx, 0.0, 0.5 * -lz));
    GeometryCorner vRT6 = new GeometryCorner("vRT6", Mesh.BPV_FFF, new IPoint3d(lx, ly, 0.5 * +lz));
    GeometryCorner vLT6 = new GeometryCorner("vLT6", Mesh.BPV_FFF, new IPoint3d(lx, ly, 0.5 * -lz));
    GeometryCorner vRM6 = new GeometryCorner("vRM6", Mesh.BPV_FFF, new IPoint3d(lx, lengthYdiv, 0.5 * +lz));
    GeometryCorner vLM6 = new GeometryCorner("vLM6", Mesh.BPV_FFF, new IPoint3d(lx, lengthYdiv, 0.5 * -lz));

    GeometryCorner viRB1 = new GeometryCorner("viRB1", new IPoint3d(0.5 * (lx - strip), notchA + gapYbot, 0.5 * lz - gapZ));
    GeometryCorner viLB1 = new GeometryCorner("viLB1", new IPoint3d(0.5 * (lx - strip), notchA + gapYbot, -0.5 * lz + gapZ));
    GeometryCorner viRT1 = new GeometryCorner("viRT1", new IPoint3d(0.5 * (lx - strip), ly - gapYtop, 0.5 * lz - gapZ));
    GeometryCorner viLT1 = new GeometryCorner("viLT1", new IPoint3d(0.5 * (lx - strip), ly - gapYtop, -0.5 * lz + gapZ));
    GeometryCorner viRB2 = new GeometryCorner("viRB2", new IPoint3d(0.5 * (lx + strip), notchA + gapYbot, 0.5 * lz - gapZ));
    GeometryCorner viLB2 = new GeometryCorner("viLB2", new IPoint3d(0.5 * (lx + strip), notchA + gapYbot, -0.5 * lz + gapZ));
    GeometryCorner viRT2 = new GeometryCorner("viRT2", new IPoint3d(0.5 * (lx + strip), ly - gapYtop, 0.5 * lz - gapZ));
    GeometryCorner viLT2 = new GeometryCorner("viLT2", new IPoint3d(0.5 * (lx + strip), ly - gapYtop, -0.5 * lz + gapZ));
    
    cornersGeometry.add(vRB1);
    cornersGeometry.add(vLB1);
    cornersGeometry.add(vLT1);
    cornersGeometry.add(vRT1);
    cornersGeometry.add(vLM1);
    cornersGeometry.add(vRM1);
    cornersGeometry.add(vRB2);
    cornersGeometry.add(vLB2);
    cornersGeometry.add(vLT2);
    cornersGeometry.add(vRT2);
    cornersGeometry.add(vLM2);
    cornersGeometry.add(vRM2);
    cornersGeometry.add(vRB3);
    cornersGeometry.add(vLB3);
    cornersGeometry.add(vLT3);
    cornersGeometry.add(vRT3);
    cornersGeometry.add(vLM3);
    cornersGeometry.add(vRM3);
    cornersGeometry.add(vRB4);
    cornersGeometry.add(vLB4);
    cornersGeometry.add(vLT4);
    cornersGeometry.add(vRT4);
    cornersGeometry.add(vLM4);
    cornersGeometry.add(vRM4);
    cornersGeometry.add(vRB5);
    cornersGeometry.add(vLB5);
    cornersGeometry.add(vLT5);
    cornersGeometry.add(vRT5);
    cornersGeometry.add(vLM5);
    cornersGeometry.add(vRM5);
    cornersGeometry.add(vRB6);
    cornersGeometry.add(vLB6);
    cornersGeometry.add(vLT6);
    cornersGeometry.add(vRT6);
    cornersGeometry.add(vLM6);
    cornersGeometry.add(vRM6);
    cornersGeometry.add(viRB1);
    cornersGeometry.add(viLB1);
    cornersGeometry.add(viRT1);
    cornersGeometry.add(viLT1);
    cornersGeometry.add(viRB2);
    cornersGeometry.add(viLB2);
    cornersGeometry.add(viRT2);
    cornersGeometry.add(viLT2);
    
    // ------------------------- edges lines

    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    GeometryEdge eBlr1 = new GeometryLine("eBlr1", Mesh.BPV_FFF, vLB1, vRB1, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eMlr1 = new GeometryLine("eMlr1", Mesh.BPV_FFF, vLM1, vRM1, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eTlr1 = new GeometryLine("eTlr1", Mesh.BPV_FFF, vLT1, vRT1, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eRbm1 = new GeometryLine("eRbm1", Mesh.BPV_FFF, vRB1, vRM1, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eRmt1 = new GeometryLine("eRmt1", Mesh.BPV_FFF, vRM1, vRT1, nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge eLbm1 = new GeometryLine("eLbm1", Mesh.BPV_FFF, vLB1, vLM1, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eLmt1 = new GeometryLine("eLmt1", Mesh.BPV_FFF, vLM1, vLT1, nunFactorlessElementsY, Shapes.LINEAR);

    GeometryEdge eBlr2 = new GeometryLine("eBlr2", Mesh.BPV_FFF, vLB2, vRB2, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eMlr2 = new GeometryLine("eMlr2", Mesh.BPV_FFF, vLM2, vRM2, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eTlr2 = new GeometryLine("eTlr2", Mesh.BPV_FFF, vLT2, vRT2, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eRbm2 = new GeometryLine("eRbm2", Mesh.BPV_FFF, vRB2, vRM2, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eRmt2 = new GeometryLine("eRmt2", Mesh.BPV_FFF, vRM2, vRT2, nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge eLbm2 = new GeometryLine("eLbm2", Mesh.BPV_FFF, vLB2, vLM2, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eLmt2 = new GeometryLine("eLmt2", Mesh.BPV_FFF, vLM2, vLT2, nunFactorlessElementsY, Shapes.LINEAR);

    GeometryEdge eBlr3 = new GeometryLine("eBlr3", Mesh.BPV_FFF, vLB3, vRB3, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eMlr3 = new GeometryLine("eMlr3", Mesh.BPV_FFF, vLM3, vRM3, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eTlr3 = new GeometryLine("eTlr3", Mesh.BPV_FFF, vLT3, vRT3, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eRbm3 = new GeometryLine("eRbm3", Mesh.BPV_FFF, vRB3, vRM3, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eRmt3 = new GeometryLine("eRmt3", Mesh.BPV_FFF, vRM3, vRT3, nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge eLbm3 = new GeometryLine("eLbm3", Mesh.BPV_FFF, vLB3, vLM3, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eLmt3 = new GeometryLine("eLmt3", Mesh.BPV_FFF, vLM3, vLT3, nunFactorlessElementsY, Shapes.LINEAR);

    GeometryEdge eBlr4 = new GeometryLine("eBlr4", Mesh.BPV_FFF, vLB4, vRB4, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eMlr4 = new GeometryLine("eMlr4", Mesh.BPV_FFF, vLM4, vRM4, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eTlr4 = new GeometryLine("eTlr4", Mesh.BPV_FFF, vLT4, vRT4, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eRbm4 = new GeometryLine("eRbm4", Mesh.BPV_FFF, vRB4, vRM4, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eRmt4 = new GeometryLine("eRmt4", Mesh.BPV_FFF, vRM4, vRT4, nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge eLbm4 = new GeometryLine("eLbm4", Mesh.BPV_FFF, vLB4, vLM4, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eLmt4 = new GeometryLine("eLmt4", Mesh.BPV_FFF, vLM4, vLT4, nunFactorlessElementsY, Shapes.LINEAR);

    GeometryEdge eBlr5 = new GeometryLine("eBlr5", Mesh.BPV_FFF, vLB5, vRB5, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eMlr5 = new GeometryLine("eMlr5", Mesh.BPV_FFF, vLM5, vRM5, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eTlr5 = new GeometryLine("eTlr5", Mesh.BPV_FFF, vLT5, vRT5, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eRbm5 = new GeometryLine("eRbm5", Mesh.BPV_FFF, vRB5, vRM5, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eRmt5 = new GeometryLine("eRmt5", Mesh.BPV_FFF, vRM5, vRT5, nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge eLbm5 = new GeometryLine("eLbm5", Mesh.BPV_FFF, vLB5, vLM5, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eLmt5 = new GeometryLine("eLmt5", Mesh.BPV_FFF, vLM5, vLT5, nunFactorlessElementsY, Shapes.LINEAR);
    
    GeometryEdge eBlr6 = new GeometryLine("eBlr6", Mesh.BPV_FFF, vLB6, vRB6, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eMlr6 = new GeometryLine("eMlr6", Mesh.BPV_FFF, vLM6, vRM6, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eTlr6 = new GeometryLine("eTlr6", Mesh.BPV_FFF, vLT6, vRT6, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eRbm6 = new GeometryLine("eRbm6", Mesh.BPV_FFF, vRB6, vRM6, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eRmt6 = new GeometryLine("eRmt6", Mesh.BPV_FFF, vRM6, vRT6, nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge eLbm6 = new GeometryLine("eLbm6", Mesh.BPV_FFF, vLB6, vLM6, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eLmt6 = new GeometryLine("eLmt6", Mesh.BPV_FFF, vLM6, vLT6, nunFactorlessElementsY, Shapes.LINEAR);
    
    GeometryEdge eRB12 = new GeometryLine("eRB12", Mesh.BPV_FFF, vRB1, vRB2, nunFactlessElemXborder, Shapes.LINEAR);
    GeometryEdge eRB23 = new GeometryLine("eRB23", Mesh.BPV_FFF, vRB2, vRB3, nunFactlessElemXcenter, Shapes.LINEAR);
    GeometryEdge eRB45 = new GeometryLine("eRB45", Mesh.BPV_FFF, vRB4, vRB5, nunFactlessElemXcenter, Shapes.LINEAR);
    GeometryEdge eRB56 = new GeometryLine("eRB56", Mesh.BPV_FFF, vRB5, vRB6, nunFactlessElemXborder, Shapes.LINEAR);
    
    GeometryEdge eRT12 = new GeometryLine("eRT12", Mesh.BPV_FFF, vRT1, vRT2, nunFactlessElemXborder, Shapes.LINEAR);
    GeometryEdge eRT23 = new GeometryLine("eRT23", Mesh.BPV_FFF, vRT2, vRT3, nunFactlessElemXcenter, Shapes.LINEAR);
    GeometryEdge eRT34 = new GeometryLine("eRT34", Mesh.BPV_FFF, vRT3, vRT4, nunFactorlessElemAlongW, Shapes.LINEAR);
    GeometryEdge eRT45 = new GeometryLine("eRT45", Mesh.BPV_FFF, vRT4, vRT5, nunFactlessElemXcenter, Shapes.LINEAR);
    GeometryEdge eRT56 = new GeometryLine("eRT56", Mesh.BPV_FFF, vRT5, vRT6, nunFactlessElemXborder, Shapes.LINEAR);
    
    GeometryEdge eLB12 = new GeometryLine("eLB12", Mesh.BPV_FFF, vLB1, vLB2, nunFactlessElemXborder, Shapes.LINEAR);
    GeometryEdge eLB23 = new GeometryLine("eLB23", Mesh.BPV_FFF, vLB2, vLB3, nunFactlessElemXcenter, Shapes.LINEAR);
    GeometryEdge eLB45 = new GeometryLine("eLB45", Mesh.BPV_FFF, vLB4, vLB5, nunFactlessElemXcenter, Shapes.LINEAR);
    GeometryEdge eLB56 = new GeometryLine("eLB56", Mesh.BPV_FFF, vLB5, vLB6, nunFactlessElemXborder, Shapes.LINEAR);    

    GeometryEdge eLT12 = new GeometryLine("eLT12", Mesh.BPV_FFF, vLT1, vLT2, nunFactlessElemXborder, Shapes.LINEAR);
    GeometryEdge eLT23 = new GeometryLine("eLT23", Mesh.BPV_FFF, vLT2, vLT3, nunFactlessElemXcenter, Shapes.LINEAR);
    GeometryEdge eLT34 = new GeometryLine("eLT34", Mesh.BPV_FFF, vLT3, vLT4, nunFactorlessElemAlongW, Shapes.LINEAR);
    GeometryEdge eLT45 = new GeometryLine("eLT45", Mesh.BPV_FFF, vLT4, vLT5, nunFactlessElemXcenter, Shapes.LINEAR);
    GeometryEdge eLT56 = new GeometryLine("eLT56", Mesh.BPV_FFF, vLT5, vLT6, nunFactlessElemXborder, Shapes.LINEAR);    

    GeometryEdge eRM12 = new GeometryLine("eRM12", Mesh.BPV_FFF, vRM1, vRM2, nunFactlessElemXborder, Shapes.LINEAR);
    GeometryEdge eRM23 = new GeometryLine("eRM23", Mesh.BPV_FFF, vRM2, vRM3, nunFactlessElemXcenter, Shapes.LINEAR);
    GeometryEdge eRM34 = new GeometryLine("eRM34", Mesh.BPV_FFF, vRM3, vRM4, nunFactorlessElemAlongW, Shapes.LINEAR);
    GeometryEdge eRM45 = new GeometryLine("eRM45", Mesh.BPV_FFF, vRM4, vRM5, nunFactlessElemXcenter, Shapes.LINEAR);
    GeometryEdge eRM56 = new GeometryLine("eRM56", Mesh.BPV_FFF, vRM5, vRM6, nunFactlessElemXborder, Shapes.LINEAR);
    
    GeometryEdge eLM12 = new GeometryLine("eLM12", Mesh.BPV_FFF, vLM1, vLM2, nunFactlessElemXborder, Shapes.LINEAR);
    GeometryEdge eLM23 = new GeometryLine("eLM23", Mesh.BPV_FFF, vLM2, vLM3, nunFactlessElemXcenter, Shapes.LINEAR);
    GeometryEdge eLM34 = new GeometryLine("eLM34", Mesh.BPV_FFF, vLM3, vLM4, nunFactorlessElemAlongW, Shapes.LINEAR);
    GeometryEdge eLM45 = new GeometryLine("eLM45", Mesh.BPV_FFF, vLM4, vLM5, nunFactlessElemXcenter, Shapes.LINEAR);
    GeometryEdge eLM56 = new GeometryLine("eLM56", Mesh.BPV_FFF, vLM5, vLM6, nunFactlessElemXborder, Shapes.LINEAR);
    
    GeometryEdge eiBlr1 = new GeometryLine("eiBlr1", viLB1, viRB1, nCellsZ, Shapes.LINEAR);
    GeometryEdge eiTlr1 = new GeometryLine("eiTlr1", viLT1, viRT1, nCellsZ, Shapes.LINEAR);
    GeometryEdge eiRbt1 = new GeometryLine("eiRbt1", viRB1, viRT1, nCellsY, Shapes.LINEAR);
    GeometryEdge eiLbt1 = new GeometryLine("eiLbt1", viLB1, viLT1, nCellsY, Shapes.LINEAR);
    GeometryEdge eiBlr2 = new GeometryLine("eiBlr2", viLB2, viRB2, nCellsZ, Shapes.LINEAR);
    GeometryEdge eiTlr2 = new GeometryLine("eiTlr2", viLT2, viRT2, nCellsZ, Shapes.LINEAR);
    GeometryEdge eiRbt2 = new GeometryLine("eiRbt2", viRB2, viRT2, nCellsY, Shapes.LINEAR);
    GeometryEdge eiLbt2 = new GeometryLine("eiLbt2", viLB2, viLT2, nCellsY, Shapes.LINEAR);    
    GeometryEdge eiRB12 = new GeometryLine("eiRB12", viRB1, viRB2, 1, Shapes.LINEAR);
    GeometryEdge eiRT12 = new GeometryLine("eiRT12", viRT1, viRT2, 1, Shapes.LINEAR);
    GeometryEdge eiLB12 = new GeometryLine("eiLB12", viLB1, viLB2, 1, Shapes.LINEAR);
    GeometryEdge eiLT12 = new GeometryLine("eiLT12", viLT1, viLT2, 1, Shapes.LINEAR);

    edgesGeometry.add(eBlr1);
    edgesGeometry.add(eMlr1);
    edgesGeometry.add(eTlr1);
    edgesGeometry.add(eRbm1);
    edgesGeometry.add(eRmt1);
    edgesGeometry.add(eLbm1);
    edgesGeometry.add(eLmt1);
    edgesGeometry.add(eBlr2);
    edgesGeometry.add(eMlr2);
    edgesGeometry.add(eTlr2);
    edgesGeometry.add(eRbm2);
    edgesGeometry.add(eRmt2);
    edgesGeometry.add(eLbm2);
    edgesGeometry.add(eLmt2);
    edgesGeometry.add(eBlr3);
    edgesGeometry.add(eMlr3);
    edgesGeometry.add(eTlr3);
    edgesGeometry.add(eRbm3);
    edgesGeometry.add(eRmt3);
    edgesGeometry.add(eLbm3);
    edgesGeometry.add(eLmt3);
    edgesGeometry.add(eBlr4);
    edgesGeometry.add(eMlr4);
    edgesGeometry.add(eTlr4);
    edgesGeometry.add(eRbm4);
    edgesGeometry.add(eRmt4);
    edgesGeometry.add(eLbm4);
    edgesGeometry.add(eLmt4);
    edgesGeometry.add(eBlr5);
    edgesGeometry.add(eMlr5);
    edgesGeometry.add(eTlr5);
    edgesGeometry.add(eRbm5);
    edgesGeometry.add(eRmt5);
    edgesGeometry.add(eLbm5);
    edgesGeometry.add(eLmt5);
    edgesGeometry.add(eBlr6);
    edgesGeometry.add(eMlr6);
    edgesGeometry.add(eTlr6);
    edgesGeometry.add(eRbm6);
    edgesGeometry.add(eRmt6);
    edgesGeometry.add(eLbm6);
    edgesGeometry.add(eLmt6);

    edgesGeometry.add(eRB12);
    edgesGeometry.add(eRB23);
    edgesGeometry.add(eRB45);
    edgesGeometry.add(eRB56);
    edgesGeometry.add(eRT12);
    edgesGeometry.add(eRT23);
    edgesGeometry.add(eRT34);
    edgesGeometry.add(eRT45);
    edgesGeometry.add(eRT56);
    edgesGeometry.add(eRM12);
    edgesGeometry.add(eRM23);
    edgesGeometry.add(eRM34);
    edgesGeometry.add(eRM45);
    edgesGeometry.add(eRM56);
    edgesGeometry.add(eLB12);
    edgesGeometry.add(eLB23);
    edgesGeometry.add(eLB45);
    edgesGeometry.add(eLB56);
    edgesGeometry.add(eLT12);
    edgesGeometry.add(eLT23);
    edgesGeometry.add(eLT34);
    edgesGeometry.add(eLT45);
    edgesGeometry.add(eLT56);
    edgesGeometry.add(eLM12);
    edgesGeometry.add(eLM23);
    edgesGeometry.add(eLM34);
    edgesGeometry.add(eLM45);
    edgesGeometry.add(eLM56);

    edgesGeometry.add(eiBlr1);
    edgesGeometry.add(eiTlr1);
    edgesGeometry.add(eiRbt1);
    edgesGeometry.add(eiLbt1);
    edgesGeometry.add(eiBlr2);
    edgesGeometry.add(eiTlr2);
    edgesGeometry.add(eiRbt2);
    edgesGeometry.add(eiLbt2);
    edgesGeometry.add(eiRB12);
    edgesGeometry.add(eiRT12);
    edgesGeometry.add(eiLB12);
    edgesGeometry.add(eiLT12);

    // ------------------------- boundary surfaces

    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();

    GeometrySurface s1B = new GeometrySurface("s1B", Mesh.BPV_FFF, eBlr1, eRbm1, eMlr1, eLbm1, +1, +1, -1, -1);
    GeometrySurface s1T = new GeometrySurface("s1T", Mesh.BPV_FFF, eMlr1, eRmt1, eTlr1, eLmt1, +1, +1, -1, -1);
    GeometrySurface s6B = new GeometrySurface("s6B", Mesh.BPV_FFF, eBlr6, eLbm6, eMlr6, eRbm6, -1, +1, +1, -1);
    GeometrySurface s6T = new GeometrySurface("s6T", Mesh.BPV_FFF, eMlr6, eLmt6, eTlr6, eRmt6, -1, +1, +1, -1);

    GeometrySurface sT12 = new GeometrySurface("sT12", Mesh.BPV_FFF, eRT12, eTlr2, eLT12, eTlr1, +1, -1, -1, +1);
    GeometrySurface sT23 = new GeometrySurface("sT23", Mesh.BPV_FFF, eRT23, eTlr3, eLT23, eTlr2, +1, -1, -1, +1);
    GeometrySurface sT34 = new GeometrySurface("sT34", Mesh.BPV_FFF, eRT34, eTlr4, eLT34, eTlr3, +1, -1, -1, +1);
    GeometrySurface sT45 = new GeometrySurface("sT45", Mesh.BPV_FFF, eRT45, eTlr5, eLT45, eTlr4, +1, -1, -1, +1);
    GeometrySurface sT56 = new GeometrySurface("sT56", Mesh.BPV_FFF, eRT56, eTlr6, eLT56, eTlr5, +1, -1, -1, +1);
    GeometrySurface sB12 = new GeometrySurface("sB12", Mesh.BPV_FFF, eRB12, eBlr1, eLB12, eBlr2, -1, -1, +1, +1);
    GeometrySurface sB23 = new GeometrySurface("sB23", Mesh.BPV_FFF, eRB23, eBlr2, eLB23, eBlr3, -1, -1, +1, +1);
    GeometrySurface sB45 = new GeometrySurface("sB45", Mesh.BPV_FFF, eRB45, eBlr4, eLB45, eBlr5, -1, -1, +1, +1);
    GeometrySurface sB56 = new GeometrySurface("sB56", Mesh.BPV_FFF, eRB56, eBlr5, eLB56, eBlr6, -1, -1, +1, +1);
    GeometrySurface sRT12 = new GeometrySurface("sRT12", Mesh.BPV_FFF, eRT12, eRmt1, eRM12, eRmt2, -1, -1, +1, +1);
    GeometrySurface sRT23 = new GeometrySurface("sRT23", Mesh.BPV_FFF, eRT23, eRmt2, eRM23, eRmt3, -1, -1, +1, +1);
    GeometrySurface sRT34 = new GeometrySurface("sRT34", Mesh.BPV_FFF, eRT34, eRmt3, eRM34, eRmt4, -1, -1, +1, +1);
    GeometrySurface sRT45 = new GeometrySurface("sRT45", Mesh.BPV_FFF, eRT45, eRmt4, eRM45, eRmt5, -1, -1, +1, +1);
    GeometrySurface sRT56 = new GeometrySurface("sRT56", Mesh.BPV_FFF, eRT56, eRmt5, eRM56, eRmt6, -1, -1, +1, +1);
    GeometrySurface sRB12 = new GeometrySurface("sRB12", Mesh.BPV_FFF, eRM12, eRbm1, eRB12, eRbm2, -1, -1, +1, +1);
    GeometrySurface sRB23 = new GeometrySurface("sRB23", Mesh.BPV_FFF, eRM23, eRbm2, eRB23, eRbm3, -1, -1, +1, +1);
    GeometrySurface sRB45 = new GeometrySurface("sRB45", Mesh.BPV_FFF, eRM45, eRbm4, eRB45, eRbm5, -1, -1, +1, +1);
    GeometrySurface sRB56 = new GeometrySurface("sRB56", Mesh.BPV_FFF, eRM56, eRbm5, eRB56, eRbm6, -1, -1, +1, +1);
    GeometrySurface sLT12 = new GeometrySurface("sLT12", Mesh.BPV_FFF, eLT12, eLmt2, eLM12, eLmt1, +1, -1, -1, +1);
    GeometrySurface sLT23 = new GeometrySurface("sLT23", Mesh.BPV_FFF, eLT23, eLmt3, eLM23, eLmt2, +1, -1, -1, +1);
    GeometrySurface sLT34 = new GeometrySurface("sLT34", Mesh.BPV_FFF, eLT34, eLmt4, eLM34, eLmt3, +1, -1, -1, +1);
    GeometrySurface sLT45 = new GeometrySurface("sLT45", Mesh.BPV_FFF, eLT45, eLmt5, eLM45, eLmt4, +1, -1, -1, +1);
    GeometrySurface sLT56 = new GeometrySurface("sLT56", Mesh.BPV_FFF, eLT56, eLmt6, eLM56, eLmt5, +1, -1, -1, +1);
    GeometrySurface sLB12 = new GeometrySurface("sLB12", Mesh.BPV_FFF, eLM12, eLbm2, eLB12, eLbm1, +1, -1, -1, +1);
    GeometrySurface sLB23 = new GeometrySurface("sLB23", Mesh.BPV_FFF, eLM23, eLbm3, eLB23, eLbm2, +1, -1, -1, +1);
    GeometrySurface sLB45 = new GeometrySurface("sLB45", Mesh.BPV_FFF, eLM45, eLbm5, eLB45, eLbm4, +1, -1, -1, +1);
    GeometrySurface sLB56 = new GeometrySurface("sLB56", Mesh.BPV_FFF, eLM56, eLbm6, eLB56, eLbm5, +1, -1, -1, +1);

    GeometrySurface s3B = new GeometrySurface("s3B", Mesh.BPV_FFF, eBlr3, eLbm3, eMlr3, eRbm3, -1, +1, +1, -1);
    GeometrySurface s4B = new GeometrySurface("s4B", Mesh.BPV_FFF, eBlr4, eRbm4, eMlr4, eLbm4, +1, +1, -1, -1);
    GeometrySurface sM34 = new GeometrySurface("sM34", Mesh.BPV_FFF, eMlr3, eLM34, eMlr4, eRM34, -1, +1, +1, -1);

    // ------------------------- internal surfaces that delimit a volume
    String internal = new String();
    GeometrySurface ifaceBack = new GeometrySurface("ifaceBack", eiBlr1, eiRbt1, eiTlr1, eiLbt1, +1, +1, -1, -1, internal);
    GeometrySurface ifaceFront = new GeometrySurface("ifaceFront", eiBlr2, eiLbt2, eiTlr2, eiRbt2, -1, +1, +1, -1, internal);
    GeometrySurface ifaceB = new GeometrySurface("ifaceB1", eiRB12, eiBlr1, eiLB12, eiBlr2, -1, -1, +1, +1, internal);
    GeometrySurface ifaceL = new GeometrySurface("ifaceL1", eiLT12, eiLbt2, eiLB12, eiLbt1, +1, -1, -1, +1, internal);
    GeometrySurface ifaceR = new GeometrySurface("ifaceR1",  eiRT12, eiRbt1, eiRB12, eiRbt2, -1, -1, +1, +1, internal);
    GeometrySurface ifaceT = new GeometrySurface("ifaceT1", eiRT12, eiTlr2, eiLT12, eiTlr1, +1, -1, -1, +1, internal);
    
    surfaceGeometry.add(s1B);
    surfaceGeometry.add(s1T);
    surfaceGeometry.add(s6B);
    surfaceGeometry.add(s6T);
    surfaceGeometry.add(sT12);
    surfaceGeometry.add(sT23);
    surfaceGeometry.add(sT34);
    surfaceGeometry.add(sT45);
    surfaceGeometry.add(sT56);
    surfaceGeometry.add(sB12);
    surfaceGeometry.add(sB23);
    surfaceGeometry.add(sB45);
    surfaceGeometry.add(sB56);
    surfaceGeometry.add(sRT12);
    surfaceGeometry.add(sRT23);
    surfaceGeometry.add(sRT34);
    surfaceGeometry.add(sRT45);
    surfaceGeometry.add(sRT56);
    surfaceGeometry.add(sRB12);
    surfaceGeometry.add(sRB23);
    surfaceGeometry.add(sRB45);
    surfaceGeometry.add(sRB56);
    surfaceGeometry.add(sLT12);
    surfaceGeometry.add(sLT23);
    surfaceGeometry.add(sLT34);
    surfaceGeometry.add(sLT45);
    surfaceGeometry.add(sLT56);
    surfaceGeometry.add(sLB12);
    surfaceGeometry.add(sLB23);
    surfaceGeometry.add(sLB45);
    surfaceGeometry.add(sLB56);

    surfaceGeometry.add(s3B);
    surfaceGeometry.add(s4B);
    surfaceGeometry.add(sM34);

    surfaceGeometry.add(ifaceBack);    
    surfaceGeometry.add(ifaceFront);
    surfaceGeometry.add(ifaceB);
    surfaceGeometry.add(ifaceL);
    surfaceGeometry.add(ifaceR);
    surfaceGeometry.add(ifaceT);

    // ------------------------- volumes (to be discretized in cells) : in order: a surface and its opposite surfface

    ArrayList<GeometryVolume> volumeGeometry = new ArrayList<GeometryVolume>();
    GeometryVolume volumA = new GeometryVolume("volumA", ifaceFront, ifaceBack, ifaceR, ifaceL, ifaceB, ifaceT);

    volumeGeometry.add(volumA);
    // -------------------------

    BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry, volumeGeometry);
    bemMesh.add(boundaryI);

  } // ------------------------- end of:  setUpGeometryAndDiscretizationParameters
    

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometrySurface> surfaceGeometry = bemMesh.get(0).getSurfaceGeometry();
    double force = q / (loadW * lz);
    double[] dload = new double[] { 0.0, -1.0 * force, 0.0 };
    BemLoadings.applyConstantLoad(dload, Geometry.getGeometrySurface("sT34", surfaceGeometry), model);

  }  // ------------------------ end setUpLoadings


  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    BemMesh.setParticularNodeBoundaryConditionAlongArbitraryLine(model, new IPoint3d(0.0, 0.0, 0.5 * -lz),
        new IPoint3d(0.0, 0.0, 0.5 * +lz), Mesh.BPV_TTF);
    BemMesh.setParticularNodeBoundaryConditionAlongArbitraryLine(model, new IPoint3d(lx, 0.0, 0.5 * -lz),
        new IPoint3d(lx, 0.0, 0.5 * +lz), Mesh.BPV_FTF);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0, 0.0, 0.5 * -lz), Mesh.BPV_TTT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0, 0.0, 0.5 * +lz), Mesh.BPV_TTF);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(lx, 0.0, 0.5 * +lz), Mesh.BPV_FTF);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(lx, 0.0, 0.5 * -lz), Mesh.BPV_FTT);

  }  // ------------------------- end setParticularBoundaryConditions


  @Override
  public void activateParticularCells(BemModel model) {

    if (SolverPreDefinedModel.getProgressiveCellActivation()) {      //-- for progressive activation of cells
      
      //-- start region
      double tol = 0.001;
      double x1 = 0.5 * lx - 0.5 * notchW - tol;
      double x2 = 0.5 * lx + 0.5 * notchW + tol;
      double y1 = notchA + gapYbot - tol;
      double y2 = notchA + gapYbot + tol;
      double z1 = 0.5 * -lz - tol;
      double z2 = 0.5 * +lz + tol;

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

            if (count > 3) {    // mín. 4 points to compose a face of hexahedral cell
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

            if (count > 3) {    // mín. 4 points to compose a face of hexahedral cell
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


}  // ======================================================================  end of class BemCsda3DKormeling2

