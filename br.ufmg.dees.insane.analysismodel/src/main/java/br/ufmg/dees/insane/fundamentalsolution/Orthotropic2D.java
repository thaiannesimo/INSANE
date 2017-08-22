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

package br.ufmg.dees.insane.fundamentalsolution;

import br.ufmg.dees.insane.util.complexvariables.IComplex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * A class containing the Orthotropic set of fundamental solutions for PlaneStress analysis.
 * @author Lucas Adolfo, Rodrigo Peixoto.
 * @since May 2011.
 */
public class Orthotropic2D extends FundamentalSolution {
  
  private IComplex[] dMu = {new IComplex(), new IComplex()};
  
  private IComplex[][] dA = {{new IComplex(), new IComplex()}, {new IComplex(), new IComplex()}};
  
  private IComplex[][] dP = {{new IComplex(), new IComplex()}, {new IComplex(), new IComplex()}};
  
  @Override
  public IMatrix getKernel(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal, HashMap<String, Double> matValues) {
   
    this.getCharateristicEquationRoots(matValues);
    this.getMatrixP(matValues);
    this.getMatrixA(matValues);
    
    IComplex[] z0 = new IComplex[2];
    IComplex[] z = new IComplex[2];
    
    for (int i = 0; i < 2; i++) {
      z0[i] = dMu[i].multByReal(nodeP.getY());
      z0[i].add2(new IComplex(nodeP.getX(), 0.0));
      z[i] = dMu[i].multByReal(nodeQ.getY());
      z[i].add2(new IComplex(nodeQ.getX(), 0.0));
    }
    
    double n1 = vNormal.getVector()[0];
    double n2 = vNormal.getVector()[1];
    

    switch (key) {

      case FundamentalSolution.U:
        
        IComplex[] a = new IComplex[2];
        
        for (int i = 0; i < 2; i++) {
          a[i] = z[i].sub(z0[i]);
          a[i].log2();
        }
        
        IComplex aux1 = new IComplex();
        aux1.setIComplex(dP[0][0].multByComplex(dA[0][0]));
        aux1.multByComplex2(a[0]);
        
        IComplex aux2 = new IComplex();
        aux2.setIComplex(dP[0][1].multByComplex(dA[0][1]));
        aux2.multByComplex2(a[1]);
        
        IComplex aux3 = new IComplex();
        aux3.setIComplex(dP[0][0].multByComplex(dA[1][0]));
        aux3.multByComplex2(a[0]);
        
        IComplex aux4 = new IComplex();
        aux4.setIComplex(dP[0][1].multByComplex(dA[1][1]));
        aux4.multByComplex2(a[1]);
        
        IComplex aux5 = new IComplex();
        aux5.setIComplex(dP[1][0].multByComplex(dA[0][0]));
        aux5.multByComplex2(a[0]);
       
        IComplex aux6 = new IComplex();
        aux6.setIComplex(dP[1][1].multByComplex(dA[0][1]));
        aux6.multByComplex2(a[1]);
        
        IComplex aux7 = new IComplex();
        aux7.setIComplex(dP[1][0].multByComplex(dA[1][0]));
        aux7.multByComplex2(a[0]);
        
        IComplex aux8 = new IComplex();
        aux8.setIComplex(dP[1][1].multByComplex(dA[1][1]));
        aux8.multByComplex2(a[1]);
        
        IComplex u00 = new IComplex();
        u00.setIComplex(aux1.add(aux2));
        
        IComplex u10 = new IComplex();
        u10.setIComplex(aux3.add(aux4));
        
        IComplex u01 = new IComplex();
        u01.setIComplex(aux5.add(aux6));
        
        IComplex u11 = new IComplex();
        u11.setIComplex(aux7.add(aux8));
        
        IMatrix statUij = new IMatrix(2, 2);
        
        statUij.getMatrix()[0][0] = 2 * u00.getRealPart();
        statUij.getMatrix()[1][0] = 2 * u10.getRealPart();
        
        statUij.getMatrix()[0][1] = 2 * u01.getRealPart();
        statUij.getMatrix()[1][1] = 2 * u11.getRealPart();
             
        return statUij;

      case FundamentalSolution.T:
        
        IComplex[] norm = new IComplex[2];
        norm[0].setRealPart(n1);
        norm[0].setImaginaryPart(0);
        
        norm[1].setRealPart(n2);
        norm[1].setImaginaryPart(0);
        
        IComplex[] b = new IComplex[2];
        
        for (int i = 0; i < 2; i++) {
          b[i] = dMu[i].multByComplex(norm[0]);
          b[i].sub2(norm[1]);
        }
        
        IComplex[] c = new IComplex[2];
        
        for (int i = 0; i < 2; i++) {
          c[i] = z[i].sub(z0[i]);
        }
        
        IComplex aux9 = new IComplex();
        aux9.setIComplex(dMu[0].multByComplex(dA[0][0]));
        aux9.divByComplex2(c[0]);
        aux9.multByComplex2(b[0]);
        
        IComplex aux10 = new IComplex();
        aux10.setIComplex(dMu[1].multByComplex(dA[0][1]));
        aux10.divByComplex2(c[1]);
        aux10.multByComplex2(b[1]);
        
        IComplex aux11 = new IComplex();
        aux11.setIComplex(dA[1][0].multByReal(-1.0));
        aux11.divByComplex2(c[0]);
        aux11.multByComplex2(b[0]);
        
        IComplex aux12 = new IComplex();
        aux12.setIComplex(dA[1][1].multByReal(-1.0));
        aux12.divByComplex2(c[1]);
        aux12.multByComplex2(b[1]);
        
        IComplex aux13 = new IComplex();
        aux13.setIComplex(dA[0][0].multByReal(-1.0));
        aux13.divByComplex2(c[0]);
        aux13.multByComplex2(b[0]);
        
        IComplex aux14 = new IComplex();
        aux14.setIComplex(dA[0][1].multByReal(-1.0));
        aux14.divByComplex2(c[1]);
        aux14.multByComplex2(b[1]);
        
        IComplex aux15 = new IComplex();
        aux15.setIComplex(dMu[0].multByComplex(dA[1][0]));
        aux15.divByComplex2(c[0]);
        aux15.multByComplex2(b[0]);
        
        IComplex aux16 = new IComplex();
        aux16.setIComplex(dMu[1].multByComplex(dA[1][1]));
        aux16.divByComplex2(c[1]);
        aux16.multByComplex2(b[1]);
        
        IComplex t00 = new IComplex();
        t00.setIComplex(aux9.add(aux10));
        
        IComplex t10 = new IComplex();
        t10.setIComplex(aux15.add(aux16));
        
        IComplex t01 = new IComplex();
        t01.setIComplex(aux13.add(aux14));
        
        IComplex t11 = new IComplex();
        t11.setIComplex(aux11.add(aux12));
        
        IMatrix statTij = new IMatrix(2, 2);
        
        statTij.getMatrix()[0][0] = 2 * t00.getRealPart();
        statTij.getMatrix()[1][0] = 2 * t10.getRealPart();
        
        statTij.getMatrix()[0][1] = 2 * t01.getRealPart();
        statTij.getMatrix()[1][1] = 2 * t11.getRealPart();

        return statTij;
        
      case FundamentalSolution.DE:
        
        IComplex[] d = new IComplex[2];
        
        for (int i = 0; i < 2; i++) {
          d[i] = z[i].sub(z0[i]);
        }
        
        IComplex aux17 = new IComplex();
        aux17.setIComplex(dP[0][0].multByComplex(dA[0][0]));
        aux17.multByReal2(1.0);
        aux17.divByComplex2(d[0]);
        
        IComplex aux18 = new IComplex();
        aux18.setIComplex(dP[0][1].multByReal(1.0));
        aux18.divByComplex2(d[1]);
        
        IComplex aux19 = new IComplex();
        aux19.setIComplex(dP[1][0].multByComplex(dA[0][0]));
        aux19.multByReal2(1.0);
        aux19.divByComplex2(d[0]);
        
        IComplex aux20 = new IComplex();
        aux20.setIComplex(dP[1][1].multByReal(1.0));
        aux20.divByComplex2(d[1]);
        
        IComplex aux21 = new IComplex();
        aux21.setIComplex(dP[1][0].multByComplex(dA[0][0]));
        aux21.multByComplex2(dMu[0]);;
        aux21.divByComplex2(d[0]);
        
        IComplex aux22 = new IComplex();
        aux22.setIComplex(dP[1][1].multByComplex(dMu[1]));
        aux22.divByComplex2(d[1]);
        
        IComplex aux23 = new IComplex();
        aux23.setIComplex(dP[0][0].multByComplex(dA[1][0]));
        aux23.multByComplex2(dMu[0]);;
        aux23.divByComplex2(d[0]);
        
        IComplex aux24 = new IComplex();
        aux24.setIComplex(dP[0][1].multByComplex(dMu[1]));
        aux24.divByComplex2(d[1]);
        
        IComplex aux25 = new IComplex();
        aux25.setIComplex(dP[1][0].multByComplex(dA[1][0]));
        aux25.multByComplex2(dMu[0]);
        aux25.divByComplex2(d[0]);
        
        IComplex aux26 = new IComplex();
        aux26.setIComplex(dP[1][1].multByComplex(dMu[1]));
        aux26.divByComplex2(d[1]);
        
        IComplex aux27 = new IComplex();
        aux27.setIComplex(dP[0][0].multByComplex(dA[0][0]));
        aux27.multByComplex2(dMu[0]);
        aux27.divByComplex2(d[0]);
        
        IComplex aux28 = new IComplex();
        aux28.setIComplex(dP[0][1].multByComplex(dMu[1]));
        aux28.divByComplex2(d[1]);
        
        IComplex aux29 = new IComplex();
        aux29.setIComplex(dP[0][0].multByComplex(dA[1][0]));
        aux29.multByReal2(1.0);
        aux29.divByComplex2(d[0]);
        
        IComplex aux30 = new IComplex();
        aux30.setIComplex(dP[0][1].multByReal(1.0));
        aux30.divByComplex2(d[1]);
        
        IComplex aux31 = new IComplex();
        aux31.setIComplex(dP[1][0].multByComplex(dA[1][0]));
        aux31.multByReal2(1.0);
        aux31.divByComplex2(d[0]);
        
        IComplex aux32 = new IComplex();
        aux32.setIComplex(dP[1][1].multByReal(1.0));
        aux32.divByComplex2(d[1]);
        
        IComplex u111 = new IComplex();
        u111.setIComplex(aux17.add(aux18));
        
        IComplex u121 = new IComplex();
        u121.setIComplex(aux19.add(aux20));
        
        IComplex u122 = new IComplex();
        u122.setIComplex(aux21.add(aux22));
        
        IComplex u212 = new IComplex();
        u212.setIComplex(aux23.add(aux24));
        
        IComplex u222 = new IComplex();
        u222.setIComplex(aux25.add(aux26));
        
        IComplex u112 = new IComplex();
        u112.setIComplex(aux27.add(aux28));
        
        IComplex u211 = new IComplex();
        u211.setIComplex(aux29.add(aux30));
        
        IComplex u221 = new IComplex();
        u221.setIComplex(aux31.add(aux32));
        
        IMatrix statDeijk = new IMatrix(3, 2);
        
        statDeijk.getMatrix()[0][0] = 2.0 * u111.getRealPart();
        statDeijk.getMatrix()[1][0] = 2.0 * u212.getRealPart();
        statDeijk.getMatrix()[2][0] = (2.0 * u112.getRealPart() + 2.0 * u211.getRealPart()) / 2.0;
        
        statDeijk.getMatrix()[0][1] = 2.0 * u121.getRealPart();
        statDeijk.getMatrix()[1][1] = 2.0 * u222.getRealPart();
        statDeijk.getMatrix()[2][1] = (2.0 * u122.getRealPart() + 2.0 * u221.getRealPart()) / 2.0;
        
        return statDeijk;
        
      case FundamentalSolution.SE:
        
        IComplex[] e = new IComplex[2];
        
        for (int i = 0; i < 2; i++) {
          e[i] = z[i].sub(z0[i]);
          e[i].squareComplex2();
        }
        
        IComplex[] nor = new IComplex[2];
        nor[0].setRealPart(n1);
        nor[0].setImaginaryPart(0);
        
        nor[1].setRealPart(n2);
        nor[1].setImaginaryPart(0);
        
        IComplex[] f = new IComplex[2];
        
        for (int i = 0; i < 2; i++) {
          f[i] = dMu[i].multByComplex(nor[0]);
          f[i].sub2(nor[1]);
        }
        
        IComplex aux33 = new IComplex();
        aux33.setIComplex(f[0].multByComplex(dA[0][0]));
        aux33.multByComplex2(dMu[0]);
        aux33.multByReal2(1.0);
        aux33.divByComplex2(e[0]);
        
        IComplex aux34 = new IComplex();
        aux34.setIComplex(f[1].multByComplex(dA[0][1]));
        aux34.multByComplex2(dMu[1]);
        aux34.multByReal2(1.0);
        aux34.divByComplex2(e[1]);
        
        IComplex aux35 = new IComplex();
        aux35.setIComplex(f[0].multByComplex(dA[0][0]));
        aux35.multByReal2(-1.0);
        aux35.multByReal2(1.0);
        aux35.divByComplex2(e[0]);
        
        IComplex aux36 = new IComplex();
        aux36.setIComplex(f[1].multByComplex(dA[0][1]));
        aux36.multByReal2(-1.0);
        aux36.multByReal2(1.0);
        aux36.divByComplex2(e[1]);
        
        IComplex aux37 = new IComplex();
        aux37.setIComplex(f[0].multByComplex(dA[1][0]));
        aux37.multByComplex2(dMu[0]);
        aux37.multByComplex2(dMu[0]);
        aux37.divByComplex2(e[0]);
        
        IComplex aux38 = new IComplex();
        aux38.setIComplex(f[1].multByComplex(dA[1][1]));
        aux38.multByComplex2(dMu[1]);
        aux38.multByComplex2(dMu[1]);
        aux38.divByComplex2(e[1]);
        
        IComplex aux39 = new IComplex();
        aux39.setIComplex(f[0].multByComplex(dA[1][0]));
        aux39.multByReal2(-1.0);
        aux39.multByComplex2(dMu[0]);
        aux39.divByComplex2(e[0]);
        
        IComplex aux40 = new IComplex();
        aux40.setIComplex(f[1].multByComplex(dA[1][1]));
        aux40.multByReal2(-1.0);
        aux40.multByComplex2(dMu[1]);
        aux40.divByComplex2(e[1]);
        
        IComplex aux41 = new IComplex();
        aux41.setIComplex(f[0].multByComplex(dA[0][0]));
        aux41.multByComplex2(dMu[0]);
        aux41.multByComplex2(dMu[0]);
        aux41.divByComplex2(e[0]);
        
        IComplex aux42 = new IComplex();
        aux42.setIComplex(f[1].multByComplex(dA[0][1]));
        aux42.multByComplex2(dMu[1]);
        aux42.multByComplex2(dMu[1]);
        aux42.divByComplex2(e[1]);
        
        IComplex aux43 = new IComplex();
        aux43.setIComplex(f[0].multByComplex(dA[1][0]));
        aux43.multByComplex2(dMu[0]);
        aux43.multByReal2(1.0);
        aux43.divByComplex2(e[0]);
        
        IComplex aux44 = new IComplex();
        aux44.setIComplex(f[1].multByComplex(dA[1][1]));
        aux44.multByComplex2(dMu[1]);
        aux44.multByReal2(1.0);
        aux44.divByComplex2(e[1]);
        
        IComplex aux45 = new IComplex();
        aux45.setIComplex(f[0].multByComplex(dA[0][0]));
        aux45.multByReal2(-1.0);
        aux45.multByComplex2(dMu[0]);
        aux45.divByComplex2(e[0]);
        
        IComplex aux46 = new IComplex();
        aux46.setIComplex(f[1].multByComplex(dA[1][1]));
        aux46.multByReal2(-1.0);
        aux46.multByComplex2(dMu[1]);
        aux46.divByComplex2(e[1]);
        
        IComplex aux47 = new IComplex();
        aux47.setIComplex(f[0].multByComplex(dA[1][0]));
        aux47.multByReal2(-1.0);
        aux47.multByReal2(1.0);
        aux47.divByComplex2(e[0]);
        
        IComplex aux48 = new IComplex();
        aux48.setIComplex(f[1].multByComplex(dA[1][1]));
        aux48.multByReal2(-1.0);
        aux48.multByReal2(1.0);
        aux48.divByComplex2(e[1]);
        
        IComplex t111 = new IComplex();
        t111.setIComplex(aux33.add(aux34));
        
        IComplex t121 = new IComplex();
        t121.setIComplex(aux35.add(aux36));
        
        IComplex t212 = new IComplex();
        t212.setIComplex(aux37.add(aux38));
        
        IComplex t222 = new IComplex();
        t222.setIComplex(aux39.add(aux40));
        
        IComplex t112 = new IComplex();
        t112.setIComplex(aux41.add(aux42));
        
        IComplex t211 = new IComplex();
        t211.setIComplex(aux43.add(aux44));
        
        IComplex t122 = new IComplex();
        t122.setIComplex(aux45.add(aux46));
        
        IComplex t221 = new IComplex();
        t221.setIComplex(aux47.add(aux48));
        
        IMatrix statSeijk = new IMatrix(3, 2);
        
        statSeijk.getMatrix()[0][0] = - 2.0 * t111.getRealPart();
        statSeijk.getMatrix()[1][0] = - 2.0 * t221.getRealPart();
        statSeijk.getMatrix()[2][0] = (- 2.0 * t112.getRealPart() - 2.0 * t211.getRealPart()) / 2.0;
        
        statSeijk.getMatrix()[0][1] = - 2.0 * t121.getRealPart();
        statSeijk.getMatrix()[1][1] = - 2.0 * t222.getRealPart();
        statSeijk.getMatrix()[2][1] = (- 2.0 * t122.getRealPart() - 2.0 * t221.getRealPart()) / 2.0;
        
        return statSeijk;

      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }

  }
  
  /**
   * Evaluates the roots of the characteristic equation.
   * @param matValues A map containing the material properties values.  
   */
  private void getCharateristicEquationRoots(HashMap<String, Double> matValues) {
    
    double beta11 = 1.0 / matValues.get("ELASTICITY");
    double beta12 = -1.0 * matValues.get("POISSON12") / matValues.get("ELASTICITY");
    double beta22 = 1.0 / matValues.get("ELASTICITY22");
    double beta66 = 1.0 / matValues.get("SHEAR_MODULUS");
    double b = (2.0 * beta12 + beta66) / (beta11);
    double c = (beta22 / beta11);
    
    if (b * b - 4.0 * c >= 0) {
      double z1 = (-b + Math.sqrt(b * b - 4.0 * c)) / 2.0;
      double z2 = (-b - Math.sqrt(b * b - 4.0 * c)) / 2.0;
      if (z1 >= 0.0) {
        dMu[0].setRealPart(Math.sqrt(z1));
        dMu[0].setImaginaryPart(0.0);              
      } else { 
        dMu[0].setRealPart(0.0);
        dMu[0].setImaginaryPart(Math.sqrt(-1.0 * z1));
      }
      if (z2 >= 0.0) {
        dMu[1].setRealPart(Math.sqrt(z2)); 
        dMu[1].setImaginaryPart(0.0);
      } else {
        dMu[1].setRealPart(0.0);
        dMu[1].setImaginaryPart(Math.sqrt(-1.0 * z2)); 
      }
    } else {
      double alpha = ((-1.0 * b) / 2.0);
      double beta = (Math.sqrt(4.0 * c - b * b) / 2.0);
      dMu[0].setRealPart(Math.sqrt((alpha + Math.sqrt(alpha * alpha + beta * beta)) / 2.0));  
      dMu[0].setImaginaryPart(Math.sqrt((-1.0 * alpha + Math.sqrt(alpha * alpha + beta * beta)) / 2.0)); 
      dMu[1].setRealPart(-1.0 * Math.sqrt((alpha + Math.sqrt(alpha * alpha + beta * beta)) / 2.0));  
      dMu[1].setImaginaryPart(Math.sqrt((-1.0 * alpha + Math.sqrt(alpha * alpha + beta * beta)) / 2.0)); 
    }
        
  }
  
  /**
   * Evaluates matrix P of complex numbers.
   * @param matValues A map containing the material properties values.
   */
  private void getMatrixP(HashMap<String, Double> matValues) {
    
    double beta11 = 1.0 / matValues.get("ELASTICITY");
    IComplex beta12 = new IComplex(-1.0 * matValues.get("POISSON12") / matValues.get("ELASTICITY"), 0.0);
    IComplex beta22 = new IComplex(1.0 / matValues.get("ELASTICITY22"), 0.0);    
    
    for (int k = 0; k < 2; k++) {
      
      IComplex dMui2 = dMu[k].squareComplex();
      dMui2.multByReal2(beta11);
      dP[1][k].setIComplex(dMui2.add(beta12));
      
      IComplex dMudiv = beta22.divByComplex(dMu[k]);
      IComplex dMumult = dMu[k].multByReal(beta12.getRealPart());
      dP[2][k].setIComplex(dMumult.add(dMudiv));
 
    }
  }
  
  /**
   * Evaluates matrix A of complex numbers.
   * @param matValues A map containing the material properties values.
   */
  private void getMatrixA(HashMap<String, Double> matValues) {
    
    double beta11 = 1.0 / matValues.get("ELASTICITY");
    double beta12 = -1.0 * matValues.get("POISSON12") / matValues.get("ELASTICITY");
    double beta22 = 1.0 / matValues.get("ELASTICITY22");
    double a = dMu[0].getSquareAbsoluteValue();
    double b = dMu[1].getSquareAbsoluteValue();
    
    IMatrix matB = new IMatrix(4,4);
    
    matB.setElement(0, 0, 2.0 * beta11 * dMu[0].getRealPart() * dMu[0].getImaginaryPart());
    matB.setElement(0, 1, beta11 * (dMu[0].getRealPart() * dMu[0].getRealPart() - dMu[0].getImaginaryPart() * dMu[0].getImaginaryPart()) + beta12);
    matB.setElement(0, 2, 2.0 * beta11 * dMu[1].getRealPart() * dMu[1].getImaginaryPart());
    matB.setElement(0, 3, beta11 * (dMu[1].getRealPart() * dMu[1].getRealPart() - dMu[1].getImaginaryPart() * dMu[1].getImaginaryPart()) + beta12);
    
    matB.setElement(1, 0, beta12 * dMu[0].getImaginaryPart() - beta22 * dMu[0].getImaginaryPart() / a);
    matB.setElement(1, 1, beta12 * dMu[0].getRealPart() + beta22 * dMu[0].getRealPart() / a);
    matB.setElement(1, 2, beta12 * dMu[1].getImaginaryPart() - beta22 * dMu[1].getImaginaryPart() / b);
    matB.setElement(1, 3, beta12 * dMu[1].getRealPart() + beta22 * dMu[1].getRealPart() / b);
    
    matB.setElement(2, 0, 0.0);
    matB.setElement(2, 1, 1.0);
    matB.setElement(2, 2, 0.0);
    matB.setElement(2, 3, 1.0);
    
    matB.setElement(3, 0, dMu[0].getImaginaryPart());
    matB.setElement(3, 1, dMu[0].getRealPart());
    matB.setElement(3, 2, dMu[1].getImaginaryPart());
    matB.setElement(3, 3, dMu[1].getRealPart());
    
    IVector coef = new IVector(4);
    
    coef.setElement(0, 0.0);
    coef.setElement(1, 0.0);
    coef.setElement(2, 0.0);
    coef.setElement(3, 1.0 / (4.0 * Math.PI));
    
    IMatrix invB = matB.inverse();
    
    IVector[] res = new IVector[2]; 
       
    res[0] = invB.mul(coef);

    coef.setElement(2, -1.0 / (4.0 * Math.PI));
    coef.setElement(3, 0.0);
    
    res[1] = invB.mul(coef);
    
    for (int i = 0; i < 2; i++) {
      for (int j = 0; j < 2; j++) {
        dA[i][j].setIComplex(new IComplex(res[i].getElement(2 * j), res[i].getElement(2 * j + 1)));
      }
    } 
  
  }

  @Override
  public IMatrix getKernelSize(int key) {

    IMatrix kernel = new IMatrix(0, 0);
    switch (key) {
      case FundamentalSolution.U:
        kernel.setSize(2, 2);
        break;
      case FundamentalSolution.T:
        kernel.setSize(2, 2);
        break;
      case FundamentalSolution.E:
        kernel.setSize(2, 3);
        break;
      case FundamentalSolution.R:
        kernel.setSize(2, 3);
        break;
      case FundamentalSolution.P:
        kernel.setSize(2, 2);
        break;
      case FundamentalSolution.DE:
        kernel.setSize(3, 2);
        break;
      case FundamentalSolution.SE:
        kernel.setSize(3, 2);
        break;
      case FundamentalSolution.WE:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.VE:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.FE:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.HE:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.QE:
        kernel.setSize(3, 2);
        break;
      case FundamentalSolution.D:
        kernel.setSize(3, 2);
        break;
      case FundamentalSolution.S:
        kernel.setSize(3, 2);
        break;
      case FundamentalSolution.W:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.V:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.F:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.H:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.Q:
        kernel.setSize(3, 2);
        break;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }
    return kernel;

  }

  @Override
  public int getKernelSingularityOrder(int key) {

    int kernel = 0;
    switch (key) {
      case FundamentalSolution.U:
        kernel = 1;
        break;
      case FundamentalSolution.T:
        kernel = 2;
        break;
      case FundamentalSolution.E:
        kernel = 2;
        break;
      case FundamentalSolution.R:
        kernel = 2;
        break;
      case FundamentalSolution.P:
        kernel = 0;
        break;
      case FundamentalSolution.DE:
        kernel = 2;
        break;
      case FundamentalSolution.SE:
        kernel = 3;
        break;
      case FundamentalSolution.WE:
        kernel = 3;
        break;
      case FundamentalSolution.VE:
        kernel = 3;
        break;
      case FundamentalSolution.FE:
        kernel = 0;
        break;
      case FundamentalSolution.HE:
        kernel = 0;
        break;
      case FundamentalSolution.QE:
        kernel = 0;
        break;
      case FundamentalSolution.D:
        kernel = 2;
        break;
      case FundamentalSolution.S:
        kernel = 3;
        break;
      case FundamentalSolution.W:
        kernel = 3;
        break;
      case FundamentalSolution.V:
        kernel = 3;
        break;
      case FundamentalSolution.F:
        kernel = 0;
        break;
      case FundamentalSolution.H:
        kernel = 0;
        break;
      case FundamentalSolution.Q:
        kernel = 0;
        break;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }
    return kernel;

  }
  

}