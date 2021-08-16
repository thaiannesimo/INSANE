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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;

/**
 * @author
 */
public class TunnelExcavation extends Solution {
  private Assembler assembler;
  private LoadCombination loadCombination;
  private ValueCombination restraintCombination;
  String excavationId = "ExcavationRegion";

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

    HalfEdgeDataStructure masterHEDS = new HalfEdgeDataStructure();
    ArrayList<String> degenerationLabels = new ArrayList<>();

    /**
     * fills the HEDS by reading the elements present in assembler
     */
    for (Element element : this.assembler.getModel().getElementsList()) {
      br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid solid = new br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid(element.getLabel());
      solid.setValue(element.getLabel(), element.getDegenerations().get(0).getOriginalLabel());
      LinkedList<Vertex> elementVerticesList = new LinkedList<>();

      // preenche a lista com as degenerações presentes no modelo
      String did = element.getDegenerations().get(0).getOriginalLabel();
      if (stringCheckerInArrayList(degenerationLabels, did) == false) {
        degenerationLabels.add(did);
      }

      for (ElementNode node : element.getIncidence()) {
        Vertex v = new Vertex();
        v.setId(node.getLabel());
        v.setCoords(node.getCoords());
        if (masterHEDS.checkVertexByLabel(v, masterHEDS.getVerticesList())) {
          elementVerticesList.add(masterHEDS.searchVertexByLabel(v, masterHEDS.getVerticesList()));
        } else {
          elementVerticesList.add(v);
        }
      }
      masterHEDS.fillModelFromAFace(elementVerticesList, element.getLabel(), solid);
      masterHEDS.getSolidsList().add(solid);
    }

    // cria uma HEDS para cada umas das degenerações presentes
    HashMap<String, HalfEdgeDataStructure> mapHEDS = mapHEDSCreator(degenerationLabels, masterHEDS);
    String b = "b";
    // HalfEdgeDataStructure heds = masterHEDS;
    // for (String dlal: degenerationLabels) {
    // mapHEDS.get(dlal)= masterHEDS.clone();
    // }

    // for (br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid solid :
    // masterHEDS.getSolidsList()) {
    // for (Face face : solid.getFacesList()) {
    // Element element = null;
    // if (solid.getValue(face.getId()).getClass().equals(element)) {
    // element = (Element) solid.getValue(face.getId());
    // String dle = element.getDegenerations().get(0).getOriginalLabel();
    // for (String dlal : degenerationLabels) {
    // if (dlal.equals(dle)) {
    //
    //
    // }
    // }
    //
    // }
    //
    // }
    // }

  }

  /**
   * Cria um hashmap contendo uma HEDS para cada String da lista
   * 
   * @param ArrayList<String>
   * @return HashMap <String, HalfEdgeDataStructure>
   */
  private static HashMap<String, HalfEdgeDataStructure> mapHEDSCreator(ArrayList<String> degenerationLabels, HalfEdgeDataStructure baseHEDS) {
    HashMap<String, HalfEdgeDataStructure> mapHEDS = new HashMap<>();
    HashMap<String, LinkedList<Face>> mapDLFacesToRemove = identifyFacesToRemove(baseHEDS, degenerationLabels);
    for (String dl : degenerationLabels) {
      mapHEDS.put(dl, baseHEDS.clone());
      mapHEDS.get(dl).setId(dl);
      for (Face face: mapDLFacesToRemove.get(dl)) {
        mapHEDS.get(dl).removeFace(face.getId());
      }
    }
    return mapHEDS;
  }
/**
 * Identifica as faces para serem removidas de uma HEDS com base na degeneração
 * @param h
 * @param dl
 * @return
 */
  private static HashMap<String, LinkedList<Face>> identifyFacesToRemove(HalfEdgeDataStructure h, ArrayList<String> dl) {
    HashMap<String, LinkedList<Face>> facesToRemove = new HashMap<>();
    for (String deg: dl) {
      facesToRemove.put(deg, new LinkedList<Face>());
    }
    for (br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid solid : h.getSolidsList()) {
      String solidDL = solid.getValue(solid.getId()).toString();
      for (String dlid : dl) {
        if (!solidDL.equals(dlid)) {
          for (Face solidFace : solid.getFacesList()) {
            facesToRemove.get(dlid).add(solidFace);
          }
        }

      }
    }
    return facesToRemove;
  }

  /**
   * Returns false if the proposed id for the vertex is not contained in the
   * array
   */
  private static boolean idCheckerInVertexArrayList(LinkedList<Vertex> arrayToAnalyze, String idProposal) {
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
      String did = el.getDegenerations().get(0).getOriginalLabel();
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