package br.ufmg.dees.insane.parser.transcriptor;

import br.ufmg.dees.insane.geometry.vtk.Field;
import br.ufmg.dees.insane.geometry.vtk.PolygonalData;
import br.ufmg.dees.insane.geometry.vtk.RectilinearGrid;
import br.ufmg.dees.insane.geometry.vtk.StructuredGrid;
import br.ufmg.dees.insane.geometry.vtk.StructuredPoints;
import br.ufmg.dees.insane.geometry.vtk.UnstructuredGrid;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.CrackTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.ElementTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.MaterialTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.NodeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.SectionTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.SurfaceDiscontinuityTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.TranscriptionModel;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.StringTokenizer;
import org.apache.commons.lang3.text.WordUtils;

/**
 * A class to fill the model data file of VTK.
 * @author Kelson Wolff & Roque Pitangueira
 * @since July, 2017
 * @see http://www.vtk.org/wp-content/uploads/2015/04/file-formats.pdf
 */
public class FillingModelDataFromVtkFiles {

  /**
   * @param fi file reader
   * @return string.
   * @throws Exception e
   */
  private static String readLine(FileReader fi) throws Exception {
    try {
      String temp = "";
      int ret = 0;
      char tc;
      boolean achou = false;
      while ((!achou) && (ret != -1)) {
        ret = fi.read();
        if (ret != -1) {
          tc = (char) ret;
          if (tc == '\n') {
            achou = true;
          } else {
            temp += tc;
          }
        }
      }
      return temp;
    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      throw new Exception(msg);
    }
  }

  /**
   * findLineStartingWithString method.
   * @param fi file reader
   * @param s string
   * @return string
   */
  private static String findLineStartingWithString(FileReader fi, String s) {
    String temp = "";
    do {
      try {
        temp = readLine(fi);

      } catch (Exception e) {
        return null;
      }
    } while (!temp.startsWith(s));
    return temp;
  }
  
  /**
   * readModel Class method.
   * @param fi file reader
   * @param md model
   */
  public static void readModelClass(FileReader fi, TranscriptionModel md) {
    String line = "";
    String modelClass = null;
    StringBuilder auxBuilder = new StringBuilder();

    do {
      try {
        line = readLine(fi);
        if (line.startsWith("MODEL CLASS:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            WordUtils.capitalize(aux);
            auxBuilder.append(aux);
          }
          modelClass = auxBuilder.toString().substring(11, auxBuilder.length());
        }

      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));

    if (modelClass != null) {
      md.setClassC(modelClass);
    } 
  }
  
  /**
   * readProblemDriver Class method.
   * @param fi file reader
   * @param md model
   */
  public static void readProblemDriver(FileReader fi, TranscriptionModel md) {
    String line = "";
    String pDriver = null;
    StringBuilder auxBuilder = new StringBuilder();

    do {
      try {
        line = readLine(fi);
        if (line.startsWith("PROBLEM DRIVER:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            WordUtils.capitalize(aux);
            auxBuilder.append(aux);
          }
          pDriver = auxBuilder.toString().substring(14, auxBuilder.length());
        }

      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));

    if (pDriver != null) {
      md.setProblemP(pDriver);
    }
  }
  
  /**
   * readAnalysisModel Class method.
   * @param fi file reader
   * @param md model
   */
  public static void readAnalysisModel(FileReader fi, TranscriptionModel md) {
    String line = "";
    String analysisModel = null;
    StringBuilder auxBuilder = new StringBuilder();

    do {
      try {
        line = readLine(fi);
        if (line.startsWith("ANALYSIS MODEL:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            WordUtils.capitalize(aux);
            auxBuilder.append(aux);
          }
          analysisModel = auxBuilder.toString().substring(14, auxBuilder.length());
        }

      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));
    
    if (analysisModel != null) {
      md.setAnalysis(analysisModel);
    } 
  }
  
  /**
   * readCrack Class method.
   * @param fi file reader
   * @param md model
   */
  public static void readCrack(FileReader fi, TranscriptionModel md) {
    String line = "";
    boolean withCrackPropagation = false;
    boolean onlyOneCrack = false;
    StringBuilder auxBuilder1 = new StringBuilder();
    StringBuilder auxBuilder2 = new StringBuilder();

    do {
      try {
        line = readLine(fi);
        if (line.startsWith("WITH CRACK PROPAGATION:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder1.append(aux);
          }
          withCrackPropagation = Boolean.parseBoolean(auxBuilder1.toString().substring(21, auxBuilder1.length()));
        }
        if (line.startsWith("ONLY ONE CRACK:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder2.append(aux);
          }
          onlyOneCrack = Boolean.parseBoolean(auxBuilder2.toString().substring(13, auxBuilder2.length()));
        }
        
      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));

    if (withCrackPropagation) {
      CrackTranscription cT = new CrackTranscription();
      cT.setWithCrackPropagation(withCrackPropagation);
      cT.setOnlyOneCrack(onlyOneCrack);
      md.setCrack(cT);
    }
  }
  
  /**
   * readSurfaceDiscontinuity Class method.
   * @param fi file reader
   * @param md model
   * @param vtkMd the TranscriptionVtkToModelData
   */
  public static void readSurfaceDiscontinuity(FileReader fi, TranscriptionModel md, TranscriptionVtkToModelData vtkMd) {
    String line = "";
    String discontinuityClass = null;
    String solidFile = null;
    String surfaceDiscontinuityFile = null;
    int numberOfIntegrationPoints = 0;
    StringBuilder auxBuilder1 = new StringBuilder();
    StringBuilder auxBuilder2 = new StringBuilder();

    do {
      try {
        line = readLine(fi);
        if (line.startsWith("DISCONTINUITY CLASS:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder1.append(aux);
          }
          discontinuityClass = auxBuilder1.toString().substring(19, auxBuilder1.length());
        }
        if (line.startsWith("NUMBER OF INTEGRATION POINTS:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder2.append(aux);
          }
          numberOfIntegrationPoints = Integer.parseInt(auxBuilder2.toString().substring(26, auxBuilder2.length()));
        }
        
      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));

    if (discontinuityClass != null) {
      if (discontinuityClass.equals("SurfaceDiscontinuityByGfem")) {
        solidFile = vtkMd.getSolid3DFile();
        surfaceDiscontinuityFile = vtkMd.getCrack2DFile();
        SurfaceDiscontinuityTranscription sdT = new SurfaceDiscontinuityTranscription();
        sdT.setDiscontinuityClass(discontinuityClass);
        sdT.setSolidFile(solidFile);
        sdT.setSurfaceDiscontinuityFile(surfaceDiscontinuityFile);
        sdT.setNumberOfIntegrationPoints(numberOfIntegrationPoints);
        md.setSurfaceDiscontinuity(sdT);
      } 
    }
  }
  
  
  /**
   * readVtkDataSet3D Class method.
   * @param fi file reader
   * @param md model
   * @param vtkMd the TranscriptionVtkToModelData
   */
  public static void readVtkDataSet3D(FileReader fi, TranscriptionModel md, TranscriptionVtkToModelData vtkMd) {
    findLineStartingWithString(fi, "#");
    String line = "";
    String dataSet = null;
    
    do {
      try {
        line = readLine(fi);
        if (line.startsWith("DATASET")) {
          StringTokenizer st = new StringTokenizer(line);
          st.nextToken();
          dataSet = st.nextToken().trim();
        }
        
      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));
    
    vtkMd.setVtkTopology3D(dataSet);
  }
  
  /**
   * readVtkDataSet2D Class method.
   * @param fi file reader
   * @param md model
   * @param vtkMd the TranscriptionVtkToModelData
   */
  public static void readVtkDataSet2D(FileReader fi, TranscriptionModel md, TranscriptionVtkToModelData vtkMd) {
    findLineStartingWithString(fi, "#");
    String line = "";
    String dataSet = null;
    
    do {
      try {
        line = readLine(fi);
        if (line.startsWith("DATASET")) {
          StringTokenizer st = new StringTokenizer(line);
          st.nextToken();
          dataSet = st.nextToken().trim();
        }
        
      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));
    
    vtkMd.setVtkTopology2D(dataSet);
  }
  
  /**
   * readMaterial method.
   * @param fi file reader
   * @param md model
   */
  public static void readMaterial(FileReader fi, TranscriptionModel md) {  

    double elasticity = 0;
    double poisson = 0;
    double ft = 0;
    double fractureEnery = 0;
    double initCrackShearStiff = 0;
    String materialClass = null;

    findLineStartingWithString(fi, "NUMBER OF INTEGRATION POINTS:");
    String line = "";
    StringBuilder auxBuilder1 = new StringBuilder();
    StringBuilder auxBuilder2 = new StringBuilder();
    StringBuilder auxBuilder3 = new StringBuilder();
    StringBuilder auxBuilder4 = new StringBuilder();
    StringBuilder auxBuilder5 = new StringBuilder();
    StringBuilder auxBuilder6 = new StringBuilder();

    do {
      try {
        line = readLine(fi);
        if (line.startsWith("MATERIAL CLASS:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder1.append(aux);
          }
          materialClass = auxBuilder1.toString().substring(14, auxBuilder1.length());
        }
        if (line.startsWith("ELASTICITY:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder2.append(aux);
          }
          elasticity = Double.parseDouble(auxBuilder2.toString().substring(11, auxBuilder2.length()));
        }
        if (line.startsWith("POISSON:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder3.append(aux);
          }
          poisson = Double.parseDouble(auxBuilder3.toString().substring(8, auxBuilder3.length()));
        }
        if (line.startsWith("FT:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder4.append(aux);
          }
          ft = Double.parseDouble(auxBuilder4.toString().substring(3, auxBuilder4.length()));
        }
        if (line.startsWith("FRACTURE ENERGY:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder5.append(aux);
          }
          fractureEnery = Double.parseDouble(auxBuilder5.toString().substring(15, auxBuilder5.length()));
        }
        if (line.startsWith("INITIAL CRACK SHEAR STIFFNESS:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder6.append(aux);
          }
          initCrackShearStiff = Double.parseDouble(auxBuilder6.toString().substring(27, auxBuilder6.length()));
        }
        
      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));
    
    if (materialClass != null) {
      double g = elasticity / (2 * (1 + poisson));
      MaterialTranscription[] mat = new MaterialTranscription[1];
      mat[0] = new MaterialTranscription(elasticity, poisson, g);
      mat[0].setClassM(materialClass);
      mat[0].setFt(ft);
      mat[0].setFractureEnery(fractureEnery);
      mat[0].setInitCrackShearStiff(initCrackShearStiff);
      md.setMaterials(mat);
    } 

  }
  
  /**
   * readSection method.
   * @param md model
   * @return array
   */
  public static SectionTranscription[] readSection(TranscriptionModel md) {
    SectionTranscription[] sec = new SectionTranscription[1];
    String s = "sec1";
    sec[0] = new SectionTranscription(s, md.getMaterials()[0]);

    return sec;
  }
  
  /**
   * readVtkTopology3D Class method.
   * @param fi file reader
   * @param md model
   * @param vtkMd transcription VTK to model data (instance of TranscriptionVtkToModelData class)
   */
  public static void readVtkTopology3D(FileReader fi, TranscriptionModel md, TranscriptionVtkToModelData vtkMd) {
    
    if (vtkMd.getVtkTopology3D() instanceof UnstructuredGrid) {
      
      UnstructuredGrid grid = (UnstructuredGrid) vtkMd.getVtkTopology3D();
      try {
        fi = new FileReader(vtkMd.getSolid3DFile());
      } catch (Exception e) {
        e.printStackTrace();
      }
      readVtkPoints(fi, md, grid);
      
      try {
        fi = new FileReader(vtkMd.getSolid3DFile());
      } catch (Exception e) {
        e.printStackTrace();
      }
      readVtkCells(fi, md, grid);
      
      try {
        fi = new FileReader(vtkMd.getSolid3DFile());
      } catch (Exception e) {
        e.printStackTrace();
      }
      readVtkCellTypes(fi, md, grid);
      
    } else if (vtkMd.getVtkTopology3D() instanceof Field) {
      // NOT IMPLEMENTED
    } else if (vtkMd.getVtkTopology3D() instanceof PolygonalData) {
      // NOT IMPLEMENTED
    } else if (vtkMd.getVtkTopology3D() instanceof RectilinearGrid) {
      // NOT IMPLEMENTED
    } else if (vtkMd.getVtkTopology3D() instanceof StructuredGrid) {
      // NOT IMPLEMENTED
    } else if (vtkMd.getVtkTopology3D() instanceof StructuredPoints) {
      // NOT IMPLEMENTED
    }
  }
  
  /**
   * readVtkTopology2D Class method.
   * @param fi file reader
   * @param md model
   * @param vtkMd transcription VTK to model data (instance of TranscriptionVtkToModelData class)
   */
  public static void readVtkTopology2D(FileReader fi, TranscriptionModel md, TranscriptionVtkToModelData vtkMd) {
    
    if (vtkMd.getVtkTopology2D() instanceof UnstructuredGrid) {
      
      UnstructuredGrid grid = (UnstructuredGrid) vtkMd.getVtkTopology2D();
      try {
        fi = new FileReader(vtkMd.getCrack2DFile());
      } catch (Exception e) {
        e.printStackTrace();
      }
      readVtkPoints(fi, md, grid);
      
      try {
        fi = new FileReader(vtkMd.getCrack2DFile());
      } catch (Exception e) {
        e.printStackTrace();
      }
      readVtkCells(fi, md, grid);
      
      try {
        fi = new FileReader(vtkMd.getCrack2DFile());
      } catch (Exception e) {
        e.printStackTrace();
      }
      readVtkCellTypes(fi, md, grid);
      
    } else if (vtkMd.getVtkTopology2D() instanceof Field) {
      // NOT IMPLEMENTED
    } else if (vtkMd.getVtkTopology2D() instanceof PolygonalData) {
      // NOT IMPLEMENTED
    } else if (vtkMd.getVtkTopology2D() instanceof RectilinearGrid) {
      // NOT IMPLEMENTED
    } else if (vtkMd.getVtkTopology2D() instanceof StructuredGrid) {
      // NOT IMPLEMENTED
    } else if (vtkMd.getVtkTopology2D() instanceof StructuredPoints) {
      // NOT IMPLEMENTED
    }
  }
  
  /**
   * Reads the VTK points from provided file reader and sets the points into the VTK topology of type UnstructuredGrid.
   * @param fi file reader
   * @param md model
   * @param grid the VTK topology of type UnstructuredGrid
   */
  private static void readVtkPoints(FileReader fi, TranscriptionModel md, UnstructuredGrid grid) {
    
    String line = findLineStartingWithString(fi, "POINTS");

    try {
      if (line.startsWith("POINTS")) {
        StringTokenizer st = new StringTokenizer(line);
        st.nextToken();
        int numberOfPoints = Integer.parseInt(st.nextToken().trim());
        grid.setNumberOfPoints(numberOfPoints);
        st.nextToken();
        line = readLine(fi);
      } 
    } catch (Exception e) {
      e.printStackTrace();
    }
    
    do {
      try {
        StringTokenizer st = new StringTokenizer(line);
        int nTokensInThisLine = st.countTokens();
        for (int i = 0; i < (nTokensInThisLine / 3); i++) {
          double x = Double.parseDouble(st.nextToken().trim());
          double y = Double.parseDouble(st.nextToken().trim());
          double z = Double.parseDouble(st.nextToken().trim());
          ArrayList<Double> point = new ArrayList<Double>();
          point.add(x);
          point.add(y);
          point.add(z);
          grid.addPoint(point);
        }
        line = readLine(fi);
      } catch (Exception e) {
        e.printStackTrace();
      }
    } while (grid.getPoints().size() < grid.getNumberOfPoints());
  }

  /**
   * Reads the VTK cells from provided file reader and sets the cells into the VTK topology of type UnstructuredGrid.
   * @param fi file reader
   * @param md model
   * @param grid the VTK topology of type UnstructuredGrid
   */
  private static void readVtkCells(FileReader fi, TranscriptionModel md, UnstructuredGrid grid) {
    
    String line = findLineStartingWithString(fi, "CELLS");

    try {
      if (line.startsWith("CELLS")) {
        StringTokenizer st = new StringTokenizer(line);
        st.nextToken();
        int numberOfCells = Integer.parseInt(st.nextToken().trim());
        int sizeOfCellList = Integer.parseInt(st.nextToken().trim());
        grid.setNumberOfCells(numberOfCells);
        grid.setSizeOfCellList(sizeOfCellList);
        line = readLine(fi);
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    
    do {
      try {
        StringTokenizer st = new StringTokenizer(line);
        int numberOfCellPoints = Integer.parseInt(st.nextToken().trim());
        ArrayList<Integer> cell = new ArrayList<Integer>();
        for (int i = 0; i < numberOfCellPoints; i++) {
          int cellPoint = Integer.parseInt(st.nextToken().trim());
          cell.add(cellPoint);
        }
        grid.addCell(cell);
        line = readLine(fi);
      } catch (Exception e) {
        e.printStackTrace();
      }
    } while (grid.getCells().size() < grid.getNumberOfCells());
  }

  /**
   * Reads the VTK cell types from provided file reader and sets the cell types into the VTK topology of type UnstructuredGrid.
   * @param fi file reader
   * @param md model
   * @param grid the VTK topology of type UnstructuredGrid
   */
  private static void readVtkCellTypes(FileReader fi, TranscriptionModel md, UnstructuredGrid grid) {
    
    String line = findLineStartingWithString(fi, "CELL_TYPES");

    try {
      if (line.startsWith("CELL_TYPES")) {
        StringTokenizer st = new StringTokenizer(line);
        st.nextToken();
        int numberOfCells = Integer.parseInt(st.nextToken().trim());
        if (numberOfCells != grid.getNumberOfCells()) {
          System.out.println("ERROR IMPORTING VTK FILE IN CLASS FillingModelDataFromVtkFiles AND METHOD readVtkCellTypes");
        }
        line = readLine(fi);
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    
    do {
      try {
        StringTokenizer st = new StringTokenizer(line);
        int cellType = Integer.parseInt(st.nextToken().trim());
        grid.addCellType(cellType);
        line = readLine(fi);
      } catch (Exception e) {
        e.printStackTrace();
      }
    } while (grid.getCellTypes().size() < grid.getNumberOfCells());
  }
  
  /**
   * setNodes method.
   * @param md model
   * @param grid the VTK topology of type UnstructuredGrid 
   * @param nodeDofs the total DOFs (Degrees of Freedom) of a single node. 
   */
  public static void setNodes(TranscriptionModel md, UnstructuredGrid grid, int nodeDofs) {
    ArrayList<NodeTranscription> nodesList = new ArrayList<NodeTranscription>();
    
    int nodeId = 0;
    ListIterator<ArrayList<Double>> points = grid.getPoints().listIterator();
    while (points.hasNext()) {
      ArrayList<Double> point = points.next();
      double x = point.get(0);
      double y = point.get(1);
      double z = point.get(2);
      nodeId++;
      String nodeLabel = String.valueOf(nodeId);
      NodeTranscription node = new NodeTranscription(x, y, z, nodeLabel, nodeDofs);
      double[] preDisplacements = new double[nodeDofs];
      for (int i = 0; i < nodeDofs; i++) {
        node.getRestraintDof()[i] = false;
        preDisplacements[i] = 0.0;
      }
      node.setPredisplacements(preDisplacements);
      nodesList.add(node);
    }
    
    NodeTranscription[] noSet = new NodeTranscription[nodesList.size()];
    for (int i = 0; i < nodesList.size(); i++) {
      noSet[i] = nodesList.get(i);
    }

    md.setNodes(noSet);
  }
  
  /**
   * setElements method.
   * @param md model
   * @param grid the VTK topology of type UnstructuredGrid 
   * @param vtkMd transcription VTK to model data (instance of TranscriptionVtkToModelData class) 
   */
  public static void setElements(TranscriptionModel md, UnstructuredGrid grid, TranscriptionVtkToModelData vtkMd) {
    
    ArrayList<ElementTranscription> elementsList = new ArrayList<ElementTranscription>();
    int countElement = 0;
    ListIterator<ArrayList<Integer>> cells = grid.getCells().listIterator();
    while (cells.hasNext()) {
      ArrayList<Integer> cell = cells.next();
      NodeTranscription[] incidence = new NodeTranscription[cell.size()];
      for (int i = 0; i < cell.size(); i++) {
        int nodeNumber = cell.get(i) + 1;
        String nodeLabel = String.valueOf(nodeNumber);
        incidence[i] = md.getNode(nodeLabel);
      }
      
      SectionTranscription section = md.getSections()[0];
      int cellType = grid.getCellTypes().get(countElement);
      String vtkCellType = grid.getCellType(cellType);
      String elementClass = vtkMd.getElementClass(vtkCellType);
      countElement++;
      String elementLabel = "E" + String.valueOf(countElement);
      ElementTranscription element = new ElementTranscription(incidence, elementLabel, elementClass, section, md);
      int[] integrationOrder = vtkMd.getElementIntegrationOrder(vtkCellType);
      element.setIntegrationOrder(integrationOrder);
      elementsList.add(element);
    }
    
    ElementTranscription[] elSet = new ElementTranscription[elementsList.size()];
    for (int i = 0; i < elementsList.size(); i++) {
      elSet[i] = elementsList.get(i);
    }

    md.setElements(elSet); 
  }

}
