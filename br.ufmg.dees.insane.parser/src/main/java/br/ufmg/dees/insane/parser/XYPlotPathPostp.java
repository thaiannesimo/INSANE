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

package br.ufmg.dees.insane.parser;

import java.util.Observable;
import java.util.Observer;

/**
 * The creates a graphic by observing the the model and updating the post processor model.
 * @author Samuel Silva Penna
 * @since 27/06/2006
 *
 */
public class XYPlotPathPostp extends Observable implements Observer {

	/** 
	 * Update of this class.
	 * @see java.util.Observer#update(java.util.Observable, java.lang.Object).
	 */
	/** {@inheritDoc} */
	public void update(Observable o, Object arg) {

	}

	//	private XYPlot xYPlotModel;
	//	//	private FemModel fem; 
	//	//	private EquilibriumPath solution;
	//	private String nodeLabel = "";
	//	private String xValueLabel = "";
	//	private String yValueLabel = "";
	//	private String graphTitle = "";
	//	private String xAxisTitle = "";
	//	private String yAxisTitle = "";
	//	private String sequenceTitle = "";
	//
	//	/**
	//	 * The Constructor method for this class.
	//	 * @param fem The fem model.
	//	 */
	//	public XYPlotPathPostp(FemModel fem) {
	//
	//	}
	//
	//	/**
	//	 * The Constructor method for this class.
	//	 */
	//	public XYPlotPathPostp() {
	//
	//	}
	//
	//	/**
	//	 * The method initialize a graph.
	//	 */
	//	public void initXYPlot() {
	//		//creating x axis    
	//		IPoint3d originX = new IPoint3d(0, 0);
	//		IPoint3d endX = new IPoint3d(0, 0);
	//		Axis x = new Axis(this.xAxisTitle, originX, endX);
	//		x.setMainMark(1);
	//
	//		//creating y axis    
	//		IPoint3d originY = new IPoint3d(0, 0);
	//		IPoint3d endY = new IPoint3d(0, 0);
	//		Axis y = new Axis(this.yAxisTitle, originY, endY);
	//		y.setMainMark(1);
	//
	//		//creating the axis list 
	//		ArrayList<Axis> axisList = new ArrayList<Axis>();
	//		axisList.add(x);
	//		axisList.add(y);
	//
	//		List<IPoint3d> pointsListOne = new ArrayList<IPoint3d>();
	//
	//		IPoint3d pt = new IPoint3d(0, 0);
	//		pointsListOne.add(pt);
	//
	//		//definindo limites superior e inferior da sequencia
	//		IPoint3d inf1 = new IPoint3d(0.0, 0.0);
	//		IPoint3d sup1 = new IPoint3d(10.0, 10.0);
	//
	//		//creating a sequence
	//		ISequence sequenceOne = new ISequence(this.sequenceTitle, pointsListOne, inf1, sup1);
	//
	//		//fill the sequence list
	//		ArrayList<ISequence> sequenceList = new ArrayList<ISequence>();
	//		sequenceList.add(sequenceOne);
	//
	//		//creating the graph
	//		xYPlotModel = new XYPlot(this.graphTitle, axisList, sequenceList);
	//		CaptionState state = new CaptionState();
	//		state.setXPosition(endX.getX());
	//		state.setYPosition(endY.getY());
	//
	//	}
	//
	//	
	//	/** {@inheritDoc} */
	//	@Override
	//	public void update(Observable arg0, Object arg) {
	//		//this.solution = (EquilibriumPath)arg0;
	//		FemModelToPostpModel parserPostpModel = (FemModelToPostpModel) arg0;
	//		PostpModel postpModelMesh = new PostpModel();
	//		try {
	//			postpModelMesh.addStep(parserPostpModel.getStepPostp());
	//		} catch (Exception e) {
	//			// can't add throws exception to the update, because of java.util.Observable
	//			e.printStackTrace();
	//		}
	//
	//		double yp = 0.0;
	//		double xp = 0.0;
	//
	//		if (yValueLabel == "FinalLoadFactor") {
	//			yp = (Double) (postpModelMesh.getStepList().get(0)).getStepValue("FinalLoadFactor");
	//		} else {
	//			if ((postpModelMesh.getStepList().get(0)).getGeoPostpModelList().get(0).getPointModel(nodeLabel).getValues().containsKey(yValueLabel)) {
	//				yp = (Double) (postpModelMesh.getStepList().get(0)).getGeoPostpModelList().get(0).getPointModel(nodeLabel).getValue(yValueLabel);
	//			} else {
	//				yp = 0.0;
	//			}
	//		}
	//
	//		if (xValueLabel == "FinalLoadFactor") {
	//			xp = (Double) (postpModelMesh.getStepList().get(0)).getStepValue("FinalLoadFactor");
	//		} else {
	//			if ((postpModelMesh.getStepList().get(0)).getGeoPostpModelList().get(0).getPointModel(nodeLabel).getValues().containsKey(xValueLabel)) {
	//				xp = (Double) (postpModelMesh.getStepList().get(0)).getGeoPostpModelList().get(0).getPointModel(nodeLabel).getValue(xValueLabel);
	//			} else {
	//				xp = 0.0;
	//			}
	//		}
	//
	//		if (this.xYPlotModel.getAxis(0).getP2().getX() < (xp)) {
	//			this.xYPlotModel.getAxis(0).setP2(new IPoint3d(1.1 * xp, 0));
	//		}
	//		if (this.xYPlotModel.getAxis(0).getP1().getX() > (xp)) {
	//			this.xYPlotModel.getAxis(0).setP1(new IPoint3d(1.1 * xp, 0));
	//		}
	//
	//		if (this.xYPlotModel.getAxis(1).getP2().getY() < (yp)) {
	//			this.xYPlotModel.getAxis(1).setP2(new IPoint3d(0, 1.1 * yp));
	//		}
	//		if (this.xYPlotModel.getAxis(1).getP1().getY() > (yp)) {
	//			this.xYPlotModel.getAxis(1).setP1(new IPoint3d(0, 1.1 * yp));
	//		}
	//
	//		this.xYPlotModel.getSequence(0).getPointsList().add(new IPoint3d(xp, yp));
	//
	//		CaptionState state = new CaptionState();
	//		state.setXPosition(xp);
	//		state.setYPosition(yp);
	//
	//		this.update();
	//	}
	//
	//	/**
	//	 * The method set changes and notify the observers. 
	//	 */
	//	public void update() {
	//		this.setChanged();
	//		this.hasChanged();
	//		this.notifyObservers();
	//	}
	//
	//	/**The method return the getXYPlotModel.
	//	 * @return the xYPlotModel
	//	 */
	//	public XYPlot getXYPlotModel() {
	//		return xYPlotModel;
	//	}
	//
	//	/**The method sets the XYPlot.
	//	 * @param plotModel the xYPlotModel to set
	//	 */
	//	public void setXYPlotModel(XYPlot plotModel) {
	//		xYPlotModel = plotModel;
	//	}
	//
	//	/**The method return the getNodeLabel.
	//	 * @return the nodeLabel
	//	 */
	//	public String getNodeLabel() {
	//		return nodeLabel;
	//	}
	//
	//	/**The method sets the String.
	//	 * @param nodeLabel the nodeLabel to set
	//	 */
	//	public void setNodeLabel(String nodeLabel) {
	//		this.nodeLabel = nodeLabel;
	//	}
	//
	//	/**The method return the getXValueLabel.
	//	 * @return the xValueLabel
	//	 */
	//	public String getXValueLabel() {
	//		return xValueLabel;
	//	}
	//
	//	/**The method sets the String.
	//	 * @param valueLabel the xValueLabel to set
	//	 */
	//	public void setXValueLabel(String valueLabel) {
	//		xValueLabel = valueLabel;
	//	}
	//
	//	/**The method return the getYValueLabel.
	//	 * @return the yValueLabel
	//	 */
	//	public String getYValueLabel() {
	//		return yValueLabel;
	//	}
	//
	//	/**The method sets the String.
	//	 * @param valueLabel the yValueLabel to set
	//	 */
	//	public void setYValueLabel(String valueLabel) {
	//		yValueLabel = valueLabel;
	//	}
	//
	//	/**The method return the getGraphTitle.
	//	 * @return the graphTitle
	//	 */
	//	public String getGraphTitle() {
	//		return graphTitle;
	//	}
	//
	//	/**The method sets the String.
	//	 * @param graphTitle the graphTitle to set
	//	 */
	//	public void setGraphTitle(String graphTitle) {
	//		this.graphTitle = graphTitle;
	//	}
	//
	//	/**The method return the getXAxisTitle.
	//	 * @return the xAxisTitle
	//	 */
	//	public String getXAxisTitle() {
	//		return xAxisTitle;
	//	}
	//
	//	/**The method sets the String.
	//	 * @param axisTitle the xAxisTitle to set
	//	 */
	//	public void setXAxisTitle(String axisTitle) {
	//		xAxisTitle = axisTitle;
	//	}
	//
	//	/**The method return the getYAxisTitle.
	//	 * @return the yAxisTitle
	//	 */
	//	public String getYAxisTitle() {
	//		return yAxisTitle;
	//	}
	//
	//	/**The method sets the String.
	//	 * @param axisTitle the yAxisTitle to set
	//	 */
	//	public void setYAxisTitle(String axisTitle) {
	//		yAxisTitle = axisTitle;
	//	}
	//
	//	/**The method return the getSequenceTitle.
	//	 * @return the sequenceTitle
	//	 */
	//	public String getSequenceTitle() {
	//		return sequenceTitle;
	//	}
	//
	//	/**The method sets the String.
	//	 * @param sequenceTitle the sequenceTitle to set
	//	 */
	//	public void setSequenceTitle(String sequenceTitle) {
	//		this.sequenceTitle = sequenceTitle;
	//	}

} //end of this class
