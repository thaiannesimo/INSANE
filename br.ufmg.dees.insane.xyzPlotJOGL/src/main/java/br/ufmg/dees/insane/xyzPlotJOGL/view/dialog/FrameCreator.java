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

package br.ufmg.dees.insane.xyzPlotJOGL.view.dialog;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.beans.PropertyVetoException;

import br.ufmg.dees.insane.util.plotModel.PlotModel;
import br.ufmg.dees.insane.xyzPlotJOGL.view.DesktopXYPlot;
import br.ufmg.dees.insane.xyzPlotJOGL.view.InternalInterfaceXYZPlotJOGL;

/** */
public class FrameCreator {

	/**@param model A PlotModel.
	 * @return A DesktopXYPlot. */
	public static DesktopXYPlot createChart(PlotModel model) {

		InternalInterfaceXYZPlotJOGL chart = new InternalInterfaceXYZPlotJOGL();
		chart.setModel(model);
		chart.validate();
		
		for (int i = 0; i < chart.getModel().getSequencesList().size(); i++) {
			String label = chart.getModel().getSequencesList().get(i).getLabel();
			chart.setTitle(chart.getTitle() + " --- " + label);
		}
		
		DesktopXYPlot frame = new DesktopXYPlot();
		frame.addInternalFrame(chart);		
		frame.validate();

		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		Dimension frameSize = frame.getSize();
		if (frameSize.height > screenSize.height) { frameSize.height = screenSize.height; }
		if (frameSize.width > screenSize.width) { frameSize.width = screenSize.width; }		
		frame.setLocation((screenSize.width - frameSize.width) / 2, (screenSize.height - frameSize.height) / 2);	

		try { chart.setMaximum(true); } catch (PropertyVetoException e) { e.printStackTrace(); }
		
		chart.show();
		
		return frame;			

	}	

}
