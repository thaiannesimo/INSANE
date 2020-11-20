package br.ufmg.dees.insane.parser.transcriptor.mesh;

public class TranscriptionMesh {
  private MeshNodeTranscription[] nodes;
  private MeshEdgeTranscription[] edges;
  private MeshFaceTranscription[] face;
  private String meshName;
  
  public TranscriptionMesh() {
   
  }
  
  public MeshNodeTranscription[] getNodes() {
    return nodes;
  }

  public void setNodes(MeshNodeTranscription[] nodes) {
    this.nodes = nodes.clone();
  }

  public MeshEdgeTranscription[] getEdges() {
    return edges;
  }

  public void setEdges(MeshEdgeTranscription[] edges) {
    this.edges = edges.clone();
  }

  public MeshFaceTranscription[] getFace() {
    return face;
  }

  public void setFace(MeshFaceTranscription[] face) {
    this.face = face.clone();
  }

  public String getMeshName() {
    return meshName;
  }

  public void setMeshName(String meshName) {
    this.meshName = meshName;
  }
  

}
