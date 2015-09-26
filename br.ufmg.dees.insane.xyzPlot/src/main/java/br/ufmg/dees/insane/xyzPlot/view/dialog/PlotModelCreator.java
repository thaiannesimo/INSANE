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

package br.ufmg.dees.insane.xyzPlot.view.dialog;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.text.DecimalFormat;
import java.util.ArrayList;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.plotModel.Axis;
import br.ufmg.dees.insane.util.plotModel.ISequence;
import br.ufmg.dees.insane.util.plotModel.PlotModel;

/**
 * This class interprets some sequences and creates PlotModels.
 * 
 * @author Samuel Penna, Filipe Emanuel.
 * @since October 2012.
 */
public class PlotModelCreator {

	/**
	 * @param s A String.
	 * @return A PlotModel.
	 */
	public static PlotModel createPlotModelSequences(String s) {

		DecimalFormat exp = new DecimalFormat("0.00E00");

		IPoint3d originX = new IPoint3d(0.0, 0.0);
		IPoint3d endX = new IPoint3d(1.0, 0.0);
		Axis x = new Axis("Sequences", originX, endX);
		x.setMainMark(0.1);
		x.setSecondaryMark(0.05);
		x.setNumberFormat(exp);

		IPoint3d originY = new IPoint3d(0.0, -250.0);
		IPoint3d endY = new IPoint3d(0.0, 150.0);
		Axis y = new Axis("Sequences", originY, endY);
		y.setMainMark(21.0);
		y.setSecondaryMark(6.0);
		y.setNumberFormat(exp);

		ArrayList<Axis> axisList = new ArrayList<Axis>();
		ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

		try {

			String line = "";
			BufferedReader reader = new BufferedReader(new StringReader(s));

			int l = 0;
			while ((line = reader.readLine()) != null) {

				String[] dataValue = null;

				dataValue = line.split("\t");
				sequenceList.add(new ISequence());
				sequenceList.get(l).setLabel(dataValue[0]);

				ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();

				line = reader.readLine();
				dataValue = line.split("\t");
				for (int i = 0; i < dataValue.length; i++) {
					pointsList.add(new IPoint3d());
				}
				for (int i = 0; i < dataValue.length; i++) {
					pointsList.get(i).setX(Double.parseDouble(dataValue[i]));
				}

				line = reader.readLine();
				dataValue = line.split("\t");
				for (int i = 0; i < dataValue.length; i++) {
					pointsList.get(i).setY(Double.parseDouble(dataValue[i]));
				}

				sequenceList.get(l).setPointsList(pointsList);
				sequenceList.get(l).setInfLimit(sequenceList.get(l).getPointsList().get(0));
				sequenceList.get(l).setSupLimit(sequenceList.get(l).getPointsList().get(sequenceList.get(l).getPointsList().size() - 1));

				line = reader.readLine();

				l++;

			}

		} catch (IOException e) {
			e.printStackTrace();
		}

		PlotModel graphicTest = new PlotModel("Sequences", "Sequences", axisList, sequenceList);

		return graphicTest;

	}

	/**
	 * @param sequenceList A array of isequences.
	 * @return A PlotModel.
	 */
	public static PlotModel createPlotModelSequences(ArrayList<ISequence> sequenceList) {

		DecimalFormat exp = new DecimalFormat("0.00E00");

		IPoint3d originX = new IPoint3d(0.0, 0.0);
		IPoint3d endX = new IPoint3d(1.0, 0.0);
		Axis x = new Axis("Sequences", originX, endX);
		x.setMainMark(0.1);
		x.setSecondaryMark(0.05);
		x.setNumberFormat(exp);

		IPoint3d originY = new IPoint3d(0.0, -250.0);
		IPoint3d endY = new IPoint3d(0.0, 150.0);
		Axis y = new Axis("Sequences", originY, endY);
		y.setMainMark(21.0);
		y.setSecondaryMark(6.0);
		y.setNumberFormat(exp);

		ArrayList<Axis> axisList = new ArrayList<Axis>();
		//		ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();				
		//		sequenceList.add(s);

		//		try {
		//
		//			String line = "";
		//			BufferedReader reader = new BufferedReader(new StringReader(s));
		//
		//			int l = 0;
		//			while ((line = reader.readLine()) != null) {			
		//
		//				String[] dataValue = null;
		//
		//				dataValue = line.split("\t");					
		//				sequenceList.add(new ISequence());
		//				sequenceList.get(l).setLabel(dataValue[0]);
		//
		//				ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>(); 
		//
		//				line = reader.readLine();
		//				dataValue = line.split("\t");			
		//				for (int i = 0; i < dataValue.length; i++) { pointsList.add(new IPoint3d()); }				
		//				for (int i = 0; i < dataValue.length; i++) { pointsList.get(i).setX(Double.parseDouble(dataValue[i])); }
		//
		//				line = reader.readLine();
		//				dataValue = line.split("\t");
		//				for (int i = 0; i < dataValue.length; i++) { pointsList.get(i).setY(Double.parseDouble(dataValue[i])); }
		//
		//				sequenceList.get(l).setPointsList(pointsList);				
		//				sequenceList.get(l).setInfLimit(sequenceList.get(l).getPointsList().get(0));
		//				sequenceList.get(l).setSupLimit(sequenceList.get(l).getPointsList().get(sequenceList.get(l).getPointsList().size() - 1));
		//
		//				line = reader.readLine();
		//
		//				l++;
		//
		//			}
		//
		//		} catch (IOException e) {
		//			e.printStackTrace();
		//		}

		PlotModel graphicTest = new PlotModel("Sequences", "Sequences", axisList, sequenceList);

		return graphicTest;

	}

	/**
	 * @param s A String.
	 * @return A PlotModel.
	 */
	public static PlotModel createPlotModelMaxValues(String s) {

		DecimalFormat exp = new DecimalFormat("0.00E00");

		IPoint3d originX = new IPoint3d(0.0, 0.0);
		IPoint3d endX = new IPoint3d(1.0, 0.0);
		Axis x = new Axis("Sequences", originX, endX);
		x.setMainMark(0.1);
		x.setSecondaryMark(0.05);
		x.setNumberFormat(exp);

		IPoint3d originY = new IPoint3d(0.0, -250.0);
		IPoint3d endY = new IPoint3d(0.0, 150.0);
		Axis y = new Axis("Sequences", originY, endY);
		y.setMainMark(21.0);
		y.setSecondaryMark(6.0);
		y.setNumberFormat(exp);

		ArrayList<Axis> axisList = new ArrayList<Axis>();
		ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();

		try {

			String line = "";
			BufferedReader reader = new BufferedReader(new StringReader(s));

			String[] dataValue = null;
			line = reader.readLine();
			int l = 0;
			while ((line = reader.readLine()) != null) {

				dataValue = line.split("\t");
				sequenceList.add(new ISequence());
				sequenceList.get(l).setLabel(dataValue[0]);

				ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();
				sequenceList.get(l).setPointsList(pointsList);

				int i = 0;
				boolean stillPoints = true;
				line = reader.readLine();

				while (stillPoints) {
					dataValue = line.split("\t");
					pointsList.add(new IPoint3d());
					pointsList.get(i).setX(Double.parseDouble(dataValue[0]));
					pointsList.get(i).setY(Double.parseDouble(dataValue[1]));
					i++;
					line = reader.readLine();
					if (line == null || line.equals("")) {
						stillPoints = false;
					}
				}
				l++;
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

		PlotModel graphicTest = new PlotModel("Sequences", "Sequences", axisList, sequenceList);

		return graphicTest;

	}

}
