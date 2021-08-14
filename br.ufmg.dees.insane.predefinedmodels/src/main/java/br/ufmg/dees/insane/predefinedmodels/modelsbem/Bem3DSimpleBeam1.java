package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import br.ufmg.dees.insane.analysismodel.BemSolidElasticity;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin3D;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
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

/** .
 */
public class Bem3DSimpleBeam1 extends BemModelInstance {

  private static double dE = 2500.0;
  private static double dNu = 0.3;

  // ----------------------------------------------

  private static Double lengthx = 100.0;
  private static Double lengthy = 20.0;
  private static Double lengthz = 10.0;
  private static double strip = 0.05;  // -- central strip, relative to total lenght (0 < strip < 1)
  private static double lengthA = 0.3;  // -- internal volume hight, relative do lengthy (0 < lengtha < 1)

  private static Double[] dispCtrlParameters = new Double[] { 7., 2., +0.001 };
  
  // ----------------------------------------------

  private static boolean centralLoad = true;
  private static Double q1 = -1000.0 / (strip * lengthx * lengthz);

  private static boolean distributedLoad = false;
  private static Double q2 = -10000.0 / (lengthx * lengthz);

  // ----------------------------------------------

  private static int nunFactorlessElementsX = 5;
  private static int nunFactorlessElementsY = 3;
  private static int nunFactorlessElementsZ = 4;
  private static int nunFactorlessElemAlongStrip = 2;
  private static int nunFactorlessElementsA = 2;
  
  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "x" + lengthx.intValue() + "y" + lengthy.intValue() + "z" + lengthz.intValue());
    setFactorLessCode("" + nunFactorlessElementsX + nunFactorlessElementsY + nunFactorlessElementsZ);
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

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_MAZARS)) {
      MaterialSelector.setMazars(model, 0, dE, dNu, new double[] { 0.0001, 0.95, 10000.0, 1.0, 3000.0 });
      return true;
    }
    return false;
  }

    
  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // ------------------------- corner points (vertices)

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();

    GeometryCorner vRB1 = new GeometryCorner("vRB1", Mesh.BPV_TTF, new IPoint3d(0.0, 0.0, 0.5 * +lengthz));
    GeometryCorner vLB1 = new GeometryCorner("vLB1", Mesh.BPV_TTT, new IPoint3d(0.0, 0.0, 0.5 * -lengthz));
    GeometryCorner vRT1 = new GeometryCorner("vRT1", Mesh.BPV_FFF, new IPoint3d(0.0, lengthy, 0.5 * +lengthz));
    GeometryCorner vLT1 = new GeometryCorner("vLT1", Mesh.BPV_FFF, new IPoint3d(0.0, lengthy, 0.5 * -lengthz));
    GeometryCorner vRM1 = new GeometryCorner("vRM1", Mesh.BPV_FFF, new IPoint3d(0.0, lengthA * lengthy, 0.5 * +lengthz));
    GeometryCorner vLM1 = new GeometryCorner("vLM1", Mesh.BPV_FFF, new IPoint3d(0.0, lengthA * lengthy, 0.5 * -lengthz));

    GeometryCorner vRB2 = new GeometryCorner("vRB2", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx * (1.0 - strip), 0.0, 0.5 * +lengthz));
    GeometryCorner vLB2 = new GeometryCorner("vLB2", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx * (1.0 - strip), 0.0, 0.5 * -lengthz));
    GeometryCorner vRT2 = new GeometryCorner("vRT2", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx * (1.0 - strip), lengthy, 0.5 * +lengthz));
    GeometryCorner vLT2 = new GeometryCorner("vLT2", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx * (1.0 - strip), lengthy, 0.5 * -lengthz));
    GeometryCorner vRM2 = new GeometryCorner("vRM2", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx * (1.0 - strip), lengthA * lengthy, 0.5 * +lengthz));
    GeometryCorner vLM2 = new GeometryCorner("vLM2", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx * (1.0 - strip), lengthA * lengthy, 0.5 * -lengthz));

    GeometryCorner vRB3 = new GeometryCorner("vRB3", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx * (1.0 + strip), 0.0, 0.5 * +lengthz));
    GeometryCorner vLB3 = new GeometryCorner("vLB3", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx * (1.0 + strip), 0.0, 0.5 * -lengthz));
    GeometryCorner vRT3 = new GeometryCorner("vRT3", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx * (1.0 + strip), lengthy, 0.5 * +lengthz));
    GeometryCorner vLT3 = new GeometryCorner("vLT3", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx * (1.0 + strip), lengthy, 0.5 * -lengthz));
    GeometryCorner vRM3 = new GeometryCorner("vRM3", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx * (1.0 + strip), lengthA * lengthy, 0.5 * +lengthz));
    GeometryCorner vLM3 = new GeometryCorner("vLM3", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx * (1.0 + strip), lengthA * lengthy, 0.5 * -lengthz));

    GeometryCorner vRB4 = new GeometryCorner("vRB4", Mesh.BPV_FTF, new IPoint3d(lengthx, 0.0, 0.5 * +lengthz));
    GeometryCorner vLB4 = new GeometryCorner("vLB4", Mesh.BPV_FTT, new IPoint3d(lengthx, 0.0, 0.5 * -lengthz));
    GeometryCorner vRT4 = new GeometryCorner("vRT4", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthy, 0.5 * +lengthz));
    GeometryCorner vLT4 = new GeometryCorner("vLT4", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthy, 0.5 * -lengthz));
    GeometryCorner vRM4 = new GeometryCorner("vRM4", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthA * lengthy, 0.5 * +lengthz));
    GeometryCorner vLM4 = new GeometryCorner("vLM4", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthA * lengthy, 0.5 * -lengthz));
    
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
    
    
    // ------------------------- edges lines
    
    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    GeometryEdge eBlr1 = new GeometryLine("eBlr1", Mesh.BPV_TTF, vLB1, vRB1, nunFactorlessElementsZ, Shapes.LINEAR);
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

    GeometryEdge eBlr4 = new GeometryLine("eBlr4", Mesh.BPV_FTF, vLB4, vRB4, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eMlr4 = new GeometryLine("eMlr4", Mesh.BPV_FFF, vLM4, vRM4, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eTlr4 = new GeometryLine("eTlr4", Mesh.BPV_FFF, vLT4, vRT4, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge eRbm4 = new GeometryLine("eRbm4", Mesh.BPV_FFF, vRB4, vRM4, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eRmt4 = new GeometryLine("eRmt4", Mesh.BPV_FFF, vRM4, vRT4, nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge eLbm4 = new GeometryLine("eLbm4", Mesh.BPV_FFF, vLB4, vLM4, nunFactorlessElementsA, Shapes.LINEAR);
    GeometryEdge eLmt4 = new GeometryLine("eLmt4", Mesh.BPV_FFF, vLM4, vLT4, nunFactorlessElementsY, Shapes.LINEAR);
    
    GeometryEdge eRB12 = new GeometryLine("eRB12", Mesh.BPV_FFF, vRB1, vRB2, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge eRB23 = new GeometryLine("eRB23", Mesh.BPV_FFF, vRB2, vRB3, nunFactorlessElemAlongStrip, Shapes.LINEAR);
    GeometryEdge eRB34 = new GeometryLine("eRB34", Mesh.BPV_FFF, vRB3, vRB4, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge eRT12 = new GeometryLine("eRT12", Mesh.BPV_FFF, vRT1, vRT2, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge eRT23 = new GeometryLine("eRT23", Mesh.BPV_FFF, vRT2, vRT3, nunFactorlessElemAlongStrip, Shapes.LINEAR);
    GeometryEdge eRT34 = new GeometryLine("eRT34", Mesh.BPV_FFF, vRT3, vRT4, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge eLB12 = new GeometryLine("eLB12", Mesh.BPV_FFF, vLB1, vLB2, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge eLB23 = new GeometryLine("eLB23", Mesh.BPV_FFF, vLB2, vLB3, nunFactorlessElemAlongStrip, Shapes.LINEAR);
    GeometryEdge eLB34 = new GeometryLine("eLB34", Mesh.BPV_FFF, vLB3, vLB4, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge eLT12 = new GeometryLine("eLT12", Mesh.BPV_FFF, vLT1, vLT2, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge eLT23 = new GeometryLine("eLT23", Mesh.BPV_FFF, vLT2, vLT3, nunFactorlessElemAlongStrip, Shapes.LINEAR);
    GeometryEdge eLT34 = new GeometryLine("eLT34", Mesh.BPV_FFF, vLT3, vLT4, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge eRM12 = new GeometryLine("eRM12", Mesh.BPV_FFF, vRM1, vRM2, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge eRM23 = new GeometryLine("eRM23", Mesh.BPV_FFF, vRM2, vRM3, nunFactorlessElemAlongStrip, Shapes.LINEAR);
    GeometryEdge eRM34 = new GeometryLine("eRM34", Mesh.BPV_FFF, vRM3, vRM4, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge eLM12 = new GeometryLine("eLM12", Mesh.BPV_FFF, vLM1, vLM2, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge eLM23 = new GeometryLine("eLM23", Mesh.BPV_FFF, vLM2, vLM3, nunFactorlessElemAlongStrip, Shapes.LINEAR);
    GeometryEdge eLM34 = new GeometryLine("eLM34", Mesh.BPV_FFF, vLM3, vLM4, nunFactorlessElementsX, Shapes.LINEAR);
    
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
    
    edgesGeometry.add(eRB12);
    edgesGeometry.add(eRB23);
    edgesGeometry.add(eRB34);
    edgesGeometry.add(eRT12);
    edgesGeometry.add(eRT23);
    edgesGeometry.add(eRT34);
    edgesGeometry.add(eRM12);
    edgesGeometry.add(eRM23);
    edgesGeometry.add(eRM34);
    edgesGeometry.add(eLB12);
    edgesGeometry.add(eLB23);
    edgesGeometry.add(eLB34);
    edgesGeometry.add(eLT12);
    edgesGeometry.add(eLT23);
    edgesGeometry.add(eLT34);
    edgesGeometry.add(eLM12);
    edgesGeometry.add(eLM23);
    edgesGeometry.add(eLM34);
    
    // ------------------------- boundary surfaces
    
    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();
    
    GeometrySurface s1B = new GeometrySurface("s1B", Mesh.BPV_FFF, eBlr1, eRbm1, eMlr1, eLbm1, +1, +1, -1, -1);
    GeometrySurface s1T = new GeometrySurface("s1T", Mesh.BPV_FFF, eMlr1, eRmt1, eTlr1, eLmt1, +1, +1, -1, -1);
    GeometrySurface s4B = new GeometrySurface("s4B", Mesh.BPV_FFF, eBlr4, eLbm4, eMlr4, eRbm4, -1, +1, +1, -1);
    GeometrySurface s4T = new GeometrySurface("s4T", Mesh.BPV_FFF, eMlr4, eLmt4, eTlr4, eRmt4, -1, +1, +1, -1);
    
    GeometrySurface sT12 = new GeometrySurface("sT12", Mesh.BPV_FFF, eRT12, eTlr2, eLT12, eTlr1, +1, -1, -1, +1);
    GeometrySurface sT23 = new GeometrySurface("sT23", Mesh.BPV_FFF, eRT23, eTlr3, eLT23, eTlr2, +1, -1, -1, +1);
    GeometrySurface sT34 = new GeometrySurface("sT34", Mesh.BPV_FFF, eRT34, eTlr4, eLT34, eTlr3, +1, -1, -1, +1);
    GeometrySurface sB12 = new GeometrySurface("sB12", Mesh.BPV_FFF, eRB12, eBlr1, eLB12, eBlr2, -1, -1, +1, +1);
    GeometrySurface sB23 = new GeometrySurface("sB23", Mesh.BPV_FFF, eRB23, eBlr2, eLB23, eBlr3, -1, -1, +1, +1);
    GeometrySurface sB34 = new GeometrySurface("sB34", Mesh.BPV_FFF, eRB34, eBlr3, eLB34, eBlr4, -1, -1, +1, +1);

    GeometrySurface sRT12 = new GeometrySurface("sRT12", Mesh.BPV_FFF, eRT12, eRmt1, eRM12, eRmt2, -1, -1, +1, +1);
    GeometrySurface sRT23 = new GeometrySurface("sRT23", Mesh.BPV_FFF, eRT23, eRmt2, eRM23, eRmt3, -1, -1, +1, +1);
    GeometrySurface sRT34 = new GeometrySurface("sRT34", Mesh.BPV_FFF, eRT34, eRmt3, eRM34, eRmt4, -1, -1, +1, +1);
    GeometrySurface sRB12 = new GeometrySurface("sRB12", Mesh.BPV_FFF, eRM12, eRbm1, eRB12, eRbm2, -1, -1, +1, +1);
    GeometrySurface sRB23 = new GeometrySurface("sRB23", Mesh.BPV_FFF, eRM23, eRbm2, eRB23, eRbm3, -1, -1, +1, +1);
    GeometrySurface sRB34 = new GeometrySurface("sRB34", Mesh.BPV_FFF, eRM34, eRbm3, eRB34, eRbm4, -1, -1, +1, +1);
    GeometrySurface sLT12 = new GeometrySurface("sLT12", Mesh.BPV_FFF, eLT12, eLmt2, eLM12, eLmt1, +1, -1, -1, +1);
    GeometrySurface sLT23 = new GeometrySurface("sLT23", Mesh.BPV_FFF, eLT23, eLmt3, eLM23, eLmt2, +1, -1, -1, +1);
    GeometrySurface sLT34 = new GeometrySurface("sLT34", Mesh.BPV_FFF, eLT34, eLmt4, eLM34, eLmt3, +1, -1, -1, +1);
    GeometrySurface sLB12 = new GeometrySurface("sLB12", Mesh.BPV_FFF, eLM12, eLbm2, eLB12, eLbm1, +1, -1, -1, +1);
    GeometrySurface sLB23 = new GeometrySurface("sLB23", Mesh.BPV_FFF, eLM23, eLbm3, eLB23, eLbm2, +1, -1, -1, +1);
    GeometrySurface sLB34 = new GeometrySurface("sLB34", Mesh.BPV_FFF, eLM34, eLbm4, eLB34, eLbm3, +1, -1, -1, +1);
    
    // ------------------------- internal surfaces that delimit a volume
    String internal = new String();
    GeometrySurface s2B = new GeometrySurface("s2B", eBlr2, eRbm2, eMlr2, eLbm2, +1, +1, -1, -1, internal);
    GeometrySurface s3B = new GeometrySurface("s2B", eBlr3, eLbm3, eMlr3, eRbm3, -1, +1, +1, -1, internal);
    GeometrySurface sM23 = new GeometrySurface("sM23", eMlr2, eRM23, eMlr3, eLM23, +1, +1, -1, -1, internal);

    
    surfaceGeometry.add(s1B);
    surfaceGeometry.add(s1T);
    surfaceGeometry.add(s4B);
    surfaceGeometry.add(s4T);
    surfaceGeometry.add(sT12);
    surfaceGeometry.add(sT23);
    surfaceGeometry.add(sT34);
    surfaceGeometry.add(sB12);
    surfaceGeometry.add(sB23);
    surfaceGeometry.add(sB34);
    surfaceGeometry.add(sRT12);
    surfaceGeometry.add(sRT23);
    surfaceGeometry.add(sRT34);
    surfaceGeometry.add(sRB12);
    surfaceGeometry.add(sRB23);
    surfaceGeometry.add(sRB34);
    surfaceGeometry.add(sLT12);
    surfaceGeometry.add(sLT23);
    surfaceGeometry.add(sLT34);
    surfaceGeometry.add(sLB12);
    surfaceGeometry.add(sLB23);
    surfaceGeometry.add(sLB34);

    surfaceGeometry.add(s2B);
    surfaceGeometry.add(s3B);
    surfaceGeometry.add(sM23);
    
    // ------------------------- volumes (to be discretized in cells) : in order: a surface and its opposite surfface
    
    ArrayList<GeometryVolume> volumeGeometry = new ArrayList<GeometryVolume>();
    
    GeometryVolume volumA = new GeometryVolume("volumA", sRB23, sLB23, sB23, sM23, s2B, s3B);
    
    volumeGeometry.add(volumA);
    
    // ------------------------- 
    
    BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry, volumeGeometry);
    bemMesh.add(boundaryI);

  } // ------------------------- end of:  setUpGeometryAndDiscretizationParameters

  
  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometrySurface> surfaceGeometry = bemMesh.get(0).getSurfaceGeometry();

    if (centralLoad) {
      double[] deadLoad1 = new double[] { 0.0, q1, 0.0 };
      BemLoadings.applyConstantLoad(deadLoad1, Geometry.getGeometrySurface("sT23", surfaceGeometry), model);
    } else if (distributedLoad) {
      double[] deadLoad2 = new double[] { 0.0, q2, 0.0 };
      BemLoadings.applyConstantLoad(deadLoad2, Geometry.getGeometrySurface("sT12", surfaceGeometry), model);
      BemLoadings.applyConstantLoad(deadLoad2, Geometry.getGeometrySurface("sT23", surfaceGeometry), model);
      BemLoadings.applyConstantLoad(deadLoad2, Geometry.getGeometrySurface("sT34", surfaceGeometry), model);
    } else {
      System.out.println("\n\n @----> Load type error, on Bem3DSimpleBeam1 ! \n\n");
    }
  }  // ------------------------ end setUpLoadings

  
  
  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }
    return false;
  }

  
}  // ======================================================================  end of class Bem3DSimpleBeam1
