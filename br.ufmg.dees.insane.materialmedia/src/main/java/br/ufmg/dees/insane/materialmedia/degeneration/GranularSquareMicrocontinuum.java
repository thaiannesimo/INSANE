/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.materialmedia.degeneration;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.MicromorphicMedia;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.material.GranularMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.mesh.mesostructure.MesoModelTags;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

/**
 * A class representing a square microcontinuum (RVE) assigned to a granular RVE.
 * @author Pamela Nogueira, Leandro Lopes
 * @since October, 2020
 */
public class GranularSquareMicrocontinuum extends Microcontinuum {

  private static final long serialVersionUID = 1L;
  
  /** The external description of this microcontinuum. */
  public static final String DESCRIPTION = "GranularSquare";
  
  /** The characteristic length of this microcontinuum (material particle). */
  private final double lch;
  
  /** The coordinates of the vertices that define the geometry of this granular "square" microcontinuum. */
  private final IMatrix cVertices = new IMatrix(4, 2);
  
  private final double numberOfFaces;
  
  /**
   * Build a granular square microcontinuum (RVE) and its (micro)degenerations.
   * 
   * @param dgnMacro The (macro)degeneration that contains this microcontinuum.
   */  
  public GranularSquareMicrocontinuum(Degeneration dgnMacro) {
    
    // Build microcontinuum (macro)degeneration
    this.setHeight(0.0);
    this.getDegenerationValues().clear();
       
    this.setLabel(dgnMacro.getLabel());
    this.setOriginalLabel(dgnMacro.getOriginalLabel());
    this.setRepresentation(dgnMacro.getRepresentation());
    this.setThickness(((PrescribedDegeneration) dgnMacro).getThickness());   
    
    // Get (micro)degenerations parameters
    Material granularMat = ((PrescribedDegeneration) dgnMacro).getMaterial();
    Material matrixMat = ((GranularMaterial) granularMat).getMatrixMaterial();
    Material particleMat = ((GranularMaterial) granularMat).getParticleMaterial();
  
    String analysisModelLabel = dgnMacro.getRepresentation().getAnalysisModel().getLabel();
    int beginIndex = MicromorphicMedia.class.getSimpleName().length();
    int endIndex = analysisModelLabel.length();
    AnalysisModel analysisModel = AnalysisModel.createInstance(analysisModelLabel.substring(beginIndex, endIndex));
    
    ConstitutiveModel constModel = new LinearElasticConstModel(); //CORRETO?
    
    // Geometric informations
    lch = ((GranularMaterial) granularMat).getRveSize();
    
    cVertices.setElement(0, 0, -0.5 * lch);
    cVertices.setElement(0, 1, -0.5 * lch);
    cVertices.setElement(1, 0,  0.5 * lch);
    cVertices.setElement(1, 1, -0.5 * lch);
    cVertices.setElement(2, 0,  0.5 * lch);
    cVertices.setElement(2, 1,  0.5 * lch);
    cVertices.setElement(3, 0, -0.5 * lch);
    cVertices.setElement(3, 1,  0.5 * lch);
    
    // Granular data structure
    HalfEdgeDataStructure heds = ((GranularMaterial) granularMat).getGranularDataStructure();
    this.numberOfFaces = heds.getNumberOfFaces();
    
    IntegrationPoint ip = new GaussPoint();
    
    // Build internal (micro)degeneration
    for (Face face : heds.getFacesList()) {
      PrescribedDegeneration dgn = new PrescribedDegeneration();
      dgn.setHeight(0.0);
      dgn.setThickness(0.0);
      dgn.getDegenerationValues().clear();
      try {
        if ((boolean) face.getValues().get(MesoModelTags.IS_PARTICLE)) {
          dgn.setMaterial(particleMat);
        }
      } catch (Exception e) {
        dgn.setMaterial(matrixMat);
      }
      this.getInternalDegenerations().add(dgn);
    }
    
    for (int i = 0; i < heds.getNumberOfFaces(); i++) {
      Face face = heds.getFacesList().get(i);
      ArrayList<Vertex> faceVertices = face.getVertices();
      Representation representation = new Representation();
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(ip.getCoord(0, 0));
      nc.setCsi2(ip.getCoord(0, 0));
      representation.setNaturalcoords(nc);
      representation.setCartesianCoords(new IPoint3d(this.getCartesianPointCoords(nc.toDouble(), faceVertices)));
      representation.setWeight(ip.getWeight(0,0) * ip.getWeight(0,0));
      representation.setAnalysisModel(analysisModel);
      representation.setCm(constModel);
      (this.getInternalDegenerations().get(i - 1)).setRepresentation(representation);
      (this.getInternalDegenerations().get(i - 1)).setLabel("iIP-" + i);
    }
    
    ListIterator<Degeneration> dgs = this.getInternalDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    
  }
  
  /**
   * @param point
   * @param faceVertices
   * @return
   */
  public double[] getCartesianPointCoords(double[] point, ArrayList<Vertex> faceVertices) {
    double a = point[0];
    double b = point[1];

    IVector n = new IVector(4);

    double n0 = ((0.25) * (1 - a) * (1 - b));
    double n1 = ((0.25) * (1 + a) * (1 - b));
    double n2 = ((0.25) * (1 + a) * (1 + b));
    double n3 = ((0.25) * (1 - a) * (1 + b));

    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);

    double[] pointCoords = new double[2];
    
    IMatrix verticesCoords = new IMatrix(4, 2);
    
    verticesCoords.setElement(0, 0, faceVertices.get(0).getCoords().getX());
    verticesCoords.setElement(0, 1, faceVertices.get(0).getCoords().getY());
    verticesCoords.setElement(1, 0, faceVertices.get(1).getCoords().getX());
    verticesCoords.setElement(1, 1, faceVertices.get(1).getCoords().getY());
    verticesCoords.setElement(2, 0, faceVertices.get(2).getCoords().getX());
    verticesCoords.setElement(2, 1, faceVertices.get(2).getCoords().getY());
    verticesCoords.setElement(3, 0, faceVertices.get(3).getCoords().getX());
    verticesCoords.setElement(3, 1, faceVertices.get(3).getCoords().getY());
    
    for (int i = 0; i < 2; i++) {      
      pointCoords[i] = n.dot(verticesCoords.getColumn(i));     
    }

    return pointCoords;

  }
      
  @Override
  public double[] getCartesianPointCoords(double[] point) {
    double a = point[0];
    double b = point[1];

    IVector n = new IVector(4);

    double n0 = ((0.25) * (1 - a) * (1 - b));
    double n1 = ((0.25) * (1 + a) * (1 - b));
    double n2 = ((0.25) * (1 + a) * (1 + b));
    double n3 = ((0.25) * (1 - a) * (1 + b));

    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);
    
    double[] pointCoords = new double[2];
    
    for (int i = 0; i < 2; i++) {      
      pointCoords[i] = n.dot(cVertices.getColumn(i));     
    }
    
    return pointCoords;
  }
  
  @Override
  public double[] getCartesianPointCoords(double[] point, int subcontour) {
    double a = point[0];
    
    IVector n = new IVector(2);
    
    double n0 = ((0.5) * (1 - a));
    double n1 = ((0.5) * (1 + a));
    
    n.setElement(0, n0);
    n.setElement(1, n1);
    
    IMatrix subcontourVertices = new IMatrix(2, 2);
    if (subcontour < (cVertices.getNumRow() - 1)) {
      cVertices.copySubMatrix(subcontour, 0, 2, 2, 0, 0, subcontourVertices);
    } else {
      cVertices.copySubMatrix(subcontour, 0, 1, 2, 0, 0, subcontourVertices);
      cVertices.copySubMatrix(0, 0, 1, 2, 1, 0, subcontourVertices);
    }
    
    double[] pointCoords = new double[2];
    
    for (int i = 0; i < 2; i++) {
      pointCoords[i] = n.dot(subcontourVertices.getColumn(i));
    }
    
    return pointCoords;
  }
  
  @Override
  public double getDomainJacobianTransformation(double[] point) {
    return (0.5 * lch/numberOfFaces) * (0.5 * lch/numberOfFaces);
  }
  
  @Override
  public double getContourJacobianTransformation(double[] point, int subcontour) {
    return (0.5 * lch/numberOfFaces);
  }
  
  @Override
  public double getMicrocontinuumCoefficient() {
    return 1.0;
  }
  
  @Override
  public IVector getNormalVector(double[] point, int subcontour) {
    IVector normal = new IVector(2);
    if (subcontour == 0) {
      normal.setElement(1, -1.0);
    } else if (subcontour == 1) {
      normal.setElement(0, 1.0);
    } else if (subcontour == 2) {
      normal.setElement(1, 1.0);
    } else if (subcontour == 3) {
      normal.setElement(0, -1.0);
    }   
    return normal;
  }
  
  @Override
  public double getGeometricDomain() {
    return lch/numberOfFaces * lch/numberOfFaces;
  }
  
  @Override
  public int getNumberOfSubcontours() {
    return 4;
  }
  
  @Override // (2 x 2) integration points.
  public Tensor getSecondOrderGeometricMoment() {
    Tensor tensorGij = new Tensor(2, 2);
    
    int[] integrationOrder = {2, 2};
    IntegrationPoint ip = new GaussPoint();
    
    double area = this.getGeometricDomain();
    double jac = this.getDomainJacobianTransformation(null);
    
    for (int i = 1; i <= 2; i++) {
      for (int j = 1; j <= 2; j++) {
        
        double value = 0.0;
        for (int m = 0; m < integrationOrder[0]; m++) {
          for (int n = 0; n < integrationOrder[1]; n++) {
            
            double[] naturalCoords = new double[2];
            naturalCoords[0] = ip.getCoord(integrationOrder[0] - 1, m);
            naturalCoords[1] = ip.getCoord(integrationOrder[1] - 1, n);
            
            double[] pointCoords = this.getCartesianPointCoords(naturalCoords);
            
            double weight = ip.getWeight(integrationOrder[0] - 1, m) * ip.getWeight(integrationOrder[1] - 1, n);
            
            value += 1.0 / area * pointCoords[i - 1] * pointCoords[j - 1] * weight * jac;
            
          }
        }
        
        tensorGij.setValue(i, j, value);
                  
      }
    }
    
    return tensorGij;
  }
  
  @Override // (3 x 3) integration points.
  public Tensor getFourthOrderGeometricMoment() {
    Tensor tensorGijkl = new Tensor(4, 2);
    
    int[] integrationOrder = {3, 3};
    IntegrationPoint ip = new GaussPoint();
    
    double area = this.getGeometricDomain();
    double jac = this.getDomainJacobianTransformation(null);
    
    for (int i = 1; i <= 2; i++) {
      for (int j = 1; j <= 2; j++) {
        for (int k = 1; k <= 2; k++) {
          for (int l = 1; l <= 2; l++) {
            
            
            double value = 0.0;
            for (int m = 0; m < integrationOrder[0]; m++) {
              for (int n = 0; n < integrationOrder[1]; n++) {
                
                double[] naturalCoords = new double[2];
                naturalCoords[0] = ip.getCoord(integrationOrder[0] - 1, m);
                naturalCoords[1] = ip.getCoord(integrationOrder[1] - 1, n);
                
                double[] pointCoords = this.getCartesianPointCoords(naturalCoords);
                
                double weight = ip.getWeight(integrationOrder[0] - 1, m) * ip.getWeight(integrationOrder[1] - 1, n);
                
                value += 1.0 / area * pointCoords[i - 1] * pointCoords[j - 1] * pointCoords[k - 1] * pointCoords[l - 1] * weight * jac;
                
              }
            }
            
            tensorGijkl.setValue(i, j, k, l, value);
               
          }
        }
      }
    }
    
    return tensorGijkl;
  }
  
  @Override
  public Tensor getGeometricParameterJ() {
    Tensor parameterJak = new Tensor(2, 2);
    
    Tensor tensorGmn = this.getSecondOrderGeometricMoment(); // Gmn is a diagonal tensor for a square microcontinuum, hence:
    
    Tensor tensorGki1 = new Tensor(2, 2);
    tensorGki1.setValue(1, 1, 1.0 / tensorGmn.getValue(1, 1));
    tensorGki1.setValue(2, 2, 1.0 / tensorGmn.getValue(2, 2));
    
    Tensor tensorGimno = this.getFourthOrderGeometricMoment();
    
    for (int a = 1; a <= 2; a++) {
      for (int k = 1; k <= 2; k++) {
        double value = 0.0;
        for (int m = 1; m <= 2; m++) {
          for (int n = 1; n <= 2; n++) {
            for (int o = 1; o <= 2; o++) {
              value += Tensor.kroneckerDelta(a, m, n, o) * Tensor.kroneckerDelta(o, k) * tensorGmn.getValue(m, n);
              for (int i = 1; i <= 2; i++) {
                value -= Tensor.kroneckerDelta(a, m, n, o) * 1.0 / 3.0 * tensorGimno.getValue(i, m, n, o) * tensorGki1.getValue(k, i);
              }
            }
          }
        }
        parameterJak.setValue(a, k, value);
      }
    }
        
    return parameterJak;
  }
  
  @Override // Jak is a diagonal "arrangement" for a square microcontinuum, hence:
  public Tensor getInverseGeometricParameterJ() {
    Tensor parameterJak = this.getGeometricParameterJ();
 
    Tensor parameterJak1 = new Tensor(2, 2);
    parameterJak1.setValue(1, 1, 1.0 / parameterJak.getValue(1, 1));
    parameterJak1.setValue(2, 2, 1.0 / parameterJak.getValue(2, 2));
    
    return parameterJak1;
  }
  
  @Override
  public Tensor getGeometricParameterK() {
    Tensor parameterKpk = new Tensor(2, 2);
    
    Tensor parameterJap1 = this.getInverseGeometricParameterJ();
    
    Tensor tensorGmn = this.getSecondOrderGeometricMoment();
    
    for (int p = 1; p <= 2; p++) {
      for (int k = 1; k <= 2; k++) {
        double value = 0.0;
        for (int a = 1; a <= 2; a++) {
          for (int m = 1; m <= 2; m++) {
            for (int n = 1; n <= 2; n++) {
              value += parameterJap1.getValue(a, p) * Tensor.kroneckerDelta(a, k, m, n) * tensorGmn.getValue(m, n);
            }
          }
        } 
        parameterKpk.setValue(p, k, Tensor.kroneckerDelta(p, k) - value);
      }
    }
    
    return parameterKpk;
  }
  
  @Override // Note that: Gin = G * Tensor.kroneckerDelta(i, n), i.e, a spherical tensor for square microcontinuum, so: Gin * Gkm^-1 = Tensor.kroneckerDelta(i, n) * Tensor.kroneckerDelta(k, m)
  public Tensor getGeometricParamenterH() {
    Tensor parameterHmkin = new Tensor(4, 2);
    
    int dimension = 2;
    
    for (int m = 1; m <= 2; m++) {
      for (int k = 1; k <= 2; k++) {
        for (int i = 1; i <= 2; i++) {
          for (int n = 1; n <= 2; n++) {
            double value = 1.0 / 2.0 * Tensor.kroneckerDelta(m, i) * Tensor.kroneckerDelta(k, n) - 1.0 / (2.0 * (2.0 + dimension)) * Tensor.kroneckerDelta(m, k) * Tensor.kroneckerDelta(i, n);
            parameterHmkin.setValue(m, k, i, n, value);
          }
        }
      }
    }
    
    return parameterHmkin;
  }
  
  @Override
  public Tensor getInverseGeometricParamenterH() {
    Tensor parameterHmkin = this.getGeometricParamenterH();
    
    IMatrix auxiliar = new IMatrix(4, 4);
    int row = 0;
    int column = 0;
    for (int m = 1; m <= 2; m++) {
      for (int k = 1; k <= 2; k++) {
        
        // Set row
        if (m == 1 && k == 1) {
          
          row = 0;
          
        } else if (m == 1 && k == 2) {
          
          row = 1;
          
        } else if (m == 2 && k == 1) {
          
          row = 2;
          
        } else if (m == 2 && k == 2) {
          
          row = 3;
          
        }        
        
        for (int i = 1; i <= 2; i++) {
          for (int n = 1; n <= 2; n++) {
                     
            // Set column
            if (i == 1 && n == 1) {
              
              column = 0;
              
            } else if (i == 1 && n == 2) {
              
              column = 1;
              
            } else if (i == 2 && n == 1) {
              
              column = 2;
              
            } else if (i == 2 && n == 2) {
              
              column = 3;
              
            }
            
            auxiliar.setElement(row, column, parameterHmkin.getValue(m, k, i, n));
            
          }
        }
      }
    }
    
    auxiliar = auxiliar.pseudoInverse();
    
    Tensor parameterHopmk1 = new Tensor(4, 2);
    
    int o = 0;
    int p = 0;
    int m = 0;
    int k = 0; 
    for (int i = 0; i < 4; i++) {
      for (int j = 0; j < 4; j++) {
        
        if (i == 0) {
          o = 1;
          p = 1;
        } else if (i == 1) {
          o = 1;
          p = 2;
        } else if (i == 2) {
          o = 2;
          p = 1;
        } else if (i == 3) {
          o = 2;
          p = 2;
        }
        
        if (j == 0) {
          m = 1;
          k = 1;
        } else if (j == 1) {
          m = 1;
          k = 2;
        } else if (j == 2) {
          m = 2;
          k = 1;
        } else if (j == 3) {
          m = 2;
          k = 2;
        }
        
        parameterHopmk1.setValue(o, p, m, k, auxiliar.getElement(i, j));
        
      }
    }
    
    return parameterHopmk1;
  }
  
}
