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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.MicromorphicMedia;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MaterialKeys;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.ListIterator;

/**
 * A class representing a cubic microcontinuum (RVE) assigned to the material particle.
 * @author Leandro Lopes
 * @since 13/04/2019, last modified April 2019
 */
public class CubicMicrocontinuum extends Microcontinuum {

  private static final long serialVersionUID = 1L;
  
  /** The external description of this microcontinuum. */
  public static final String DESCRIPTION = "Cubic";
  
  /** The characteristic length of this microcontinuum (material particle). */
  private final double lch;
  
  /** The vertices coordinates of this "cubic" microcontinuum. */
  private final IMatrix cVertices = new IMatrix(8, 3);
  
  /**
   * Build a cubic microcontinuum (RVE) and its (micro)degenerations.
   * 
   * @param dgnMacro The (macro)degeneration that contains this microcontinuum.
   * @param nSubInternalIPs The number of internal (micro)degenations (integration points) in each direction.
   * @param nSubcontourIPs The number of contour (micro)degenations (integration points) in each direction of each subcontour.
   */  
  public CubicMicrocontinuum(Degeneration dgnMacro, int nSubInternalIPs, int nSubcontourIPs) {
    // Build microcontinuum (macro)degeneration
    this.setHeight(0.0);
    this.setThickness(0.0);
    this.getDegenerationValues().clear();
       
    this.setLabel(dgnMacro.getLabel());
    this.setOriginalLabel(dgnMacro.getOriginalLabel());
    this.setRepresentation(dgnMacro.getRepresentation());
    
    // Get (micro)degenerations parameters
    Material material = ((PrescribedDegeneration) dgnMacro).getMaterial();
  
    String analysisModelLabel = dgnMacro.getRepresentation().getAnalysisModel().getLabel();
    int beginIndex = MicromorphicMedia.class.getSimpleName().length();
    int endIndex = analysisModelLabel.length();
    AnalysisModel analysisModel = AnalysisModel.createInstance(analysisModelLabel.substring(beginIndex, endIndex));
    
    ConstitutiveModel constModel = dgnMacro.getRepresentation().getCm();
    
    // Delete (macro)degeneration constitutive model
    this.getRepresentation().setCm(null);
    
    // Geometric informations
    lch = material.getMaterialValues(MaterialKeys.L_CH);
    
    cVertices.setElement(0, 0, -0.5 * lch);
    cVertices.setElement(0, 1, -0.5 * lch);
    cVertices.setElement(0, 2, -0.5 * lch);
    cVertices.setElement(1, 0,  0.5 * lch);
    cVertices.setElement(1, 1, -0.5 * lch);
    cVertices.setElement(1, 2, -0.5 * lch);
    cVertices.setElement(2, 0,  0.5 * lch);
    cVertices.setElement(2, 1,  0.5 * lch);
    cVertices.setElement(2, 2, -0.5 * lch);
    cVertices.setElement(3, 0, -0.5 * lch);
    cVertices.setElement(3, 1,  0.5 * lch);
    cVertices.setElement(3, 2, -0.5 * lch);
    cVertices.setElement(4, 0, -0.5 * lch);
    cVertices.setElement(4, 1, -0.5 * lch);
    cVertices.setElement(4, 2,  0.5 * lch);
    cVertices.setElement(5, 0,  0.5 * lch);
    cVertices.setElement(5, 1, -0.5 * lch);
    cVertices.setElement(5, 2,  0.5 * lch);
    cVertices.setElement(6, 0,  0.5 * lch);
    cVertices.setElement(6, 1,  0.5 * lch);
    cVertices.setElement(6, 2,  0.5 * lch);
    cVertices.setElement(7, 0, -0.5 * lch);
    cVertices.setElement(7, 1,  0.5 * lch);
    cVertices.setElement(7, 2,  0.5 * lch);
    
    IntegrationPoint ip = new GaussPoint();
    
    // Build internal (micro)degenerations
    int dgNumber = nSubInternalIPs * nSubInternalIPs * nSubInternalIPs;
    for (int i = 0; i < dgNumber; i++) {
      PrescribedDegeneration dgn = new PrescribedDegeneration();
      dgn.setHeight(0.0);
      dgn.setThickness(0.0);
      dgn.getDegenerationValues().clear();
      dgn.setMaterial(material);
      this.getInternalDegenerations().add(dgn);
    }
    
    int k = 1;
    for (int i = 0; i < nSubInternalIPs; i++) {
      for (int j = 0; j < nSubInternalIPs; j++) {
        for (int m = 0; m < nSubInternalIPs; m++) {
          INaturalCoords nc = new INaturalCoords();
          nc.setCsi1(ip.getCoord(nSubInternalIPs - 1, i));
          nc.setCsi2(ip.getCoord(nSubInternalIPs - 1, j));
          nc.setCsi3(ip.getCoord(nSubInternalIPs - 1, m));
          Representation representation = new Representation();
          representation.setNaturalcoords(nc);
          representation.setCartesianCoords(new IPoint3d(this.getCartesianPointCoords(nc.toDouble())));
          representation.setWeight(ip.getWeight(nSubInternalIPs - 1, i) * ip.getWeight(nSubInternalIPs - 1, j) * ip.getWeight(nSubInternalIPs - 1, m));
          representation.setAnalysisModel(analysisModel);
          representation.setCm(constModel);
          (this.getInternalDegenerations().get(k - 1)).setRepresentation(representation);
          (this.getInternalDegenerations().get(k - 1)).setLabel("iIP-" + k);
          k++;
        }
      }
    }
    
    ListIterator<Degeneration> dgs = this.getInternalDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    
    // Build contour (micro)degenerations
    dgNumber = this.getNumberOfSubcontours() * nSubcontourIPs * nSubcontourIPs;
    for (int i = 0; i < dgNumber; i++) {
      PrescribedDegeneration dgn = new PrescribedDegeneration();
      dgn.setHeight(0.0);
      dgn.setThickness(0.0);
      dgn.getDegenerationValues().clear();
      dgn.setMaterial(material);
      this.getContourDegenerations().add(dgn);
    }
    
    k = 1;
    for (int i = 0; i < this.getNumberOfSubcontours(); i++) {
      for (int j = 0; j < nSubcontourIPs; j++) {
        for (int m = 0; m < nSubcontourIPs; m++) {
          Representation representation = new Representation();
          INaturalCoords nc = new INaturalCoords();
          nc.setCsi1(ip.getCoord(nSubcontourIPs - 1, j));
          nc.setCsi2(ip.getCoord(nSubcontourIPs - 1, m));
          representation.setNaturalcoords(nc);
          representation.setCartesianCoords(new IPoint3d(this.getCartesianPointCoords(nc.toDouble(), i)));
          representation.setWeight(ip.getWeight(nSubcontourIPs - 1, j) * ip.getWeight(nSubcontourIPs - 1, m));
          representation.setAnalysisModel(analysisModel);
          representation.setCm(constModel);
          (this.getContourDegenerations().get(k - 1)).setRepresentation(representation);
          (this.getContourDegenerations().get(k - 1)).setLabel("cIP-" + k);
          k++;
        }
      }
    }
    
    dgs = this.getContourDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    
  }
  
  @Override
  public double[] getCartesianPointCoords(double[] point) {
    double a = point[0];
    double b = point[1];
    double c = point[2];

    IVector n = new IVector(8);

    double n0 = ((0.125) * (1 - a) * (1 - b) * (1 - c));
    double n1 = ((0.125) * (1 + a) * (1 - b) * (1 - c));
    double n2 = ((0.125) * (1 + a) * (1 + b) * (1 - c));
    double n3 = ((0.125) * (1 - a) * (1 + b) * (1 - c));
    double n4 = ((0.125) * (1 - a) * (1 - b) * (1 + c));
    double n5 = ((0.125) * (1 + a) * (1 - b) * (1 + c));
    double n6 = ((0.125) * (1 + a) * (1 + b) * (1 + c));
    double n7 = ((0.125) * (1 - a) * (1 + b) * (1 + c));

    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);
    n.setElement(4, n4);
    n.setElement(5, n5);
    n.setElement(6, n6);
    n.setElement(7, n7);
    
    double[] pointCoords = new double[3];
    
    for (int i = 0; i < 3; i++) {      
      pointCoords[i] = n.dot(cVertices.getColumn(i));     
    }
    
    return pointCoords;
  }
  
  @Override
  public double[] getCartesianPointCoords(double[] point, int subcontour) {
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
    
    IMatrix subcontourVertices = new IMatrix(4, 3);
    if (subcontour == 0) {
      cVertices.copySubMatrix(5, 0, 1, 3, 0, 0, subcontourVertices);
      cVertices.copySubMatrix(1, 0, 1, 3, 1, 0, subcontourVertices);
      cVertices.copySubMatrix(2, 0, 1, 3, 2, 0, subcontourVertices);
      cVertices.copySubMatrix(6, 0, 1, 3, 3, 0, subcontourVertices);
    } else if (subcontour == 1) {
      cVertices.copySubMatrix(7, 0, 1, 3, 0, 0, subcontourVertices);
      cVertices.copySubMatrix(6, 0, 1, 3, 1, 0, subcontourVertices);
      cVertices.copySubMatrix(2, 0, 1, 3, 2, 0, subcontourVertices);
      cVertices.copySubMatrix(3, 0, 1, 3, 3, 0, subcontourVertices);
    } else if (subcontour == 2) {
      cVertices.copySubMatrix(4, 0, 1, 3, 0, 0, subcontourVertices);
      cVertices.copySubMatrix(5, 0, 1, 3, 1, 0, subcontourVertices);
      cVertices.copySubMatrix(6, 0, 1, 3, 2, 0, subcontourVertices);
      cVertices.copySubMatrix(7, 0, 1, 3, 3, 0, subcontourVertices);
    } else if (subcontour == 3) {
      cVertices.copySubMatrix(0, 0, 1, 3, 0, 0, subcontourVertices);
      cVertices.copySubMatrix(4, 0, 1, 3, 1, 0, subcontourVertices);
      cVertices.copySubMatrix(7, 0, 1, 3, 2, 0, subcontourVertices);
      cVertices.copySubMatrix(3, 0, 1, 3, 3, 0, subcontourVertices);
    } else if (subcontour == 4) {
      cVertices.copySubMatrix(0, 0, 1, 3, 0, 0, subcontourVertices);
      cVertices.copySubMatrix(1, 0, 1, 3, 1, 0, subcontourVertices);
      cVertices.copySubMatrix(5, 0, 1, 3, 2, 0, subcontourVertices);
      cVertices.copySubMatrix(4, 0, 1, 3, 3, 0, subcontourVertices);
    } else if (subcontour == 5) {
      cVertices.copySubMatrix(1, 0, 1, 3, 0, 0, subcontourVertices);
      cVertices.copySubMatrix(0, 0, 1, 3, 1, 0, subcontourVertices);
      cVertices.copySubMatrix(3, 0, 1, 3, 2, 0, subcontourVertices);
      cVertices.copySubMatrix(2, 0, 1, 3, 3, 0, subcontourVertices);
    }
    
    double[] pointCoords = new double[3];
    
    for (int i = 0; i < 3; i++) {
      pointCoords[i] = n.dot(subcontourVertices.getColumn(i));
    }
    
    return pointCoords;
  }
  
  @Override
  public double getDomainJacobianTransformation(double[] point) {
    return (0.5 * lch) * (0.5 * lch) * (0.5 * lch);
  }
  
  @Override
  public double getContourJacobianTransformation(double[] point, int subcontour) {
    return (0.5 * lch) * (0.5 * lch);
  }
  
  @Override
  public double getMicrocontinuumCoefficient() {
    return 1.0;
  }
  
  @Override
  public IVector getNormalVector(double[] point, int subcontour) {
    IVector normal = new IVector(3);
    if (subcontour == 0) {
      normal.setElement(0, 1.0);
    } else if (subcontour == 1) {
      normal.setElement(1, 1.0);
    } else if (subcontour == 2) {
      normal.setElement(2, 1.0);
    } else if (subcontour == 3) {
      normal.setElement(0, -1.0);
    } else if (subcontour == 4) {
      normal.setElement(1, -1.0);
    } else if (subcontour == 5) {
      normal.setElement(2, -1.0);
    }   
    return normal;
  }
  
  @Override
  public double getGeometricDomain() {
    return lch * lch * lch;
  }
  
  @Override
  public int getNumberOfSubcontours() {
    return 6;
  }
  
  @Override // (2 x 2 x 2) integration points.
  public Tensor getSecondOrderGeometricMoment() {
    Tensor tensorGij = new Tensor(2, 3);
    
    int[] integrationOrder = {2, 2, 2};
    IntegrationPoint ip = new GaussPoint();
    
    double volume = this.getGeometricDomain();
    double jac = this.getDomainJacobianTransformation(null);
    
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        
        double value = 0.0;
        for (int m = 0; m < integrationOrder[0]; m++) {
          for (int n = 0; n < integrationOrder[1]; n++) {
            for (int o = 0; o < integrationOrder[2]; o++) {
              
              double[] naturalCoords = new double[3];
              naturalCoords[0] = ip.getCoord(integrationOrder[0] - 1, m);
              naturalCoords[1] = ip.getCoord(integrationOrder[1] - 1, n);
              naturalCoords[2] = ip.getCoord(integrationOrder[2] - 1, o);
              
              double[] pointCoords = this.getCartesianPointCoords(naturalCoords);
              
              double weight = ip.getWeight(integrationOrder[0] - 1, m) * ip.getWeight(integrationOrder[1] - 1, n) * ip.getWeight(integrationOrder[2] - 1, o);
              
              value += 1.0 / volume * pointCoords[i - 1] * pointCoords[j - 1] * weight * jac;              
              
            }    
          }
        }
        
        tensorGij.setValue(i, j, value);
                  
      }
    }
    
    return tensorGij;
  }
  
  @Override // (3 x 3 x 3) integration points.
  public Tensor getFourthOrderGeometricMoment() {
    Tensor tensorGijkl = new Tensor(4, 3);
    
    int[] integrationOrder = {3, 3, 3};
    IntegrationPoint ip = new GaussPoint();
    
    double volume = this.getGeometricDomain();
    double jac = this.getDomainJacobianTransformation(null);
    
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            
            
            double value = 0.0;
            for (int m = 0; m < integrationOrder[0]; m++) {
              for (int n = 0; n < integrationOrder[1]; n++) {
                for (int o = 0; o < integrationOrder[2]; o++) {
                  
                  double[] naturalCoords = new double[3];
                  naturalCoords[0] = ip.getCoord(integrationOrder[0] - 1, m);
                  naturalCoords[1] = ip.getCoord(integrationOrder[1] - 1, n);
                  naturalCoords[2] = ip.getCoord(integrationOrder[2] - 1, o);
                  
                  double[] pointCoords = this.getCartesianPointCoords(naturalCoords);
                  
                  double weight = ip.getWeight(integrationOrder[0] - 1, m) * ip.getWeight(integrationOrder[1] - 1, n) * ip.getWeight(integrationOrder[2] - 1, o);
                  
                  value += 1.0 / volume * pointCoords[i - 1] * pointCoords[j - 1] * pointCoords[k - 1] * pointCoords[l - 1] * weight * jac;                  
                  
                }              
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
    Tensor parameterJak = new Tensor(2, 3);
    
    Tensor tensorGmn = this.getSecondOrderGeometricMoment(); // Gmn is a diagonal tensor for a cubic microcontinuum, hence:
    
    Tensor tensorGki1 = new Tensor(2, 3);
    tensorGki1.setValue(1, 1, 1.0 / tensorGmn.getValue(1, 1));
    tensorGki1.setValue(2, 2, 1.0 / tensorGmn.getValue(2, 2));
    tensorGki1.setValue(3, 3, 1.0 / tensorGmn.getValue(3, 3));
    
    Tensor tensorGimno = this.getFourthOrderGeometricMoment();
    
    for (int a = 1; a <= 3; a++) {
      for (int k = 1; k <= 3; k++) {
        double value = 0.0;
        for (int m = 1; m <= 3; m++) {
          for (int n = 1; n <= 3; n++) {
            for (int o = 1; o <= 3; o++) {
              value += Tensor.kroneckerDelta(a, m, n, o) * Tensor.kroneckerDelta(o, k) * tensorGmn.getValue(m, n);
              for (int i = 1; i <= 3; i++) {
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
  
  @Override // Jak is a diagonal "arrangement" for a cubic microcontinuum, hence:
  public Tensor getInverseGeometricParameterJ() {
    Tensor parameterJak = this.getGeometricParameterJ();
 
    Tensor parameterJak1 = new Tensor(2, 3);
    parameterJak1.setValue(1, 1, 1.0 / parameterJak.getValue(1, 1));
    parameterJak1.setValue(2, 2, 1.0 / parameterJak.getValue(2, 2));
    parameterJak1.setValue(3, 3, 1.0 / parameterJak.getValue(3, 3));
    
    return parameterJak1;
  }
  
  @Override
  public Tensor getGeometricParameterK() {
    Tensor parameterKpk = new Tensor(2, 3);
    
    Tensor parameterJap1 = this.getInverseGeometricParameterJ();
    
    Tensor tensorGmn = this.getSecondOrderGeometricMoment();
    
    for (int p = 1; p <= 3; p++) {
      for (int k = 1; k <= 3; k++) {
        double value = 0.0;
        for (int a = 1; a <= 3; a++) {
          for (int m = 1; m <= 3; m++) {
            for (int n = 1; n <= 3; n++) {
              value += parameterJap1.getValue(a, p) * Tensor.kroneckerDelta(a, k, m, n) * tensorGmn.getValue(m, n);
            }
          }
        } 
        parameterKpk.setValue(p, k, Tensor.kroneckerDelta(p, k) - value);
      }
    }
    
    return parameterKpk;
  }
  
  @Override // Note that: Gin = G * Tensor.kroneckerDelta(i, n), i.e, a spherical tensor for cubic microcontinuum, so: Gin * Gkm^-1 = Tensor.kroneckerDelta(i, n) * Tensor.kroneckerDelta(k, m)
  public Tensor getGeometricParamenterH() {
    Tensor parameterHmkin = new Tensor(4, 3);
    
    int dimension = 3;
    
    for (int m = 1; m <= 3; m++) {
      for (int k = 1; k <= 3; k++) {
        for (int i = 1; i <= 3; i++) {
          for (int n = 1; n <= 3; n++) {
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
    
    IMatrix auxiliar = new IMatrix(9, 9);
    int row = 0;
    int column = 0;
    for (int m = 1; m <= 3; m++) {
      for (int k = 1; k <= 3; k++) {
        
        // Set row
        if (m == 1 && k == 1) {
          
          row = 0;
          
        } else if (m == 1 && k == 2) {
          
          row = 1;
          
        } else if (m == 1 && k == 3) {
          
          row = 2;
          
        } else if (m == 2 && k == 1) {
          
          row = 3;
          
        } else if (m == 2 && k == 2) {
          
          row = 4;
          
        } else if (m == 2 && k == 3) {
          
          row = 5;
          
        } else if (m == 3 && k == 1) {
          
          row = 6;
          
        } else if (m == 3 && k == 2) {
          
          row = 7;
          
        } else if (m == 3 && k == 3) {
          
          row = 8;
          
        }       
        
        for (int i = 1; i <= 3; i++) {
          for (int n = 1; n <= 3; n++) {
                     
            // Set column
            if (i == 1 && n == 1) {
              
              column = 0;
              
            } else if (i == 1 && n == 2) {
              
              column = 1;
              
            } else if (i == 1 && n == 3) {
              
              column = 2;
              
            } else if (i == 2 && n == 1) {
              
              column = 3;
              
            } else if (i == 2 && n == 2) {
              
              column = 4;
              
            } else if (i == 2 && n == 3) {
              
              column = 5;
              
            } else if (i == 3 && n == 1) {
              
              column = 6;
              
            } else if (i == 3 && n == 2) {
              
              column = 7;
              
            } else if (i == 3 && n == 3) {
              
              column = 8;
              
            }
            
            auxiliar.setElement(row, column, parameterHmkin.getValue(m, k, i, n));
            
          }
        }
      }
    }
    
    auxiliar = auxiliar.pseudoInverse();
    
    Tensor parameterHopmk1 = new Tensor(4, 3);
    
    int o = 0;
    int p = 0;
    int m = 0;
    int k = 0; 
    for (int i = 0; i < 9; i++) {
      for (int j = 0; j < 9; j++) {
        
        if (i == 0) {
          o = 1;
          p = 1;
        } else if (i == 1) {
          o = 1;
          p = 2;
        } else if (i == 2) {
          o = 1;
          p = 3;
        } else if (i == 3) {
          o = 2;
          p = 1;
        } else if (i == 4) {
          o = 2;
          p = 2;
        } else if (i == 5) {
          o = 2;
          p = 3;
        } else if (i == 6) {
          o = 3;
          p = 1;
        } else if (i == 7) {
          o = 3;
          p = 2;
        } else if (i == 8) {
          o = 3;
          p = 3;
        }
        
        if (j == 0) {
          m = 1;
          k = 1;
        } else if (j == 1) {
          m = 1;
          k = 2;
        } else if (j == 2) {
          m = 1;
          k = 3;
        } else if (j == 3) {
          m = 2;
          k = 1;
        } else if (j == 4) {
          m = 2;
          k = 2;
        } else if (j == 5) {
          m = 2;
          k = 3;
        } else if (j == 6) {
          m = 3;
          k = 1;
        } else if (j == 7) {
          m = 3;
          k = 2;
        } else if (j == 8) {
          m = 3;
          k = 3;
        }
        
        parameterHopmk1.setValue(o, p, m, k, auxiliar.getElement(i, j));
        
      }
    }
    
    return parameterHopmk1;
  }
  
}
