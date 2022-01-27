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
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;

/**
 * A class to fill the model data file of VTK.
 * @author Kelson Wolff & Roque Pitangueira
 * @since July, 2017
 * @see "http://www.vtk.org/wp-content/uploads/2015/04/file-formats.pdf"
 */
public class FillingModelDataFromVtkFiles {

  /**
   * readLine method.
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
    double intermedCrackShearStiff = 0;
    double criticalOpening = 0;
    String materialClass = null;

    //findLineStartingWithString(fi, "NUMBER OF INTEGRATION POINTS:");
    String line = "";
    StringBuilder auxBuilder1 = new StringBuilder();
    StringBuilder auxBuilder2 = new StringBuilder();
    StringBuilder auxBuilder3 = new StringBuilder();
    StringBuilder auxBuilder4 = new StringBuilder();
    StringBuilder auxBuilder5 = new StringBuilder();
    StringBuilder auxBuilder6 = new StringBuilder();
    StringBuilder auxBuilder7 = new StringBuilder();
    StringBuilder auxBuilder8 = new StringBuilder();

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
        if (line.startsWith("FRACTURE ENERGY:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder4.append(aux);
          }
          fractureEnery = Double.parseDouble(auxBuilder4.toString().substring(15, auxBuilder4.length()));
        }
        if (line.startsWith("TENSILE STRENGTH:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder5.append(aux);
          }
          ft = Double.parseDouble(auxBuilder5.toString().substring(16, auxBuilder5.length()));
        }
        if (line.startsWith("INITIAL CRACK SHEAR STIFFNESS:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder6.append(aux);
          }
          initCrackShearStiff = Double.parseDouble(auxBuilder6.toString().substring(27, auxBuilder6.length()));
        }
        if (line.startsWith("INTERMEDIATE CRACK SHEAR STIFFNESS:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder7.append(aux);
          }
          intermedCrackShearStiff = Double.parseDouble(auxBuilder7.toString().substring(32, auxBuilder7.length()));
        }
        if (line.startsWith("CRITICAL OPENING:")) {
          StringTokenizer st = new StringTokenizer(line);
          while (st.hasMoreTokens()) {
            String aux = st.nextToken();
            auxBuilder8.append(aux);
          }
          criticalOpening = Double.parseDouble(auxBuilder8.toString().substring(16, auxBuilder8.length()));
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
      mat[0].setInitCrackShearStiff(initCrackShearStiff);
      mat[0].setIntermedCrackShearStiff(intermedCrackShearStiff);
      mat[0].setCriticalOpening(criticalOpening);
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
      String vtk3DFile = null;
      if (vtkMd.getSolid3DFile() != null) {
        vtk3DFile = vtkMd.getSolid3DFile();
      } else if (vtkMd.getVtkGeo3DFile() != null) {
        vtk3DFile = vtkMd.getVtkGeo3DFile();
      }
      try {
        fi = new FileReader(vtk3DFile);
      } catch (Exception e) {
        e.printStackTrace();
      }
      readVtkPoints(fi, md, grid);
      
      try {
        fi = new FileReader(vtk3DFile);
      } catch (Exception e) {
        e.printStackTrace();
      }
      readVtkCells(fi, md, grid);
      
      try {
        fi = new FileReader(vtk3DFile);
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
      String vtk2DFile = null;
      if (vtkMd.getCrack2DFile() != null) {
        vtk2DFile = vtkMd.getCrack2DFile();
      } else if (vtkMd.getVtkGeo2DFile() != null) {
        vtk2DFile = vtkMd.getVtkGeo2DFile();
      }
      try {
        fi = new FileReader(vtk2DFile);
      } catch (Exception e) {
        e.printStackTrace();
      }
      readVtkPoints(fi, md, grid);
      
      try {
        fi = new FileReader(vtk2DFile);
      } catch (Exception e) {
        e.printStackTrace();
      }
      readVtkCells(fi, md, grid);
      
      try {
        fi = new FileReader(vtk2DFile);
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
  
  /**
   * readForceBoundaryConditions method.
   * @param fi file reader
   * @param md model
   */
  public static void readForceBoundaryConditions(FileReader fi, TranscriptionModel md) {
    
    Vector<Bc> forceBCs = new Vector<Bc>();

    Bc forceBc = null;
    Plane forcePlane = null;
    int numberOfForceBcs = 0;
    int numberOfForceRestrictingPlanes = 0;
    boolean beginOfForceBCs = false;
    boolean endOfForceBCs = false;

    String line = "";

    do {
      try {
        line = readLine(fi);
        if (line.startsWith("NUMBER OF FORCE BCs:")) {
          beginOfForceBCs = true;
          StringTokenizer str = new StringTokenizer(line);
          int nTokensIgnoredInThisLine = 4;
          for (int i = 0; i < nTokensIgnoredInThisLine; i++) {
            str.nextToken();
          }
          numberOfForceBcs = Integer.parseInt(str.nextToken().trim());
        }
        
        if (beginOfForceBCs && !endOfForceBCs) {
          for (int i = 0; i < numberOfForceBcs; i++) {
            forceBc = new FillingModelDataFromVtkFiles().new Bc();
            line = readLine(fi);
            if (line.startsWith("FORCE BC VALUE:")) {
              forceBc.value = new Vector<Double>(3);
              
              StringTokenizer str = new StringTokenizer(line);
              int nTokensIgnoredInThisLine = 3;
              for (int j = 0; j < nTokensIgnoredInThisLine; j++) {
                str.nextToken();
              }
              double fx = Double.parseDouble(str.nextToken().trim());
              double fy = Double.parseDouble(str.nextToken().trim());
              double fz = Double.parseDouble(str.nextToken().trim());
              forceBc.value.add(0, fx);
              forceBc.value.add(1, fy);
              forceBc.value.add(2, fz);
            }
            
            line = readLine(fi);
            if (line.startsWith("NUMBER OF FORCE RESTRICTING PLANES:")) {
              StringTokenizer str = new StringTokenizer(line);
              int nTokensIgnoredInThisLine = 5;
              for (int j = 0; j < nTokensIgnoredInThisLine; j++) {
                str.nextToken();
              }
              numberOfForceRestrictingPlanes = Integer.parseInt(str.nextToken().trim());
            }
            
            forceBc.restrictingPlanes = new Vector<Plane>();
            for (int j = 0; j < numberOfForceRestrictingPlanes; j++) {
              forcePlane = new FillingModelDataFromVtkFiles().new Plane();
              forcePlane.pointOfPlane = new IPoint3d();
              forcePlane.normal = new IPoint3d();
              line = readLine(fi);
              if (line.startsWith("FORCE RESTRICTING PLANE POINT:")) {
                StringTokenizer str = new StringTokenizer(line);
                int nTokensIgnoredInThisLine = 4;
                for (int k = 0; k < nTokensIgnoredInThisLine; k++) {
                  str.nextToken();
                }
                double x = Double.parseDouble(str.nextToken().trim());
                double y = Double.parseDouble(str.nextToken().trim());
                double z = Double.parseDouble(str.nextToken().trim());
                forcePlane.pointOfPlane.setX(x);
                forcePlane.pointOfPlane.setY(y);
                forcePlane.pointOfPlane.setZ(z);
              }
              
              line = readLine(fi);
              if (line.startsWith("FORCE RESTRICTING PLANE NORMAL:")) {
                StringTokenizer str = new StringTokenizer(line);
                int nTokensIgnoredInThisLine = 4;
                for (int k = 0; k < nTokensIgnoredInThisLine; k++) {
                  str.nextToken();
                }
                double x = Double.parseDouble(str.nextToken().trim());
                double y = Double.parseDouble(str.nextToken().trim());
                double z = Double.parseDouble(str.nextToken().trim());
                forcePlane.normal.setX(x);
                forcePlane.normal.setY(y);
                forcePlane.normal.setZ(z);
              }
              forceBc.restrictingPlanes.addElement(forcePlane);
            }
            forceBCs.add(forceBc);
          }
          endOfForceBCs = true;
        }
        
        
      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));
    
    setForceBcAtNodes(md, forceBCs);

  }
  
  /**
   * readDisplacementBoundaryConditions method.
   * @param fi file reader
   * @param md model
   */
  public static void readDisplacementBoundaryConditions(FileReader fi, TranscriptionModel md) {
    
    Vector<Bc> displacementBCs = new Vector<Bc>();

    String line = "";
    
    Bc displacementBc = null;
    Plane displacementPlane = null;
    int numberOfDisplacementBcs = 0;
    int numberOfDisplacementRestrictingPlanes = 0;
    boolean beginOfDisplacementBCs = false;
    boolean endOfDisplacementBCs = false;
    
    do {
      try {
        line = readLine(fi);
        if (line.startsWith("NUMBER OF DISPLACEMENT BCs:")) {
          beginOfDisplacementBCs = true;
          StringTokenizer str = new StringTokenizer(line);
          int nTokensIgnoredInThisLine = 4;
          for (int i = 0; i < nTokensIgnoredInThisLine; i++) {
            str.nextToken();
          }
          numberOfDisplacementBcs = Integer.parseInt(str.nextToken().trim());
        }
        
        if (beginOfDisplacementBCs && !endOfDisplacementBCs) {
          for (int i = 0; i < numberOfDisplacementBcs; i++) {
            displacementBc = new FillingModelDataFromVtkFiles().new Bc();
            line = readLine(fi);
            if (line.startsWith("DISPLACEMENT BC VALUE:")) {
              displacementBc.value = new Vector<Double>(3);
              
              StringTokenizer str = new StringTokenizer(line);
              int nTokensIgnoredInThisLine = 3;
              for (int j = 0; j < nTokensIgnoredInThisLine; j++) {
                str.nextToken();
              }
              double x = Double.parseDouble(str.nextToken().trim());
              double y = Double.parseDouble(str.nextToken().trim());
              double z = Double.parseDouble(str.nextToken().trim());
              displacementBc.value.add(0, x);
              displacementBc.value.add(1, y);
              displacementBc.value.add(2, z);
            }
            
            line = readLine(fi);
            if (line.startsWith("DISPLACEMENT BC RESTRAINTS:")) {
              displacementBc.displacementRestraints = new Vector<Boolean>();
              
              StringTokenizer str = new StringTokenizer(line);
              int nTokensIgnoredInThisLine = 3;
              for (int j = 0; j < nTokensIgnoredInThisLine; j++) {
                str.nextToken();
              }
              boolean x = Boolean.parseBoolean(str.nextToken().trim());
              boolean y = Boolean.parseBoolean(str.nextToken().trim());
              boolean z = Boolean.parseBoolean(str.nextToken().trim());
              displacementBc.displacementRestraints.add(0, x);
              displacementBc.displacementRestraints.add(1, y);
              displacementBc.displacementRestraints.add(2, z);
            }
            
            line = readLine(fi);
            if (line.startsWith("NUMBER OF DISPLACEMENT RESTRICTING PLANES:")) {
              StringTokenizer str = new StringTokenizer(line);
              int nTokensIgnoredInThisLine = 5;
              for (int j = 0; j < nTokensIgnoredInThisLine; j++) {
                str.nextToken();
              }
              numberOfDisplacementRestrictingPlanes = Integer.parseInt(str.nextToken().trim());
            }
            
            displacementBc.restrictingPlanes = new Vector<Plane>();
            for (int j = 0; j < numberOfDisplacementRestrictingPlanes; j++) {
              displacementPlane = new FillingModelDataFromVtkFiles().new Plane();
              displacementPlane.pointOfPlane = new IPoint3d();
              displacementPlane.normal = new IPoint3d();
              line = readLine(fi);
              if (line.startsWith("DISPLACEMENT RESTRICTING PLANE POINT:")) {
                StringTokenizer str = new StringTokenizer(line);
                int nTokensIgnoredInThisLine = 4;
                for (int k = 0; k < nTokensIgnoredInThisLine; k++) {
                  str.nextToken();
                }
                double x = Double.parseDouble(str.nextToken().trim());
                double y = Double.parseDouble(str.nextToken().trim());
                double z = Double.parseDouble(str.nextToken().trim());
                displacementPlane.pointOfPlane.setX(x);
                displacementPlane.pointOfPlane.setY(y);
                displacementPlane.pointOfPlane.setZ(z);
              }
              
              line = readLine(fi);
              if (line.startsWith("DISPLACEMENT RESTRICTING PLANE NORMAL:")) {
                StringTokenizer str = new StringTokenizer(line);
                int nTokensIgnoredInThisLine = 4;
                for (int k = 0; k < nTokensIgnoredInThisLine; k++) {
                  str.nextToken();
                }
                double x = Double.parseDouble(str.nextToken().trim());
                double y = Double.parseDouble(str.nextToken().trim());
                double z = Double.parseDouble(str.nextToken().trim());
                displacementPlane.normal.setX(x);
                displacementPlane.normal.setY(y);
                displacementPlane.normal.setZ(z);
              }
              displacementBc.restrictingPlanes.addElement(displacementPlane);
            }
            displacementBCs.add(displacementBc);
          }
          endOfDisplacementBCs = true;
        }
        
      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));
    
    setDisplacementBcAtNodes(md, displacementBCs);

  }
  
  /**
  * readCrackTipBoundaryConditions method.
  * @param fi file reader
  * @param md model
  * @param grid grid
  */
  public static void readCrackTipBoundaryConditions(FileReader fi, TranscriptionModel md, UnstructuredGrid grid) {

    Vector<Bc> crackTipBCs = new Vector<Bc>();

    String line = "";

    Bc crackTipBc = null;
    Plane crackTipPlane = null;
    int numberOfCrackTipBcs = 0;
    int numberOfCrackTipRestrictingPlanes = 0;
    boolean beginOfCrackTipBCs = false;
    boolean endOfCrackTipBCs = false;

    do {
      try {
        line = readLine(fi);
        if (line.startsWith("NUMBER OF CRACK TIP BCs:")) {
          beginOfCrackTipBCs = true;
          StringTokenizer str = new StringTokenizer(line);
          int nTokensIgnoredInThisLine = 5;
          for (int i = 0; i < nTokensIgnoredInThisLine; i++) {
            str.nextToken();
          }
          numberOfCrackTipBcs = Integer.parseInt(str.nextToken().trim());
        }

        if (beginOfCrackTipBCs && !endOfCrackTipBCs) {
          for (int i = 0; i < numberOfCrackTipBcs; i++) {
            crackTipBc = new FillingModelDataFromVtkFiles().new Bc();

            line = readLine(fi);
            if (line.startsWith("NUMBER OF CRACK TIP RESTRICTING PLANES:")) {
              StringTokenizer str = new StringTokenizer(line);
              int nTokensIgnoredInThisLine = 6;
              for (int j = 0; j < nTokensIgnoredInThisLine; j++) {
                str.nextToken();
              }
              numberOfCrackTipRestrictingPlanes = Integer.parseInt(str.nextToken().trim());
            }

            crackTipBc.restrictingPlanes = new Vector<Plane>();
            for (int j = 0; j < numberOfCrackTipRestrictingPlanes; j++) {
              crackTipPlane = new FillingModelDataFromVtkFiles().new Plane();
              crackTipPlane.pointOfPlane = new IPoint3d();
              crackTipPlane.normal = new IPoint3d();
              line = readLine(fi);
              if (line.startsWith("CRACK TIP RESTRICTING PLANE POINT:")) {
                StringTokenizer str = new StringTokenizer(line);
                int nTokensIgnoredInThisLine = 5;
                for (int k = 0; k < nTokensIgnoredInThisLine; k++) {
                  str.nextToken();
                }
                double x = Double.parseDouble(str.nextToken().trim());
                double y = Double.parseDouble(str.nextToken().trim());
                double z = Double.parseDouble(str.nextToken().trim());
                crackTipPlane.pointOfPlane.setX(x);
                crackTipPlane.pointOfPlane.setY(y);
                crackTipPlane.pointOfPlane.setZ(z);
              }

              line = readLine(fi);
              if (line.startsWith("CRACK TIP RESTRICTING PLANE NORMAL:")) {
                StringTokenizer str = new StringTokenizer(line);
                int nTokensIgnoredInThisLine = 5;
                for (int k = 0; k < nTokensIgnoredInThisLine; k++) {
                  str.nextToken();
                }
                double x = Double.parseDouble(str.nextToken().trim());
                double y = Double.parseDouble(str.nextToken().trim());
                double z = Double.parseDouble(str.nextToken().trim());
                crackTipPlane.normal.setX(x);
                crackTipPlane.normal.setY(y);
                crackTipPlane.normal.setZ(z);
              }
              crackTipBc.restrictingPlanes.addElement(crackTipPlane);
            }
            crackTipBCs.add(crackTipBc);
          }
          endOfCrackTipBCs = true;
        }

      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));

    setCrackTipBcAtModel(md, crackTipBCs, grid);

  }
  
  class Plane {
    IPoint3d normal;
    IPoint3d pointOfPlane;
  }
  
  class Bc {
    Vector<Double> value = new Vector<Double>();
    Vector<Plane> restrictingPlanes = new Vector<Plane>();
    Vector<Boolean> displacementRestraints = new Vector<Boolean>();
  }
  
  private static void getPointsAbovePlaneInit(Vector<IPoint3d> pts, Vector<Integer> ptIds, IPoint3d normalOfPlane, IPoint3d ptOfPlane) {
    Vector<Integer> ptIdsOut = new Vector<Integer>();
    for (int curPtId = 0; curPtId < pts.size(); curPtId++) {
      double scalProd = 0.0;
      double a = 0;
      double b = 0;
      double c = 0;
      for (int j = 0; j < 3; j++) {
        if (j == 0) {
          a = (pts.get(curPtId)).getX();
          b = ptOfPlane.getX();
          c = normalOfPlane.getX();
        } else if (j == 1) {
          a = (pts.get(curPtId)).getY();
          b = ptOfPlane.getY();
          c = normalOfPlane.getY();
        } else if (j == 2) {
          a = (pts.get(curPtId)).getZ();
          b = ptOfPlane.getZ();
          c = normalOfPlane.getZ();
        }
        scalProd += (a - b) * c;
      }

      if (scalProd > 0.0) {
        ptIdsOut.add(curPtId);
      }
    }
    ptIds.addAll(ptIdsOut);
  }

  private static void getPointsAbovePlane(Vector<IPoint3d> pts, Vector<Integer> ptIds, IPoint3d normalOfPlane, IPoint3d ptOfPlane) {
    Vector<Integer> ptIdsOut = new Vector<Integer>();
    for (int i = 0; i < ptIds.size(); i++) {
      int curPtId = ptIds.get(i);
      double scalProd = 0.0;
      double a = 0;
      double b = 0;
      double c = 0;
      for (int j = 0; j < 3; j++) {
        if (j == 0) {
          a = (pts.get(curPtId)).getX();
          b = ptOfPlane.getX();
          c = normalOfPlane.getX();
        } else if (j == 1) {
          a = (pts.get(curPtId)).getY();
          b = ptOfPlane.getY();
          c = normalOfPlane.getY();
        } else if (j == 2) {
          a = (pts.get(curPtId)).getZ();
          b = ptOfPlane.getZ();
          c = normalOfPlane.getZ();
        }
        scalProd += (a - b) * c;
      }

      if (scalProd > 0.0) {
        ptIdsOut.add(curPtId);
      }
    }
    ptIds.addAll(ptIdsOut);
    List<Integer> duplicatedPointIdsList = getDuplicatedPointIdsList(ptIds);
    ptIds.removeAllElements();
    ptIds.addAll(duplicatedPointIdsList);
  }

  private static Vector<Integer> getPtIdsInRegionRestrictedByPlanes(Vector<IPoint3d> pts, Vector<Plane> restrictingPlanes) {
    Vector<Integer> ptIdsInRegion = new Vector<Integer>();
    for (int planeId = 0; planeId < restrictingPlanes.size(); planeId++) {
      Plane curPlane = restrictingPlanes.get(planeId);
      if (planeId == 0) {
        getPointsAbovePlaneInit(pts, ptIdsInRegion, curPlane.normal, curPlane.pointOfPlane);
      } else {
        getPointsAbovePlane(pts, ptIdsInRegion, curPlane.normal, curPlane.pointOfPlane);
      }
    }
    return ptIdsInRegion;
  }
  
  private static List<Integer> getDuplicatedPointIdsList(Vector<Integer> pointIds) {
    List<Integer> list = new ArrayList<Integer>();
    for (int i = 0; i < pointIds.size(); i++) {
      list.add(pointIds.get(i));
    }
    
    List<Integer> duplicatedPointIdsList = new ArrayList<Integer>();
    Set<Integer> uniqueSet = new HashSet<Integer>(list);
    for (Integer pointId : uniqueSet) {
      //System.out.println(pointId + ": " + Collections.frequency(list, pointId));
      int freq = Collections.frequency(list, pointId);
      if (freq == 2) {
        duplicatedPointIdsList.add(pointId);
      }
    }
    return duplicatedPointIdsList;
  }
  
  private static void setForceBcAtNodes(TranscriptionModel md, Vector<Bc> forceBCs) {
    Vector<IPoint3d> points = new Vector<IPoint3d>();
    int nNodes = md.getNodes().length;
    NodeTranscription[] nodes = md.getNodes();
    for (int i = 0; i < nNodes; i++) {
      NodeTranscription node = nodes[i];
      IPoint3d point = new IPoint3d();
      point.setX(node.getX());
      point.setY(node.getY());
      point.setZ(node.getZ());
      points.add(point);
    }
    for (int i = 0; i < forceBCs.size(); i++) {
      Bc curForceBc = forceBCs.get(i);
      Vector<Integer> curAffectedPoints = getPtIdsInRegionRestrictedByPlanes(points, curForceBc.restrictingPlanes);
      if (!curAffectedPoints.isEmpty()) {
        nodes = md.getNodes();
        for (int j = 0; j < nNodes; j++) {
          NodeTranscription node = nodes[j];
          int nodeId = Integer.parseInt(node.getId());
          for (int k = 0; k < curAffectedPoints.size(); k++) {
            int currentPointId = curAffectedPoints.get(k) + 1;
            if (currentPointId == nodeId) {
              node.setLoadX(curForceBc.value.get(0));
              node.setLoadY(curForceBc.value.get(1));
              node.setLoadZ(curForceBc.value.get(2));
              node.setHasPointLoad(true); 
              String elmIdIbelongTo = getElementIdIBelongTo(md, node);
              node.setPointLoadElementId(elmIdIbelongTo); 
            }
          }
        }
      } else {
        System.out.println("The force boudary conditions points wasn't found"); 
      }
    } 
  }
  
  private static void setDisplacementBcAtNodes(TranscriptionModel md, Vector<Bc> displacementBCs) {
    Vector<IPoint3d> points = new Vector<IPoint3d>();
    int nNodes = md.getNodes().length;
    NodeTranscription[] nodes = md.getNodes();
    for (int i = 0; i < nNodes; i++) {
      NodeTranscription node = nodes[i];
      IPoint3d point = new IPoint3d();
      point.setX(node.getX());
      point.setY(node.getY());
      point.setZ(node.getZ());
      points.add(point);
    }
    
    for (int i = 0; i < displacementBCs.size(); i++) {
      Bc curDisplacementBc = displacementBCs.get(i);
      Vector<Integer> curAffectedPoints = getPtIdsInRegionRestrictedByPlanes(points, curDisplacementBc.restrictingPlanes);
      if (!curAffectedPoints.isEmpty()) {
        nodes = md.getNodes();
        for (int j = 0; j < nNodes; j++) {
          NodeTranscription node = nodes[j];
          int dof = node.getDof();
          int nodeId = Integer.parseInt(node.getId());
          for (int k = 0; k < curAffectedPoints.size(); k++) {
            int currentPointId = curAffectedPoints.get(k) + 1;
            if (currentPointId == nodeId) {
              for (int n = 0; n < dof; n++) {
                if (node.getPreDisplacements()[n] == 0) {
                  node.getPreDisplacements()[n] = curDisplacementBc.value.get(n);
                }
              }
              boolean[] restraints = new boolean[dof];
              for (int n = 0; n < dof; n++) {
                restraints[n] = curDisplacementBc.displacementRestraints.get(n);
              }
              node.setRestraint(restraints);
            }
          }
        }
      } else {
        System.out.println("The predisplacement and restraint boudary conditions points wasn't found");
      }
    }  
  }
  
  private static void setCrackTipBcAtModel(TranscriptionModel md, Vector<Bc> crackTipBCs, UnstructuredGrid grid) {
    Vector<IPoint3d> points = new Vector<IPoint3d>();
    ListIterator<ArrayList<Double>> vertices = grid.getPoints().listIterator();
    while (vertices.hasNext()) {
      ArrayList<Double> vtx = vertices.next();
      IPoint3d point = new IPoint3d();
      point.setX(vtx.get(0));
      point.setY(vtx.get(1));
      point.setZ(vtx.get(2));
      points.add(point);
    }
    
    for (int i = 0; i < crackTipBCs.size(); i++) {
      Bc curCrackTipBc = crackTipBCs.get(i);
      Vector<Integer> curAffectedPoints = getPtIdsInRegionRestrictedByPlanes(points, curCrackTipBc.restrictingPlanes);
      if (!curAffectedPoints.isEmpty()) {
        List<Integer> crackTipVerticesLabels = md.getCrack().getCrackTipVerticesLabels();
        for (int j = 0; j < curAffectedPoints.size(); j++) {
          crackTipVerticesLabels.add(curAffectedPoints.get(j));
        }
        md.getCrack().setCrackTipVerticesLabels(crackTipVerticesLabels); 
      } else {
        System.out.println("The crack tip boudary conditions points wasn't found");
      }
    }  
  }
  
  private static String getElementIdIBelongTo(TranscriptionModel model, NodeTranscription node) {
    String elmId = "";
    ElementTranscription[] elements = model.getElements();
    for (int i = 0; i < elements.length; i++) {
      ElementTranscription element = elements[i];
      NodeTranscription[] incidence = element.getInc();
      for (int j = 0; j < incidence.length; j++) {
        NodeTranscription inc = incidence[j];
        if (inc.getId().equals(node.getId())) {
          elmId = element.getId();
          j = incidence.length;
          i = elements.length;
        }
      }
    }
    return elmId;
  }
  
}