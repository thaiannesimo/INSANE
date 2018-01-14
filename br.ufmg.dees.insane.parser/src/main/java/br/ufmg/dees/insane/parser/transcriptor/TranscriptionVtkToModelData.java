package br.ufmg.dees.insane.parser.transcriptor;

import br.ufmg.dees.insane.geometry.vtk.Field;
import br.ufmg.dees.insane.geometry.vtk.PolygonalData;
import br.ufmg.dees.insane.geometry.vtk.RectilinearGrid;
import br.ufmg.dees.insane.geometry.vtk.StructuredGrid;
import br.ufmg.dees.insane.geometry.vtk.StructuredPoints;
import br.ufmg.dees.insane.geometry.vtk.UnstructuredGrid;
import br.ufmg.dees.insane.geometry.vtk.VtkTopology;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.TranscriptionModel;
import java.io.FileReader;
import java.io.IOException;

/**
 * Class responsible for transcription file information from VTK to model the data.
 * @author Kelson Wolff & Roque Pitangueira
 * @since July 2017
 */
public class TranscriptionVtkToModelData {
  
  private TranscriptionModel model;
  private String femDataFile;
  private String solid3DFile;
  private String crack2DFile;
  private String vtkGeo3DFile;
  private String vtkGeo2DFile;
  private VtkTopology vtkTopology3D;
  private VtkTopology vtkTopology2D;

  /**
   * The constructor of this class.
   */
  public TranscriptionVtkToModelData() {
    this.model = new TranscriptionModel();
  }
  
  /**
   * fillModelFromAnsys method.
   * @throws IOException e
   */
  public void fillModelFromVtk() throws IOException {

    FileReader fiModelClass = null;
    try {
      fiModelClass = new FileReader(femDataFile);

      FillingModelDataFromVtkFiles.readModelClass(fiModelClass, model);

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    FileReader fiProblemDriver = null;
    try {
      fiProblemDriver = new FileReader(femDataFile);

      FillingModelDataFromVtkFiles.readProblemDriver(fiProblemDriver, model);

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    FileReader fiAnalysisModel = null;
    try {
      fiAnalysisModel = new FileReader(femDataFile);

      FillingModelDataFromVtkFiles.readAnalysisModel(fiAnalysisModel, model);

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    FileReader fiCrack = null;
    try {
      fiCrack = new FileReader(femDataFile);

      FillingModelDataFromVtkFiles.readCrack(fiCrack, model);

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    FileReader fiSurfaceDiscontinuity = null;
    try {
      fiSurfaceDiscontinuity = new FileReader(femDataFile);

      FillingModelDataFromVtkFiles.readSurfaceDiscontinuity(fiSurfaceDiscontinuity, model, this);

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    // VTK DATASET 3D
    FileReader fiVtkDataSet3D = null;
    try {
      if (solid3DFile != null) {
        fiVtkDataSet3D = new FileReader(solid3DFile);
      } else if (vtkGeo3DFile != null) {
        fiVtkDataSet3D = new FileReader(vtkGeo3DFile);
      }
      
      if (fiVtkDataSet3D != null) {
        FillingModelDataFromVtkFiles.readVtkDataSet3D(fiVtkDataSet3D, model, this);
      }

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    // VTK DATASET 2D
    FileReader fiVtkDataSet2D = null;
    try {
      if (crack2DFile != null) {
        fiVtkDataSet2D = new FileReader(crack2DFile);
      } else if (vtkGeo2DFile != null) {
        fiVtkDataSet2D = new FileReader(vtkGeo2DFile);
      }
      
      if (fiVtkDataSet2D != null) {
        FillingModelDataFromVtkFiles.readVtkDataSet2D(fiVtkDataSet2D, model, this);
      }

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    // Material
    FileReader fiMaterial = null;
    try {
      fiMaterial = new FileReader(femDataFile);

      FillingModelDataFromVtkFiles.readMaterial(fiMaterial, model);

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    // Section
    for (int i = 0; i < 1; i++) {
      model.setSections(FillingModelDataFromVtkFiles.readSection(model));
    }
    
    //VTK Topology 3D
    FileReader fiVtkTopo3D = null;
    try {
      if (solid3DFile != null) {
        fiVtkTopo3D = new FileReader(solid3DFile);
      } else if (vtkGeo3DFile != null) {
        fiVtkTopo3D = new FileReader(vtkGeo3DFile);
      }

      if (fiVtkTopo3D != null) {
        FillingModelDataFromVtkFiles.readVtkTopology3D(fiVtkTopo3D, model, this);
      }

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    //VTK Topology 2D
    FileReader fiVtkTopo2D = null;
    try {
      if (crack2DFile != null) {
        fiVtkTopo2D = new FileReader(crack2DFile);
      } else if (vtkGeo2DFile != null) {
        fiVtkTopo2D = new FileReader(vtkGeo2DFile);
      }

      if (fiVtkTopo2D != null) {
        FillingModelDataFromVtkFiles.readVtkTopology2D(fiVtkTopo2D, model, this);
      }

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    //Nodes
    try {
      UnstructuredGrid grid = null;
      int nodeDofs = 0;
      if (solid3DFile != null || vtkGeo3DFile != null) {
        grid = (UnstructuredGrid) this.getVtkTopology3D();
        nodeDofs = 3;
      } else if (vtkGeo2DFile != null) {
        grid = (UnstructuredGrid) this.getVtkTopology2D();
        nodeDofs = 2;
      }
      
      FillingModelDataFromVtkFiles.setNodes(model, grid, nodeDofs);
      
    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }

    //Elements
    try {
      UnstructuredGrid grid = null;
      if (solid3DFile != null || vtkGeo3DFile != null) {
        grid = (UnstructuredGrid) this.getVtkTopology3D();
      } else if (vtkGeo2DFile != null) {
        grid = (UnstructuredGrid) this.getVtkTopology2D();
      }

      FillingModelDataFromVtkFiles.setElements(model, grid, this);

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    // Force Boundary Conditions
    FileReader fiForceBc = null;
    try {
      fiForceBc = new FileReader(femDataFile);

      FillingModelDataFromVtkFiles.readForceBoundaryConditions(fiForceBc, model);

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    // Displacement Boundary Conditions
    FileReader fiDisplacementBc = null;
    try {
      fiDisplacementBc = new FileReader(femDataFile);

      FillingModelDataFromVtkFiles.readDisplacementBoundaryConditions(fiDisplacementBc, model);

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
    // Crack Tip Boundary Conditions
    FileReader fiCrackTipBc = null;
    try {
      fiCrackTipBc = new FileReader(femDataFile);
      
      UnstructuredGrid grid = null;
      if (crack2DFile != null) {
        grid = (UnstructuredGrid) this.getVtkTopology2D();
      }

      FillingModelDataFromVtkFiles.readCrackTipBoundaryConditions(fiCrackTipBc, model, grid);

    } catch (Exception e) {
      String msg = "DATA READING ERROR!!!\n" + e.getMessage();
      System.out.println(msg);
    }
    
  }

  /**
   * Returns the FEM data file.
   * @return the femDataFile
   */
  public String getFemDataFile() {
    return femDataFile;
  }

  /**
   * Sets the FEM data file.
   * @param femDataFile the femDataFile to set
   */
  public void setFemDataFile(String femDataFile) {
    this.femDataFile = femDataFile;
  }

  /**
   * Returns the solid3DFile.
   * @return the solid3DFile
   */
  public String getSolid3DFile() {
    return solid3DFile;
  }

  /**
   * Sets the solid3D file.
   * @param solid3DFile the solid3DFile to set
   */
  public void setSolid3DFile(String solid3DFile) {
    this.solid3DFile = solid3DFile;
  }

  /**
   * Returns the crack2DFile.
   * @return the crack2DFile
   */
  public String getCrack2DFile() {
    return crack2DFile;
  }

  /**
   * Sets the crack2DFile.
   * @param crack2dFile the crack2DFile to set
   */
  public void setCrack2DFile(String crack2dFile) {
    crack2DFile = crack2dFile;
  }
  
  /**
   * Returns the vtkGeo3DFile.
   * @return the vtkGeo3DFile
   */
  public String getVtkGeo3DFile() {
    return vtkGeo3DFile;
  }

  /**
   * Sets the vtkGeo3DFile.
   * @param vtkGeo3DFile the vtkGeo3DFile to set
   */
  public void setVtkGeo3DFile(String vtkGeo3DFile) {
    this.vtkGeo3DFile = vtkGeo3DFile;
  }

  /**
   * Returns the vtkGeo2DFile.
   * @return the vtkGeo2DFile
   */
  public String getVtkGeo2DFile() {
    return vtkGeo2DFile;
  }

  /**
   * Sets the vtkGeo2DFile.
   * @param vtkGeo2DFile the vtkGeo2DFile to set
   */
  public void setVtkGeo2DFile(String vtkGeo2DFile) {
    this.vtkGeo2DFile = vtkGeo2DFile;
  }

  /**
   * Returns the model.
   * @return the model
   */
  public TranscriptionModel getModel() {
    return model;
  }

  /**
   * Sets the model.
   * @param model the model to set
   */
  public void setModel(TranscriptionModel model) {
    this.model = model;
  }

  /**
   * Returns the vtkTopology3D.
   * @return the vtkTopology3D
   */
  public VtkTopology getVtkTopology3D() {
    return vtkTopology3D;
  }

  /**
   * Sets the vtkTopology3D.
   * @param vtkTopology3D the vtkTopology3D to set
   */
  public void setVtkTopology3D(VtkTopology vtkTopology3D) {
    this.vtkTopology3D = vtkTopology3D;
  }
  
  /**
   * Sets the vtkTopology3D.
   * @param vtkTopology3D the vtkTopology3D to set
   */
  public void setVtkTopology3D(String vtkTopology3D) {
    switch (vtkTopology3D) {
      case "STRUCTURED_POINTS":
        this.vtkTopology3D = new StructuredPoints();
        break;
      case "STRUCTURED_GRID":
        this.vtkTopology3D = new StructuredGrid();
        break;
      case "UNSTRUCTURED_GRID":
        this.vtkTopology3D = new UnstructuredGrid();
        break;
      case "POLYDATA":
        this.vtkTopology3D = new PolygonalData();
        break;
      case "RECTILINEAR_GRID":
        this.vtkTopology3D = new RectilinearGrid();
        break;
      case "FIELD":
        this.vtkTopology3D = new Field();
        break;
      default:
        this.vtkTopology3D = new UnstructuredGrid();
        break;
    }
  }
  
  /**
   * Returns the vtkTopology2D.
   * @return the vtkTopology2D
   */
  public VtkTopology getVtkTopology2D() {
    return vtkTopology2D;
  }

  /**
   * Sets the vtkTopology2D.
   * @param vtkTopology2D the vtkTopology2D to set
   */
  public void setVtkTopology2D(VtkTopology vtkTopology2D) {
    this.vtkTopology2D = vtkTopology2D;
  }

  /**
   * Sets the vtkTopology2D.
   * @param vtkTopology2D the vtkTopology3D to set
   */
  public void setVtkTopology2D(String vtkTopology2D) {
    switch (vtkTopology2D) {
      case "STRUCTURED_POINTS":
        this.vtkTopology2D = new StructuredPoints();
        break;
      case "STRUCTURED_GRID":
        this.vtkTopology2D = new StructuredGrid();
        break;
      case "UNSTRUCTURED_GRID":
        this.vtkTopology2D = new UnstructuredGrid();
        break;
      case "POLYDATA":
        this.vtkTopology2D = new PolygonalData();
        break;
      case "RECTILINEAR_GRID":
        this.vtkTopology2D = new RectilinearGrid();
        break;
      case "FIELD":
        this.vtkTopology2D = new Field();
        break;
      default:
        this.vtkTopology2D = new UnstructuredGrid();
        break;
    }
  }
  
  /**
   * Returns the Insane Element class for provided VTK cell type.
   * @param vtkCellType the provided VTK cell type
   * @return the analogous Insane Element class
   */
  public String getElementClass(String vtkCellType) {
    String result = "";
    switch (vtkCellType) {
      case "VTK_LINE":
        result = "ParametricElement.Bar.L1";
        break;
      case "VTK_QUADRATIC_EDGE":
        result = "ParametricElement.Bar.L2";
        break;
      case "VTK_TRIANGLE":
        result = "ParametricElement.Triangular.T3";
        break;
      case "VTK_QUADRATIC_TRIANGLE":
        result = "ParametricElement.Triangular.T6";
        break;
      case "VTK_PIXEL":
        result = "ParametricElement.Quadrilateral.Q4";
        break;
      case "VTK_QUAD":
        result = "ParametricElement.Quadrilateral.Q4";
        break;
      case "VTK_QUADRATIC_QUAD":
        result = "ParametricElement.Quadrilateral.Q8";
        break;
      case "VTK_TETRA":
        result = "ParametricElement.Tetrahedral.Tetra4";
        break;
      case "VTK_QUADRATIC_TETRA":
        result = "ParametricElement.Tetrahedral.Tetra10";
        break;
      case "VTK_VOXEL":
        result = "ParametricElement.Hexahedral.H8";
        break;
      case "VTK_HEXAHEDRON":
        result = "ParametricElement.Hexahedral.H8";
        break;
      case "VTK_QUADRATIC_HEXAHEDRON":
        result = "ParametricElement.Hexahedral.H20";
        break;
      default:
        result = "ParametricElement.Tetrahedral.Tetra4";
        break;
    }
    return result;
  }
  
  /**
   * Returns the Insane element order for provided VTK cell type.
   * @param vtkCellType the provided VTK cell type
   * @return the analogous Insane integration order
   */
  public int[] getElementIntegrationOrder(String vtkCellType) {
    int[] result = new int[3];
    switch (vtkCellType) {
      case "VTK_LINE":
        result = new int[]{1, 0, 0};
        break;
      case "VTK_QUADRATIC_EDGE":
        result = new int[]{2, 0, 0};
        break;
      case "VTK_TRIANGLE":
        result = new int[]{1, 0, 0};
        break;
      case "VTK_QUADRATIC_TRIANGLE":
        result = new int[]{3, 0, 0};
        break;
      case "VTK_PIXEL":
        result = new int[]{2, 0, 0};
        break;
      case "VTK_QUAD":
        result = new int[]{2, 0, 0};
        break;
      case "VTK_QUADRATIC_QUAD":
        result = new int[]{3, 0, 0};
        break;
      case "VTK_TETRA":
        result = new int[]{1, 0, 0};
        break;
      case "VTK_QUADRATIC_TETRA":
        result = new int[]{4, 0, 0};
        break;
      case "VTK_VOXEL":
        result = new int[]{2, 0, 0};
        break;
      case "VTK_HEXAHEDRON":
        result = new int[]{2, 0, 0};
        break;
      case "VTK_QUADRATIC_HEXAHEDRON":
        result = new int[]{3, 0, 0};
        break;
      default:
        result = new int[]{1, 0, 0};
        break;
    }
    return result;
  }
  
  /**
   * Returns the Insane node DOFs(Degrees Of Freedom), corresponding to a single node, for provided VTK cell type.
   * @param vtkCellType the provided VTK cell type
   * @return the analogous Insane DOFs(Degrees Of Freedom), corresponding to a single node
   */
  public int getNodeDofs(String vtkCellType) {
    int result = 0;
    switch (vtkCellType) {
      case "VTK_LINE":
        result = 1;
        break;
      case "VTK_QUADRATIC_EDGE":
        result = 1;
        break;
      case "VTK_TRIANGLE":
        result = 2;
        break;
      case "VTK_QUADRATIC_TRIANGLE":
        result = 2;
        break;
      case "VTK_PIXEL":
        result = 2;
        break;
      case "VTK_QUAD":
        result = 2;
        break;
      case "VTK_QUADRATIC_QUAD":
        result = 2;
        break;
      case "VTK_TETRA":
        result = 3;
        break;
      case "VTK_QUADRATIC_TETRA":
        result = 3;
        break;
      case "VTK_VOXEL":
        result = 3;
        break;
      case "VTK_HEXAHEDRON":
        result = 3;
        break;
      case "VTK_QUADRATIC_HEXAHEDRON":
        result = 3;
        break;
      default:
        result = 3;
        break;
    }
    return result;
  }

}
