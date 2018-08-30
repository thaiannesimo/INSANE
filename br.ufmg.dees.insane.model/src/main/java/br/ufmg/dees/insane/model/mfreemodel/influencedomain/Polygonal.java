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

package br.ufmg.dees.insane.model.mfreemodel.influencedomain;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing an Influence Domain's tensorial-type geometry for
 * Ck/Cinf functions.
 * 
 * @author Debora Cordeiro, Felicio Barros
 * @since June 2015
 */
public class Polygonal extends Geometry implements InfluenceDomain {

  /**
   * The general polygonal-type label.
   */
  private String label;

  /**
   * The model's nodesList.
   */
  private ArrayList<MfreeNode> nodesList;

  /**
   * Default tensorial-type constructor.
   */
  public Polygonal() {

  }

  /** {@inheritDoc}
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /** {@inheritDoc} 
   */
  public String getLabel() {
    return this.label;
  }

  /**
   * The distance function.
   * 
   * @param coordI
   *          the node I coord
   * @param coordJ
   *          the node J coord
   * @param coordP
   *          the node P coord
   * @return distLine the distance
   */
  public double distLine(double[] coordI, double[] coordJ, double[] coordP) {
    double area = 0.5 * (coordJ[0] * coordP[1] + coordP[0] * coordI[1] 
        + coordI[0] * coordJ[1] - coordI[1] * coordJ[0]
        - coordJ[1] * coordP[0] - coordI[0] * coordP[1]);

    double comprimento = Math.pow(Math.pow((coordI[0] - coordJ[0]), 2) 
        + Math.pow((coordI[1] - coordJ[1]), 2), 0.5);

    return 2 * Math.abs(area) / comprimento;
  }

  /**
   * The distance function.
   * 
   * @param coordI
   *          the node I coord
   * @param coordJ
   *          the node J coord
   * @param coordP
   *          the node P coord
   * @return dDistLineDX the distance
   */
  public double dDistLineDX(double[] coordI, double[] coordJ, double[] coordP) {

    double darea = 0.5 * (coordI[1] - coordJ[1]);
    double length = Math.pow(Math.pow((coordI[0] - coordJ[0]), 2) 
        + Math.pow((coordI[1] - coordJ[1]), 2), 0.5);
    double ddist = -2.0 * darea / length;

    return ddist;
  }

  /**
   * The distance function.
   * 
   * @param coordI
   *          the node I coord
   * @param coordJ
   *          the node J coord
   * @param coordP
   *          the node P coord
   * @return dDistLineDY the distance
   */
  public double dDistLineDY(double[] coordI, double[] coordJ, double[] coordP) {

    double darea = 0.5 * (coordJ[0] - coordI[0]);
    double length = Math.pow(Math.pow((coordI[0] - coordJ[0]), 2) 
        + Math.pow((coordI[1] - coordJ[1]), 2), 0.5);
    double ddist = -2.0 * darea / length;

    return ddist;
  }

  /**
   * The function that returns +1 if angle is +, -1 if angle is -, 0 if angle is
   * 0.
   * 
   * @param coordI
   *          the node I coord
   * @param coordJ
   *          the node J coord
   * @param coordP
   *          the node P coord
   * @return sigAngle the distance
   */
  public int sigAngle(double[] coordI, double[] coordJ, double[] coordP) {

    // init variables
    int signal = 0;
    double aux = 0.0;
    double[] vec1 = new double[3];
    double[] vec2 = new double[3];

    for (int i = 0; i < 3; i++) {

      vec1[i] = coordJ[i] - coordI[i];
      vec2[i] = coordP[i] - coordJ[i];

    }

    aux = vec1[0] * vec2[1] - vec1[1] * vec2[0];

    double graus = aux*180.0/Math.PI;
 //   System.out.println("Angle:" + graus);

    if (aux > 0) {
      signal = -1;
    } else if (aux == 0) {
      signal = 0;
    } else {
      signal = 1;
    }

    return signal;
  }

  /**
   * w function Cinf for a given (x,y).
   * 
   * @param x
   *          the x coord
   * @param y
   *          the y coord
   * @param nodeAlfa
   *          the cloud's central node
   * @return wCinf the weight function at x,y from node alfa
   */
  public double wCinf(double x, double y, MfreeNode nodeAlfa) {

    // init variables
    ArrayList<MfreeNode> cloud = (ArrayList<MfreeNode>) nodeAlfa.getNodeValues().get(Node.CLOUD);

    // constants
    double gama = 0.6;
    double beta = 0.3;

    // other variables
    int mAlfa = 0; // number of cloud boundary function for each cloud
    double cAlfa = 0.0; // scaling parameter
    double w = 0.0; // weight function

    // coordInates
    double[] coordNO = new double[3];
    double[] coordLOCAL = nodeAlfa.getCoords(); // cloud's central noeud
    // coordInate
    double[] coordI = new double[3];
    double[] coordJ = new double[3];
    double[] coordK = new double[3];
    double xi = 0.0; // parametric coordInate

    coordNO[0] = x;
    coordNO[1] = y;

    double produto = 1.0;

    int limInicial = 0;

    int limFinal = cloud.size() - 2;

    // System.out.println("
    // ***************************************************************** Node: "
    // + nodeAlfa.getLabel());
    double sinalAnterior = 0;

    for (int iLado = limInicial; iLado <= limFinal; iLado++) {

      coordJ = cloud.get(iLado).getCoords();
      coordK = cloud.get(iLado + 1).getCoords();

      if (iLado == 0) {

        if (cloud.get(0).getLabel().equals(cloud.get(cloud.size() - 1).getLabel())) {

          //internal cloud - 18/01/18 de (cloud.size() - 1) a (cloud.size() - 2)  
          coordI = cloud.get(cloud.size() - 2).getCoords();
          sinalAnterior = sigAngle(coordI, coordJ, coordK);

        } else {
          sinalAnterior = 1; // Border cloud
        }

      } else {
        coordI = cloud.get(iLado - 1).getCoords();
        sinalAnterior = sigAngle(coordI, coordJ, coordK);
      }

      if (sinalAnterior != 0) {

        double dist = distLine(coordJ, coordK, coordNO);

        double distalfa = distLine(coordJ, coordK, coordLOCAL);

        xi = (dist / Math.abs(distalfa)) 
            * Math.pow((1.0 - Math.pow(2.0, gama)) / Math.log(beta), (1.0 / gama));

        double aux = Math.pow(xi, -gama);
        double epsN = Math.exp(-aux);
        double funcR = epsN;

        produto = produto * funcR;
        mAlfa = mAlfa + 1;
      }

    }

    cAlfa = mAlfa * (Math.log(beta) / (1.0 - Math.pow(2.0, gama)));
    w = produto * Math.exp(cAlfa);

    if (Double.isNaN(w)) {

      System.out.println("Node: " + nodeAlfa.getLabel() + " w: " + w);
    }

    
    return w;
  }

  /**
   * wCk function for a given (x,y).
   * 
   * @param coordX
   *          the x coord
   * @param coordY
   *          the y coord
   * @param nodeAlfa
   *          the cloud's central node
   * @return wCinf the weight function at x,y from node alpha
   */
  public double wfCk(double coordX, double coordY, MfreeNode nodeAlfa) {

//    if (Double.parseDouble(nodeAlfa.getLabel())==186){
//      System.out.println("186");
//    }
    
    // init variables
    ArrayList<MfreeNode> cloud = (ArrayList<MfreeNode>) nodeAlfa.getNodeValues().get(Node.CLOUD);

    // constants
    double gama = 0.6;
    double betaR = 0.3;
    double kappa = 1.0;
    // weight function
    double wfCk = 0.0; 

    // coordInates
    double[] coordNo = new double[3]; // node (x,y)  to whom we want to obtain the weight function  
    double[] coordLocal = nodeAlfa.getCoords(); // cloud's central noeud
    // coordInates
    double[] coordI = new double[3];
    double[] coordJ = new double[3];
    double[] coordK = new double[3];
    double[] coordL = new double[3];
   
    double xi = 0.0; // parametric coordInate

    coordNo[0] = coordX;
    coordNo[1] = coordY;

    double eps = 0.0;
    double dist = 0.0;
    double distalfa = 0.0;
    double epsXalfa = 0.0;
    double eps1 = 0.0;
    double eps1Xalfa = 0.0;
    double epsM = 0.0;
    double epsMXalfa = 0.0;
    double epsN = 0.0;
    double epsNXalfa = 0.0;
    double funcR = 0.0;
    double funcRalfa = 0.0;

    int limInicial = 0;

    int limFinal = 0;

    limFinal = cloud.size() - 2;

    double mAlfa = 0.0;
    double produto = 1.0;

    int nuvInterna = 1;

    // System.out.println("************************** Node: " + nodeAlfa.getLabel());
    // System.out.println(" xxxxxxxx X: " + coordX);
    // System.out.println(" yyyyyyyy Y: " + coordY);

  
    for (int iLado = limInicial; iLado <= limFinal; iLado++) {

     //  System.out.println(" -------------------------- iLado: " + iLado);

      if (iLado == 0) {

        if (cloud.get(0).getLabel().equals(cloud.get(cloud.size() - 1).getLabel())) {
       
          nuvInterna = 1;
         // 18/01/18 de (cloud.size() - 1) a (cloud.size() - 2)  
          coordI = cloud.get(cloud.size() -2).getCoords();
       //   System.out.println(" *** NodeI: " + cloud.get(cloud.size() - 2).getLabel());
        } else {

          // Nuvem de contorno
          // System.out.println(" *** Nuvem contorno!!!");
          nuvInterna = 0;
          coordI = coordLocal;
    //       System.out.println(" *** NodeI: " + nodeAlfa.getLabel());

        }

      } else {

        coordI = cloud.get(iLado - 1).getCoords();
   //     System.out.println(" *** NodeI: " + cloud.get(iLado - 1).getLabel());
      }

      coordJ = cloud.get(iLado).getCoords();
      coordK = cloud.get(iLado + 1).getCoords();

    //   System.out.println(" *** NodeJ: " + cloud.get(iLado).getLabel());
    //   System.out.println(" *** NodeK: " + cloud.get(iLado + 1).getLabel());

      if (iLado == limFinal) {
        if (cloud.get(0).getLabel().equals(cloud.get(cloud.size() - 1).getLabel())) {

          //internal cloud 
          nuvInterna = 1;
          coordL = cloud.get(limInicial+1).getCoords();
       //   System.out.println(" *** NodeL: " + cloud.get(limInicial+1).getLabel());
          //LimInicial+1 changed 10-05-18 from LimInicial
        } else {
          // Border cloud 
          coordL = coordLocal;
         //  System.out.println(" *** NodeL: " + nodeAlfa.getLabel());

        }

      } else {

        coordL = cloud.get(iLado + 2).getCoords();
     //   System.out.println(" *** NodeL: " + cloud.get(iLado + 2).getLabel());

      }

      dist = distLine(coordJ, coordK, coordNo);

   //    System.out.println(" *** dist: " + dist);

      if (dist > 0) {

        distalfa = distLine(coordJ, coordK, coordLocal);

    //     System.out.println(" *** distAlfa: " + distalfa);

        xi = (dist / Math.abs(distalfa)) * Math.pow((1.0 - Math.pow(2.0, gama)) 
            / Math.log(betaR), (1.0 / gama));

     //    System.out.println(" *** xi: " + xi);

        double aux = Math.pow(xi, -gama);
        eps = Math.exp(-aux);
    //     System.out.println(" *** eps: " + eps);
      } else {
        eps = 0.0;
     //    System.out.println(" *** eps: " + eps);
      }

      double sinalAnterior = sigAngle(coordI, coordJ, coordK);
      double sinalPosterior = sigAngle(coordJ, coordK, coordL);

     //  System.out.println(" *** sinalAnterior: " + sinalAnterior);
     //  System.out.println(" *** sinalPosterior: " + sinalPosterior);

      if ((sinalAnterior >= 0) && (sinalPosterior >= 0)) {
        if (sinalAnterior != 0) {

          produto = produto * eps;
          mAlfa = mAlfa + 1;
       //   System.out.println(" *** sinalAnterior diferente de 0 ***");
        }
      } else {
        if (distalfa > 0) {
          double xiAlfa = (distalfa / Math.abs(distalfa))
              * Math.pow((1.0 - Math.pow(2.0, gama)) / Math.log(betaR), (1.0 / gama));

          double aux = Math.pow(xiAlfa, -gama);
          epsXalfa = Math.exp(-aux);
        } else {

          epsXalfa = 0.0;

        }

        if (iLado == 0) {
          if ((nuvInterna == 1) && (sinalAnterior == -1)) {
            eps1 = eps;
            eps1Xalfa = epsXalfa;
          }

          if (sinalPosterior == -1) {
            epsM = eps;
            epsMXalfa = epsXalfa;
          }

        } else {
          if (sinalAnterior == -1) {
            epsN = eps;
            epsNXalfa = epsXalfa;
            funcR = (epsM + epsN + Math.pow((Math.pow(epsM, 2.0) + Math.pow(epsN, 2.0)), 0.5))
                * Math.pow((Math.pow(epsM, 2.0) + Math.pow(epsN, 2.0)), (kappa / 2.0));
            funcRalfa = (epsMXalfa + epsNXalfa + Math.pow((Math.pow(epsMXalfa, 2.0) 
                + Math.pow(epsNXalfa, 2.0)), 0.5))
                * Math.pow((Math.pow(epsMXalfa, 2.0) + Math.pow(epsNXalfa, 2.0)), (kappa / 2.0));

            produto = produto * funcR / funcRalfa;

        //     System.out.println(" *** epsMXalfa: " + epsMXalfa);
        //     System.out.println(" *** epsNXalfa: " + epsNXalfa);
         //    System.out.println(" *** funcRalfa: " + funcRalfa);
        //     System.out.println(" *** produto: " + produto);
             
        //     System.out.println(" *** R function ***");

          }

          if (sinalPosterior == -1) {

            if ((nuvInterna == 1) && (iLado == limFinal)) {
              epsM = eps;
              epsMXalfa = epsXalfa;
              epsN = eps1;
              epsNXalfa = eps1Xalfa;
              funcR = (epsM + epsN + Math.pow((Math.pow(epsM, 2.0) + Math.pow(epsN, 2.0)), 0.5))
                  * Math.pow((Math.pow(epsM, 2.0) + Math.pow(epsN, 2.0)), (kappa / 2.0));
              funcRalfa = (epsMXalfa + epsNXalfa + Math.pow((Math.pow(epsMXalfa, 2.0) 
                  + Math.pow(epsNXalfa, 2.0)), 0.5))
                  * Math.pow((Math.pow(epsMXalfa, 2.0) + Math.pow(epsNXalfa, 2.0)), (kappa / 2.0));
              produto = produto * funcR / funcRalfa;

         //      System.out.println(" *** epsMXalfa: " + epsMXalfa);
        //       System.out.println(" *** epsNXalfa: " + epsNXalfa);
          //     System.out.println(" *** funcRalfa: " + funcRalfa);
          //     System.out.println(" *** produto: " + produto);

          //     System.out.println(" *** R function ***");

            } else {
              epsM = eps;
              epsMXalfa = epsXalfa;
            }

          }
        }
      }
    }

    double calfa = mAlfa * (Math.log(betaR) / (1.0 - Math.pow(2.0, gama)));
    wfCk = produto * Math.exp(calfa);
   //  System.out.println(" *** calfa: " + calfa);
   //  System.out.println(" *** produto: " + produto);
    // System.out.println(" ****************** wCk: " + wfCk);
    
 //   System.out.println(" Node: " + nodeAlfa.getLabel() + " X: " + coordX + "  Y: " + coordY + " **** wCk: " + wfCk);
    
    if (Double.isNaN(wfCk)) {

      System.out.println("Node: " + nodeAlfa.getLabel() + " w: " + wfCk);
    }


    return wfCk;
  }

  // Shepard function derivative in y direction (rectangular element)
  // conv_anterior = 1 if side is convex with the previous side, =0 if it's not. 
  // conv_posterior = 1 if side is convex with the next side, =0 if it's not.
  // nuvInterna = 1 if the cloud is internal, =0 if it's not 
  // Original code from Felicio Bruzzi Barros - 09 July 2009
  public double DPHI_SHEPARD_CINFR_dy(double x, double y, MfreeNode nodeAlfa) {

    // init variables
    ArrayList<MfreeNode> cloud = (ArrayList<MfreeNode>) nodeAlfa.getNodeValues().get(Node.CLOUD);

    // constants
    double gama = 0.6;
    double betaR = 0.3;
    double kappa = 1.0;
  
    // coordInates
    // node to whom we want to obtain the Shepard function derivative 
    double[] coordNo = new double[3]; 
    double[] coordLocal = nodeAlfa.getCoords(); // cloud's central node
    double[] coordI = new double[3];
    double[] coordJ = new double[3];
    double[] coordK = new double[3];
    double[] coordL = new double[3];

    double xi = 0.0; // parametric coordInate
    double dxi = 0.0; // parametric coordInate

    coordNo[0] = x;
    coordNo[1] = y;

    double eps = 0.0;
    double deps = 0.0;
    double dist = 0.0;
    double distalfa = 0.0;
    double ddist = 0.0;
    double epsXAlfa = 0.0;
    double eps1 = 0.0;
    double deps1 = 0.0;
    double eps1Xalfa = 0.0;
    double epsM = 0.0;
    double depsM = 0.0;
    double epsMXalfa = 0.0;
    double epsN = 0.0;
    double depsN = 0.0;
    double epsNXalfa = 0.0;
    double epsR = 0.0;
    double depsR = 0.0;
    double funcR = 0.0;
    double funcRalfa = 0.0;
    double dfuncR = 0.0;

    ArrayList<Double> epsVec = new ArrayList<Double>();
    ArrayList<Double> depsVec = new ArrayList<Double>();
    ArrayList<Double> prodVec = new ArrayList<Double>();

    int limInicial = 0;
    int limFinal = cloud.size() - 2;

    double mAlfa = 0.0;
    double produto = 1.0;

    double nuvInterna = 0.0;

    for (int iLado = limInicial; iLado <= limFinal; iLado++) {

      epsVec.add(0.0);
      depsVec.add(0.0);
      prodVec.add(0.0);

      if (iLado == 0) {

        if (cloud.get(0).getLabel().equals(cloud.get(cloud.size() - 1).getLabel())) {
          //internal cloud 
          nuvInterna = 1;
          // 18/01/18 de (cloud.size() - 1) a (cloud.size() - 2)  
          coordI = cloud.get(cloud.size() - 2).getCoords();
        } else {
          //Border cloud 
          nuvInterna = 0;
          coordI = coordLocal;
        }

      } else {
        coordI = cloud.get(iLado - 1).getCoords();
      }

      coordJ = cloud.get(iLado).getCoords();
      coordK = cloud.get(iLado + 1).getCoords();

      if (iLado == limFinal) {
        if (cloud.get(0).getLabel().equals(cloud.get(cloud.size() - 1).getLabel())) {
          //internal cloud 
          nuvInterna = 1;
        //  coordL = cloud.get(limInicial).getCoords();
          
          coordL = cloud.get(limInicial+1).getCoords();
      //    System.out.println(" *** NodeL: " + cloud.get(limInicial+1).getLabel());
          //LimInicial+1 changed 10-05-18 from LimInicial
        } else {
          //Border cloud 
          coordL = coordLocal;
        }

      } else {
        coordL = cloud.get(iLado + 2).getCoords();
      }

      dist = this.distLine(coordJ, coordK, coordNo);

      if (dist > 0) {

        distalfa = this.distLine(coordJ, coordK, coordLocal);
        ddist = this.dDistLineDY(coordJ, coordK, coordNo);

        xi = (dist / Math.abs(distalfa)) 
            * Math.pow((1.0 - Math.pow(2.0, gama)) / Math.log(betaR), (1.0 / gama));
        dxi = (ddist / Math.abs(distalfa)) 
            * Math.pow((1.0 - Math.pow(2.0, gama)) / Math.log(betaR), (1.0 / gama));

        double aux = Math.pow(xi, -gama);

        eps = Math.exp(-aux);

        double frac = gama * dxi / (Math.pow(xi, (gama + 1.0))); 
        deps = frac * eps;

      } else { 
        //to points on the cloud's border 
        eps = 0.0;
        deps = 0.0;
      }

      double sinalAnterior = sigAngle(coordI, coordJ, coordK);
      double sinalPosterior = sigAngle(coordJ, coordK, coordL);

      if ((sinalAnterior >= 0) && (sinalPosterior >= 0)) {
        
        //if point is aligned nothing is added 
        if (sinalAnterior != 0) { 
          
          produto = produto * eps; // R function not used 
          mAlfa = mAlfa + 1; // Counts the number of sides where the Rfuncion is not employed 

          epsVec.set(iLado, eps);
          depsVec.set(iLado, deps);

        } else {

          epsVec.set(iLado, 1.0); // aligned sides, so prod_vec doens't change 
          depsVec.set(iLado, 0.0); // prod_vec(i_lado) contribution is 0 

        }

      } else {

        if (distalfa > 0) {

          double xiAlfa = (distalfa / Math.abs(distalfa))
              * Math.pow((1.0 - Math.pow(2.0, gama)) / Math.log(betaR), (1.0 / gama));
          epsXAlfa = Math.exp(-Math.pow(xiAlfa, (-gama)));

        } else {

          epsXAlfa = 0.0;

        }

        if (iLado == 0) { // No caso do primeiro no da nuvem interna R=eps_x1 V
                          // eps_(ultimo lado)
          if ((nuvInterna == 1) && (sinalAnterior == -1)) {
            eps1 = eps;
            deps1 = deps;
            eps1Xalfa = epsXAlfa;
          }

          if (sinalPosterior == -1) {
            epsM = eps;
            depsM = deps;
            epsMXalfa = epsXAlfa;
          }

          epsVec.set(iLado, 1.0); // aligned sides, so prod_vec doens't change 
          depsVec.set(iLado, 0.0); // prod_vec(i_lado) contribution is 0 

        } else { // Para demais nos, calcula-se R entre o lado atual e o
                 // anterior
          if (sinalAnterior == -1) {
            epsN = eps;
            depsN = deps;
            epsNXalfa = epsXAlfa;

            double a = Math.pow(Math.pow(epsM, 2.0) + Math.pow(epsN, 2.0), 0.5);
            double b = (epsM * depsM + epsN * depsN);
            double c = depsM + depsN;
            double d = epsM + epsM;

            funcR = (d + a) * (Math.pow(a, kappa));

            if (a != 0.0) {
              dfuncR = kappa * (Math.pow(a, (kappa - 2.0)) * b * (d + a) 
                  + (Math.pow(a, kappa) * (c + b / a)));
            } else {
              dfuncR = 0.0;
            }

            a = Math.pow(Math.pow(epsMXalfa, 2.0) + Math.pow(epsNXalfa, 2.0), 0.5);
            d = epsMXalfa + epsNXalfa;

            funcRalfa = (d + a) * (Math.pow(a, kappa));

            epsR = funcR / funcRalfa;

            depsR = dfuncR / funcRalfa;

            epsVec.set(iLado, epsR);
            depsVec.set(iLado, depsR);

            produto = produto * epsR;

          }

          if (sinalPosterior == -1) { // Armazena-se para o proximo passo do
                                      // la�o caso nao seja o ultimo lado
            if ((nuvInterna == 1) && (iLado == limFinal)) {

              epsM = eps;
              depsM = deps;
              epsMXalfa = epsXAlfa;
              epsN = eps1;
              depsN = deps1;
              epsNXalfa = eps1Xalfa;

              double a = Math.pow(Math.pow(epsM, 2.0) + Math.pow(epsN, 2.0), 0.5);
              double b = (epsM * depsM + epsN * depsN);
              double c = depsM + depsN;
              double d = epsM + epsM;

              funcR = (d + a) * (Math.pow(a, kappa));

              if (a != 0.0) {
                dfuncR = kappa * (Math.pow(a, (kappa - 2.0)) * b * (d + a) 
                    + (Math.pow(a, kappa) * (c + b / a)));
              } else {
                dfuncR = 0.0;
              }

              a = Math.pow(Math.pow(epsMXalfa, 2.0) + Math.pow(epsNXalfa, 2.0), 0.5);
              d = epsMXalfa + epsNXalfa;
              funcRalfa = (d + a) * (Math.pow(a, kappa));
              epsR = funcR / funcRalfa;
              depsR = dfuncR / funcRalfa;

              epsVec.set(iLado, epsR);
              depsVec.set(iLado, depsR);

              produto = produto * epsR;

            } else {
              epsM = eps;
              depsM = deps;
              epsMXalfa = epsXAlfa;

              epsVec.set(iLado, 1.0);
              depsVec.set(iLado, 0.0);
            }
          }
        }
      }
    }

    double cAlfa = mAlfa * (Math.log(betaR) / (1.0 - Math.pow(2.0, gama)));

    for (int iLado = limInicial; iLado <= limFinal; iLado++) {

      prodVec.set(iLado, 1.0);

      for (int jLado = limInicial; jLado <= limFinal; jLado++) {
        if (jLado != iLado) {
          prodVec.set(iLado, prodVec.get(iLado) * epsVec.get(jLado));
        }
      }

      prodVec.set(iLado, prodVec.get(iLado) * depsVec.get(iLado));
    }

    double soma = 0.0;
    for (int i = 0; i < prodVec.size(); i++) {
      soma = soma + prodVec.get(i);
    }

    double dW = Math.exp(cAlfa) * soma;

    if (Double.isNaN(dW)) {

      System.out.println("Node: " + nodeAlfa.getLabel() + " dw y: " + dW);
    }

    return dW;
  }

  // Shepard function derivative in x direction (rectangular element)
  // conv_anterior = 1 if side is convex with the previous side, =0 if it's not. 
  // conv_posterior = 1 if side is convex with the next side, =0 if it's not.
  // nuvInterna = 1 if the cloud is internal, =0 if it's not 
  // Original code from Felicio Bruzzi Barros - 09 July 2009
  public double DPHI_SHEPARD_CINFR_dx(double x, double y, MfreeNode nodeAlfa) {

    // init variables
    ArrayList<MfreeNode> cloud = (ArrayList<MfreeNode>) nodeAlfa.getNodeValues().get(Node.CLOUD);

    // constants
    double gama = 0.6;
    double betaR = 0.3;
    double kappa = 1.0;

     // coordInates
    double[] coordNO = new double[3]; // node to whom we want to obtain the shepard function derirative 
    double[] coordLocal = nodeAlfa.getCoords(); // cloud's central node
    double[] coordI = new double[3];
    double[] coordJ = new double[3];
    double[] coordK = new double[3];
    double[] coordL = new double[3];

    double xi = 0.0; // parametric coordInate
    double dxi = 0.0; // parametric coordInate

    coordNO[0] = x;
    coordNO[1] = y;

    double eps = 0.0;
    double deps = 0.0;
    double dist = 0.0;
    double distalfa = 0.0;
    double ddist = 0.0;
    double epsXAlfa = 0.0;
    double eps1 = 0.0;
    double deps1 = 0.0;
    double eps1Xalfa = 0.0;
    double epsM = 0.0;
    double depsM = 0.0;
    double epsMXalfa = 0.0;
    double epsN = 0.0;
    double depsN = 0.0;
    double epsNXalfa = 0.0;
    double epsR = 0.0;
    double depsR = 0.0;
    double funcR = 0.0;
    double funcRalfa = 0.0;
    double dfuncR = 0.0;

    ArrayList<Double> epsVec = new ArrayList<Double>();
    ArrayList<Double> depsVec = new ArrayList<Double>();
    ArrayList<Double> prodVec = new ArrayList<Double>();

    int limInicial = 0;
    int limFinal = cloud.size() - 2;

    double mAlfa = 0.0;
    double produto = 1.0;

    // verificar valor default inicial
    double nuvInterna = 0.0;

    for (int iLado = limInicial; iLado <= limFinal; iLado++) {

      epsVec.add(0.0);
      depsVec.add(0.0);
      prodVec.add(0.0);

      if (iLado == 0) {

        if (cloud.get(0).getLabel().equals(cloud.get(cloud.size() - 1).getLabel())) {
          // Internal cloud 
          nuvInterna = 1;
          coordI = cloud.get(cloud.size() -2).getCoords();
        } else {
          // Border cloud 
          nuvInterna = 0;
          coordI = coordLocal;
        }

      } else {
        coordI = cloud.get(iLado - 1).getCoords();
      }

      coordJ = cloud.get(iLado).getCoords();
      coordK = cloud.get(iLado + 1).getCoords();

      if (iLado == limFinal) {
        if (cloud.get(0).getLabel().equals(cloud.get(cloud.size() - 1).getLabel())) {
          // Internal cloud 
          nuvInterna = 1;
          coordL = cloud.get(limInicial+1).getCoords();
        // System.out.println(" *** NodeL: " + cloud.get(limInicial+1).getLabel());
          //LimInicial+1 changed 10-05-18 from LimInicial
        } else {
          // Border cloud 
          coordL = coordLocal;
        }

      } else {
        coordL = cloud.get(iLado + 2).getCoords();
      }

      dist = this.distLine(coordJ, coordK, coordNO);

      if (dist > 0) {

        distalfa = this.distLine(coordJ, coordK, coordLocal);
        ddist = this.dDistLineDX(coordJ, coordK, coordNO);

        xi = (dist / Math.abs(distalfa)) * Math.pow((1.0 - Math.pow(2.0, gama)) 
            / Math.log(betaR), (1.0 / gama));
        dxi = (ddist / Math.abs(distalfa)) * Math.pow((1.0 - Math.pow(2.0, gama)) 
            / Math.log(betaR), (1.0 / gama));

        double aux = Math.pow(xi, -gama);

        eps = Math.exp(-aux);

        double frac = gama * dxi / (Math.pow(xi, (gama + 1.0))); // frac = deps/eps - to avoid division by 0                                                               // zero
        deps = frac * eps;

      } else { // Para posicoes no contorno da nuvem ou no prolongamento de
               // algum lado do mesmo
        eps = 0.0;
        deps = 0.0;
      }

      double sinalAnterior = sigAngle(coordI, coordJ, coordK);
      double sinalPosterior = sigAngle(coordJ, coordK, coordL);

      if ((sinalAnterior >= 0) && (sinalPosterior >= 0)) {

        if (sinalAnterior != 0) { // No caso de mesmo alinhamento nao se
                                  // acrescenta nada
          produto = produto * eps; // Nao se usa a func R
          mAlfa = mAlfa + 1; // Contabiliza o numero de lados em que a func R
                             // nao foi usada

          epsVec.set(iLado, eps);
          depsVec.set(iLado, deps);

        } else {

          epsVec.set(iLado, 1.0);
          depsVec.set(iLado, 0.0);

        }

      } else {

        if (distalfa > 0) {

          double xiAlfa = (distalfa / Math.abs(distalfa))
              * Math.pow((1.0 - Math.pow(2.0, gama)) / Math.log(betaR), (1.0 / gama));
          epsXAlfa = Math.exp(-Math.pow(xiAlfa, (-gama)));

        } else {

          epsXAlfa = 0.0;

        }

        if (iLado == 0) { // No caso do primeiro no da nuvem interna R=eps_x1 V
                          // eps_(ultimo lado)
          if ((nuvInterna == 1) && (sinalAnterior == -1)) {
            eps1 = eps;
            deps1 = deps;
            eps1Xalfa = epsXAlfa;
          }

          if (sinalPosterior == -1) {
            epsM = eps;
            depsM = deps;
            epsMXalfa = epsXAlfa;
          }

          epsVec.set(iLado, 1.0); // Para que nao altere o calculo de prod_vec
                                  // (lados alinhados)
          depsVec.set(iLado, 0.0); // Para que anule a contribuicao de
                                   // prod_vec(i_lado)

        } else { // Para demais nos, calcula-se R entre o lado atual e o
                 // anterior
          if (sinalAnterior == -1) {
            epsN = eps;
            depsN = deps;
            epsNXalfa = epsXAlfa;

            double a = Math.pow(Math.pow(epsM, 2.0) + Math.pow(epsN, 2.0), 0.5);
            double b = (epsM * depsM + epsN * depsN);
            double c = depsM + depsN;
            double d = epsM + epsM;

            funcR = (d + a) * (Math.pow(a, kappa));

            if (a != 0.0) {
              dfuncR = kappa * (Math.pow(a, (kappa - 2.0)) * b * (d + a) 
                  + (Math.pow(a, kappa) * (c + b / a)));
            } else {
              dfuncR = 0.0;
            }

            a = Math.pow(Math.pow(epsMXalfa, 2.0) + Math.pow(epsNXalfa, 2.0), 0.5);
            d = epsMXalfa + epsNXalfa;

            funcRalfa = (d + a) * (Math.pow(a, kappa));

            epsR = funcR / funcRalfa;

            depsR = dfuncR / funcRalfa;

            epsVec.set(iLado, epsR);
            depsVec.set(iLado, depsR);

            produto = produto * epsR;

            // System.out.println("Nuvem Concava:" + nodeAlfa.getLabel());
          }

          if (sinalPosterior == -1) { // Armazena-se para o proximo passo do
                                      // lado caso nao seja o ultimo lado
            if ((nuvInterna == 1) && (iLado == limFinal)) {

              epsM = eps;
              depsM = deps;
              epsMXalfa = epsXAlfa;
              epsN = eps1;
              depsN = deps1;
              epsNXalfa = eps1Xalfa;

              double a = Math.pow(Math.pow(epsM, 2.0) + Math.pow(epsN, 2.0), 0.5);
              double b = (epsM * depsM + epsN * depsN);
              double c = depsM + depsN;
              double d = epsM + epsM;

              funcR = (d + a) * (Math.pow(a, kappa));

              if (a != 0.0) {
                dfuncR = kappa * (Math.pow(a, (kappa - 2.0)) * b * (d + a) 
                    + (Math.pow(a, kappa) * (c + b / a)));
              } else {
                dfuncR = 0.0;
              }

              a = Math.pow(Math.pow(epsMXalfa, 2.0) + Math.pow(epsNXalfa, 2.0), 0.5);
              d = epsMXalfa + epsNXalfa;
              funcRalfa = (d + a) * (Math.pow(a, kappa));
              epsR = funcR / funcRalfa;
              depsR = dfuncR / funcRalfa;

              epsVec.set(iLado, epsR);
              depsVec.set(iLado, depsR);

              produto = produto * epsR;

            } else {
              epsM = eps;
              depsM = deps;
              epsMXalfa = epsXAlfa;

              epsVec.set(iLado, 1.0);
              depsVec.set(iLado, 0.0);
            }
          }
        }
      }
    }

    double cAlfa = mAlfa * (Math.log(betaR) / (1.0 - Math.pow(2.0, gama)));

    for (int iLado = limInicial; iLado <= limFinal; iLado++) {

      prodVec.set(iLado, 1.0);

      for (int jLado = limInicial; jLado <= limFinal; jLado++) {
        if (jLado != iLado) {
          prodVec.set(iLado, prodVec.get(iLado) * epsVec.get(jLado));
        }
      }

      prodVec.set(iLado, prodVec.get(iLado) * depsVec.get(iLado));
    }

    double soma = 0.0;
    for (int i = 0; i < prodVec.size(); i++) {
      soma = soma + prodVec.get(i);
    }

    double dW = Math.exp(cAlfa) * soma;
    // System.out.println(" ****************** dWx: " + dW);

     if (Double.isNaN(dW)) {

      System.out.println("Node: " + nodeAlfa.getLabel() + " dw x: " + dW);
    }

    return dW;

  }

  /** {@inheritDoc} 
   * */
  public double getPointWeight(IPoint3d x, MfreeNode center) {
    // double w = this.wCinf(x.getX(), x.getY(), center);
    double wk = this.wfCk(x.getX(), x.getY(), center);

    // System.out.println("
    // ***************************************************************** Node: "
    // + center.getLabel());
    // //System.out.println(" ****************** W: " + w);
    // System.out.println(" ****************** Wk: " + wk);

    return wk;
  }

  /** {@inheritDoc} 
   * */
  public IVector getPointWeightFirstDerivative(IPoint3d x, MfreeNode center) {
    double[] array = new double[3];

    array[0] = this.DPHI_SHEPARD_CINFR_dx(x.getX(), x.getY(), center);
    array[1] = this.DPHI_SHEPARD_CINFR_dy(x.getX(), x.getY(), center);

    // System.out.println(" ****************** dWx: " + array[0]);
    // System.out.println(" ****************** dWy: " + array[1]);

    IVector vec = new IVector(array);

    return vec;
  }

  /** {@inheritDoc} 
   * */
  public boolean isInside(IPoint3d x, IPoint3d center) {
    boolean isInside = false;

    ArrayList<IPoint3d> vertices = new ArrayList<IPoint3d>();
    ArrayList<MfreeNode> cloud = new ArrayList<MfreeNode>();
    MfreeNode c = new MfreeNode();

    for (int i = 0; i < this.nodesList.size(); i++) {

      IPoint3d n = this.nodesList.get(i).getPoint();

      if (n.getX() == center.getX() && n.getY() == center.getY()) {
        cloud = (ArrayList<MfreeNode>) this.nodesList.get(i).getNodeValues().get(Node.CLOUD);
        c = this.nodesList.get(i);
      }
    }

    if (!cloud.get(0).getLabel().equals(cloud.get(cloud.size() - 1).getLabel())) {
      // nuvem externa
      vertices.add(c.getPoint());
    }

    for (int i = 0; i < cloud.size(); i++) {
      vertices.add(cloud.get(i).getPoint());
    }

    //26.03.17 test to verify if this computationalgeometry method works 
    if (ComputationalGeometry.isPointInOrOnPolygon(x, vertices)) {

      isInside = true;

    } 
//      else {
//
//      for (int i = 0; i < vertices.size(); i++) {
//        if (x.getX() == vertices.get(i).getX() && x.getY() == vertices.get(i).getY()) {
//          isInside = true;
//        }
//
//        if (!cloud.get(0).getLabel().equals(cloud.get(cloud.size() - 1).getLabel())) {
//          // nuvem externa
//          if (x.getX() == center.getX() && x.getY() == center.getY()) {
//            isInside = true;
//          }
//        }
//      }
//
//    }

//     System.out.println(" ***************************** x X " + x.getX());
//     System.out.println(" ***************************** x Y " + x.getY());
//     System.out.println(" ***************************** center X " + center.getX());
//     System.out.println(" ***************************** center Y " + center.getY());
//     System.out.println(" ***************************** isInPoly " +
//     x.isPointInPolygon(vertices));
//     System.out.println(" ***************************** isInPoly2 " +
//     x.isPointInPolygon2(vertices));
//     System.out.println(" ***************************** isInside " +
//     isInside);
    // for (int i = 0; i < cloud.size(); i++) {
    // System.out.println(" ****** vertice " + (cloud.get(i).getLabel()));
    // }

    return isInside;
  }

  /** {@inheritDoc} 
   * */
  public IPoint3d getPointShift(IPoint3d x, MfreeNode center) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} 
   * */
  public double getRho() {
    // TODO Auto-generated method stub
    System.out.println(" getRho()");
    return 1.0;
  }

  /** {@inheritDoc} 
   * */
  public double getRhoX() {
    // TODO Auto-generated method stub
    System.out.println(" getRhoX()");
    return 10;
  }

  /** {@inheritDoc} 
   * */
  public double getRhoY() {
    // TODO Auto-generated method stub
    System.out.println(" getRhoY()");
    return 10;
  }

  /** {@inheritDoc} 
   * */
  public double getRhoZ() {
    // TODO Auto-generated method stub
    System.out.println(" getRhoZ()");
    return 10;
  }

  /** {@inheritDoc}
   * */
  public double getRho(int dir) {
    // TODO Auto-generated method stub
    System.out.println(" getRho()");
    return 10;
  }

  public ArrayList<MfreeNode> getNodesList() {
    return nodesList;
  }

  public void setNodesList(ArrayList<MfreeNode> nodesList) {
    this.nodesList = nodesList;
  }

}