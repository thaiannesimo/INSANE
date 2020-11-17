package br.ufmg.dees.insane.parser.transcriptor;

import br.ufmg.dees.insane.parser.transcriptor.mesh.MeshNodeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.TranscriptionMesh;
import java.io.BufferedReader;
import java.util.ArrayList;

public class FillingMeshFromGmsh {
  
  public static void readNodes(BufferedReader bf, TranscriptionMesh ms) {
    
    String line = "";
    String[] splitLine;
    int numEntityBlocks;
    int numNodes;
    int minNodeTag;
    int maxNodeTag;
    
    int nodesInBlock;
    
    ArrayList<MeshNodeTranscription> nodeList = new ArrayList<>();
    
    try {
      line = bf.readLine();
      splitLine = line.split(" ");
      numEntityBlocks = Integer.parseInt(splitLine[0]);
      numNodes = Integer.parseInt(splitLine[1]);
      minNodeTag = Integer.parseInt(splitLine[2]);
      maxNodeTag = Integer.parseInt(splitLine[3]);
      
      line = bf.readLine();
      while (line != "$EndNodes") {
        splitLine = line.split(" ");
        
        int blockNodes = Integer.parseInt(splitLine[3]);
        int nodeTag;
        
        for (int i = 0; i < blockNodes; i++) {
          nodeTag = Integer.parseInt(bf.readLine());
          nodeList.add(new MeshNodeTranscription(nodeTag));
        }
        
        for (int i = 0; i < blockNodes; i++) {
          splitLine = bf.readLine().split(" ");
          nodeList.get(i).setX(Integer.parseInt(splitLine[0]));
          nodeList.get(i).setY(Integer.parseInt(splitLine[1]));
          nodeList.get(i).setZ(Integer.parseInt(splitLine[2]));
        }
        
        line = bf.readLine();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    
    MeshNodeTranscription[] meshNodesList = new MeshNodeTranscription[nodeList.size()];
    
    for (int i = 0; i < nodeList.size(); i++) {
      meshNodesList[i] = nodeList.get(i);
    }
    
    ms.setNodes(meshNodesList);

  }
}
