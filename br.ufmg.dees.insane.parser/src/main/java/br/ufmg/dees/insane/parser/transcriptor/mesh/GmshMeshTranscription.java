package br.ufmg.dees.insane.parser.transcriptor.mesh;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;

/**
 * A class that represents the mesh entities for Gmsh importation.
 * @author Rafael Bayao
 * @since 23/11/2020
 */
public class GmshMeshTranscription {
  private GmshNodeTranscription[] nodes;
  private GmshEdgeTranscription[] edges;
  private GmshFaceTranscription[] faces;
  private String meshName;
  private ArrayList<GmshEntityBlock> blocks = new ArrayList<>();
  private HalfEdgeDataStructure heds;
  
  
  /**
   * Return the nodes the MeshNodeTranscription[].
   * @return nodes the MeshNodeTranscription[]
   */
  public GmshNodeTranscription[] getNodes() {
    return nodes;
  }

  /**
   * Set the nodes the MeshNodeTranscription[].
   * @param nodes the MeshNodeTranscription[]
   */
  public void setNodes(GmshNodeTranscription[] nodes) {
    this.nodes = nodes.clone();
  }

  /**
   * Return the edges the MeshEdgeTranscription[].
   * @return edges the MeshEdgeTranscription[]
   */
  public GmshEdgeTranscription[] getEdges() {
    return edges;
  }

  /**
   * Set the edges the MeshEdgeTranscription[].
   * @param edges the MeshEdgeTranscription[
   */
  public void setEdges(GmshEdgeTranscription[] edges) {
    this.edges = edges.clone();
  }

  
  /**
   * Return the face the MeshFaceTranscription[].
   * @return face the MeshFaceTranscription[]
   */
  public GmshFaceTranscription[] getFace() {
    return faces;
  }

  /**
   * Set the face the MeshFaceTranscription[].
   * @param face the MeshFaceTranscription[]
   */
  public void setFace(GmshFaceTranscription[] face) {
    this.faces = face.clone();
  }

  /**
   * Return meshName the Mesh model name.
   * @return meshName the String
   */
  public String getMeshName() {
    return meshName;
  }

  /**
   * Set the meshName the String.
   * @param meshName the String
   */
  public void setMeshName(String meshName) {
    this.meshName = meshName;
  }

  /**
   * @return the blocks
   */
  public ArrayList<GmshEntityBlock> getBlocks() {
    return blocks;
  }

  /**
   * @param blocks the blocks to set
   */
  public void setBlocks(ArrayList<GmshEntityBlock> blocks) {
    this.blocks = blocks;
  }
  
  public void addEntityBlock(GmshEntityBlock block) {
    this.blocks.add(block);
  }
  
  /**
   * Creates HEDs from transcripted mesh
   * @return
   */
  public HalfEdgeDataStructure getHalfEdgeDataStructure() {
    heds = new HalfEdgeDataStructure();
    HashMap<String, Vertex> verticesMap = new HashMap <>();
    HashMap<String, Edge> edgesMap = new HashMap<>();
    
    fillVertices(verticesMap);
    fillEdges(verticesMap, edgesMap);
    fillFaces(edgesMap);
    
    
    return heds;
  }

  /**
   * Fill HEDs faces
   * @param edgesMap
   */
  private void fillFaces(HashMap<String, Edge> edgesMap) {
    
    for (GmshFaceTranscription face : faces) {
      LinkedList<HalfEdge> hEdgesOriginalFaceList = heds.getHalfEdgesToFace(face.getEdgesList(edgesMap));
      Face newFace = face.toFace(hEdgesOriginalFaceList);
      heds.getFacesList().add(newFace);
    }

    
  }

  /**
   * Fill HEDS edges
   * @param verticesMap
   * @param edgesMap
   */
  private void fillEdges(HashMap<String, Vertex> verticesMap, HashMap<String, Edge> edgesMap) {
    for (GmshEdgeTranscription edge : edges) {
      Edge newEdge = edge.toEdge(verticesMap);
      heds.getEdgesList().add(newEdge);
      edgesMap.put(newEdge.getId(), newEdge);
    }
    
  }

  /**
   * Fill edges vertices
   * @param verticesMap
   */
  private void fillVertices(HashMap<String, Vertex> verticesMap) {
    for (GmshNodeTranscription node : nodes) {
      Vertex newVertex = node.toVertex();
      heds.getVerticesList().add(newVertex);
      verticesMap.put(newVertex.getId(), newVertex);
    }
    
  }
  

}
