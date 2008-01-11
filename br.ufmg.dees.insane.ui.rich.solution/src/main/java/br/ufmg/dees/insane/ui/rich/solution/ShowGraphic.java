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
package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.parser.FemModelToPostpModel;
import br.ufmg.dees.insane.parser.XYPlotPathPostp;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.ui.rich.solution.view.SynchronizedSettings;
import br.ufmg.dees.insane.xyplot.view.InternalInterfaceXYPlot;

/**
 * @author Samuel Penna, Roque Pitangueira
 * @since 14/12/2006
 */
public class ShowGraphic implements Runnable {
	private FemModelToPostpModel parser;
	private final InsaneInterface parent;
	private final PersistenceAsXML p;
	private SynchronizedSettings synchSettings;

	/**
	 * Constructor method.
	 * @param parent Parent interface
	 * @param p PersistenceAsXML
	 */
	public ShowGraphic(InsaneInterface parent, PersistenceAsXML p) {
		this.parent = parent;
		this.p = p;
	}

	/**
	 * Runs class.
	 */
	public void run() {
		try {
			Thread.sleep(125);

			parser = new FemModelToPostpModel((FemModel) p.getModel());
			parser.setSolution(p.getSolution());
			(p.getModel()).addObserver(parser);

			XYPlotPathPostp graph = new XYPlotPathPostp((FemModel) p.getModel());
			graph.setNodeLabel(this.synchSettings.getNodeLabel());
			graph.setXValueLabel(this.synchSettings.getXAxisValue());
			graph.setYValueLabel(this.synchSettings.getYAxisValue());
			graph.setGraphTitle(this.synchSettings.getGraphicTitle());
			graph.setXAxisTitle(this.synchSettings.getXAxisTitle());
			graph.setYAxisTitle(this.synchSettings.getYAxisTitle());
			graph.setSequenceTitle(this.synchSettings.getSequenceTitle());
			graph.initXYPlot();

			parser.addObserver(graph);

			InternalInterfaceXYPlot intFrame = new InternalInterfaceXYPlot();
			intFrame.validate();
			intFrame.setModel(graph.getXYPlotModel());
			(this.parent).addInternalFrame(intFrame);
			intFrame.toFront();
			graph.addObserver(intFrame);

		} catch (Exception e) {
			System.out.println("ShowGraphic Class Thread Error");
		}
	}

	/**
	 * Returns synchronized settings.
	 * @return synchronized settings
	 */
	public SynchronizedSettings getSynchSettings() {
		return synchSettings;
	}

	/**
	 * Sets synchronized settings.
	 * @param synchSettings synchronized settings 
	 */
	public void setSynchSettings(SynchronizedSettings synchSettings) {
		this.synchSettings = synchSettings;
	}

}
