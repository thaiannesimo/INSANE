package br.ufmg.dees.insane.parser.transcriptor.mesh;

import java.util.ArrayList;

/**
 * A class that represents the mesh entities for Gmsh importation.
 * @author Rafael Bayao
 * @since 23/11/2020
 */
public class TranscriptionMesh {
  private MeshNodeTranscription[] nodes;
  private MeshEdgeTranscription[] edges;
  private MeshFaceTranscription[] face;
  private String meshName;
  private ArrayList<EntityBlock> blocks = new ArrayList<>();
  
  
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
    return face;
  }

  /**
   * Set the face the MeshFaceTranscription[].
   * @param face the MeshFaceTranscription[]
   */
  public void setFace(MeshFaceTranscription[] face) {
    this.face = face.clone();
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
  

}
