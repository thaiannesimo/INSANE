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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.solver.Crout;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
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

    // Generation of geometric elements.
    ArrayList<Edge> allEdges = new ArrayList<Edge>();
    ArrayList<Vertex> allVertices = new ArrayList<Vertex>();
    ArrayList<Edge> grountEdges = new ArrayList<Edge>();
    ArrayList<Vertex> grountVertices = new ArrayList<Vertex>();
    ArrayList<Edge> excavationEdges = new ArrayList<Edge>();
    ArrayList<Vertex> excavationVertices = new ArrayList<Vertex>();
    String excavationId = "ExcavationRegion";

    for (Element el : this.getAssembler().getModel().getElementsList()) {
      String elementLabel = el.getLabel();
      String regionId = el.getDegenerations().get(0).getOriginalLabel();

      if (!regionId.equals(excavationId)) {
        ArrayList<ElementNode> elementNodes = el.getIncidence();

        for (int i = 0; i < elementNodes.size(); i++) {
          double[] v1;
          String v1Id;

          if (i == 0) {
            v1 = elementNodes.get(elementNodes.size() - 1).getCoords();
            v1Id = elementNodes.get(elementNodes.size() - 1).getLabel();
          } else {
            v1 = elementNodes.get(i - 1).getCoords();
            v1Id = elementNodes.get(i - 1).getLabel();
          }

          double[] v2 = elementNodes.get(i).getCoords();
          String v2Id = elementNodes.get(i).getLabel();
          IPoint3d ip1 = new IPoint3d(v1);
          IPoint3d ip2 = new IPoint3d(v2);

          // String vertexIId = "x,y,z" + ip1.getX() + "," + ip1.getY() + "," +
          // ip1.getZ();
          // String vertexFId = "x,y,z" + ip2.getX() + "," + ip2.getY() + "," +
          // ip2.getZ();
          Vertex vI = new Vertex(v1Id, ip1);
          Vertex vF = new Vertex(v2Id, ip2);

          if (idCheckerInVertexArrayList(grountVertices, v2Id) == false) {
            grountVertices.add(vF);
          }
          if (idCheckerInVertexArrayList(allVertices, v2Id) == false) {
            allVertices.add(vF);
          }

          /**
           * orders the vertices in the ascending y direction followed by the
           * ascending x direction
           */
          if (vI.getCoords().getY() > vF.getCoords().getY()) {
            Vertex jk = vI;
            vI = vF;
            vF = jk;
            jk = null;
          } else if (vI.getCoords().getY() == vF.getCoords().getY()) {
            if (vI.getCoords().getX() > vF.getCoords().getX()) {
              Vertex jk = vI;
              vI = vF;
              vF = jk;
              jk = null;
            }
          }

          String edgeId = vI.getId() + "-" + vF.getId();
          Edge e = new Edge(edgeId, vI, vF);
          if (idCheckerInEdgesArrayList(grountEdges, edgeId) == false) {
            grountEdges.add(e);
          }
          if (idCheckerInEdgesArrayList(allEdges, edgeId) == false) {
            allEdges.add(e);
          }
        }
      } else {
        ArrayList<ElementNode> elementNodes = el.getIncidence();

        for (int i = 0; i < elementNodes.size(); i++) {
          double[] v1;
          String v1Id;

          if (i == 0) {
            v1 = elementNodes.get(elementNodes.size() - 1).getCoords();
            v1Id = elementNodes.get(elementNodes.size() - 1).getLabel();
          } else {
            v1 = elementNodes.get(i - 1).getCoords();
            v1Id = elementNodes.get(i - 1).getLabel();
          }

          double[] v2 = elementNodes.get(i).getCoords();
          String v2Id = elementNodes.get(i).getLabel();

          IPoint3d ip1 = new IPoint3d(v1);
          IPoint3d ip2 = new IPoint3d(v2);

          // String vertexIId = "x,y,z" + ip1.getX() + "," + ip1.getY() + "," +
          // ip1.getZ();
          // String vertexFId = "x,y,z" + ip2.getX() + "," + ip2.getY() + "," +
          // ip2.getZ();
          Vertex vI = new Vertex(v1Id, ip1);
          Vertex vF = new Vertex(v2Id, ip2);
          if (idCheckerInVertexArrayList(excavationVertices, v2Id) == false) {
            excavationVertices.add(vF);
          }
          if (idCheckerInVertexArrayList(allVertices, v2Id) == false) {
            allVertices.add(vF);
          }

          /**
           * orders the vertices in the ascending y direction followed by the
           * ascending x direction
           */
          if (vI.getCoords().getY() > vF.getCoords().getY()) {
            Vertex jk = vI;
            vI = vF;
            vF = jk;
            jk = null;
          } else if (vI.getCoords().getY() == vF.getCoords().getY()) {
            if (vI.getCoords().getX() > vF.getCoords().getX()) {
              Vertex jk = vI;
              vI = vF;
              vF = jk;
              jk = null;
            }
          }

          String edgeId = vI.getId() + "-" + vF.getId();
          Edge e = new Edge(edgeId, vI, vF);

          if (idCheckerInEdgesArrayList(excavationEdges, edgeId) == false) {
            excavationEdges.add(e);
          }
          if (idCheckerInEdgesArrayList(allEdges, edgeId) == false) {
            allEdges.add(e);
          }
        }
      }
    }
    ArrayList<Vertex> excavationContourVertices = new ArrayList<Vertex>();
    for (int i = 0; i < excavationVertices.size(); i++) {
      if (idCheckerInVertexArrayList(grountVertices, excavationVertices.get(i).getId()) == true) {
        excavationContourVertices.add(excavationVertices.get(i));
      }
    }

    ArrayList<Edge> excavationContourEdges = new ArrayList<Edge>();
    for (int i = 0; i < excavationEdges.size(); i++) {
      if (idCheckerInEdgesArrayList(grountEdges, excavationEdges.get(i).getId()) == true) {
        excavationContourEdges.add(excavationEdges.get(i));
      }
    }

  }

  /**
   * Returns false if the proposed id for the vertex is not contained in the
   * array
   */
  private static boolean idCheckerInVertexArrayList(ArrayList<Vertex> arrayToAnalyze, String idProposal) {
    int v = 0;
    for (int i = 0; i < arrayToAnalyze.size(); i++) {
      if (arrayToAnalyze.get(i).getId().equals(idProposal)) {
        v = v + 1;
      }
    }
    if (v != 0) {
      return true;
    } else {
      return false;
    }
  }

  /**
   * Returns false if the proposed id for the edge is not contained in the
   * ArrayList<Edge>.
   */
  private static boolean idCheckerInEdgesArrayList(ArrayList<Edge> arrayToAnalyze, String idProposal) {
    int v = 0;
    for (int i = 0; i < arrayToAnalyze.size(); i++) {
      if (arrayToAnalyze.get(i).getId().equals(idProposal)) {
        v = v + 1;
      }
    }
    if (v != 0) {
      return true;
    } else {
      return false;
    }
  }

  private static boolean stringCheckerInArrayList(ArrayList<String> arrayToAnalyze, String idProposal) {
    int v = 0;
    for (int i = 0; i < arrayToAnalyze.size(); i++) {
      if (arrayToAnalyze.get(i).equals(idProposal)) {
        v = v + 1;
      }
    }
    if (v != 0) {
      return true;
    } else {
      return false;
    }
  }

  private static Vertex setVertex(Vertex v) {
    return v;
  }

  // generates the degeneration labels array
  private static ArrayList<String> degenarationLabelsArray(Assembler assembler) {
    ArrayList<String> arrayToBeFilled = new ArrayList<String>();
    for (Element el : assembler.getModel().getElementsList()) {
      String did = el.getDegenerations().get(0).getLabel();
      if (stringCheckerInArrayList(arrayToBeFilled, did) == false) {
        arrayToBeFilled.add(did);
      }
    }
    return arrayToBeFilled;
  }
  
  
  private void orderVertices(Vertex vI, Vertex vF) {
    if (vI.getCoords().getY() > vF.getCoords().getY()) {
      Vertex jk = vI;
      vI = vF;
      vF = jk;
      jk = null;
    } else if (vI.getCoords().getY() == vF.getCoords().getY()) {
      if (vI.getCoords().getX() > vF.getCoords().getX()) {
        Vertex jk = vI;
        vI = vF;
        vF = jk;
        jk = null;
      }
    }
    vI = setVertex(vI);
    vF = setVertex(vF);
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