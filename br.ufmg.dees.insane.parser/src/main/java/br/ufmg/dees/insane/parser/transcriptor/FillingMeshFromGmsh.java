package br.ufmg.dees.insane.parser.transcriptor;

import br.ufmg.dees.insane.parser.transcriptor.mesh.GmshEntityBlock;
import br.ufmg.dees.insane.parser.transcriptor.mesh.GmshEdgeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.GmshFaceTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.GmshNodeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.GmshMeshTranscription;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * A class to fill the mesh file of Gmsh.
 * 
 * @author Rafael Bayao
 * @since 23/11/2020
 */
public class FillingMeshFromGmsh {

  private static HashMap<Integer, Integer> nodesPerFace = new HashMap<>();
  private static int edgeCounter;

  static {
    // Triangle element with 3 nodes
    nodesPerFace.put(2, 3);
    // Square element with 4 nodes
    nodesPerFace.put(3, 4);

    edgeCounter = 1;
  }

  /**
   * Read the $Nodes section.
   * 
   * @param bf the BufferedReader
   * @param ms the TranscriptionMesh
   * @return true if successful else false
   */
  public static boolean readNodes(BufferedReader bf, GmshMeshTranscription ms) {

    String line;
    String[] splitLine;

    ArrayList<GmshNodeTranscription> nodeList = new ArrayList<>();

    try {
      // Read line without useful information
      line = bf.readLine();

      line = bf.readLine();
      int nodeTag;

      while (!line.equals("$EndNodes")) {
        splitLine = line.split(" ");

        int dimBlock = Integer.parseInt(splitLine[0]);
        int dimTag = Integer.parseInt(splitLine[1]);
        int blockNodes = Integer.parseInt(splitLine[3]);

        GmshEntityBlock block = new GmshEntityBlock(dimBlock, dimTag);

        ms.addEntityBlock(block);

        for (int i = 0; i < blockNodes; i++) {
          nodeTag = Integer.parseInt(bf.readLine());
          nodeList.add(new GmshNodeTranscription(nodeTag, block));
          block.addNodeEntity(nodeList.get(nodeList.size() - 1));
        }

        for (int i = nodeList.size() - blockNodes; i < nodeList.size(); i++) {
          splitLine = bf.readLine().split(" ");
          nodeList.get(i).setX(Double.parseDouble(splitLine[0]));
          nodeList.get(i).setY(Double.parseDouble(splitLine[1]));
          nodeList.get(i).setZ(Double.parseDouble(splitLine[2]));
          nodeList.get(i).updateVertexCoord();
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

    GmshNodeTranscription[] meshNodesList = new GmshNodeTranscription[nodeList.size()];

    for (int i = 0; i < nodeList.size(); i++) {
      meshNodesList[i] = nodeList.get(i);
    }

    ms.setNodes(meshNodesList);
    return true;
  }

  /**
   * Read the $Elements section.
   * 
   * @param bf the BufferedReader
   * @param ms the TranscriptionMesh
   * @return true if successful else false
   */
  public static boolean readElements(BufferedReader bf, GmshMeshTranscription ms) {
    String line;
    String[] splitLine;

    ArrayList<GmshNodeTranscription> nodesArray = null;
    nodesArray = getNodesList(ms);
    HashMap<String, GmshEdgeTranscription> edgesMap = new LinkedHashMap<>();
    ArrayList<GmshFaceTranscription> faceList = new ArrayList<>();

    GmshEntityBlock block;

    // Restart edgesCounter
    edgeCounter = 1;

    try {
      // Read line without useful information
      bf.readLine();

      line = bf.readLine();

      while (!line.equals("$EndElements")) {

        splitLine = line.split(" ");
        int dimBlock = Integer.parseInt(splitLine[0]);
        int dimTag = Integer.parseInt(splitLine[1]);
        int elementType = Integer.parseInt(splitLine[2]);
        int numElements = Integer.parseInt(splitLine[3]);

        // Reading block of face elements and edges not in the gmsh geometry
        if (nodesPerFace.containsKey(elementType)) {

          block = findOrCreateBlock(ms, dimBlock, dimTag);

          for (int i = 0; i < numElements; i++) {
            line = bf.readLine();
            splitLine = line.split(" ");

            // Nodes of each face
            int nodes = nodesPerFace.get(elementType);
            // Edges of each face
            String[] faceEdges = new String[nodes];

            for (int j = 1; j < nodes; j++) {
              GmshEdgeTranscription edge = findOrCreateEdge(splitLine[j], splitLine[j + 1], edgesMap, nodesArray);
              faceEdges[j - 1] = (String) edge.getId();
            }

            GmshEdgeTranscription edge = findOrCreateEdge(splitLine[1], splitLine[nodes], edgesMap, nodesArray);
            faceEdges[nodes - 1] = (String) edge.getId();

            // Creates the Face
            GmshFaceTranscription newFace = new GmshFaceTranscription(faceEdges, Integer.parseInt(splitLine[0]), block,
                Arrays.copyOfRange(splitLine, 1, splitLine.length));
            faceList.add(newFace);
            block.addElementEntity(newFace);
          }

          // Reading block of edges elements that are in one of the geometry's
          // line
        } else if (elementType == 1) {

          block = findOrCreateBlock(ms, dimBlock, dimTag);

          for (int i = 0; i < numElements; i++) {
            line = bf.readLine();
            splitLine = line.split(" ");

            GmshEdgeTranscription edge = findOrCreateEdge(splitLine[1], splitLine[2], edgesMap, nodesArray);

            // Add the edge to the block (if edge is already in block it does
            // nothing)
            block.addElementEntity(edge);
          }
        } else {
          for (int i = 0; i < Integer.parseInt(splitLine[3]); i++) {
            bf.readLine();
          }
        }
        line = bf.readLine();
      }
    } catch (NullPointerException e) {
      String msg = "Couldn't find $EndElements" + e.getMessage();
      System.out.println(msg);
      e.printStackTrace();
      return false;
    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }

    Object[] edgesValues = edgesMap.values().toArray();
    GmshEdgeTranscription[] meshEdgeList = new GmshEdgeTranscription[edgesValues.length];

    for (int i = 0; i < edgesValues.length; i++) {
      meshEdgeList[i] = (GmshEdgeTranscription) edgesValues[i];
    }

    ms.setEdges(meshEdgeList);

    GmshFaceTranscription[] meshFaceList = new GmshFaceTranscription[faceList.size()];

    for (int i = 0; i < faceList.size(); i++) {
      faceList.get(i).setId(Integer.toString(i + 1));
      meshFaceList[i] = faceList.get(i);
    }
    ms.setFace(meshFaceList);

    return true;
  }

  /**
   * Finds the edge with corresponding nodes or created if it don't exists
   * 
   * @param node0
   * @param node1
   * @param edgesMap
   * @param nodesArray
   * @return the found or created edge
   */
  private static GmshEdgeTranscription findOrCreateEdge(String node0, String node1, HashMap<String, GmshEdgeTranscription> edgesMap, ArrayList<GmshNodeTranscription> nodesArray) {

    GmshEdgeTranscription edge;
    int[] minMax = findMinMaxNode(node0, node1);
    String testKey = minMax[0] + "-" + minMax[1];
    if (edgesMap.containsKey(testKey)) {
      edge = edgesMap.get(testKey);
    } else {
      edge = makeEdge(minMax, nodesArray);
      edge.setId(Integer.toString(edgeCounter));
      edgesMap.put(testKey, edge);
      edgeCounter++;
    }
    return edge;
  }

  /**
   * Return an ArrayList from TranscriptionMesh.getNodes() array
   * 
   * @param ms the TranscriptionMesh
   * @return nodesArray the ArrayList
   */
  private static ArrayList<GmshNodeTranscription> getNodesList(GmshMeshTranscription ms) {
    ArrayList<GmshNodeTranscription> nodesArray = new ArrayList<>();
    for (GmshNodeTranscription node : ms.getNodes()) {
      nodesArray.add(node);
    }
    return nodesArray;
  }

  /**
   * Create a new edge and set coords
   * 
   * @param nodes
   * @param nodesArray
   * @return a new edge
   */
  private static GmshEdgeTranscription makeEdge(int[] nodes, ArrayList<GmshNodeTranscription> nodesArray) {

    int node1 = nodes[0];
    int node2 = nodes[1];

    IPoint3d coordsNode1 = null;
    IPoint3d coordsNode2 = null;

    coordsNode1 = nodesArray.get(node1 - 1).getCoords();
    coordsNode2 = nodesArray.get(node2 - 1).getCoords();

    GmshEdgeTranscription edge = new GmshEdgeTranscription(node1 + "-" + node2, node1, node2, null);
    edge.setCoords(coordsNode1, coordsNode2);
    return edge;

  }

  /**
   * Find or create a block with the parameters
   * 
   * @param ms
   * @param dimBlock
   * @param dimTag
   * @return the block or create a new block the EntityBlock
   */
  private static GmshEntityBlock findOrCreateBlock(GmshMeshTranscription ms, int dimBlock, int dimTag) {

    GmshEntityBlock block = null;
    for (int i = 0; i < ms.getBlocks().size(); i++) {
      block = ms.getBlocks().get(i);
      if (block.getDimBlock() == dimBlock && block.getDimTag() == dimTag) {
        return block;
      }
    }

    block = new GmshEntityBlock(dimBlock, dimTag);
    ms.addEntityBlock(block);
    return block;

  }

  /**
   * Sort nodes in order to avoid duplicates.
   * 
   * @param node1 the String
   * @param node2 the String
   * @return "minNode-maxNode" the String
   */
  private static int[] findMinMaxNode(String node1, String node2) {
    int n1 = Integer.parseInt(node1);
    int n2 = Integer.parseInt(node2);
    if (n2 > n1) {
      return new int[] { n1, n2 };
    } else {
      return new int[] { n2, n1 };
    }
  }

}
