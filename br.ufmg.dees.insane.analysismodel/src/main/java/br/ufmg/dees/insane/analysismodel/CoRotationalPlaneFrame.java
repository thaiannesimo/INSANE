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

package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import java.util.ArrayList;

/**
 * This class specifies GeometricallyNonLinearAnalysisModel to a 2D, Co-Rotational framework.
 * 
 * @author Joao Felipe Melo and Roque Pitangueira
 * @since May 2017
 */
public class CoRotationalPlaneFrame extends GeometricallyNonLinearAnalysisModel {

  private static final long serialVersionUID = 1L;
  
  /**
   * Constructs a new PlaneFrame.
   */
  public CoRotationalPlaneFrame() {
  }
  
  @Override
  public String getLabel() {
    return "CoRotationalPlaneFrame";
  }
  
  @Override
  protected int getNdf() {
    // TODO Auto-generated method stub
    return 3;
  }

  @Override
  public int getDominion() {
    // TODO Auto-generated method stub
    return 2;
  }
  
  @Override
  public int getNumberOfInternalVariables() {
    return 2;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 2;
  }
  
  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dlabels = {"GeneralizedStress_Nx", "GeneralizedStress_Mz"};
    return dlabels;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    String[] dlabels = {"GeneralizedStrain_ea", "GeneralizedStrain_kappaz"};
    return dlabels;
  }
  
  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("Rz");
    return spv;
  }

  @Override
  public ArrayList<StringPointValues> getDOFLabels(int n) {
    ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
    StringPointValues spv = this.getDOFLabels();
    for (int i = 0; i < n; i++) {
      al.add(i, spv);
    }
    return al;
  }

  @Override
  public int getNumberOfDOF(int n) {
    return 3 * n;
  }

  @Override
  public int getDOFindex(String s, int ndof) {
    if (s.trim().equals("Dx")) {
      return 0;
    } else if (s.trim().equals("Dy")) {
      return 1;
    } else if (s.trim().equals("Rz")) {
      return 2;
    } else {
      return -1;
    }
  }

  @Override
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") 
        || s.trim().equals("Dy")
        || s.trim().equals("Rz")) {
      b = true;
    }
    return b;
  }
  
  @Override
  public IMatrix nodalRotationMatrix(double angle1, double angle2) {
    IMatrix mat = new IMatrix(6, 6);
    mat.setIdentity();
    double ia = angle1 * Math.PI / 180;
    double fa = angle2 * Math.PI / 180;
    mat.setElement(0, 0, Math.cos(ia));
    mat.setElement(0, 1, Math.sin(ia));
    mat.setElement(1, 0, -Math.sin(ia));
    mat.setElement(1, 1, Math.cos(ia));
    mat.setElement(3, 3, Math.cos(fa));
    mat.setElement(3, 4, Math.sin(fa));
    mat.setElement(4, 3, -Math.sin(fa));
    mat.setElement(4, 4, Math.cos(fa));
    return (mat);
  }
  
  /**
   * 
   * @param cn nodal coordinates
   * @return lox
   */
  public double getL0X(IMatrix cn) {
    double lox = (cn.getElement(1, 0) - cn.getElement(0, 0));
    return lox;
  }
  
  /**
   * 
   * @param cn nodal coordinates
   * @return loy
   */
  public double getL0Y(IMatrix cn) {
    double loy = (cn.getElement(1, 1) - cn.getElement(0, 1));
    return loy;
  }
  
  /**
   * 
   * @param cn nodal coordinates
   * @return lo
   */
  public double getL0(IMatrix cn) {
    double lox = this.getL0X(cn);
    double loy = this.getL0Y(cn);
    double l = Math.pow((lox * lox) + (loy * loy), 0.5);
    return l;
  }
  
  /**
   * 
   * @param u displacements
   * @param cn nodal coordinates
   * @return l
   */
  public double getL(IMatrix u, IMatrix cn) {
    double auxL1 = Math.pow(this.getL0X(cn) + u.getElement(1, 0) - u.getElement(0, 0), 2);
    double auxL2 = Math.pow(this.getL0Y(cn) + u.getElement(1, 1) - u.getElement(0, 1), 2);
    double l = Math.pow(auxL1 + auxL2, 0.5);
    return l;
  }
  
  /**
   * 
   * @param u displacements
   * @param cn nodal coordinates
   * @return the axial deformation taken from the corotated configuration
   */
  public double getCoRotatedAxialDeformation(IMatrix u, IMatrix cn) {
    return this.getL(u, cn) - this.getL0(cn);
  }
    
  @Override
  public IMatrix getTransformationMatrix(double angle) {

    double s = Math.sin(angle);
    double c = Math.cos(angle);
  
    IMatrix t = new IMatrix(6, 6);
  
    t.setElement(0, 0,  c);
    t.setElement(0, 1,  s);
    t.setElement(1, 0, -s);
    t.setElement(1, 1,  c);
  
    t.setElement(2, 2, 1.0);
  
    t.setElement(3, 3,  c);
    t.setElement(3, 4,  s);
    t.setElement(4, 3, -s);
    t.setElement(4, 4,  c);
  
    t.setElement(5, 5, 1.0);
  
    return t;
  }
  
  @Override
  public IMatrix getCoRotationalTransformationMatrix(IMatrix u, IMatrix cn, double alfa) {

    double s = Math.sin(alfa);
    double c = Math.cos(alfa);
    
    double l = this.getL(u, cn);
  
    IMatrix t = new IMatrix(3, 6);
  
    t.setElement(0, 0, -c);
    t.setElement(0, 1, -s);
    t.setElement(0, 3,  c);
    t.setElement(0, 4,  s);
    
    t.setElement(1, 0, -s / l);
    t.setElement(1, 1,  c / l);
    t.setElement(1, 2,    1);
    t.setElement(1, 3,  s / l);
    t.setElement(1, 4, -c / l);
    
    t.setElement(2, 0, -s / l);
    t.setElement(2, 1,  c / l);
    t.setElement(2, 3,  s / l);
    t.setElement(2, 4, -c / l);
    t.setElement(2, 5,    1);
  
    return t;
  }
  
/**
 * 
 * @param alfa
 * @return
 */
  public IMatrix getR(double alfa) {

    double s = Math.sin(alfa);
    double c = Math.cos(alfa);
  
    IMatrix r = new IMatrix(6, 1);
  
    r.setElement(0, 0, -c);
    r.setElement(1, 0, -s);
    r.setElement(3, 0,  c);
    r.setElement(4, 0,  s);
  
    return r;
  }
  
/**
 * 
 * @param alfa
 * @return
 */
  public IMatrix getZ(double alfa) {

    double s = Math.sin(alfa);
    double c = Math.cos(alfa);
  
    IMatrix z = new IMatrix(6, 1);
  
    z.setElement(0, 0,  s);
    z.setElement(1, 0, -c);
    z.setElement(3, 0, -s);
    z.setElement(4, 0,  c);
  
    return z;
  }
  
  /**
   * 
   * @param cn nodal coordinates
   * @return jacobian
   */
  public double getJacobianTransformation(IMatrix cn) {
    return this.getL0(cn) / 2;
  }
  
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix u, IMatrix cn, double nc, IVector quadrants) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getInternalVariablesVector(IMatrix u, IMatrix cn, double nc, IVector quadrants) {
    // TODO Auto-generated method stub
    return null;
  }
  
  @Override
  public double getIntegrationFactor() {
    // TODO Auto-generated method stub
    return 1;
  } 
  
//  @Override
//  publicetInternalVariablesOperator(IMatrix u, IMatrix cn, double nc, IVector quadrants){
//    // TODO Auto-generated method stub
//    return null;
//  }
//
//  @Override
//  public IVector getInternalVariablesVector(IMatrix u, IMatrix cn, double nc, IVector quadrants) {
//    // TODO Auto-generated method stub
//    return null;
//  }
//  
//  @Override
//  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
//    // TODO Auto-generated method stub
//    return null;
//  }
//  
//  @Override
//  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
//    // TODO Auto-generated method stub
//    return null;
//  }

//  @Override
//  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
//    // TODO Auto-generated method stub
//    return null;
//  }
//  @Override
//  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
//    // TODO Auto-generated method stub
//    return null;
//  }

//  @Override
//  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
//    // TODO Auto-generated method stub
//    return null;
//  }

}