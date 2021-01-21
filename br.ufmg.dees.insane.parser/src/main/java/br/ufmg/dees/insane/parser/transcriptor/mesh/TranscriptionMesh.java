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
public class TranscriptionMesh {
  private MeshNodeTranscription[] nodes;
  private MeshEdgeTranscription[] edges;
  private MeshFaceTranscription[] faces;
  private String meshName;
  private ArrayList<EntityBlock> blocks = new ArrayList<>();
  private HalfEdgeDataStructure heds;
  
  
  /**
   * Return the nodes the MeshNodeTranscription[].
   * @return nodes the MeshNodeTranscription[]
   */
  public MeshNodeTranscription[] getNodes() {
    return nodes;
  }

  /**
   * Set the nodes the MeshNodeTranscription[].
   * @param nodes the MeshNodeTranscription[]
   */
  public void setNodes(MeshNodeTranscription[] nodes) {
    this.nodes = nodes.clone();
  }

  /**
   * Return the edges the MeshEdgeTranscription[].
   * @return edges the MeshEdgeTranscription[]
   */
  public MeshEdgeTranscription[] getEdges() {
    return edges;
  }

  /**
   * Set the edges the MeshEdgeTranscription[].
   * @param edges the MeshEdgeTranscription[
   */
  public void setEdges(MeshEdgeTranscription[] edges) {
    this.edges = edges.clone();
  }

  
  /**
   * Return the face the MeshFaceTranscription[].
   * @return face the MeshFaceTranscription[]
   */
  public MeshFaceTranscription[] getFace() {
    return faces;
  }

  /**
   * Set the face the MeshFaceTranscription[].
   * @param face the MeshFaceTranscription[]
   */
  public void setFace(MeshFaceTranscription[] face) {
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
  public ArrayList<EntityBlock> getBlocks() {
    return blocks;
  }

  /**
   * @param blocks the blocks to set
   */
  public void setBlocks(ArrayList<EntityBlock> blocks) {
    this.blocks = blocks;
  }
  
  public void addEntityBlock(EntityBlock block) {
    this.blocks.add(block);
  }
  
  public HalfEdgeDataStructure getHalfEdgeDataStructure() {
    heds = new HalfEdgeDataStructure();
    HashMap<String, Vertex> verticesMap = new HashMap <>();
    HashMap<String, Edge> edgesMap = new HashMap<>();
    
    fillVertices(verticesMap);
    fillEdges(verticesMap, edgesMap);
    fillFaces(edgesMap);
    
    
    return heds;
  }

  private void fillFaces(HashMap<String, Edge> edgesMap) {
    
    for (MeshFaceTranscription face : faces) {
      LinkedList<HalfEdge> hEdgesOriginalFaceList = heds.getHalfEdgesToFace(face.getEdgesList(edgesMap));
      Face newFace = face.toFace(hEdgesOriginalFaceList);
      heds.getFacesList().add(newFace);
    }

    
  }

  private void fillEdges(HashMap<String, Vertex> verticesMap, HashMap<String, Edge> edgesMap) {
    for (MeshEdgeTranscription edge : edges) {
      Edge newEdge = edge.toEdge(verticesMap);
      heds.getEdgesList().add(newEdge);
      edgesMap.put(newEdge.getId(), newEdge);
    }
    
  }

  private void fillVertices(HashMap<String, Vertex> verticesMap) {
    for (MeshNodeTranscription node : nodes) {
      Vertex newVertex = node.toVertex();
      heds.getVerticesList().add(newVertex);
      verticesMap.put(newVertex.getId(), newVertex);
    }
    
  }
  

}
