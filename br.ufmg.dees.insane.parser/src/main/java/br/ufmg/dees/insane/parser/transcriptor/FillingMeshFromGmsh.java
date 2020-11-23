package br.ufmg.dees.insane.parser.transcriptor;

import br.ufmg.dees.insane.parser.transcriptor.mesh.MeshEdgeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.MeshFaceTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.MeshNodeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.TranscriptionMesh;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;


/**
 * A class to fill the mesh file of Gmsh.
 * @author Rafael Bayao
 * @since 23/11/2020
 */
public class FillingMeshFromGmsh {
  
  /**
   * Read the $Nodes section.
   * @param bf the BufferedReader
   * @param ms the TranscriptionMesh
   * @return true if successful else false
   */
  public static boolean readNodes(BufferedReader bf, TranscriptionMesh ms) {

    String line;
    String[] splitLine;

    ArrayList<MeshNodeTranscription> nodeList = new ArrayList<>();

    try {
      line = bf.readLine();

      //    splitLine = line.split(" ");
      //    int numEntityBlocks = Integer.parseInt(splitLine[0]);
      //    int numNodes = Integer.parseInt(splitLine[1]);
      //    int minNodeTag = Integer.parseInt(splitLine[2]);
      //    int maxNodeTag = Integer.parseInt(splitLine[3]);

      line = bf.readLine();
      while (!line.equals("$EndNodes")) {
        splitLine = line.split(" ");

        int blockNodes = Integer.parseInt(splitLine[3]);
        int nodeTag;

        for (int i = 0; i < blockNodes; i++) {
          nodeTag = Integer.parseInt(bf.readLine());
          nodeList.add(new MeshNodeTranscription(nodeTag));
        }

        for (int i = nodeList.size() - blockNodes; i < nodeList.size(); i++) {
          splitLine = bf.readLine().split(" ");
          nodeList.get(i).setX(Double.parseDouble(splitLine[0]));
          nodeList.get(i).setY(Double.parseDouble(splitLine[1]));
          nodeList.get(i).setZ(Double.parseDouble(splitLine[2]));
        }

        line = bf.readLine();
      }
    } catch (NullPointerException e) {
      String msg = "Couldn't find $EndNodes" + e.getMessage();
      System.out.println(msg);
      return false;
    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }

    MeshNodeTranscription[] meshNodesList = new MeshNodeTranscription[nodeList.size()];

    for (int i = 0; i < nodeList.size(); i++) {
      meshNodesList[i] = nodeList.get(i);
    }

    ms.setNodes(meshNodesList);
    return true;
  }

  /**
   * Read the $Elements section.
   * @param bf the BufferedReader
   * @param ms the TranscriptionMesh
   * @return true if successful else false
   */
  public static boolean readElements(BufferedReader bf, TranscriptionMesh ms) {
    String line;
    String[] splitLine;

    Set<MeshEdgeTranscription> edgeList = new HashSet<>();
    ArrayList<MeshFaceTranscription> faceList = new ArrayList<>();

    HashMap<Integer, Integer> nodesPerFace = new HashMap<>();
    nodesPerFace.put(2, 3);
    nodesPerFace.put(3, 4);

    try {
      bf.readLine();
      line = bf.readLine();

      while (!line.equals("$EndElements")) {

        splitLine = line.split(" ");
        int elementType = Integer.parseInt(splitLine[2]);


        if (nodesPerFace.containsKey(elementType)) {
          int numElements = Integer.parseInt(splitLine[3]);
          for (int i = 0; i < numElements; i++) {
            line = bf.readLine();
            splitLine = line.split(" ");

            int nodes = nodesPerFace.get(elementType);
            String[] faceEdges = new String[nodes];
            for (int j = 1; j < nodes; j++) {
              String edge = makeMinMaxEdge(Integer.parseInt(splitLine[j]), Integer.parseInt(splitLine[j + 1]));
              faceEdges[j - 1] = edge;
              edgeList.add(new MeshEdgeTranscription(edge));
            }
            String edge = makeMinMaxEdge(Integer.parseInt(splitLine[1]), Integer.parseInt(splitLine[nodes]));
            faceEdges[nodes - 1] = edge;
            edgeList.add(new MeshEdgeTranscription(edge));

            faceList.add(new MeshFaceTranscription(faceEdges));
          }

          line = bf.readLine();
        } else {
          for (int i = 0; i < Integer.parseInt(splitLine[3]); i++) {
            bf.readLine();
          }
          line = bf.readLine();
        }
      }
    } catch (NullPointerException e) {
      String msg = "Couldn't find $EndElements" + e.getMessage();
      System.out.println(msg);
      return false;
    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }

    MeshEdgeTranscription[] meshEdgeList = new MeshEdgeTranscription[edgeList.size()];

    edgeList.toArray(meshEdgeList);

    ms.setEdges(meshEdgeList);

    MeshFaceTranscription[] meshFaceList = new MeshFaceTranscription[faceList.size()];

    for (int i = 0; i < faceList.size(); i++) {
      meshFaceList[i] = faceList.get(i);
    }
    ms.setFace(meshFaceList);

    return true;
  }

  /**
   * Sort nodes in order to avoid duplicates.
   * @param node1 the int
   * @param node2 the int
   * @return "minNode-maxNode" the String
   */
  private static String makeMinMaxEdge(int node1, int node2) {
    if (node2 > node1) {
      return node1 + "-" + node2;
    } else {
      return node2 + "-" + node1;
    }


  }
}