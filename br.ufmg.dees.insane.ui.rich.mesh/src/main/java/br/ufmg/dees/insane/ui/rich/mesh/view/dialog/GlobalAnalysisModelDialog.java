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
package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ResourceBundle;

import javax.swing.JComboBox;
import javax.swing.JPanel;

import br.ufmg.dees.insane.commons.dialogs.SimpleDialog;
import br.ufmg.dees.insane.commons.view.InsaneInterface;

/**
 * An abstract class extending JDialog representing a dialog on screen.
 * @author Ferreira, Reginaldo & Fonseca, Flavio & Pitangueira, Roque
 * @see gui.Interface
 * @since April 2004
 * @version 30/10/2007
 */
public class GlobalAnalysisModelDialog extends SimpleDialog {

	private static final long	serialVersionUID	= 1L;
	private InsaneInterface		frame;
	private JComboBox			analysisType		= new JComboBox();
	private String				analysisModel;
	private ResourceBundle		bundle;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InsaneInterface
	 */
	public GlobalAnalysisModelDialog(InsaneInterface parent) {
		this.frame = parent;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());

		JPanel mainPane = new JPanel();
		mainPane.setPreferredSize(new Dimension(200, 35));
		mainPane.setSize(new Dimension(200, 35));
		mainPane.setLayout(new GridLayout(1, 1, 2, 2));

		analysisType.addItem(bundle.getString("dlgAnalysis_msg1"));
		analysisType.addItem(bundle.getString("dlgAnalysis_msg2"));
		analysisType.addItem(bundle.getString("dlgAnalysis_msg3"));
		analysisType.addItem(bundle.getString("dlgAnalysis_msg4"));
		analysisType.addItem(bundle.getString("dlgAnalysis_msg5"));
		analysisType.addItem(bundle.getString("dlgAnalysis_msg6"));
		analysisType.addItem(bundle.getString("dlgAnalysis_msg7"));
		analysisType.addItem(bundle.getString("dlgAnalysis_msg8"));
		analysisType.setPreferredSize(new Dimension(180, 26));
		analysisType.setSelectedIndex(1);

		JPanel subPane = new JPanel();
		subPane.add(analysisType);
		mainPane.add(subPane);

		analysisModel = bundle.getString("dlgAnalysis_msg2"); // Pórtico Plano

		setPane(mainPane);
	}

// ****************************************************************************

	/**
	 * Shows the dialog.
	 * @return super.showDialog(frame, bundle.getString("dlgAnalysis_msg0"))
	 */
	public int showDialog() {
		return super.showDialog(frame, bundle.getString("dlgAnalysis_msg0"));
	}

// ****************************************************************************

	/**
	 * This method is executed on OK button click.
	 */
	public void approvedPerform() {
		switch (analysisType.getSelectedIndex()) {
			case 0: // Viga
				analysisModel = bundle.getString("dlgAnalysis_msg1");
				break;
			case 1: // Pórtico Plano
				analysisModel = bundle.getString("dlgAnalysis_msg2");
				break;
			case 2: // Treliça Plana
				analysisModel = bundle.getString("dlgAnalysis_msg3");
				break;
			case 3: // Grelha
				analysisModel = bundle.getString("dlgAnalysis_msg4");
				break;
			case 4: // Pórtico Espacial
				analysisModel = bundle.getString("dlgAnalysis_msg5");
				break;
			case 5: // Treliça Espacial
				analysisModel = bundle.getString("dlgAnalysis_msg6");
				break;
			case 6: // Estado Plano de Tensão
				analysisModel = bundle.getString("dlgAnalysis_msg7");
				break;
			case 7: // Estado Plano de Deformação
				analysisModel = bundle.getString("dlgAnalysis_msg8");
				break;				
			default:
				break;
		}
	}

// ****************************************************************************

	/** 
	 * Returns the analysisModel variable.
	 * @return analysisModel
	 */
	public String getAnalysisModel() {
		return this.analysisModel;
	}

// ****************************************************************************
}
