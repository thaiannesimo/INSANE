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
package br.ufmg.dees.insane.xyzPlotJOGL.view;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.List;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.plotModel.Axis;
import br.ufmg.dees.insane.util.plotModel.ISequence;
import br.ufmg.dees.insane.util.plotModel.PlotModel;

/**
 * InsaneXYPlot.
 * @author Samuel Penna
 */
public class InsaneXYPlot {

	/**
	 * @param args args
	 */
	public static void main(String[] args) {

		//inits Desktop
		DesktopXYPlot frame = new DesktopXYPlot();
		frame.validate();

		//Centers the window
		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		Dimension frameSize = frame.getSize();
		if (frameSize.height > screenSize.height) {
			frameSize.height = screenSize.height;
		}
		if (frameSize.width > screenSize.width) {
			frameSize.width = screenSize.width;
		}
		frame.setLocation((screenSize.width - frameSize.width) / 2, (screenSize.height - frameSize.height) / 2);
		frame.setVisible(true);

		InternalInterfaceXYZPlotJOGL xyframe = new InternalInterfaceXYZPlotJOGL();
		xyframe.validate();
		InternalInterfaceXYZPlotJOGL frame1 = new InternalInterfaceXYZPlotJOGL();
		frame1.validate();
		InternalInterfaceXYZPlotJOGL frame2 = new InternalInterfaceXYZPlotJOGL();
		frame2.validate();
		InternalInterfaceXYZPlotJOGL frame3 = new InternalInterfaceXYZPlotJOGL();
		frame3.validate();
		InternalInterfaceXYZPlotJOGL frame4 = new InternalInterfaceXYZPlotJOGL();
		frame4.validate();
		InternalInterfaceXYZPlotJOGL frame5 = new InternalInterfaceXYZPlotJOGL();
		frame5.validate();
		InternalInterfaceXYZPlotJOGL frame6 = new InternalInterfaceXYZPlotJOGL();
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
//		IPoint3d pt4 = new IPoint3d(6.5, 5.0);
//		IPoint3d pt5 = new IPoint3d(7.0, 6.5);
//		IPoint3d pt6 = new IPoint3d(7.5, 7.3);
//		IPoint3d pt7 = new IPoint3d(8.0, 8.0);
//		IPoint3d pt8 = new IPoint3d(9.0, 8.0);
//		IPoint3d pt9 = new IPoint3d(10.0, 7.5);
//		IPoint3d pt10 = new IPoint3d(10.522222, 6.5555555);
//		IPoint3d pt11 = new IPoint3d(11.0, 5.5);
//		IPoint3d pt12 = new IPoint3d(11.5, 5.0);
//		IPoint3d pt13 = new IPoint3d(12.5, 4.5);
//		IPoint3d pt14 = new IPoint3d(13.0, 4.0);
//		IPoint3d pt15 = new IPoint3d(13.5, 3.5);

		List<IPoint3d> sequenceOne = new ArrayList<IPoint3d>();

		sequenceOne.add(pt1);
		sequenceOne.add(pt2);
		sequenceOne.add(pt3);
//		sequenceOne.add(pt4);
//		sequenceOne.add(pt6);
//		sequenceOne.add(pt7);
//		sequenceOne.add(pt8);
//		sequenceOne.add(pt9);
//		sequenceOne.add(pt10);
//		sequenceOne.add(pt11);
//		sequenceOne.add(pt12);
//		sequenceOne.add(pt13);
//		sequenceOne.add(pt14);
//		sequenceOne.add(pt15);

		IPoint3d inf1 = new IPoint3d(0.0, 0.0);
		IPoint3d sup1 = new IPoint3d(10.0, 10.0);
//
//		List<IPoint3d> sequenceTwo = new ArrayList<IPoint3d>();
//		sequenceTwo.add(pt1);
//		sequenceTwo.add(pt5);
//		sequenceTwo.add(pt15);
//
//
//		ISequence seqOne = new ISequence("sequence#1", sequenceOne, inf1, sup1);
//		ArrayList<ISequence> seqList = new ArrayList<ISequence>();
//
//		// adding a sequence
//		seqList.add(seqOne);
//		double cont = 0.5;
//		List<IPoint3d> sequence;
//		for (int i = 2; i <= 7; i++) {
//			IPoint3d p1 = new IPoint3d(1.0, 1.0);
//			IPoint3d p2 = new IPoint3d(2.5 - (cont * 0.1), 2.5 - (cont * 0.2));
//			IPoint3d p3 = new IPoint3d(5.0 - (cont * 0.1), 5.0 - (cont * 0.2));
//			IPoint3d p4 = new IPoint3d(6.5 - (cont * 0.1), 5.0 - (cont * 0.2));
//			//IPoint3d p5 = new IPoint3d(7.0,6.5-(cont*0.2));
//			IPoint3d p6 = new IPoint3d(7.5, 7.3 - (cont * 0.2));
//			IPoint3d p7 = new IPoint3d(8.0, 8.0 - (cont * 0.2));
//			IPoint3d p8 = new IPoint3d(9.0, 8.0 - (cont * 0.2));
//			IPoint3d p9 = new IPoint3d(10.0, 7.5 - (cont * 0.2));
//			IPoint3d p10 = new IPoint3d(10.5, 6.5 - (cont * 0.2));
//			IPoint3d p11 = new IPoint3d(11.0, 5.5 - (cont * 0.2));
//			IPoint3d p12 = new IPoint3d(11.5, 5.0 - (cont * 0.2));
//			IPoint3d p13 = new IPoint3d(12.5, 4.5 - (cont * 0.2));
//			IPoint3d p14 = new IPoint3d(13.0, 4.0 - (cont * 0.2));
//			IPoint3d p15 = new IPoint3d(13.5, 3.5 - (cont * 0.2));
//			cont++;
//			sequence = new ArrayList<IPoint3d>();
//			sequence.add(p1);
//			sequence.add(p2);
//			sequence.add(p3);
//			sequence.add(p4);
//			sequence.add(p6);
//			sequence.add(p7);
//			sequence.add(p8);
//			sequence.add(p9);
//			sequence.add(p10);
//			sequence.add(p11);
//			sequence.add(p12);
//			sequence.add(p13);
//			sequence.add(p14);
//			sequence.add(p15);
//			ISequence seq = new ISequence("sequence#" + i, sequence, inf1, sup1);
//			seqList.add(seq);
//		}

		PlotModel[] graphicTest = new PlotModel[10];
		ISequence seqOne = new ISequence("sequence#1", sequenceOne, inf1, sup1);
		ArrayList<ISequence> seqList = new ArrayList<ISequence>();
		seqList.add(seqOne);
		// adding a graphic
		graphicTest[0] = new PlotModel("XyPlot:", "Exemplos", axis, seqList);

		return graphicTest;
	}
	
//	/**
//	 * Creates sequence.
//	 * @return array of XYPlot
//	 */
//	private static PlotModel[] createSequence() {
//		// creating axis    
//		IPoint3d originX = new IPoint3d(1.0, 1.0);
//		IPoint3d endX = new IPoint3d(15.0, 1.0);
//		Axis xx = new Axis("Stress (uf/uc2)", originX, endX);
//		xx.setMainMark(1.0);
//		xx.setSecondaryMark(0.5);
//		
//
//		IPoint3d originY = new IPoint3d(1.0, 1.0);
//		IPoint3d endY = new IPoint3d(1.0, 9.0);
//		Axis yy = new Axis("Strain (mm/mm)", originY, endY);
//		yy.setMainMark(1.0);
//		yy.setSecondaryMark(0.5);
//		ArrayList<Axis> axis = new ArrayList<Axis>();
//
//		// adding axis
//		axis.add(xx);
//		axis.add(yy);
//
//		// creating sequence points
//		IPoint3d pt1 = new IPoint3d(1.0, 1.0);
//		IPoint3d pt2 = new IPoint3d(2.56666, 2.566666);
//		IPoint3d pt3 = new IPoint3d(5.0, 5.0);
//		IPoint3d pt4 = new IPoint3d(6.5, 5.0);
//		IPoint3d pt5 = new IPoint3d(7.0, 6.5);
//		IPoint3d pt6 = new IPoint3d(7.5, 7.3);
//		IPoint3d pt7 = new IPoint3d(8.0, 8.0);
//		IPoint3d pt8 = new IPoint3d(9.0, 8.0);
//		IPoint3d pt9 = new IPoint3d(10.0, 7.5);
//		IPoint3d pt10 = new IPoint3d(10.522222, 6.5555555);
//		IPoint3d pt11 = new IPoint3d(11.0, 5.5);
//		IPoint3d pt12 = new IPoint3d(11.5, 5.0);
//		IPoint3d pt13 = new IPoint3d(12.5, 4.5);
//		IPoint3d pt14 = new IPoint3d(13.0, 4.0);
//		IPoint3d pt15 = new IPoint3d(13.5, 3.5);
//
//		List<IPoint3d> sequenceOne = new ArrayList<IPoint3d>();
//
//		sequenceOne.add(pt1);
//		sequenceOne.add(pt2);
//		sequenceOne.add(pt3);
//		sequenceOne.add(pt4);
//		sequenceOne.add(pt6);
//		sequenceOne.add(pt7);
//		sequenceOne.add(pt8);
//		sequenceOne.add(pt9);
//		sequenceOne.add(pt10);
//		sequenceOne.add(pt11);
//		sequenceOne.add(pt12);
//		sequenceOne.add(pt13);
//		sequenceOne.add(pt14);
//		sequenceOne.add(pt15);
//
//		IPoint3d inf1 = new IPoint3d(0.0, 0.0);
//		IPoint3d sup1 = new IPoint3d(10.0, 10.0);
//
//		List<IPoint3d> sequenceTwo = new ArrayList<IPoint3d>();
//		sequenceTwo.add(pt1);
//		sequenceTwo.add(pt5);
//		sequenceTwo.add(pt15);
//
//
//		ISequence seqOne = new ISequence("sequence#1", sequenceOne, inf1, sup1);
//		ArrayList<ISequence> seqList = new ArrayList<ISequence>();
//
//		// adding a sequence
//		seqList.add(seqOne);
//		double cont = 0.5;
//		List<IPoint3d> sequence;
//		for (int i = 2; i <= 7; i++) {
//			IPoint3d p1 = new IPoint3d(1.0, 1.0);
//			IPoint3d p2 = new IPoint3d(2.5 - (cont * 0.1), 2.5 - (cont * 0.2));
//			IPoint3d p3 = new IPoint3d(5.0 - (cont * 0.1), 5.0 - (cont * 0.2));
//			IPoint3d p4 = new IPoint3d(6.5 - (cont * 0.1), 5.0 - (cont * 0.2));
//			//IPoint3d p5 = new IPoint3d(7.0,6.5-(cont*0.2));
//			IPoint3d p6 = new IPoint3d(7.5, 7.3 - (cont * 0.2));
//			IPoint3d p7 = new IPoint3d(8.0, 8.0 - (cont * 0.2));
//			IPoint3d p8 = new IPoint3d(9.0, 8.0 - (cont * 0.2));
//			IPoint3d p9 = new IPoint3d(10.0, 7.5 - (cont * 0.2));
//			IPoint3d p10 = new IPoint3d(10.5, 6.5 - (cont * 0.2));
//			IPoint3d p11 = new IPoint3d(11.0, 5.5 - (cont * 0.2));
//			IPoint3d p12 = new IPoint3d(11.5, 5.0 - (cont * 0.2));
//			IPoint3d p13 = new IPoint3d(12.5, 4.5 - (cont * 0.2));
//			IPoint3d p14 = new IPoint3d(13.0, 4.0 - (cont * 0.2));
//			IPoint3d p15 = new IPoint3d(13.5, 3.5 - (cont * 0.2));
//			cont++;
//			sequence = new ArrayList<IPoint3d>();
//			sequence.add(p1);
//			sequence.add(p2);
//			sequence.add(p3);
//			sequence.add(p4);
//			sequence.add(p6);
//			sequence.add(p7);
//			sequence.add(p8);
//			sequence.add(p9);
//			sequence.add(p10);
//			sequence.add(p11);
//			sequence.add(p12);
//			sequence.add(p13);
//			sequence.add(p14);
//			sequence.add(p15);
//			ISequence seq = new ISequence("sequence#" + i, sequence, inf1, sup1);
//			seqList.add(seq);
//		}
//
//		PlotModel[] graphicTest = new PlotModel[10];
//
//		// adding a graphic
//		graphicTest[0] = new PlotModel("XyPlot:", "Exemplos", axis, seqList);
//
//		return graphicTest;
//	}

	/**
	 * Creates model.
	 * @return XYPlot
	 */
	private static PlotModel createModel() {
		IPoint3d originX = new IPoint3d(1.0, 1.0);
		IPoint3d endX = new IPoint3d(8.0, 1.0);
		Axis x = new Axis("Strain (uc)", originX, endX);
		x.setMainMark(1.0);
		x.setSecondaryMark(0.5);

		IPoint3d originY = new IPoint3d(1.0, 1.0);
		IPoint3d endY = new IPoint3d(1.0, 8.0);
		Axis y = new Axis("Stress (uf/uc2)", originY, endY);
		y.setMainMark(1.0);
		y.setSecondaryMark(0.5);

		ArrayList<Axis> axisList = new ArrayList<Axis>();

		axisList.add(x);
		axisList.add(y);

		IPoint3d pt1 = new IPoint3d(1.0, 1.0);
		IPoint3d pt2 = new IPoint3d(2.0, 4.0);
		IPoint3d pt3 = new IPoint3d(3.0, 4.0);
		IPoint3d pt4 = new IPoint3d(4.0, 5.5);
		IPoint3d pt6 = new IPoint3d(6.0, 5.0);
		IPoint3d pt7 = new IPoint3d(7.0, 4.0);
		List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();
		pointsListOne.add(pt1);
		pointsListOne.add(pt2);
		pointsListOne.add(pt3);
		pointsListOne.add(pt4);
		pointsListOne.add(pt6);
		pointsListOne.add(pt7);
		List<IPoint3d> pointsListTwo = new ArrayList<IPoint3d>();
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
	 * @return XYPlot.
	 */
	private static PlotModel createPolynomium() {
		IPoint3d originX = new IPoint3d(-4, 0);
		IPoint3d endX = new IPoint3d(6, 0);
		Axis x = new Axis("Strain (uc)", originX, endX);
		x.setMainMark(1.0);
		x.setSecondaryMark(0.5);

		IPoint3d originY = new IPoint3d(0, -10.0);
		IPoint3d endY = new IPoint3d(0, 10.0);
		Axis y = new Axis("Stress (uf/uc2)", originY, endY);
		y.setMainMark(1.0);
		y.setSecondaryMark(0.5);

		ArrayList<Axis> axisList = new ArrayList<Axis>();

		axisList.add(x);
		axisList.add(y);

		double fx = 0;
		double j = -3;

		List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();

		for (int i = 0; i < 225; i++) {
			fx = (j * j * j) + (j * j) - 5 * j - 5;
			IPoint3d pt = new IPoint3d(j, fx);
			j += 0.025;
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
	 * @return XYPlot
	 */
	private static PlotModel createPolynomiumTwo() {
		IPoint3d originX = new IPoint3d(-5, 0);
		IPoint3d endX = new IPoint3d(5, 0);
		Axis x = new Axis("Strain (uc)", originX, endX);
		x.setMainMark(1.0);
		x.setSecondaryMark(0.5);

		IPoint3d originY = new IPoint3d(0, -10.0);
		IPoint3d endY = new IPoint3d(0, 14.0);
		Axis y = new Axis("Stress (uf/uc2)", originY, endY);
		y.setMainMark(1.0);
		y.setSecondaryMark(0.5);

		ArrayList<Axis> axisList = new ArrayList<Axis>();

		axisList.add(x);
		axisList.add(y);

		double fx = 0;
		double j = -2.2;

		List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();

		for (int i = 0; i < 90; i++) {
			fx = (j * j * j * j * j) + (j * j) - 5 * (j * j * j);
			IPoint3d pt = new IPoint3d(j, fx);
			j += 0.05;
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
	 * @return PlotModel
	 */
	private static PlotModel createTrigonTwo() {
		IPoint3d originX = new IPoint3d(-10, 0);
		IPoint3d endX = new IPoint3d(11, 0);
		Axis x = new Axis("Strain (uc)", originX, endX);
		x.setMainMark(1.0);
		x.setSecondaryMark(0.5);

		IPoint3d originY = new IPoint3d(0, -5.0);
		IPoint3d endY = new IPoint3d(0, 5.0);
		Axis y = new Axis("Stress (uf/uc2)", originY, endY);
		y.setMainMark(1.0);
		y.setSecondaryMark(0.5);

		ArrayList<Axis> axisList = new ArrayList<Axis>();

		axisList.add(x);
		axisList.add(y);

		double fx1 = 0;
		double fx2 = 0;
		double j = -10;

		List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();
		List<IPoint3d> pointsListTwo = new ArrayList<IPoint3d>();

		for (int i = 0; i < 100; i++) {
			fx1 = Math.sin(j);
			fx2 = Math.cos(j);
			IPoint3d pt1 = new IPoint3d(j, fx1);
			IPoint3d pt2 = new IPoint3d(j, fx2);
			j += 0.2;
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
	 * @return PlotModel
	 */
	private static PlotModel createTrigon() {
		IPoint3d originX = new IPoint3d(-10, 0);
		IPoint3d endX = new IPoint3d(8, 0);
		Axis x = new Axis("Strain (uc)", originX, endX);
		x.setMainMark(1.0);
		x.setSecondaryMark(0.5);

		IPoint3d originY = new IPoint3d(0, -5.0);
		IPoint3d endY = new IPoint3d(0, 5.0);
		Axis y = new Axis("Stress (uf/uc2)", originY, endY);
		y.setMainMark(1.0);
		y.setSecondaryMark(0.5);

		ArrayList<Axis> axisList = new ArrayList<Axis>();

		axisList.add(x);
		axisList.add(y);

		double fx = 0;
		double j = -10;

		List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();

		for (int i = 0; i < 90; i++) {
			fx = 2 * Math.sin(j) + Math.cos(2 * j);
			IPoint3d pt = new IPoint3d(j, fx);
			j += 0.2;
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
	 * @return PlotModel
	 */
	private static PlotModel nonLinear() {
		IPoint3d originX = new IPoint3d(0, 0);
		IPoint3d endX = new IPoint3d(2, 0);
		Axis x = new Axis("Strain (uc)", originX, endX);
		x.setMainMark(0.1);
		x.setSecondaryMark(0.05);

		IPoint3d originY = new IPoint3d(0, 0);
		IPoint3d endY = new IPoint3d(0, 1.5);
		Axis y = new Axis("Stress (uf/uc2)", originY, endY);
		y.setMainMark(0.1);
		y.setSecondaryMark(0.05);

		ArrayList<Axis> axisList = new ArrayList<Axis>();

		axisList.add(x);
		axisList.add(y);

		double fx = 0;
		double fx2 = 0;
		double fx3 = 0;
		double fx4 = 0;
		double fx5 = 0;
		double fx6 = 0;
		double fx7 = 0;
		double j = 0;

		List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();
		List<IPoint3d> pointsListTwo = new ArrayList<IPoint3d>();
		List<IPoint3d> pointsListThree = new ArrayList<IPoint3d>();
		List<IPoint3d> pointsListFour = new ArrayList<IPoint3d>();
		List<IPoint3d> pointsListFive = new ArrayList<IPoint3d>();
		List<IPoint3d> pointsListSix = new ArrayList<IPoint3d>();
		List<IPoint3d> pointsListSeven = new ArrayList<IPoint3d>();

		for (int i = 0; i < 20; i++) {
			fx = Math.pow(j, 0.5);
			IPoint3d pt = new IPoint3d(j, fx);
			pointsListOne.add(pt);

			fx2 = Math.pow(j, 0.5) * 0.1;
			IPoint3d pt2 = new IPoint3d(j, fx2);
			pointsListTwo.add(pt2);

			fx3 = Math.pow(j, 0.5) * 0.2;
			IPoint3d pt3 = new IPoint3d(j, fx3);
			pointsListThree.add(pt3);

			fx4 = Math.pow(j, 0.5) * 0.3;
			IPoint3d pt4 = new IPoint3d(j, fx4);
			pointsListFour.add(pt4);

			fx5 = Math.pow(j, 0.5) * 0.4;
			IPoint3d pt5 = new IPoint3d(j, fx5);
			pointsListFive.add(pt5);

			fx6 = Math.pow(j, 0.5) * 0.5;
			IPoint3d pt6 = new IPoint3d(j, fx6);
			pointsListSix.add(pt6);

			fx7 = Math.pow(j, 0.5) * 0.6;
			IPoint3d pt7 = new IPoint3d(j, fx7);

			pointsListSeven.add(pt7);

			j += 0.1;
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
