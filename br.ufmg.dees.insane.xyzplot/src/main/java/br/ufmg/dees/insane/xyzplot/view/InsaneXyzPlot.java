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

package br.ufmg.dees.insane.xyzplot.view;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.plotmodel.Axis;
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.plotmodel.PlotModel;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.List;

/**
 * InsaneXYPlot.
 * 
 * @author Samuel Penna
 */
public class InsaneXyzPlot {

  /**
   * Main method.
   * @param args args.
   */
  public static void main(String[] args) {

    // inits Desktop
    DesktopXyzPlot frame = new DesktopXyzPlot();
    frame.validate();

    // Centers the window
    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    Dimension frameSize = frame.getSize();
    if (frameSize.height > screenSize.height) {
      frameSize.height = screenSize.height;
    }
    if (frameSize.width > screenSize.width) {
      frameSize.width = screenSize.width;
    }
    frame.setLocation((screenSize.width - frameSize.width) / 2,
        (screenSize.height - frameSize.height) / 2);
    frame.setVisible(true);

    InternalInterfaceXyzPlot xyframe = new InternalInterfaceXyzPlot();
    xyframe.validate();
    InternalInterfaceXyzPlot frame1 = new InternalInterfaceXyzPlot();
    frame1.validate();
    InternalInterfaceXyzPlot frame2 = new InternalInterfaceXyzPlot();
    frame2.validate();
    InternalInterfaceXyzPlot frame3 = new InternalInterfaceXyzPlot();
    frame3.validate();
    InternalInterfaceXyzPlot frame4 = new InternalInterfaceXyzPlot();
    frame4.validate();
    InternalInterfaceXyzPlot frame5 = new InternalInterfaceXyzPlot();
    frame5.validate();
    InternalInterfaceXyzPlot frame6 = new InternalInterfaceXyzPlot();
    frame6.validate();

    xyframe.setPlotModel(createSequence()[0]);
    frame1.setPlotModel(createModel());
    frame2.setPlotModel(createPolynomium());
    frame3.setPlotModel(createPolynomiumTwo());
    frame4.setPlotModel(createTrigon());
    frame5.setPlotModel(createTrigonTwo());
    frame6.setPlotModel(nonLinear());
    xyframe.show();
    frame1.show();
    frame2.show();
    frame3.show();
    frame4.show();
    frame5.show();
    frame6.show();

    frame.addInternalFrame(xyframe);
    frame.addInternalFrame(frame1);
    frame.addInternalFrame(frame2);
    frame.addInternalFrame(frame3);
    frame.addInternalFrame(frame4);
    frame.addInternalFrame(frame5);
    frame.addInternalFrame(frame6);

    frame.setVisible(true);

  }

  /**
   * Creates sequence.
   * 
   * @return array of XYPlot
   */
  private static PlotModel[] createSequence() {
    // creating axis
    IPoint3d originX = new IPoint3d(0.0, 0.0);
    IPoint3d endX = new IPoint3d(0.01, 0.0000);
    Axis xx = new Axis("Stress (uf/uc2)", originX, endX);
    xx.setMainMark(0.00001);
    xx.setSecondaryMark(0.000005);

    IPoint3d originY = new IPoint3d(0.0, 0.0);
    IPoint3d endY = new IPoint3d(0.0, 0.01);
    Axis yy = new Axis("Strain (mm/mm)", originY, endY);
    yy.setMainMark(0.00001);
    yy.setSecondaryMark(0.000005);
    ArrayList<Axis> axis = new ArrayList<Axis>();

    // adding axis
    axis.add(xx);
    axis.add(yy);

    // creating sequence points
    IPoint3d pt1 = new IPoint3d(0.0, 0.0);
    IPoint3d pt2 = new IPoint3d(0.01, 0.01);
    IPoint3d pt3 = new IPoint3d(0.02, 0.02);
    // IPoint3d pt4 = new IPoint3d(6.5, 5.0);
    // IPoint3d pt5 = new IPoint3d(7.0, 6.5);
    // IPoint3d pt6 = new IPoint3d(7.5, 7.3);
    // IPoint3d pt7 = new IPoint3d(8.0, 8.0);
    // IPoint3d pt8 = new IPoint3d(9.0, 8.0);
    // IPoint3d pt9 = new IPoint3d(10.0, 7.5);
    // IPoint3d pt10 = new IPoint3d(10.522222, 6.5555555);
    // IPoint3d pt11 = new IPoint3d(11.0, 5.5);
    // IPoint3d pt12 = new IPoint3d(11.5, 5.0);
    // IPoint3d pt13 = new IPoint3d(12.5, 4.5);
    // IPoint3d pt14 = new IPoint3d(13.0, 4.0);
    // IPoint3d pt15 = new IPoint3d(13.5, 3.5);

    ArrayList<IPoint3d> sequenceOne = new ArrayList<IPoint3d>();

    sequenceOne.add(pt1);
    sequenceOne.add(pt2);
    sequenceOne.add(pt3);
    // sequenceOne.add(pt4);
    // sequenceOne.add(pt6);
    // sequenceOne.add(pt7);
    // sequenceOne.add(pt8);
    // sequenceOne.add(pt9);
    // sequenceOne.add(pt10);
    // sequenceOne.add(pt11);
    // sequenceOne.add(pt12);
    // sequenceOne.add(pt13);
    // sequenceOne.add(pt14);
    // sequenceOne.add(pt15);

    IPoint3d inf1 = new IPoint3d(0.0, 0.0);
    IPoint3d sup1 = new IPoint3d(10.0, 10.0);
    //
    // ArrayList<IPoint3d> sequenceTwo = new ArrayList<IPoint3d>();
    // sequenceTwo.add(pt1);
    // sequenceTwo.add(pt5);
    // sequenceTwo.add(pt15);
    //
    //
    // ISequence seqOne = new ISequence("sequence#1", sequenceOne, inf1, sup1);
    // ArrayList<ISequence> seqList = new ArrayList<ISequence>();
    //
    // // adding a sequence
    // seqList.add(seqOne);
    // double cont = 0.5;
    // ArrayList<IPoint3d> sequence;
    // for (int i = 2; i <= 7; i++) {
    // IPoint3d p1 = new IPoint3d(1.0, 1.0);
    // IPoint3d p2 = new IPoint3d(2.5 - (cont * 0.1), 2.5 - (cont * 0.2));
    // IPoint3d p3 = new IPoint3d(5.0 - (cont * 0.1), 5.0 - (cont * 0.2));
    // IPoint3d p4 = new IPoint3d(6.5 - (cont * 0.1), 5.0 - (cont * 0.2));
    // //IPoint3d p5 = new IPoint3d(7.0,6.5-(cont*0.2));
    // IPoint3d p6 = new IPoint3d(7.5, 7.3 - (cont * 0.2));
    // IPoint3d p7 = new IPoint3d(8.0, 8.0 - (cont * 0.2));
    // IPoint3d p8 = new IPoint3d(9.0, 8.0 - (cont * 0.2));
    // IPoint3d p9 = new IPoint3d(10.0, 7.5 - (cont * 0.2));
    // IPoint3d p10 = new IPoint3d(10.5, 6.5 - (cont * 0.2));
    // IPoint3d p11 = new IPoint3d(11.0, 5.5 - (cont * 0.2));
    // IPoint3d p12 = new IPoint3d(11.5, 5.0 - (cont * 0.2));
    // IPoint3d p13 = new IPoint3d(12.5, 4.5 - (cont * 0.2));
    // IPoint3d p14 = new IPoint3d(13.0, 4.0 - (cont * 0.2));
    // IPoint3d p15 = new IPoint3d(13.5, 3.5 - (cont * 0.2));
    // cont++;
    // sequence = new ArrayList<IPoint3d>();
    // sequence.add(p1);
    // sequence.add(p2);
    // sequence.add(p3);
    // sequence.add(p4);
    // sequence.add(p6);
    // sequence.add(p7);
    // sequence.add(p8);
    // sequence.add(p9);
    // sequence.add(p10);
    // sequence.add(p11);
    // sequence.add(p12);
    // sequence.add(p13);
    // sequence.add(p14);
    // sequence.add(p15);
    // ISequence seq = new ISequence("sequence#" + i, sequence, inf1, sup1);
    // seqList.add(seq);
    // }

    PlotModel[] graphicTest = new PlotModel[10];
    ISequence seqOne = new ISequence("sequence#1", sequenceOne, inf1, sup1);
    ArrayList<ISequence> seqList = new ArrayList<ISequence>();
    seqList.add(seqOne);
    // adding a graphic
    graphicTest[0] = new PlotModel("XyPlot:", "Exemplos", axis, seqList);

    return graphicTest;
  }

  // /**
  // * Creates sequence.
  // * @return array of XYPlot
  // */
  // private static PlotModel[] createSequence() {
  // // creating axis
  // IPoint3d originX = new IPoint3d(1.0, 1.0);
  // IPoint3d endX = new IPoint3d(15.0, 1.0);
  // Axis xx = new Axis("Stress (uf/uc2)", originX, endX);
  // xx.setMainMark(1.0);
  // xx.setSecondaryMark(0.5);
  //
  //
  // IPoint3d originY = new IPoint3d(1.0, 1.0);
  // IPoint3d endY = new IPoint3d(1.0, 9.0);
  // Axis yy = new Axis("Strain (mm/mm)", originY, endY);
  // yy.setMainMark(1.0);
  // yy.setSecondaryMark(0.5);
  // ArrayList<Axis> axis = new ArrayList<Axis>();
  //
  // // adding axis
  // axis.add(xx);
  // axis.add(yy);
  //
  // // creating sequence points
  // IPoint3d pt1 = new IPoint3d(1.0, 1.0);
  // IPoint3d pt2 = new IPoint3d(2.56666, 2.566666);
  // IPoint3d pt3 = new IPoint3d(5.0, 5.0);
  // IPoint3d pt4 = new IPoint3d(6.5, 5.0);
  // IPoint3d pt5 = new IPoint3d(7.0, 6.5);
  // IPoint3d pt6 = new IPoint3d(7.5, 7.3);
  // IPoint3d pt7 = new IPoint3d(8.0, 8.0);
  // IPoint3d pt8 = new IPoint3d(9.0, 8.0);
  // IPoint3d pt9 = new IPoint3d(10.0, 7.5);
  // IPoint3d pt10 = new IPoint3d(10.522222, 6.5555555);
  // IPoint3d pt11 = new IPoint3d(11.0, 5.5);
  // IPoint3d pt12 = new IPoint3d(11.5, 5.0);
  // IPoint3d pt13 = new IPoint3d(12.5, 4.5);
  // IPoint3d pt14 = new IPoint3d(13.0, 4.0);
  // IPoint3d pt15 = new IPoint3d(13.5, 3.5);
  //
  // ArrayList<IPoint3d> sequenceOne = new ArrayList<IPoint3d>();
  //
  // sequenceOne.add(pt1);
  // sequenceOne.add(pt2);
  // sequenceOne.add(pt3);
  // sequenceOne.add(pt4);
  // sequenceOne.add(pt6);
  // sequenceOne.add(pt7);
  // sequenceOne.add(pt8);
  // sequenceOne.add(pt9);
  // sequenceOne.add(pt10);
  // sequenceOne.add(pt11);
  // sequenceOne.add(pt12);
  // sequenceOne.add(pt13);
  // sequenceOne.add(pt14);
  // sequenceOne.add(pt15);
  //
  // IPoint3d inf1 = new IPoint3d(0.0, 0.0);
  // IPoint3d sup1 = new IPoint3d(10.0, 10.0);
  //
  // ArrayList<IPoint3d> sequenceTwo = new ArrayList<IPoint3d>();
  // sequenceTwo.add(pt1);
  // sequenceTwo.add(pt5);
  // sequenceTwo.add(pt15);
  //
  //
  // ISequence seqOne = new ISequence("sequence#1", sequenceOne, inf1, sup1);
  // ArrayList<ISequence> seqList = new ArrayList<ISequence>();
  //
  // // adding a sequence
  // seqList.add(seqOne);
  // double cont = 0.5;
  // ArrayList<IPoint3d> sequence;
  // for (int i = 2; i <= 7; i++) {
  // IPoint3d p1 = new IPoint3d(1.0, 1.0);
  // IPoint3d p2 = new IPoint3d(2.5 - (cont * 0.1), 2.5 - (cont * 0.2));
  // IPoint3d p3 = new IPoint3d(5.0 - (cont * 0.1), 5.0 - (cont * 0.2));
  // IPoint3d p4 = new IPoint3d(6.5 - (cont * 0.1), 5.0 - (cont * 0.2));
  // //IPoint3d p5 = new IPoint3d(7.0,6.5-(cont*0.2));
  // IPoint3d p6 = new IPoint3d(7.5, 7.3 - (cont * 0.2));
  // IPoint3d p7 = new IPoint3d(8.0, 8.0 - (cont * 0.2));
  // IPoint3d p8 = new IPoint3d(9.0, 8.0 - (cont * 0.2));
  // IPoint3d p9 = new IPoint3d(10.0, 7.5 - (cont * 0.2));
  // IPoint3d p10 = new IPoint3d(10.5, 6.5 - (cont * 0.2));
  // IPoint3d p11 = new IPoint3d(11.0, 5.5 - (cont * 0.2));
  // IPoint3d p12 = new IPoint3d(11.5, 5.0 - (cont * 0.2));
  // IPoint3d p13 = new IPoint3d(12.5, 4.5 - (cont * 0.2));
  // IPoint3d p14 = new IPoint3d(13.0, 4.0 - (cont * 0.2));
  // IPoint3d p15 = new IPoint3d(13.5, 3.5 - (cont * 0.2));
  // cont++;
  // sequence = new ArrayList<IPoint3d>();
  // sequence.add(p1);
  // sequence.add(p2);
  // sequence.add(p3);
  // sequence.add(p4);
  // sequence.add(p6);
  // sequence.add(p7);
  // sequence.add(p8);
  // sequence.add(p9);
  // sequence.add(p10);
  // sequence.add(p11);
  // sequence.add(p12);
  // sequence.add(p13);
  // sequence.add(p14);
  // sequence.add(p15);
  // ISequence seq = new ISequence("sequence#" + i, sequence, inf1, sup1);
  // seqList.add(seq);
  // }
  //
  // PlotModel[] graphicTest = new PlotModel[10];
  //
  // // adding a graphic
  // graphicTest[0] = new PlotModel("XyPlot:", "Exemplos", axis, seqList);
  //
  // return graphicTest;
  // }

  /**
   * Creates model.
   * 
   * @return XYPlot
   */
  private static PlotModel createModel() {
    IPoint3d originX = new IPoint3d(1.0, 1.0);
    IPoint3d endX = new IPoint3d(8.0, 1.0);
    Axis xaxis = new Axis("Strain (uc)", originX, endX);
    xaxis.setMainMark(1.0);
    xaxis.setSecondaryMark(0.5);

    IPoint3d originY = new IPoint3d(1.0, 1.0);
    IPoint3d endY = new IPoint3d(1.0, 8.0);
    Axis yaxis = new Axis("Stress (uf/uc2)", originY, endY);
    yaxis.setMainMark(1.0);
    yaxis.setSecondaryMark(0.5);

    ArrayList<Axis> axisList = new ArrayList<Axis>();

    axisList.add(xaxis);
    axisList.add(yaxis);

    IPoint3d pt1 = new IPoint3d(1.0, 1.0);
    IPoint3d pt2 = new IPoint3d(2.0, 4.0);
    IPoint3d pt3 = new IPoint3d(3.0, 4.0);
    IPoint3d pt4 = new IPoint3d(4.0, 5.5);
    IPoint3d pt6 = new IPoint3d(6.0, 5.0);
    IPoint3d pt7 = new IPoint3d(7.0, 4.0);
    ArrayList<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();
    pointsListOne.add(pt1);
    pointsListOne.add(pt2);
    pointsListOne.add(pt3);
    pointsListOne.add(pt4);
    pointsListOne.add(pt6);
    pointsListOne.add(pt7);
    ArrayList<IPoint3d> pointsListTwo = new ArrayList<IPoint3d>();
    pointsListTwo.add(pt1);
    pointsListTwo.add(pt4);
    pointsListTwo.add(pt7);

    IPoint3d inf2 = new IPoint3d(pt1.getX(), pt1.getY());
    IPoint3d sup2 = new IPoint3d(pt7.getX(), pt7.getY());
    IPoint3d inf1 = new IPoint3d(0.0, 0.0);
    IPoint3d sup1 = new IPoint3d(10.0, 10.0);

    ISequence sequenceOne = new ISequence("seq#1", pointsListOne, inf1, sup1);
    ISequence sequenceTwo = new ISequence("seq#2", pointsListTwo, inf2, sup2);

    ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

    sequenceList.add(sequenceOne);
    sequenceList.add(sequenceTwo);

    PlotModel graphicTest = new PlotModel("XyPlot:", "Examples", axisList, sequenceList);

    return graphicTest;

  }

  /**
   * Creates polynomium.
   * 
   * @return XYPlot.
   */
  private static PlotModel createPolynomium() {
    IPoint3d originX = new IPoint3d(-4, 0);
    IPoint3d endX = new IPoint3d(6, 0);
    Axis xaxis = new Axis("Strain (uc)", originX, endX);
    xaxis.setMainMark(1.0);
    xaxis.setSecondaryMark(0.5);

    IPoint3d originY = new IPoint3d(0, -10.0);
    IPoint3d endY = new IPoint3d(0, 10.0);
    Axis yaxis = new Axis("Stress (uf/uc2)", originY, endY);
    yaxis.setMainMark(1.0);
    yaxis.setSecondaryMark(0.5);

    ArrayList<Axis> axisList = new ArrayList<Axis>();

    axisList.add(xaxis);
    axisList.add(yaxis);

    double fx = 0;
    double cont = -3;

    ArrayList<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();

    for (int i = 0; i < 225; i++) {
      fx = (cont * cont * cont) + (cont * cont) - 5 * cont - 5;
      IPoint3d pt = new IPoint3d(cont, fx);
      cont += 0.025;
      pointsListOne.add(pt);

    }

    IPoint3d inf1 = new IPoint3d(0.0, 0.0);
    IPoint3d sup1 = new IPoint3d(10.0, 10.0);

    ISequence sequenceOne = new ISequence("seq#1", pointsListOne, inf1, sup1);

    ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

    sequenceList.add(sequenceOne);

    PlotModel graphicTest = new PlotModel("XyPlot:", "Examples", axisList, sequenceList);

    return graphicTest;

  }

  /**
   * Creates polynomium.
   * 
   * @return XYPlot
   */
  private static PlotModel createPolynomiumTwo() {
    IPoint3d originX = new IPoint3d(-5, 0);
    IPoint3d endX = new IPoint3d(5, 0);
    Axis xaxis = new Axis("Strain (uc)", originX, endX);
    xaxis.setMainMark(1.0);
    xaxis.setSecondaryMark(0.5);

    IPoint3d originY = new IPoint3d(0, -10.0);
    IPoint3d endY = new IPoint3d(0, 14.0);
    Axis yaxis = new Axis("Stress (uf/uc2)", originY, endY);
    yaxis.setMainMark(1.0);
    yaxis.setSecondaryMark(0.5);

    ArrayList<Axis> axisList = new ArrayList<Axis>();

    axisList.add(xaxis);
    axisList.add(yaxis);

    double fx = 0;
    double cont = -2.2;

    ArrayList<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();

    for (int i = 0; i < 90; i++) {
      fx = (cont * cont * cont * cont * cont) + (cont * cont) - 5 * (cont * cont * cont);
      IPoint3d pt = new IPoint3d(cont, fx);
      cont += 0.05;
      pointsListOne.add(pt);

    }

    IPoint3d inf1 = new IPoint3d(0.0, 0.0);
    IPoint3d sup1 = new IPoint3d(10.0, 10.0);

    ISequence sequenceOne = new ISequence("seq#1", pointsListOne, inf1, sup1);

    ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

    sequenceList.add(sequenceOne);

    PlotModel graphicTest = new PlotModel("PlotModel:", "Examples", axisList, sequenceList);

    return graphicTest;

  }

  /**
   * Creates Trigon.
   * 
   * @return PlotModel
   */
  private static PlotModel createTrigonTwo() {
    IPoint3d originX = new IPoint3d(-10, 0);
    IPoint3d endX = new IPoint3d(11, 0);
    Axis xaxis = new Axis("Strain (uc)", originX, endX);
    xaxis.setMainMark(1.0);
    xaxis.setSecondaryMark(0.5);

    IPoint3d originY = new IPoint3d(0, -5.0);
    IPoint3d endY = new IPoint3d(0, 5.0);
    Axis yaxis = new Axis("Stress (uf/uc2)", originY, endY);
    yaxis.setMainMark(1.0);
    yaxis.setSecondaryMark(0.5);

    ArrayList<Axis> axisList = new ArrayList<Axis>();

    axisList.add(xaxis);
    axisList.add(yaxis);

    double fx1 = 0;
    double fx2 = 0;
    double aux = -10;

    ArrayList<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();
    ArrayList<IPoint3d> pointsListTwo = new ArrayList<IPoint3d>();

    for (int i = 0; i < 100; i++) {
      fx1 = Math.sin(aux);
      fx2 = Math.cos(aux);
      IPoint3d pt1 = new IPoint3d(aux, fx1);
      IPoint3d pt2 = new IPoint3d(aux, fx2);
      aux += 0.2;
      pointsListOne.add(pt1);
      pointsListTwo.add(pt2);

    }

    IPoint3d inf1 = new IPoint3d(0.0, 0.0);
    IPoint3d sup1 = new IPoint3d(10.0, 10.0);

    ISequence sequenceOne = new ISequence("seq#1", pointsListOne, inf1, sup1);
    ISequence sequenceTwo = new ISequence("seq#1", pointsListTwo, inf1, sup1);

    ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

    sequenceList.add(sequenceOne);
    sequenceList.add(sequenceTwo);

    PlotModel graphicTest = new PlotModel("PlotModel:", "Examples", axisList, sequenceList);

    return graphicTest;

  }

  /**
   * Creates Trigon.
   * 
   * @return PlotModel
   */
  private static PlotModel createTrigon() {
    IPoint3d originX = new IPoint3d(-10, 0);
    IPoint3d endX = new IPoint3d(8, 0);
    Axis xaxis = new Axis("Strain (uc)", originX, endX);
    xaxis.setMainMark(1.0);
    xaxis.setSecondaryMark(0.5);

    IPoint3d originY = new IPoint3d(0, -5.0);
    IPoint3d endY = new IPoint3d(0, 5.0);
    Axis yaxis = new Axis("Stress (uf/uc2)", originY, endY);
    yaxis.setMainMark(1.0);
    yaxis.setSecondaryMark(0.5);

    ArrayList<Axis> axisList = new ArrayList<Axis>();

    axisList.add(xaxis);
    axisList.add(yaxis);

    double fx = 0;
    double aux = -10;

    ArrayList<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();

    for (int i = 0; i < 90; i++) {
      fx = 2 * Math.sin(aux) + Math.cos(2 * aux);
      IPoint3d pt = new IPoint3d(aux, fx);
      aux += 0.2;
      pointsListOne.add(pt);

    }

    IPoint3d inf1 = new IPoint3d(0.0, 0.0);
    IPoint3d sup1 = new IPoint3d(10.0, 10.0);

    ISequence sequenceOne = new ISequence("seq#1", pointsListOne, inf1, sup1);

    ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

    sequenceList.add(sequenceOne);

    PlotModel graphicTest = new PlotModel("PlotModel:", "Examples", axisList, sequenceList);

    return graphicTest;

  }

  /**
   * Creates non linear.
   * 
   * @return PlotModel
   */
  private static PlotModel nonLinear() {
    IPoint3d originX = new IPoint3d(0, 0);
    IPoint3d endX = new IPoint3d(2, 0);
    Axis xaxis = new Axis("Strain (uc)", originX, endX);
    xaxis.setMainMark(0.1);
    xaxis.setSecondaryMark(0.05);

    IPoint3d originY = new IPoint3d(0, 0);
    IPoint3d endY = new IPoint3d(0, 1.5);
    Axis yaxis = new Axis("Stress (uf/uc2)", originY, endY);
    yaxis.setMainMark(0.1);
    yaxis.setSecondaryMark(0.05);

    ArrayList<Axis> axisList = new ArrayList<Axis>();

    axisList.add(xaxis);
    axisList.add(yaxis);

    double fx = 0;
    double fx2 = 0;
    double fx3 = 0;
    double fx4 = 0;
    double fx5 = 0;
    double fx6 = 0;
    double fx7 = 0;
    double aux = 0;

    ArrayList<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();
    ArrayList<IPoint3d> pointsListTwo = new ArrayList<IPoint3d>();
    ArrayList<IPoint3d> pointsListThree = new ArrayList<IPoint3d>();
    ArrayList<IPoint3d> pointsListFour = new ArrayList<IPoint3d>();
    ArrayList<IPoint3d> pointsListFive = new ArrayList<IPoint3d>();
    ArrayList<IPoint3d> pointsListSix = new ArrayList<IPoint3d>();
    ArrayList<IPoint3d> pointsListSeven = new ArrayList<IPoint3d>();

    for (int i = 0; i < 20; i++) {
      fx = Math.pow(aux, 0.5);
      IPoint3d pt = new IPoint3d(aux, fx);
      pointsListOne.add(pt);

      fx2 = Math.pow(aux, 0.5) * 0.1;
      IPoint3d pt2 = new IPoint3d(aux, fx2);
      pointsListTwo.add(pt2);

      fx3 = Math.pow(aux, 0.5) * 0.2;
      IPoint3d pt3 = new IPoint3d(aux, fx3);
      pointsListThree.add(pt3);

      fx4 = Math.pow(aux, 0.5) * 0.3;
      IPoint3d pt4 = new IPoint3d(aux, fx4);
      pointsListFour.add(pt4);

      fx5 = Math.pow(aux, 0.5) * 0.4;
      IPoint3d pt5 = new IPoint3d(aux, fx5);
      pointsListFive.add(pt5);

      fx6 = Math.pow(aux, 0.5) * 0.5;
      IPoint3d pt6 = new IPoint3d(aux, fx6);
      pointsListSix.add(pt6);

      fx7 = Math.pow(aux, 0.5) * 0.6;
      IPoint3d pt7 = new IPoint3d(aux, fx7);

      pointsListSeven.add(pt7);

      aux += 0.1;
    }

    IPoint3d inf1 = new IPoint3d(0.0, 0.0);
    IPoint3d sup1 = new IPoint3d(10.0, 10.0);

    ISequence sequenceOne = new ISequence("seq#1", pointsListOne, inf1, sup1);

    ISequence sequenceTwo = new ISequence("seq#1", pointsListTwo, inf1, sup1);

    ISequence sequenceThree = new ISequence("seq#1", pointsListThree, inf1, sup1);

    ISequence sequenceFour = new ISequence("seq#1", pointsListFour, inf1, sup1);

    ISequence sequenceFive = new ISequence("seq#1", pointsListFive, inf1, sup1);

    ISequence sequenceSix = new ISequence("seq#1", pointsListSix, inf1, sup1);

    ISequence sequenceSeven = new ISequence("seq#1", pointsListSeven, inf1, sup1);

    ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

    sequenceList.add(sequenceOne);
    sequenceList.add(sequenceTwo);
    sequenceList.add(sequenceThree);
    sequenceList.add(sequenceFour);
    sequenceList.add(sequenceFive);
    sequenceList.add(sequenceSix);
    sequenceList.add(sequenceSeven);

    PlotModel graphicTest = new PlotModel("PlotModel:", "Examples", axisList, sequenceList);

    return graphicTest;

  }

}
