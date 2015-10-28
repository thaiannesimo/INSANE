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
package br.ufmg.dees.insane.xyzPlot.io;

import java.io.FileReader;
import java.io.PrintStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.StringTokenizer;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.io.InputOutputFiles;
import br.ufmg.dees.insane.util.plotModel.Axis;
import br.ufmg.dees.insane.util.plotModel.ISequence;
import br.ufmg.dees.insane.util.plotModel.PlotModel;

/**
 * Class to read a file.
 * @author Samuel
 *
 */
public class XYPlotFile {

	private static double oX = 0.0;
	private static double oY = 0.0;
	private static double eX = 0.0;
	private static double eY = 0.0;

	/**
	 * @param printer printer
	 * @param xyPlot model
	 */
	public static void fillFileFromModel(PrintStream printer, PlotModel xyPlot) {
		DecimalFormat numberFormat = new DecimalFormat();
		numberFormat.setDecimalSeparatorAlwaysShown(false);
		numberFormat.setGroupingUsed(true);
		numberFormat.setMaximumFractionDigits(15);
		numberFormat.setMinimumFractionDigits(15);
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator(',');
		numberFormat.setDecimalFormatSymbols(fsym);

		Axis axisX = xyPlot.getAxisList().get(0);
		Axis axisY = xyPlot.getAxisList().get(1);

		printer.println("%BEGIN_PLOT_DATA");
		printer.println(xyPlot.getTitle() + "\t" + (xyPlot.getSequencesList()).size() + "\t" + axisX.getLabel() + "\t\t" + axisY.getLabel());
		printer.println("%END_PLOT_DATA");

		for (int i = 0; i < xyPlot.getSequencesList().size(); i++) {
			ISequence seq = xyPlot.getSequencesList().get(i);
			printer.println("---------------------------------------------------------------------------------------------------------------------------");
			printer.println("Sequence: " + seq.getLabel().trim());
			printer.println("---------------------------------------------------------------------------------------------------------------------------");

			printer.println("%BEGIN_SEQUENCE_" + (i + 1));
			printer.println(seq.getLabel().trim());
			printer.println("%BEGIN_TABLE");
			for (int j = 0; j < seq.getPointsList().size(); j++) {
				String x = numberFormat.format(seq.getPointsList().get(j).getX());
				String y = numberFormat.format(seq.getPointsList().get(j).getY());
				printer.println(x.replace(".", "") + "\t\t" + y.replace(".", ""));
			}
			printer.println("%END_TABLE");
			printer.println("%END_SEQUENCE_" + (xyPlot.getSequencesList()).size());

			printer.println("\n");
		}
		printer.flush();
		printer.close();
	}

	/**
	 * @param reader reader
	 * @return data
	 * @throws Exception e
	 */
	public static PlotModel fillModelFromFile(FileReader reader) throws Exception {
		String info = readModelInfo(reader);
		StringTokenizer st = new StringTokenizer(info);
		String label = st.nextToken();
		int nseqs = Integer.parseInt(st.nextToken());
		String xLabel = st.nextToken();
		String yLabel = st.nextToken();

		ArrayList<ISequence> sequences = new ArrayList<ISequence>();
		for (int i = 0; i < nseqs; i++) {
			sequences.add(readSequence(reader, i + 1));
		}

		IPoint3d originX = new IPoint3d(oX, oY);
		IPoint3d endX = new IPoint3d(eX, oY);
		Axis xAxis = new Axis(xLabel, originX, endX);
		xAxis.setMainMark(Math.abs(eX - oX) / 10);
		xAxis.setSecondaryMark(Math.abs(eX - oX) / 20);
		Axis yAxis = new Axis(yLabel, originX, endX);
		yAxis.setMainMark(Math.abs(eY - oY) / 10);
		yAxis.setSecondaryMark(Math.abs(eY - oY) / 20);
		ArrayList<Axis> axis = new ArrayList<Axis>();
		axis.add(xAxis);
		axis.add(yAxis);

		PlotModel model = new PlotModel(label, axis, sequences);

		return model;
	}

	/**
	 * @param fi reader
	 * @return data
	 */
	public static String readModelInfo(FileReader fi) {
		InputOutputFiles.findLineStartingWithString(fi, "%BEGIN_PLOT_DATA");
		String line = "";
		try {
			line = InputOutputFiles.readLine(fi);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return line;
	}

	/**
	 * @param reader reader
	 * @param i sequence index
	 * @return sequence
	 * @throws Exception e
	 */
	public static ISequence readSequence(FileReader reader, int i) throws Exception {
		InputOutputFiles.findLineStartingWithString(reader, "%BEGIN_SEQUENCE_" + i);
		String segLabel = InputOutputFiles.readLine(reader);
		InputOutputFiles.findLineStartingWithString(reader, "%BEGIN_TABLE");
		String line = "";
		ArrayList<IPoint3d> pointList = new ArrayList<IPoint3d>();
		ISequence sequence = new ISequence();
		double xMin = 0.0;
		double yMin = 0.0;
		double xMax = 0.0;
		double yMax = 0.0;
		boolean isFirst = true;
		try {
			while (!line.startsWith("%END_TABLE")) {
				line = InputOutputFiles.readLine(reader);
				if (line.startsWith("%END_TABLE")) {
					break;
				}
				StringTokenizer st = new StringTokenizer(line);
				double x = Double.parseDouble(st.nextToken().replace(",", "."));
				double y = Double.parseDouble(st.nextToken().replace(",", "."));

				// find max and min values
				if (isFirst) { 
					xMin = x;
					yMin = y;
					xMax = x;
					yMax = y;
					isFirst = false;
				} else {

					if (x < xMin) {
						xMin = x;
					}
					if (y < yMin) {
						yMin = y;
					}

					if (x > xMax) {
						xMax = x;
					}
					if (y > yMax) {
						yMax = y;
					}
				}

				IPoint3d p = new IPoint3d(x, y);
				pointList.add(p);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		sequence.setPointsList(pointList);

		IPoint3d inf = new IPoint3d(xMin, yMin);
		IPoint3d sup = new IPoint3d(xMax, yMax);

		sequence = new ISequence(segLabel, pointList, inf, sup);

		return sequence;
	}

}
