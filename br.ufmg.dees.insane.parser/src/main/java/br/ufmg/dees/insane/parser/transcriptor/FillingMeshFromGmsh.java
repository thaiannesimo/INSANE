package br.ufmg.dees.insane.parser.transcriptor;

import br.ufmg.dees.insane.parser.transcriptor.mesh.EntityBlock;
import br.ufmg.dees.insane.parser.transcriptor.mesh.MeshEdgeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.MeshFaceTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.MeshNodeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.mesh.TranscriptionMesh;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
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
      int nodeTag;
      
      while (!line.equals("$EndNodes")) {
        splitLine = line.split(" ");

        int dimBlock = Integer.parseInt(splitLine[0]);
        int dimTag = Integer.parseInt(splitLine[1]);
        int blockNodes = Integer.parseInt(splitLine[3]);
        
        EntityBlock block = new EntityBlock(dimBlock, dimTag);
        
        ms.addEntityBlock(block);
        
        for (int i = 0; i < blockNodes; i++) {
          nodeTag = Integer.parseInt(bf.readLine());
          nodeList.add(new MeshNodeTranscription(nodeTag, block));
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

    ArrayList<MeshNodeTranscription> nodesArray = null;
    nodesArray = loadNodesHashMap(ms);
    HashMap<String, MeshEdgeTranscription> edgesMap = new LinkedHashMap<>();
    //Set<MeshEdgeTranscription> edgeList = new LinkedHashSet<>();
    ArrayList<MeshFaceTranscription> faceList = new ArrayList<>();
    
    EntityBlock block;

    HashMap<Integer, Integer> nodesPerFace = new HashMap<>();
    nodesPerFace.put(2, 3);
    nodesPerFace.put(3, 4);

    try {
      bf.readLine();
      line = bf.readLine();
      int edgeCounter = 1;

      while (!line.equals("$EndElements")) {

        splitLine = line.split(" ");
        int dimBlock = Integer.parseInt(splitLine[0]);
        int dimTag = Integer.parseInt(splitLine[1]);
        int elementType = Integer.parseInt(splitLine[2]);
        int numElements = Integer.parseInt(splitLine[3]);
        System.out.println("new block reading with " + numElements+" elements");
        if (nodesPerFace.containsKey(elementType)) {
          
          block = getBlock(ms, dimBlock, dimTag);
          
          for (int i = 0; i < numElements; i++) {
            line = bf.readLine();
            splitLine = line.split(" ");

            int nodes = nodesPerFace.get(elementType);
            String[] faceEdges = new String[nodes];
            for (int j = 1; j < nodes; j++) {
              int[] minMax = findMinMaxNode(splitLine[j], splitLine[j + 1]);
              String testKey = minMax[0]+"-"+minMax[1];
              if (edgesMap.containsKey(testKey)) {
                MeshEdgeTranscription edge = edgesMap.get(testKey);
                faceEdges[j - 1] = (String) edge.getId();
              } else {
                MeshEdgeTranscription edge = makeEdge(findMinMaxNode(splitLine[j], splitLine[j + 1]), nodesArray);
                edge.setId(Integer.toString(edgeCounter));
                edgesMap.put(testKey, edge);
                faceEdges[j - 1] = (String) edge.getId();
                edgeCounter++;
              }
//              MeshEdgeTranscription edge = makeEdge(findMinMaxNode(splitLine[j], splitLine[j + 1]), nodesArray);
//              edge.setId(Integer.toString(edgeCounter));
//              Boolean added = edgeList.add(edge);
//              if (added) {
//                faceEdges[j - 1] = (String) edge.getId();
//                edgeCounter++;
//              } else {
//                for (MeshEdgeTranscription theEdge : edgeList) {
//                  if (edge.getIdGmsh().equals(theEdge.getIdGmsh())){
//                    faceEdges[j - 1] = (String) theEdge.getId();
//                  }
//                }
//              }
              

            }
            int[] minMax = findMinMaxNode(splitLine[1], splitLine[nodes]);
            String testKey = minMax[0]+"-"+minMax[1];
            if (edgesMap.containsKey(testKey)) {
              MeshEdgeTranscription edge = edgesMap.get(testKey);
              faceEdges[nodes - 1] = (String) edge.getId();
            } else {
              MeshEdgeTranscription edge = makeEdge(findMinMaxNode(splitLine[1], splitLine[nodes]), nodesArray);
              edge.setId(Integer.toString(edgeCounter));
              edgesMap.put(testKey, edge);
              faceEdges[nodes - 1] = (String) edge.getId();
              edgeCounter++;
            }
//            MeshEdgeTranscription edge = makeEdge(findMinMaxNode(splitLine[1], splitLine[nodes]), nodesArray);
//            edge.setId(Integer.toString(edgeCounter));
//            Boolean added = edgeList.add(edge);
//            if (added) {
//              faceEdges[nodes - 1] = (String) edge.getId();
//              edgeCounter++;
//            } else {
//              for (MeshEdgeTranscription theEdge : edgeList) {
//                if (edge.getIdGmsh().equals(theEdge.getIdGmsh())){
//                  faceEdges[nodes - 1] = (String) theEdge.getId();
//                }
//              }
//            }

            MeshFaceTranscription newFace = new MeshFaceTranscription(faceEdges, Integer.parseInt(splitLine[0]), block);
            faceList.add(newFace);
            block.addElementEntity(newFace);
          }

        } else if (elementType == 1) {
          
          block = getBlock(ms, dimBlock, dimTag);
          
          for (int i = 0; i < numElements; i++) {
            line = bf.readLine();
            splitLine = line.split(" ");
            
            int[] minMax = findMinMaxNode(splitLine[1], splitLine[2]);
            String testKey = minMax[0]+"-"+minMax[1];
            if (edgesMap.containsKey(testKey)) {
              continue;
            } else {
              MeshEdgeTranscription edge = makeEdge(findMinMaxNode(splitLine[1], splitLine[2]), nodesArray);
              edge.setId(Integer.toString(edgeCounter));
              edgesMap.put(testKey, edge);
              edgeCounter++;
              block.addElementEntity(edge);
            }
            
//            MeshEdgeTranscription edge = makeEdge(findMinMaxNode(splitLine[1], splitLine[2]), nodesArray);
//            edge.setId(Integer.toString(edgeCounter));
//            
//            edge.setBlock(block);
//            Boolean added = edgeList.add(edge);
//            if (added) {
//              edgeCounter++;
//              block.addElementEntity(edge);
//            }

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

//    MeshEdgeTranscription[] meshEdgeList = new MeshEdgeTranscription[edgeList.size()];
//
//    edgeList.toArray(meshEdgeList);
//
//    ms.setEdges(meshEdgeList);
    Object[] edgesValues = edgesMap.values().toArray();
    MeshEdgeTranscription[] meshEdgeList = new MeshEdgeTranscription[edgesValues.length];
    
    for (int i = 0; i < edgesValues.length; i++) {
      meshEdgeList[i] = (MeshEdgeTranscription) edgesValues[i];
    }
    
    ms.setEdges(meshEdgeList);
    
    MeshFaceTranscription[] meshFaceList = new MeshFaceTranscription[faceList.size()];

    for (int i = 0; i < faceList.size(); i++) {
      faceList.get(i).setId(Integer.toString(i+1));
      meshFaceList[i] = faceList.get(i);
    }
    ms.setFace(meshFaceList);

    return true;
  }

  private static ArrayList<MeshNodeTranscription> loadNodesHashMap(TranscriptionMesh ms) {
    ArrayList<MeshNodeTranscription> nodesArray = new ArrayList<>();
    for (MeshNodeTranscription node : ms.getNodes()) {
      nodesArray.add(node);
    }
    return nodesArray;
  }

  private static MeshEdgeTranscription makeEdge(int[] nodes, ArrayList<MeshNodeTranscription> nodesArray) {
    
    int node1 = nodes[0];
    int node2 = nodes[1];
    
    IPoint3d coordsNode1 = null;
    IPoint3d coordsNode2 = null;
    
    coordsNode1 = nodesArray.get(node1-1).getCoords();
    coordsNode2 = nodesArray.get(node2-1).getCoords();
    
    MeshEdgeTranscription edge = new MeshEdgeTranscription(node1+ "-" + node2, node1, node2, null);
    edge.setCoords(coordsNode1, coordsNode2);
    return edge;
    
  }

  private static EntityBlock getBlock(TranscriptionMesh ms, int dimBlock, int dimTag){
    
    EntityBlock block = null;
    for (int i = 0; i < ms.getBlocks().size(); i++) {
      block = ms.getBlocks().get(i);
      if (block.getDimBlock() == dimBlock && block.getDimTag() == dimTag) {
        return block;
      }
    }
    
    block = new EntityBlock(dimBlock, dimTag);
    ms.addEntityBlock(block);
    return block;
    
  }
  /**
   * Sort nodes in order to avoid duplicates.
   * @param node1 the int
   * @param node2 the int
   * @return "minNode-maxNode" the String
   */
  private static int[] findMinMaxNode(String node1, String node2) {
    int n1 = Integer.parseInt(node1);
    int n2 = Integer.parseInt(node2);
    if (n2 > n1) {
      return new int[] {n1, n2};
    } else {
      return new int[] {n2, n1};
    }
  }

 }

