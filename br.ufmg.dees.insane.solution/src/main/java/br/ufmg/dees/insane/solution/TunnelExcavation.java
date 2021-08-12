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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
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

    /**
     * Creates an ArrayList<String> for each one degeneration labels at
     * assembler
     */

    ArrayList<String> degenerationlabels = degenarationLabelsArray(this.assembler);

    /**
     * Creates an instance of HalfEdgeDataStructure (HEDS) for each degeneration
     * label found in the assembler. These HEDS are stored in a HashMap whose
     * keys are the degeneration labels, also stored as the HEDS id.
     */
    HashMap<String, HalfEdgeDataStructure> mapHEDS = new HashMap<>();
    for (String dl : degenerationlabels) {
      mapHEDS.put(dl, new HalfEdgeDataStructure());
      mapHEDS.get(dl).setId(dl);
    }

    /**
     * Creates a HEDS for entire domain
     */
    HalfEdgeDataStructure allModelHEDS = new HalfEdgeDataStructure();

    /**
     * Auxiliary HashMap for checking the edges and vertices already created
     */
    HashMap<String, Vertex> checkVertexAllModelHEDS = new HashMap<String, Vertex>();
    HashMap<String, Edge> checkEdgeAllModelHEDS = new HashMap<String, Edge>();

    /**
     * it reads the ArrayList that contains all the degeneration labels and
     * fills, from the reading of the mesh elements, one HEDS for each one, in
     * addition to filling the HEDS of the entire domain simultaneously
     */
    for (String dl : degenerationlabels) {
      HashMap<String, Vertex> checkVertexDLHEDS = new HashMap<>();
      HashMap<String, Edge> checkEdgesDLHEDS = new HashMap<String, Edge>();

      // System.out.println(dl);

      // read the element list of assembler and add each one vertex at
      // correspondent HEDS
      for (Element element : this.assembler.getModel().getElementsList()) {
        String elementDegenerationLabel = element.getDegenerations().get(0).getOriginalLabel();

        if (elementDegenerationLabel.equals(dl)) {
          br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid solid = new br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid(element.getLabel());
          // LinkedList<Vertex> elementVertexList = new LinkedList<>();
          Loop loop = new Loop(element.getLabel());
          Face face = new Face(element.getLabel(), loop);

          int auxIndexEdges = 0;
          for (ElementNode node : element.getIncidence()) {
            Vertex v = new Vertex();
            v.setId(node.getLabel());
            v.setCoords(node.getCoords());

            if (!checkVertexDLHEDS.containsKey(v.getId())) {
              mapHEDS.get(dl).addVertex(v);
            }

            if (!checkVertexAllModelHEDS.containsKey(v.getId())) {
              allModelHEDS.addVertex(v);
            }

            checkVertexDLHEDS.put(v.getId(), v);
            checkVertexAllModelHEDS.put(v.getId(), v);
            allModelHEDS.getVertex(v.getId()).getFacesId().add(element.getLabel());
            mapHEDS.get(dl).getVertex(v.getId()).getFacesId().add(element.getLabel());

            // elementVertexList.add(v);

            int il;
            if (auxIndexEdges == element.getIncidence().size() - 1) {
              il = 0;
            } else {
              il = auxIndexEdges + 1;
            }

            Vertex v2 = new Vertex();
            v2.setId(element.getIncidence().get(il).getLabel());
            v2.setCoords(element.getIncidence().get(il).getCoords());
            Vertex edgeStarterVertex = v;
            Vertex edgeFinalVertex = v2;

            if (edgeStarterVertex.getCoords().getY() > edgeFinalVertex.getCoords().getY()) {
              Vertex jk = edgeStarterVertex;
              edgeStarterVertex = edgeFinalVertex;
              edgeFinalVertex = jk;
              jk = null;
            } else if (v.getCoords().getY() == v2.getCoords().getY()) {
              if (v.getCoords().getX() > v2.getCoords().getX()) {
                Vertex jk = edgeStarterVertex;
                edgeStarterVertex = edgeFinalVertex;
                edgeFinalVertex = jk;
                jk = null;
              }
            }

            String edgeId = edgeStarterVertex.getId() + " - " + edgeFinalVertex.getId();
            Edge edge = new Edge(edgeId, edgeStarterVertex, edgeFinalVertex);
            solid.getEdgesList().add(edge);

            if (!checkEdgesDLHEDS.containsKey(edgeId)) {
              mapHEDS.get(dl).getEdgesList().add(edge);
            }
            if (!checkEdgeAllModelHEDS.containsKey(edgeId)) {
              allModelHEDS.getEdgesList().add(edge);
            }

            if (v.getId().equals(edge.getVStart().getId())) {
              mapHEDS.get(dl).searchEdgeByLabel(edge, mapHEDS.get(dl).getEdgesList()).getLeftHalfEdge().setLoop(loop);
              loop.getHalfEdgeList().add(mapHEDS.get(dl).searchEdgeByLabel(edge, mapHEDS.get(dl).getEdgesList()).getLeftHalfEdge());
              allModelHEDS.searchEdgeByLabel(edge, allModelHEDS.getEdgesList()).getLeftHalfEdge().setLoop(loop);
              loop.getHalfEdgeList().add(allModelHEDS.searchEdgeByLabel(edge, allModelHEDS.getEdgesList()).getLeftHalfEdge());
              
            } else if (v.getId().equals(edge.getVEnd().getId())) {
              edge.getRightHalfEdge().setLoop(loop);
              loop.getHalfEdgeList().add(edge.getRightHalfEdge());
              allModelHEDS.searchEdgeByLabel(edge, mapHEDS.get(dl).getEdgesList()).getRightHalfEdge().setLoop(loop);
              loop.getHalfEdgeList().add(allModelHEDS.searchEdgeByLabel(edge, allModelHEDS.getEdgesList()).getRightHalfEdge());
            }

            checkEdgesDLHEDS.put(edgeId, edge);
            checkEdgeAllModelHEDS.put(edgeId, edge);
            auxIndexEdges = auxIndexEdges + 1;

          }

          face.setSolid(solid);
          loop.setFace(face);
          solid.getFacesList().add(face);
          mapHEDS.get(dl).getFacesList().add(face);
          allModelHEDS.getFacesList().add(face);

          // allModelHEDS.fillModelFromAFace(elementVertexList,
          // element.getLabel(), solid);
          // allModelHEDS.getSolidsList().add(solid);
          // mapHEDS.get(dl).fillModelFromAFace(elementVertexList,
          // element.getLabel(), solid);
          // mapHEDS.get(dl).getSolidsList().add(solid);
        }

      }

      for (Face face : mapHEDS.get(dl).getFacesList()) {
        System.out.println(face.getId());
        for (Loop loop: face.getLoopList()) {
          for(HalfEdge he: loop.getHalfEdgeList()) {
            System.out.println(he.getId());
          }
        }

      }
    }
    for (String degenerationLabel : degenerationlabels) {
      HalfEdgeDataStructure heds = mapHEDS.get(degenerationLabel);
      System.out.println("");
      System.out.println(degenerationLabel);
      System.out.print("Lista de Vértices:");
      for (Vertex v : heds.getVerticesList()) {
        System.out.print(" [" + v.getId() + "] ");
      }
      System.out.println("");
      System.out.print("Lista de Faces:");
      for (Face f : heds.getFacesList()) {
        System.out.print(" [" + f.getId() + "(" + f.getVertices().get(0).getId() + ")" + "] ");
      }
      System.out.println("");
      System.out.print("Lista de Arestas:");
      for (Edge e : heds.getEdgesList()) {
        System.out.print(" [" + e.getId() + "|" + e.getLeftHalfEdge().getId() + "] ");
      }
    }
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