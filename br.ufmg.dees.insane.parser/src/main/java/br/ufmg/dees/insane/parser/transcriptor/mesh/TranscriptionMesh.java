package br.ufmg.dees.insane.parser.transcriptor.mesh;

public class TranscriptionMesh {
  private MeshNodeTranscription[] nodes;
  private MeshEdgeTranscription[] edges;
//  private MeshFaceTranscription[] face;
  
  public TranscriptionMesh() {

  }
  
  public void setNodes(MeshNodeTranscription[] nodes) {
    this.nodes = nodes;
    System.out.println("Nodes carregados");
  }
  

}
