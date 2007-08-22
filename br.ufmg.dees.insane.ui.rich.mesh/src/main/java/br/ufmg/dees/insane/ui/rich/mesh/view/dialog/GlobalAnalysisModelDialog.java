/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ResourceBundle;

import javax.swing.JComboBox;
import javax.swing.JPanel;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.commons.dialogs.SimpleDialog;
import br.ufmg.dees.insane.commons.view.InsaneInterface;

/**
 * An abstract class extending JDialog representing a dialog on screen.
 *
 * @author Ferreira, Reginaldo & Fonseca, Flavio & Pitangueira, Roque
 * @see gui.Interface
 * @since April 2004
 * @version 22/08/2007
 */
public class GlobalAnalysisModelDialog extends SimpleDialog {
	
	private static final long serialVersionUID = 1L;
	private InsaneInterface frame;
	public AnalysisModel analysisModel;
	private JComboBox analysisType = new JComboBox();
	private ResourceBundle bundle;
	
//  ****************************************************************************
	
	public GlobalAnalysisModelDialog(InsaneInterface parent) 
	{
		this.frame = parent;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		
		JPanel mainPane = new JPanel();
		mainPane.setPreferredSize(new Dimension(200,35));
		mainPane.setSize(new Dimension(200,35));
		mainPane.setLayout(new GridLayout(1,1,2,2));
		
		analysisType.addItem(bundle.getString("dlgAnalysis_Beam"));
		analysisType.addItem(bundle.getString("dlgAnalysis_PlaneFrame"));
		analysisType.addItem(bundle.getString("dlgAnalysis_PlaneTruss"));
		analysisType.addItem(bundle.getString("dlgAnalysis_Grid"));
		analysisType.addItem(bundle.getString("dlgAnalysis_SpaceFrame"));
		analysisType.addItem(bundle.getString("dlgAnalysis_SpaceTruss"));
		
		analysisType.setPreferredSize(new Dimension (180,26));
		analysisType.setSelectedIndex(1);
		
		JPanel subPane = new JPanel();
		subPane.add(analysisType);
		mainPane.add(subPane);
		
		setPane(mainPane);
	}
	
//  ****************************************************************************
	
    public int showDialog() {
        return super.showDialog(frame, bundle.getString("dlgAnalysis_msg1"));
    }
	
//  ****************************************************************************
	
	/**
	 * This method is executed on OK button click.
	 */
	public void approvedPerform()
	{
		switch (analysisType.getSelectedIndex())
		{	
			case 0: { analysisModel = new Beam(); 		break; }
			case 1: { analysisModel = new PlaneFrame(); break; }
			case 2: { analysisModel = new PlaneTruss(); break; }
			case 3: { analysisModel = new Grid(); 		break; }
			case 4: { analysisModel = new SpaceFrame(); break; }
			case 5: { analysisModel = new SpaceTruss(); break; }
		}
	}
	
//  ****************************************************************************	
	
	/** Returns the analysisModel variable. */
	public AnalysisModel getAnalysisModel()
	{
		return this.analysisModel;
	}
	
//  ****************************************************************************
}
