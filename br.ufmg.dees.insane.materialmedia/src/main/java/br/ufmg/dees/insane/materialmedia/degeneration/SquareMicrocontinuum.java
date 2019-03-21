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
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a square microcontinuum (RVE) assigned to the material particle.
 * @author Leandro Lopes
 * @since 16/03/2019, last modified March 2019
 */
public class SquareMicrocontinuum extends Microcontinuum {

  private static final long serialVersionUID = 1L;
  
  /** The external description of this microcontinuum. */
  public static final String DESCRIPTION = "Square";
  
  /** The characteristic length of this microcontinuum (material particle). */
  private final double lch;
  
  /** The vertices coordinates of this "square" microcontinuum. */
  private final IMatrix cVertices = new IMatrix(4, 2);
  
  /** The (micro)degeneration list of this microcontinuum. */
  private final ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
  
  /**
   * Constructs a square microcontinuum (RVE) and its (micro)degenerations.
   * 
   * @param dgnMacro The (macro)degeneration that contains this microcontinuum.
   * @param integrationOrder The number of (micro)degenations (integration points) in each direction.
   */  
  public SquareMicrocontinuum(Degeneration dgnMacro, int integrationOrder) {
    this.setHeight(0.0);
    this.getDegenerationValues().clear();
       
    this.setLabel(dgnMacro.getLabel());
    this.setOriginalLabel(dgnMacro.getOriginalLabel());
    this.setRepresentation(dgnMacro.getRepresentation());
    this.setThickness(((PrescribedDegeneration) dgnMacro).getThickness());
    
    Material material = ((PrescribedDegeneration) dgnMacro).getMaterial();
  
    String analysisModelLabel = dgnMacro.getRepresentation().getAnalysisModel().getLabel();
    int beginIndex = MicromorphicMedia.class.getSimpleName().length();
    int endIndex = analysisModelLabel.length();
    AnalysisModel analysisModel = AnalysisModel.createInstance(analysisModelLabel.substring(beginIndex, endIndex));
    
    ConstitutiveModel constModel = dgnMacro.getRepresentation().getCm();
    
    this.getRepresentation().setCm(null);
    
    int dgNumber = integrationOrder * integrationOrder;
    for (int i = 0; i < dgNumber; i++) {
      PrescribedDegeneration dgn = new PrescribedDegeneration();
      dgn.setHeight(0.0);
      dgn.setThickness(0.0);
      dgn.getDegenerationValues().clear();
      dgn.setMaterial(material);
      this.getDegenerations().add(dgn);
    }   
    
    int k = 1;
    IntegrationPoint ip = new GaussPoint();
    for (int i = 0; i < integrationOrder; i++) {
      for (int j = 0; j < integrationOrder; j++) {
        Representation representation = new Representation();
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(ip.getCoord(integrationOrder - 1, i));
        nc.setCsi2(ip.getCoord(integrationOrder - 1, j));
        representation.setNaturalcoords(nc);
        representation.setWeight(ip.getWeight(integrationOrder - 1, i) * ip.getWeight(integrationOrder - 1, j));
        representation.setAnalysisModel(analysisModel);
        representation.setCm(constModel);
        (this.getDegenerations().get(k - 1)).setRepresentation(representation);
        (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
        k++;
      }
    }    
    
    ListIterator<Degeneration> dgs = this.degenerations.listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }    
    
    lch = material.getMaterialValues(MaterialKeys.L_CH);
    
    cVertices.setElement(0, 0, -0.5 * lch);
    cVertices.setElement(0, 1, -0.5 * lch);
    cVertices.setElement(1, 0,  0.5 * lch);
    cVertices.setElement(1, 1, -0.5 * lch);
    cVertices.setElement(2, 0,  0.5 * lch);
    cVertices.setElement(2, 1,  0.5 * lch);
    cVertices.setElement(3, 0, -0.5 * lch);
    cVertices.setElement(3, 1,  0.5 * lch);
  }
  
  @Override
  public IMatrix mountC() throws Exception {
    Tensor parameterK = this.getGeometricParameterK();
    
    Tensor parameterJ = this.getGeometricParameterJ(); // Jij is a diagonal "arrangement" for a square microcontinuum, hence:
    
    Tensor parametroJ1 = new Tensor(2, 2);
    parametroJ1.setValue(1, 1, 1.0 / parameterJ.getValue(1, 1));
    parametroJ1.setValue(2, 2, 1.0 / parameterJ.getValue(2, 2));
    
    
    
    return null;
  }
  
  /**
   * Return the IVector containing the (micro)cartesian coordinates of a point.
   * 
   * @param point The natural coordinates of the point.
   * @return The IVector containing the (micro)cartesian coordinates of a point.
   */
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
  
  /**
   * Returns the jacobian transformation between natural and cartesian coordinates.
   *
   * @return The jacobian transformation between natural and cartesian coordinates.
   */
  public double getJacobianTransformation() {
    return (0.5 * lch) * (0.5 * lch);
  }
  
  /**
   * Returns the area of this "square" microcontinuum.
   *
   * @return The area of this "square" microcontinuum.
   */
  public double getArea() {
    return lch * lch;
  }
  
  /**
   * Return the second-order geometric moment tensor: (2 x 2) integration points.
   * 
   * @return The second-order geometric moment tensor.
   */
  public Tensor getSecondOrderGeometricMoment() {
    Tensor tensorGij = new Tensor(2, 2);
    
    int[] integrationOrder = {2, 2};
    IntegrationPoint ip = new GaussPoint();
    
    double area = this.getArea();
    double jac = this.getJacobianTransformation();
    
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
  
  /**
   * Return the fourth-order geometric moment tensor: (3 x 3) integration points.
   * 
   * @return The fourth-order geometric moment tensor.
   */
  public Tensor getFourthOrderGeometricMoment() {
    Tensor tensorGijkl = new Tensor(4, 2);
    
    int[] integrationOrder = {3, 3};
    IntegrationPoint ip = new GaussPoint();
    
    double area = this.getArea();
    double jac = this.getJacobianTransformation();
    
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
  
  /**
   * Return the geometric parameter J.
   * 
   * @return The geometric parameter J.
   */
  public Tensor getGeometricParameterJ() {
    Tensor parametroJak = new Tensor(2, 2);
    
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
        parametroJak.setValue(a, k, value);
      }
    }
        
    return parametroJak;
  }
  
  /**
   * Return the geometric parameter K.
   * 
   * @return The geometric parameter K.
   */
  public Tensor getGeometricParameterK() {
    Tensor parametroKpk = new Tensor(2, 2);
    
    Tensor parametroJap = this.getGeometricParameterJ(); // Jap is a diagonal "arrangement" for a square microcontinuum, hence:
    
    Tensor parametroJap1 = new Tensor(2, 2);
    parametroJap1.setValue(1, 1, 1.0 / parametroJap.getValue(1, 1));
    parametroJap1.setValue(2, 2, 1.0 / parametroJap.getValue(2, 2));
    
    Tensor tensorGmn = this.getSecondOrderGeometricMoment();
    
    for (int p = 1; p <= 2; p++) {
      for (int k = 1; k <= 2; k++) {
        double value = 0.0;
        for (int a = 1; a <= 2; a++) {
          for (int m = 1; m <= 2; m++) {
            for (int n = 1; n <= 2; n++) {
              value += parametroJap1.getValue(a, p) * Tensor.kroneckerDelta(a, k, m, n) * tensorGmn.getValue(m, n);
            }
          }
        } 
        parametroKpk.setValue(p, k, Tensor.kroneckerDelta(p, k) - value);
      }
    }
    
    return parametroKpk;
  }
  
  /**
   * Return the (micro)degeneration list of this microcontinuum.
   * 
   * @return degenerations The (micro)degeneration list of this microcontinuum.
   */
  public ArrayList<Degeneration> getDegenerations() {
    return degenerations;
  }
  
}
