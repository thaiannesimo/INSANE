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
import br.ufmg.dees.insane.predefinedmodels.meshing.AreaMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.LineMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh3D;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import java.util.ArrayList;

/** This class represents a three point bending problem with an initially skewed notch.
 *  Reference:
 *  1) R. Citarella, F. Buchholz, Comparison of crack growth simulation by DBEM and FEM for 
 *  SEN-specimens undergoing torsion or bending loading, Engrg. Frac. Mech. (2008) 489-509.   
 *  2) G. Ferté, P. Massin, N. Moës, 3d crack propagation with cohesive elements
 *  in the extended finite element method, Comput. Methods Appl. Mech. Engrg. 300 (2016) 347-374.
 *  3) C. Annavarapu, R. Settgast, E. Vitali, J. Morris, A local crack-tracking strategy to model
 *  three-dimensional crack propagation with embedded methods, Comput. Methods Appl. Mech. Engrg. 
 *  311 (2016) 815-837.
 *  4) K. Wolff, R. Pitangueira, R. Peixoto, A displacement-based and explicit non-planar 3D crack
 *   propagation model in the generalized/extended finite element method, Theor. Appl. Frac. Mech.
 *   108 (2020) 102647. 
 *  OBS: ==> in this version a region of the domain is discretized into cells.  
 * */
public class BemCsda3DSkewCrack3ptBend extends BemModelInstance {

  private static double dE = 28000.0;  // material = Plexiglas
  private static double dNu = 0.38;
  private static double ft = 15.0;   //  7.0 ref.3
  private static double gf = 0.5; 

  private static Double lx = 240.0;     // -- total length of beam
  private static Double ly = 60.0;      // -- hight
  private static Double lz = 10.0;      // -- thickness
  private static Double notchA = ly / 3.0;   // -- a: notch hight
  private static Double notchW = 3.0;        // -- w1: central notch width (not avalilabe from Refs)
  private static Double loadW = 10.0;        // -- w3: central load width
  private static Double strip = 1.0;     //-- w2: central strip width (strip < notchW)
  private static Double gapY = 2.0;      //-- w4: distance between discretized domain and top of the beam (> 0.0)
  
  private static int neY = 15;   //15     //-- num. cells dir. y
  private static int neX = 8;   //10     //-- num. b. elem. dir. x (from extremity to internal subdivision)
  private static int ndivX2 = 3; //2      //-- num. b. elem. dir. x superior (internal subdivision)
  private static int neA = 5;    //2      //-- num. b.elem. dir. y, from notch bottom to notch top
  private static int neZ = 9;    //4      //-- num. cells dir. z = num. b.elem. dir. z
  private static double lYdiv = ly / (neA+1);
  
//  private static Double[] dispCtrlParameters = new Double[] { 30., 2., -2.0 };
  private static String nodeControl = "27";
  private static int directionControl = 2; 
  private static Double dispTotalFactor = -1.0;   // -1.0
  
  private static Double q = 10.0;
  
  private static double[] matVonParams0 = new double[] { 3.33, +0.032 * dE};
  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "x" + lx.intValue() + "y" + ly.intValue() + "z" + lz.intValue());
    setFactorLessCode("" + neX + neY + neZ + neA);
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
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, matVonParams0);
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

    // -- Origin of cartesian system: center of longitudianl length x; bottom of the beam; center of transversal length z
    
    // ------------------------- corner points (vertices)  

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();
    
    GeometryCorner vRB1 = new GeometryCorner("vRB1", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, 0.0, 0.5 * +lz));
    GeometryCorner vLB1 = new GeometryCorner("vLB1", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, 0.0, 0.5 * -lz));
    GeometryCorner vRT1 = new GeometryCorner("vRT1", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, ly, 0.5 * +lz));
    GeometryCorner vLT1 = new GeometryCorner("vLT1", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, ly, 0.5 * -lz));
    GeometryCorner vRM1 = new GeometryCorner("vRM1", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, ly - 0.5 * lYdiv, 0.5 * +lz));
    GeometryCorner vLM1 = new GeometryCorner("vLM1", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, ly - 0.5 * lYdiv, 0.5 * -lz));
    cornersGeometry.add(vRB1);
    cornersGeometry.add(vLB1);
    cornersGeometry.add(vRT1);
    cornersGeometry.add(vLT1);
    cornersGeometry.add(vRM1);
    cornersGeometry.add(vLM1);
    GeometryCorner vRB2 = new GeometryCorner("vRB2", Mesh.BPV_FFF, new IPoint3d(-0.75 * (notchA) + 0.25 * notchA, 0.0, 0.5 * +lz));
    GeometryCorner vLB2 = new GeometryCorner("vLB2", Mesh.BPV_FFF, new IPoint3d(-0.75 * (notchA) - 0.25 * notchA, 0.0, 0.5 * -lz));
    GeometryCorner vRT2 = new GeometryCorner("vRT2", Mesh.BPV_FFF, new IPoint3d(-0.75 * (notchA) + 0.25 * notchA, ly, 0.5 * +lz));
    GeometryCorner vLT2 = new GeometryCorner("vLT2", Mesh.BPV_FFF, new IPoint3d(-0.75 * (notchA) - 0.25 * notchA, ly, 0.5 * -lz));
    GeometryCorner vRM2 = new GeometryCorner("vRM2", Mesh.BPV_FFF, new IPoint3d(-0.75 * (notchA) + 0.25 * notchA, ly - 0.5 * lYdiv, 0.5 * +lz));
    GeometryCorner vLM2 = new GeometryCorner("vLM2", Mesh.BPV_FFF, new IPoint3d(-0.75 * (notchA) - 0.25 * notchA, ly - 0.5 * lYdiv, 0.5 * -lz));
    cornersGeometry.add(vRB2);
    cornersGeometry.add(vLB2);
    cornersGeometry.add(vRT2);
    cornersGeometry.add(vLT2);
    cornersGeometry.add(vRM2);
    cornersGeometry.add(vLM2);
    GeometryCorner vRT3 = new GeometryCorner("vRT3", Mesh.BPV_FFF, new IPoint3d(-0.5 * loadW, ly, 0.5 * +lz));
    GeometryCorner vLT3 = new GeometryCorner("vLT3", Mesh.BPV_FFF, new IPoint3d(-0.5 * loadW, ly, 0.5 * -lz));
    cornersGeometry.add(vRT3);
    cornersGeometry.add(vLT3); //14
    GeometryCorner vRB3 = new GeometryCorner("vRB3", Mesh.BPV_FFF, new IPoint3d(-0.5 * (notchW) + 0.25 * notchA, 0.0, 0.5 * +lz));
    GeometryCorner vLB3 = new GeometryCorner("vLB3", Mesh.BPV_FFF, new IPoint3d(-0.5 * (notchW) - 0.25 * notchA, 0.0, 0.5 * -lz));
    GeometryCorner vRM3 = new GeometryCorner("vRM3", Mesh.BPV_FFF, new IPoint3d(-0.5 * (notchW) + 0.25 * notchA, notchA - 0.5 * notchW, 0.5 * +lz));
    GeometryCorner vLM3 = new GeometryCorner("vLM3", Mesh.BPV_FFF, new IPoint3d(-0.5 * (notchW) - 0.25 * notchA, notchA - 0.5 * notchW, 0.5 * -lz));
    cornersGeometry.add(vRB3); //15
    cornersGeometry.add(vLB3);
    cornersGeometry.add(vRM3);
    cornersGeometry.add(vLM3); //18
    GeometryCorner vRTa = new GeometryCorner("vRTa", Mesh.BPV_FFF, new IPoint3d(-0.5 * strip, ly - gapY, 0.5 * +lz));
    GeometryCorner vLTa = new GeometryCorner("vLTa", Mesh.BPV_FFF, new IPoint3d(-0.5 * strip, ly - gapY, 0.5 * -lz));
    GeometryCorner vRTb = new GeometryCorner("vRTb", Mesh.BPV_FFF, new IPoint3d(+0.5 * strip, ly - gapY, 0.5 * +lz));
    GeometryCorner vLTb = new GeometryCorner("vLTb", Mesh.BPV_FFF, new IPoint3d(+0.5 * strip, ly - gapY, 0.5 * -lz));
    cornersGeometry.add(vRTa);
    cornersGeometry.add(vLTa);
    cornersGeometry.add(vRTb);
    cornersGeometry.add(vLTb); //22
    GeometryCorner vRMa = new GeometryCorner("vRMa", Mesh.BPV_FFF, new IPoint3d(-0.5 * (strip) + 0.25 * notchA, notchA, 0.5 * +lz));
    GeometryCorner vLMa = new GeometryCorner("vLMa", Mesh.BPV_FFF, new IPoint3d(-0.5 * (strip) - 0.25 * notchA, notchA, 0.5 * -lz));
    GeometryCorner vRMb = new GeometryCorner("vRMb", Mesh.BPV_FFF, new IPoint3d(+0.5 * (strip) + 0.25 * notchA, notchA, 0.5 * +lz));
    GeometryCorner vLMb = new GeometryCorner("vLMb", Mesh.BPV_FFF, new IPoint3d(+0.5 * (strip) - 0.25 * notchA, notchA, 0.5 * -lz));
    cornersGeometry.add(vRMa); //23
    cornersGeometry.add(vLMa);
    cornersGeometry.add(vRMb);
    cornersGeometry.add(vLMb); //26
    GeometryCorner vRT4 = new GeometryCorner("vRT4", Mesh.BPV_FFF, new IPoint3d(0.5 * loadW, ly, 0.5 * +lz));
    GeometryCorner vLT4 = new GeometryCorner("vLT4", Mesh.BPV_FFF, new IPoint3d(0.5 * loadW, ly, 0.5 * -lz));
    cornersGeometry.add(vRT4);
    cornersGeometry.add(vLT4); //28
    GeometryCorner vRB4 = new GeometryCorner("vRB4", Mesh.BPV_FFF, new IPoint3d(+0.5 * (notchW) + 0.25 * notchA, 0.0, 0.5 * +lz));
    GeometryCorner vLB4 = new GeometryCorner("vLB4", Mesh.BPV_FFF, new IPoint3d(+0.5 * (notchW) - 0.25 * notchA, 0.0, 0.5 * -lz));
    GeometryCorner vRM4 = new GeometryCorner("vRM4", Mesh.BPV_FFF, new IPoint3d(+0.5 * (notchW) + 0.25 * notchA, notchA - 0.5 * notchW, 0.5 * +lz));
    GeometryCorner vLM4 = new GeometryCorner("vLM4", Mesh.BPV_FFF, new IPoint3d(+0.5 * (notchW) - 0.25 * notchA, notchA - 0.5 * notchW, 0.5 * -lz));
    cornersGeometry.add(vRB4); //29
    cornersGeometry.add(vLB4);
    cornersGeometry.add(vRM4);
    cornersGeometry.add(vLM4); //32
    GeometryCorner vRB5 = new GeometryCorner("vRB5", Mesh.BPV_FFF, new IPoint3d(0.75 * notchA + 0.25 * notchA, 0.0, 0.5 * +lz));
    GeometryCorner vLB5 = new GeometryCorner("vLB5", Mesh.BPV_FFF, new IPoint3d(0.75 * notchA - 0.25 * notchA, 0.0, 0.5 * -lz));
    GeometryCorner vRT5 = new GeometryCorner("vRT5", Mesh.BPV_FFF, new IPoint3d(0.75 * notchA + 0.25 * notchA, ly, 0.5 * +lz));
    GeometryCorner vLT5 = new GeometryCorner("vLT5", Mesh.BPV_FFF, new IPoint3d(0.75 * notchA - 0.25 * notchA, ly, 0.5 * -lz));
    GeometryCorner vRM5 = new GeometryCorner("vRM5", Mesh.BPV_FFF, new IPoint3d(0.75 * notchA + 0.25 * notchA, ly - 0.5 * lYdiv, 0.5 * +lz));
    GeometryCorner vLM5 = new GeometryCorner("vLM5", Mesh.BPV_FFF, new IPoint3d(0.75 * notchA - 0.25 * notchA, ly - 0.5 * lYdiv, 0.5 * -lz));
    cornersGeometry.add(vRB5);
    cornersGeometry.add(vLB5);
    cornersGeometry.add(vRT5);
    cornersGeometry.add(vLT5);
    cornersGeometry.add(vRM5);
    cornersGeometry.add(vLM5); //38
    GeometryCorner vRB6 = new GeometryCorner("vRB6", Mesh.BPV_FFF, new IPoint3d(0.5 * lx, 0.0, 0.5 * +lz));
    GeometryCorner vLB6 = new GeometryCorner("vLB6", Mesh.BPV_FFF, new IPoint3d(0.5 * lx, 0.0, 0.5 * -lz));
    GeometryCorner vRT6 = new GeometryCorner("vRT6", Mesh.BPV_FFF, new IPoint3d(0.5 * lx, ly, 0.5 * +lz));
    GeometryCorner vLT6 = new GeometryCorner("vLT6", Mesh.BPV_FFF, new IPoint3d(0.5 * lx, ly, 0.5 * -lz));
    GeometryCorner vRM6 = new GeometryCorner("vRM6", Mesh.BPV_FFF, new IPoint3d(0.5 * lx, ly - 0.5 * lYdiv, 0.5 * +lz));
    GeometryCorner vLM6 = new GeometryCorner("vLM6", Mesh.BPV_FFF, new IPoint3d(0.5 * lx, ly - 0.5 * lYdiv, 0.5 * -lz));
    cornersGeometry.add(vRB6);
    cornersGeometry.add(vLB6);
    cornersGeometry.add(vRT6);
    cornersGeometry.add(vLT6);
    cornersGeometry.add(vRM6);
    cornersGeometry.add(vLM6);
    
    // ------------------------- edges lines

    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    GeometryEdge eBlr1 = new GeometryLine("eBlr1", Mesh.BPV_FFF, vLB1, vRB1, neZ, Shapes.LINEAR);
    GeometryEdge eMlr1 = new GeometryLine("eMlr1", Mesh.BPV_FFF, vLM1, vRM1, neZ, Shapes.LINEAR);
    GeometryEdge eTlr1 = new GeometryLine("eTlr1", Mesh.BPV_FFF, vLT1, vRT1, neZ, Shapes.LINEAR);
    GeometryEdge eRbm1 = new GeometryLine("eRbm1", Mesh.BPV_FFF, vRB1, vRM1, neA, Shapes.LINEAR);
    GeometryEdge eRmt1 = new GeometryLine("eRmt1", Mesh.BPV_FFF, vRM1, vRT1, 1, Shapes.LINEAR);
    GeometryEdge eLbm1 = new GeometryLine("eLbm1", Mesh.BPV_FFF, vLB1, vLM1, neA, Shapes.LINEAR);
    GeometryEdge eLmt1 = new GeometryLine("eLmt1", Mesh.BPV_FFF, vLM1, vLT1, 1, Shapes.LINEAR);
    edgesGeometry.add(eBlr1);
    edgesGeometry.add(eMlr1);
    edgesGeometry.add(eTlr1);
    edgesGeometry.add(eRbm1);
    edgesGeometry.add(eRmt1);
    edgesGeometry.add(eLbm1);
    edgesGeometry.add(eLmt1);
    GeometryEdge eBlr2 = new GeometryLine("eBlr2", Mesh.BPV_FFF, vLB2, vRB2, neZ, Shapes.LINEAR);
    GeometryEdge eMlr2 = new GeometryLine("eMlr2", Mesh.BPV_FFF, vLM2, vRM2, neZ, Shapes.LINEAR);
    GeometryEdge eTlr2 = new GeometryLine("eTlr2", Mesh.BPV_FFF, vLT2, vRT2, neZ, Shapes.LINEAR);
    GeometryEdge eRbm2 = new GeometryLine("eRbm2", Mesh.BPV_FFF, vRB2, vRM2, neA, Shapes.LINEAR);
    GeometryEdge eRmt2 = new GeometryLine("eRmt2", Mesh.BPV_FFF, vRM2, vRT2, 1, Shapes.LINEAR);
    GeometryEdge eLbm2 = new GeometryLine("eLbm2", Mesh.BPV_FFF, vLB2, vLM2, neA, Shapes.LINEAR);
    GeometryEdge eLmt2 = new GeometryLine("eLmt2", Mesh.BPV_FFF, vLM2, vLT2, 1, Shapes.LINEAR);
    edgesGeometry.add(eBlr2);
    edgesGeometry.add(eMlr2);
    edgesGeometry.add(eTlr2);
    edgesGeometry.add(eRbm2);
    edgesGeometry.add(eRmt2);
    edgesGeometry.add(eLbm2);
    edgesGeometry.add(eLmt2);
    GeometryEdge eBlr3 = new GeometryLine("eBlr3", Mesh.BPV_FFF, vLB3, vRB3, neZ, Shapes.LINEAR);
    GeometryEdge eMlr3 = new GeometryLine("eMlr3", Mesh.BPV_FFF, vLM3, vRM3, neZ, Shapes.LINEAR);
    GeometryEdge eTlr3 = new GeometryLine("eTlr3", Mesh.BPV_FFF, vLT3, vRT3, neZ, Shapes.LINEAR);
    GeometryEdge eRbm3 = new GeometryLine("eRbm3", Mesh.BPV_FFF, vRB3, vRM3, neA, Shapes.LINEAR);
    GeometryEdge eLbm3 = new GeometryLine("eLbm3", Mesh.BPV_FFF, vLB3, vLM3, neA, Shapes.LINEAR);
    edgesGeometry.add(eBlr3);
    edgesGeometry.add(eMlr3);
    edgesGeometry.add(eTlr3);
    edgesGeometry.add(eRbm3);
    edgesGeometry.add(eLbm3);
    GeometryEdge eMlra = new GeometryLine("eMlra", Mesh.BPV_FFF, vLMa, vRMa, neZ, Shapes.LINEAR);
    GeometryEdge eTlra = new GeometryLine("eTlra", vLTa, vRTa, neZ, Shapes.LINEAR);
    GeometryEdge eRmta = new GeometryLine("eRmta", Mesh.BPV_FFF, vRMa, vRTa, neY, Shapes.LINEAR);
    GeometryEdge eLmta = new GeometryLine("eLmta", Mesh.BPV_FFF, vLMa, vLTa, neY, Shapes.LINEAR);
    GeometryEdge eLtta = new GeometryLine("eLtta", Mesh.BPV_FFF, vLTa, vLT3, 1, Shapes.LINEAR);
    GeometryEdge eRtta = new GeometryLine("eRtta", Mesh.BPV_FFF, vRTa, vRT3, 1, Shapes.LINEAR);
    GeometryEdge eMlrb = new GeometryLine("eMlrb", Mesh.BPV_FFF, vLMb, vRMb, neZ, Shapes.LINEAR);
    GeometryEdge eTlrb = new GeometryLine("eTlrb", vLTb, vRTb, neZ, Shapes.LINEAR);
    GeometryEdge eRmtb = new GeometryLine("eRmtb", Mesh.BPV_FFF, vRMb, vRTb, neY, Shapes.LINEAR);
    GeometryEdge eLmtb = new GeometryLine("eLmtb", Mesh.BPV_FFF, vLMb, vLTb, neY, Shapes.LINEAR);
    GeometryEdge eLttb = new GeometryLine("eLttb", Mesh.BPV_FFF, vLTb, vLT4, 1, Shapes.LINEAR);
    GeometryEdge eRttb = new GeometryLine("eRttb", Mesh.BPV_FFF, vRTb, vRT4, 1, Shapes.LINEAR); 
    edgesGeometry.add(eMlra);
    edgesGeometry.add(eTlra);
    edgesGeometry.add(eRmta);
    edgesGeometry.add(eLmta);
    edgesGeometry.add(eLtta);
    edgesGeometry.add(eRtta);
    edgesGeometry.add(eMlrb);
    edgesGeometry.add(eTlrb);
    edgesGeometry.add(eRmtb);
    edgesGeometry.add(eLmtb);
    edgesGeometry.add(eLttb);
    edgesGeometry.add(eRttb);
    GeometryEdge eBlr4 = new GeometryLine("eBlr4", Mesh.BPV_FFF, vLB4, vRB4, neZ, Shapes.LINEAR);
    GeometryEdge eMlr4 = new GeometryLine("eMlr4", Mesh.BPV_FFF, vLM4, vRM4, neZ, Shapes.LINEAR);
    GeometryEdge eTlr4 = new GeometryLine("eTlr4", Mesh.BPV_FFF, vLT4, vRT4, neZ, Shapes.LINEAR);
    GeometryEdge eRbm4 = new GeometryLine("eRbm4", Mesh.BPV_FFF, vRB4, vRM4, neA, Shapes.LINEAR);
    GeometryEdge eLbm4 = new GeometryLine("eLbm4", Mesh.BPV_FFF, vLB4, vLM4, neA, Shapes.LINEAR);
    edgesGeometry.add(eBlr4);
    edgesGeometry.add(eMlr4);
    edgesGeometry.add(eTlr4);
    edgesGeometry.add(eRbm4);
    edgesGeometry.add(eLbm4);
    GeometryEdge eBlr5 = new GeometryLine("eBlr5", Mesh.BPV_FFF, vLB5, vRB5, neZ, Shapes.LINEAR);
    GeometryEdge eMlr5 = new GeometryLine("eMlr5", Mesh.BPV_FFF, vLM5, vRM5, neZ, Shapes.LINEAR);
    GeometryEdge eTlr5 = new GeometryLine("eTlr5", Mesh.BPV_FFF, vLT5, vRT5, neZ, Shapes.LINEAR);
    GeometryEdge eRbm5 = new GeometryLine("eRbm5", Mesh.BPV_FFF, vRB5, vRM5, neA, Shapes.LINEAR);
    GeometryEdge eRmt5 = new GeometryLine("eRmt5", Mesh.BPV_FFF, vRM5, vRT5, 1, Shapes.LINEAR);
    GeometryEdge eLbm5 = new GeometryLine("eLbm5", Mesh.BPV_FFF, vLB5, vLM5, neA, Shapes.LINEAR);
    GeometryEdge eLmt5 = new GeometryLine("eLmt5", Mesh.BPV_FFF, vLM5, vLT5, 1, Shapes.LINEAR);
    edgesGeometry.add(eBlr5);
    edgesGeometry.add(eMlr5);
    edgesGeometry.add(eTlr5);
    edgesGeometry.add(eRbm5);
    edgesGeometry.add(eRmt5);
    edgesGeometry.add(eLbm5);
    edgesGeometry.add(eLmt5);
    GeometryEdge eBlr6 = new GeometryLine("eBlr6", Mesh.BPV_FFF, vLB6, vRB6, neZ, Shapes.LINEAR);
    GeometryEdge eMlr6 = new GeometryLine("eMlr6", Mesh.BPV_FFF, vLM6, vRM6, neZ, Shapes.LINEAR);
    GeometryEdge eTlr6 = new GeometryLine("eTlr6", Mesh.BPV_FFF, vLT6, vRT6, neZ, Shapes.LINEAR);
    GeometryEdge eRbm6 = new GeometryLine("eRbm6", Mesh.BPV_FFF, vRB6, vRM6, neA, Shapes.LINEAR);
    GeometryEdge eRmt6 = new GeometryLine("eRmt6", Mesh.BPV_FFF, vRM6, vRT6, 1, Shapes.LINEAR);
    GeometryEdge eLbm6 = new GeometryLine("eLbm6", Mesh.BPV_FFF, vLB6, vLM6, neA, Shapes.LINEAR);
    GeometryEdge eLmt6 = new GeometryLine("eLmt6", Mesh.BPV_FFF, vLM6, vLT6, 1, Shapes.LINEAR);
    edgesGeometry.add(eBlr6);
    edgesGeometry.add(eMlr6);
    edgesGeometry.add(eTlr6);
    edgesGeometry.add(eRbm6);
    edgesGeometry.add(eRmt6);
    edgesGeometry.add(eLbm6);
    edgesGeometry.add(eLmt6);
    GeometryEdge eRB12 = new GeometryLine("eRB12", Mesh.BPV_FFF, vRB1, vRB2, neX, Shapes.LINEAR);
    GeometryEdge eRB23 = new GeometryLine("eRB23", Mesh.BPV_FFF, vRB2, vRB3, neY, Shapes.LINEAR);
    GeometryEdge eRB45 = new GeometryLine("eRB45", Mesh.BPV_FFF, vRB4, vRB5, neY, Shapes.LINEAR);
    GeometryEdge eRB56 = new GeometryLine("eRB56", Mesh.BPV_FFF, vRB5, vRB6, neX, Shapes.LINEAR);
    edgesGeometry.add(eRB12);
    edgesGeometry.add(eRB23);
    edgesGeometry.add(eRB45);
    edgesGeometry.add(eRB56);
    GeometryEdge eRT12 = new GeometryLine("eRT12", Mesh.BPV_FFF, vRT1, vRT2, neX, Shapes.LINEAR);
    GeometryEdge eRT23 = new GeometryLine("eRT23", Mesh.BPV_FFF, vRT2, vRT3, ndivX2, Shapes.LINEAR); 
    GeometryEdge eRT34 = new GeometryLine("eRT34", Mesh.BPV_FFF, vRT3, vRT4, 1, Shapes.LINEAR);
    GeometryEdge eRT45 = new GeometryLine("eRT45", Mesh.BPV_FFF, vRT4, vRT5, ndivX2, Shapes.LINEAR); 
    GeometryEdge eRT56 = new GeometryLine("eRT56", Mesh.BPV_FFF, vRT5, vRT6, neX, Shapes.LINEAR);
    edgesGeometry.add(eRT12);
    edgesGeometry.add(eRT23);
    edgesGeometry.add(eRT34);
    edgesGeometry.add(eRT45);
    edgesGeometry.add(eRT56);
    GeometryEdge eLB12 = new GeometryLine("eLB12", Mesh.BPV_FFF, vLB1, vLB2, neX, Shapes.LINEAR);
    GeometryEdge eLB23 = new GeometryLine("eLB23", Mesh.BPV_FFF, vLB2, vLB3, neY, Shapes.LINEAR);
    GeometryEdge eLB45 = new GeometryLine("eLB45", Mesh.BPV_FFF, vLB4, vLB5, neY, Shapes.LINEAR);
    GeometryEdge eLB56 = new GeometryLine("eLB56", Mesh.BPV_FFF, vLB5, vLB6, neX, Shapes.LINEAR);    
    edgesGeometry.add(eLB12);
    edgesGeometry.add(eLB23);
    edgesGeometry.add(eLB45);
    edgesGeometry.add(eLB56);
    GeometryEdge eLT12 = new GeometryLine("eLT12", Mesh.BPV_FFF, vLT1, vLT2, neX, Shapes.LINEAR);
    GeometryEdge eLT23 = new GeometryLine("eLT23", Mesh.BPV_FFF, vLT2, vLT3, ndivX2, Shapes.LINEAR); 
    GeometryEdge eLT34 = new GeometryLine("eLT34", Mesh.BPV_FFF, vLT3, vLT4, 1, Shapes.LINEAR);
    GeometryEdge eLT45 = new GeometryLine("eLT45", Mesh.BPV_FFF, vLT4, vLT5, ndivX2, Shapes.LINEAR); 
    GeometryEdge eLT56 = new GeometryLine("eLT56", Mesh.BPV_FFF, vLT5, vLT6, neX, Shapes.LINEAR);    
    edgesGeometry.add(eLT12);
    edgesGeometry.add(eLT23);
    edgesGeometry.add(eLT34);
    edgesGeometry.add(eLT45);
    edgesGeometry.add(eLT56);
    GeometryEdge eRM12 = new GeometryLine("eRM12", Mesh.BPV_FFF, vRM1, vRM2, neX, Shapes.LINEAR);
    GeometryEdge eRM23 = new GeometryLine("eRM23", Mesh.BPV_FFF, vRM2, vRM3, neY, Shapes.LINEAR);
    GeometryEdge eRM3a = new GeometryLine("eRM3a", Mesh.BPV_FFF, vRM3, vRMa, ndivX2, Shapes.LINEAR); 
    GeometryEdge eRMab = new GeometryLine("eRMab", Mesh.BPV_FFF, vRMa, vRMb, 1, Shapes.LINEAR);
    GeometryEdge eRMb4 = new GeometryLine("eRMb4", Mesh.BPV_FFF, vRMb, vRM4, ndivX2, Shapes.LINEAR); 
    GeometryEdge eRM45 = new GeometryLine("eRM45", Mesh.BPV_FFF, vRM4, vRM5, neY, Shapes.LINEAR);
    GeometryEdge eRM56 = new GeometryLine("eRM56", Mesh.BPV_FFF, vRM5, vRM6, neX, Shapes.LINEAR);
    GeometryEdge eRTab = new GeometryLine("eRTab", Mesh.BPV_FFF, vRTa, vRTb, 1, Shapes.LINEAR);
    GeometryEdge eRM2a = new GeometryLine("eRM2a", Mesh.BPV_FFF, vRM2, vRTa, ndivX2, Shapes.LINEAR); 
    GeometryEdge eRMb5 = new GeometryLine("eRMb5", Mesh.BPV_FFF, vRTb, vRM5, ndivX2, Shapes.LINEAR); 
    edgesGeometry.add(eRM12);
    edgesGeometry.add(eRM23);
    edgesGeometry.add(eRM3a);
    edgesGeometry.add(eRMab);
    edgesGeometry.add(eRMb4);
    edgesGeometry.add(eRM45);
    edgesGeometry.add(eRM56);
    edgesGeometry.add(eRTab);
    edgesGeometry.add(eRM2a);
    edgesGeometry.add(eRMb5);
    GeometryEdge eLM12 = new GeometryLine("eLM12", Mesh.BPV_FFF, vLM1, vLM2, neX, Shapes.LINEAR);
    GeometryEdge eLM23 = new GeometryLine("eLM23", Mesh.BPV_FFF, vLM2, vLM3, neY, Shapes.LINEAR);
    GeometryEdge eLM3a = new GeometryLine("eLM3a", Mesh.BPV_FFF, vLM3, vLMa, ndivX2, Shapes.LINEAR); 
    GeometryEdge eLMab = new GeometryLine("eLMab", Mesh.BPV_FFF, vLMa, vLMb, 1, Shapes.LINEAR);
    GeometryEdge eLMb4 = new GeometryLine("eLMb4", Mesh.BPV_FFF, vLMb, vLM4, ndivX2, Shapes.LINEAR); 
    GeometryEdge eLM45 = new GeometryLine("eLM45", Mesh.BPV_FFF, vLM4, vLM5, neY, Shapes.LINEAR);
    GeometryEdge eLM56 = new GeometryLine("eLM56", Mesh.BPV_FFF, vLM5, vLM6, neX, Shapes.LINEAR);
    GeometryEdge eLTab = new GeometryLine("eLTab", Mesh.BPV_FFF, vLTa, vLTb, 1, Shapes.LINEAR);
    GeometryEdge eLM2a = new GeometryLine("eLM2a", Mesh.BPV_FFF, vLM2, vLTa, ndivX2, Shapes.LINEAR); 
    GeometryEdge eLMb5 = new GeometryLine("eLMb5", Mesh.BPV_FFF, vLTb, vLM5, ndivX2, Shapes.LINEAR); 
    edgesGeometry.add(eLM12);
    edgesGeometry.add(eLM23);
    edgesGeometry.add(eLM3a);
    edgesGeometry.add(eLMab);
    edgesGeometry.add(eLMb4);   
    edgesGeometry.add(eLM45);
    edgesGeometry.add(eLM56);
    edgesGeometry.add(eLTab);
    edgesGeometry.add(eLM2a);
    edgesGeometry.add(eLMb5);

    // ------------------------- boundary surfaces

    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();

    GeometrySurface s1B = new GeometrySurface("s1B", Mesh.BPV_FFF, eBlr1, eRbm1, eMlr1, eLbm1, +1, +1, -1, -1);
    GeometrySurface s1T = new GeometrySurface("s1T", Mesh.BPV_FFF, eMlr1, eRmt1, eTlr1, eLmt1, +1, +1, -1, -1);
    GeometrySurface s6B = new GeometrySurface("s6B", Mesh.BPV_FFF, eBlr6, eLbm6, eMlr6, eRbm6, -1, +1, +1, -1);
    GeometrySurface s6T = new GeometrySurface("s6T", Mesh.BPV_FFF, eMlr6, eLmt6, eTlr6, eRmt6, -1, +1, +1, -1);
    surfaceGeometry.add(s1B);
    surfaceGeometry.add(s1T);
    surfaceGeometry.add(s6B);
    surfaceGeometry.add(s6T);
    GeometrySurface sT12 = new GeometrySurface("sT12", Mesh.BPV_FFF, eRT12, eTlr2, eLT12, eTlr1, +1, -1, -1, +1);
    GeometrySurface sT23 = new GeometrySurface("sT23", Mesh.BPV_FFF, eRT23, eTlr3, eLT23, eTlr2, +1, -1, -1, +1);
    GeometrySurface sT34 = new GeometrySurface("sT34", Mesh.BPV_FFF, eRT34, eTlr4, eLT34, eTlr3, +1, -1, -1, +1);
    GeometrySurface sT45 = new GeometrySurface("sT45", Mesh.BPV_FFF, eRT45, eTlr5, eLT45, eTlr4, +1, -1, -1, +1);
    GeometrySurface sT56 = new GeometrySurface("sT56", Mesh.BPV_FFF, eRT56, eTlr6, eLT56, eTlr5, +1, -1, -1, +1);
    GeometrySurface sB12 = new GeometrySurface("sB12", Mesh.BPV_FFF, eRB12, eBlr1, eLB12, eBlr2, -1, -1, +1, +1);
    GeometrySurface sB23 = new GeometrySurface("sB23", Mesh.BPV_FFF, eRB23, eBlr2, eLB23, eBlr3, -1, -1, +1, +1);
    GeometrySurface sB45 = new GeometrySurface("sB45", Mesh.BPV_FFF, eRB45, eBlr4, eLB45, eBlr5, -1, -1, +1, +1);
    GeometrySurface sB56 = new GeometrySurface("sB56", Mesh.BPV_FFF, eRB56, eBlr5, eLB56, eBlr6, -1, -1, +1, +1);
    surfaceGeometry.add(sT12);
    surfaceGeometry.add(sT23);
    surfaceGeometry.add(sT34);
    surfaceGeometry.add(sT45);
    surfaceGeometry.add(sT56);
    surfaceGeometry.add(sB12);
    surfaceGeometry.add(sB23);
    surfaceGeometry.add(sB45);
    surfaceGeometry.add(sB56);
    GeometrySurface sRT12 = new GeometrySurface("sRT12", Mesh.BPV_FFF, eRT12, eRmt1, eRM12, eRmt2, -1, -1, +1, +1);
    GeometrySurface sRT2a = new GeometrySurface("sRT2a", Mesh.BPV_FFF, eRT23, eRmt2, eRM2a, eRtta, -1, -1, +1, +1);
    GeometrySurface sRTab = new GeometrySurface("sRTab", Mesh.BPV_FFF, eRT34, eRtta, eRTab, eRttb, -1, -1, +1, +1);
    GeometrySurface sRTb5 = new GeometrySurface("sRTb5", Mesh.BPV_FFF, eRT45, eRttb, eRMb5, eRmt5, -1, -1, +1, +1);
    GeometrySurface sRT56 = new GeometrySurface("sRT56", Mesh.BPV_FFF, eRT56, eRmt5, eRM56, eRmt6, -1, -1, +1, +1);
    GeometrySurface sLT12 = new GeometrySurface("sLT12", Mesh.BPV_FFF, eLT12, eLmt2, eLM12, eLmt1, +1, -1, -1, +1);
    GeometrySurface sLT2a = new GeometrySurface("sLT2a", Mesh.BPV_FFF, eLT23, eLtta, eLM2a, eLmt2, +1, -1, -1, +1);
    GeometrySurface sLTab = new GeometrySurface("sLTab", Mesh.BPV_FFF, eLT34, eLttb, eLTab, eLtta, +1, -1, -1, +1);
    GeometrySurface sLTb5 = new GeometrySurface("sLTb5", Mesh.BPV_FFF, eLT45, eLmt5, eLMb5, eLttb, +1, -1, -1, +1);
    GeometrySurface sLT56 = new GeometrySurface("sLT56", Mesh.BPV_FFF, eLT56, eLmt6, eLM56, eLmt5, +1, -1, -1, +1);
    surfaceGeometry.add(sRT12);
    surfaceGeometry.add(sRT2a);
    surfaceGeometry.add(sRTab);
    surfaceGeometry.add(sRTb5);
    surfaceGeometry.add(sRT56);
    surfaceGeometry.add(sLT12);
    surfaceGeometry.add(sLT2a);
    surfaceGeometry.add(sLTab);
    surfaceGeometry.add(sLTb5);
    surfaceGeometry.add(sLT56);
    GeometrySurface sRB12 = new GeometrySurface("sRB12", Mesh.BPV_FFF, eRM12, eRbm1, eRB12, eRbm2, -1, -1, +1, +1);
    GeometrySurface sRB23 = new GeometrySurface("sRB23", Mesh.BPV_FFF, eRM23, eRbm2, eRB23, eRbm3, -1, -1, +1, +1);
    GeometrySurface sRB2a = new GeometrySurface("sRB2a", Mesh.BPV_FFF, eRM2a, eRM23, eRM3a, eRmta, -1, +1, +1, +1);
    GeometrySurface sRBab = new GeometrySurface("sRBab", Mesh.BPV_FFF, eRTab, eRmta, eRMab, eRmtb, -1, -1, +1, +1);
    GeometrySurface sRBb5 = new GeometrySurface("sRBb5", Mesh.BPV_FFF, eRMb5, eRmtb, eRMb4, eRM45, -1, -1, +1, +1);
    GeometrySurface sRB45 = new GeometrySurface("sRB45", Mesh.BPV_FFF, eRM45, eRbm4, eRB45, eRbm5, -1, -1, +1, +1);
    GeometrySurface sRB56 = new GeometrySurface("sRB56", Mesh.BPV_FFF, eRM56, eRbm5, eRB56, eRbm6, -1, -1, +1, +1);
    surfaceGeometry.add(sRB12);
    surfaceGeometry.add(sRB23);
    surfaceGeometry.add(sRB2a);
    surfaceGeometry.add(sRBab);
    surfaceGeometry.add(sRBb5);
    surfaceGeometry.add(sRB45);
    surfaceGeometry.add(sRB56);
    GeometrySurface sLB12 = new GeometrySurface("sLB12", Mesh.BPV_FFF, eLM12, eLbm2, eLB12, eLbm1, +1, -1, -1, +1);
    GeometrySurface sLB23 = new GeometrySurface("sLB23", Mesh.BPV_FFF, eLM23, eLbm3, eLB23, eLbm2, +1, -1, -1, +1);
    GeometrySurface sLB2a = new GeometrySurface("sLB2a", Mesh.BPV_FFF, eLM2a, eLmta, eLM3a, eLM23, +1, -1, -1, -1);
    GeometrySurface sLBab = new GeometrySurface("sLBab", Mesh.BPV_FFF, eLTab, eLmtb, eLMab, eLmta, +1, -1, -1, +1);
    GeometrySurface sLBb5 = new GeometrySurface("sLBb5", Mesh.BPV_FFF, eLMb5, eLM45, eLMb4, eLmtb, +1, -1, -1, +1);
    GeometrySurface sLB45 = new GeometrySurface("sLB45", Mesh.BPV_FFF, eLM45, eLbm5, eLB45, eLbm4, +1, -1, -1, +1);
    GeometrySurface sLB56 = new GeometrySurface("sLB56", Mesh.BPV_FFF, eLM56, eLbm6, eLB56, eLbm5, +1, -1, -1, +1);
    surfaceGeometry.add(sLB12);
    surfaceGeometry.add(sLB23);
    surfaceGeometry.add(sLB2a);
    surfaceGeometry.add(sLBab);
    surfaceGeometry.add(sLBb5);
    surfaceGeometry.add(sLB45);
    surfaceGeometry.add(sLB56);
    GeometrySurface s3B = new GeometrySurface("s3B", Mesh.BPV_FFF, eBlr3, eLbm3, eMlr3, eRbm3, -1, +1, +1, -1);
    GeometrySurface s4B = new GeometrySurface("s4B", Mesh.BPV_FFF, eBlr4, eRbm4, eMlr4, eLbm4, +1, +1, -1, -1);
    GeometrySurface s3aM = new GeometrySurface("s3aM", Mesh.BPV_FFF, eMlr3, eLM3a, eMlra, eRM3a, -1, +1, +1, -1);
    GeometrySurface sabM = new GeometrySurface("sabM", Mesh.BPV_FFF, eMlra, eLMab, eMlrb, eRMab, -1, +1, +1, -1);
    GeometrySurface sb4M = new GeometrySurface("sb4M", Mesh.BPV_FFF, eMlrb, eLMb4, eMlr4, eRMb4, -1, +1, +1, -1);
    surfaceGeometry.add(s3B);
    surfaceGeometry.add(s4B);
    surfaceGeometry.add(s3aM);
    surfaceGeometry.add(sabM);
    surfaceGeometry.add(sb4M);
    // ------------------------- internal surfaces that delimit a volume
    String internal = new String();
    GeometrySurface siTab = new GeometrySurface("siTab", eRTab, eTlrb, eLTab, eTlra, +1, -1, -1, +1, internal);
    GeometrySurface sia = new GeometrySurface("sia", eMlra, eRmta, eTlra, eLmta, +1, +1, -1, -1, internal);
    GeometrySurface sib = new GeometrySurface("sib", eMlrb, eLmtb, eTlrb, eRmtb, -1, +1, +1, -1, internal);
    surfaceGeometry.add(siTab);
    surfaceGeometry.add(sia);
    surfaceGeometry.add(sib);

    // ------------------------- volumes (to be discretized in cells) : a surface followed by its opposite

    ArrayList<GeometryVolume> volumeGeometry = new ArrayList<GeometryVolume>();
    GeometryVolume volumA = new GeometryVolume("volumA", sib, sia, sRBab, sLBab, sabM, siTab);
    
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
  public void setModelParticularBoundaryDiscontinuity(ArrayList<BemMesh> bemMesh) {

    ArrayList<GeometrySurface> surfaceGeometryI = bemMesh.get(0).getSurfaceGeometry();
    ArrayList<GeometryEdge> edgesGeometryI = bemMesh.get(0).getEdgesGeometry();
    double lambda = SolverPreDefinedModel.getBoundaryLambda();
    BemModel model = bemMesh.get(0).getModel();
    AreaMeshing.setSurfaceEdgesElementsLambdas(model, (GeometrySurface) Geometry.getGeometrySurface("sT34", surfaceGeometryI), lambda);    
    LineMeshing.setEdgeSharedElementsLambdas(model, Geometry.getGeometryEdge("eBlr1", edgesGeometryI), lambda);
    LineMeshing.setEdgeSharedElementsLambdas(model, Geometry.getGeometryEdge("eBlr6", edgesGeometryI), lambda);
  
  }
  
  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    BemMesh.setParticularNodeBoundaryConditionAlongArbitraryLine(model, new IPoint3d(-0.5 * lx, 0.0, 0.5 * -lz),
        new IPoint3d(-0.5 * lx, 0.0, 0.5 * +lz), Mesh.BPV_TTF);
    BemMesh.setParticularNodeBoundaryConditionAlongArbitraryLine(model, new IPoint3d(0.5 * lx, 0.0, 0.5 * -lz),
        new IPoint3d(0.5 * lx, 0.0, 0.5 * +lz), Mesh.BPV_FTF);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-0.5 * lx, 0.0, 0.5 * -lz), Mesh.BPV_TTT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-0.5 * lx, 0.0, 0.5 * +lz), Mesh.BPV_TTF);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.5 * lx, 0.0, 0.5 * +lz), Mesh.BPV_FTF);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.5 * lx, 0.0, 0.5 * -lz), Mesh.BPV_FTT);

  }  // ------------------------- end setParticularBoundaryConditions

  @Override
  public void activateParticularCells(BemModel model) {

    if (SolverPreDefinedModel.getProgressiveCellActivation()) {      //-- for progressive activation of cells
      
      //-- start region
      double tol = 0.001;
      double x1 = - 0.5 * strip - tol;
      double x2 = + 0.5 * strip + tol;
      double y1 = notchA - tol;
      double y2 = notchA + tol;
      double z1 = -0.5 * lz - tol;
      double z2 =  0.5 * lz + tol;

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


//  @Override
//  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {
//
//    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
//      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
//      return true;
//    }
//    return false;
//  }

  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, nodeControl, directionControl, dispTotalFactor);
      return true;
    } else if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.INITIAL_ORTHOGONAL_ARC_LENGTH_CONTROL) ||
        SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.CYLINDRICAL_ARC_LENGTH_CONTROL) ||
        SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.GENERALIZED_DISPLACEMENT_CONTROL) ||
        SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.UPDATE_ORTHOGONAL_ARC_LENGTH_CONTROL)) {
      IterativeStrategySelector.setUplIterativeStrategy(dispTotalFactor, solution);
      return true;
    }
    return false;
  }
  
  
}  // ======================================================================  end of class BemCsda3DPetersson3