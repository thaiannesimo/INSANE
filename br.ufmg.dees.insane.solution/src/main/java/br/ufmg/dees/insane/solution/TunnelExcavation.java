/**
 * 
 */
package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.BfsKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CkzKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.Heterosis;
import br.ufmg.dees.insane.analysismodel.Line1D;
import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.analysismodel.Line3D;
import br.ufmg.dees.insane.analysismodel.MzcKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStress;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.linearalgebra.solver.Crout;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Observable;

/**
 * @author
 */
public class TunnelExcavation extends Solution {
  private Assembler assembler;
  private LoadCombination loadCombination;
  private ValueCombination restraintCombination;

  @Override
  public Assembler getAssembler() {
    return this.assembler;
  }

  @Override

  public void setAssembler(Assembler asb) {
    this.assembler = asb;
    // asb.init();
  }

  /**
   * Returns keys.
   * 
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[1];
    keys[0] = "Not Supported";
    return keys;
  }

  @Override
  public void execute() throws Exception {
    SteadyState s = new SteadyState();
    s.setSolverType(this.getSolverType());
    s.setAssembler(assembler);
    s.setLoadCombination(loadCombination);
    s.execute();

    /**
     * TODO Auto-generated method stub File stage2 = new
     * File("C:\\Users\\mathe\\OneDrive\\Documentos\\Teste 2 - Escavação\\Teste
     * 2 - Escavação\\Processing-01\\stage2.xml"); try { stage2.createNewFile();
     * } catch (IOException e2) { // TODO Auto-generated catch block
     * e2.printStackTrace(); } FileWriter st2FW = null; try { st2FW = new
     * FileWriter("C:\\Users\\mathe\\OneDrive\\Documentos\\Teste 2 -
     * Escavação\\Teste 2 - Escavação\\Processing-01\\stage2.xml"); } catch
     * (IOException e1) { // TODO Auto-generated catch block
     * e1.printStackTrace(); }
     */

    /**
     * SteadyState p = new SteadyState(); Assembler a =
     * Assembler.AssemblerFactory.createInstance(p.getModel(),
     * p.getSolution().getSolverType(),
     * p.getSolution().getClass().getSimpleName()); ArrayList<Assembler> al =
     * new ArrayList<Assembler>(); for (Element el :
     * this.p.getModel().getElementsList()) { String idLabel = el.getLabel();
     * String regionId = el.getDegenerations().get(0).getOriginalLabel(); String
     * sExcId = "ExcavationRegion"; if (!regionId.equals(sExcId)) { try {
     * st2FW.write("<ElementLabel=" + idLabel + ">\n"); } catch (IOException e)
     * { // TODO Auto-generated catch block e.printStackTrace(); } } } try {
     * st2FW.close(); } catch (IOException e) { // TODO Auto-generated catch
     * block e.printStackTrace(); }
     */
  }

  @Override
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  @Override
  public ValueCombination getRestraintCombination() {
    return restraintCombination;
  }

  @Override
  public void setLoadCombination(LoadCombination lc) {
    this.getAssembler().getModel().setCurrentLoadCombination(lc.getLabel());
    this.loadCombination = lc;
  }

  @Override
  public void setRestraintCombination(ValueCombination lc) {
    ((GFemModel) this.getAssembler().getModel()).setCurrentRestraintCombination(lc.getLabel());
    this.restraintCombination = lc;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BfsKirchhoffPlate || am instanceof CkzKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame
        || am instanceof Grid || am instanceof Heterosis || am instanceof Line1D || am instanceof Line2D || am instanceof Line3D || am instanceof MzcKirchhoffPlate || am instanceof PlaneFrame
        || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss || am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate
        || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame) {
      return true;
    }
    return false;
  }

  /**
   * @Override public LoadCombination getLoadCombination() { // TODO
   *           Auto-generated method stub return null; }
   * @Override public ValueCombination getRestraintCombination() { // TODO
   *           Auto-generated method stub return null; }
   * @Override public void setLoadCombination(LoadCombination loadCombination) {
   *           // TODO Auto-generated method stub }
   * @Override public void setRestraintCombination(ValueCombination rc) { //
   *           TODO Auto-generated method stub }
   * @Override public boolean isCombinable(AnalysisModel am) { // TODO
   *           Auto-generated method stub return true; }
   */
}