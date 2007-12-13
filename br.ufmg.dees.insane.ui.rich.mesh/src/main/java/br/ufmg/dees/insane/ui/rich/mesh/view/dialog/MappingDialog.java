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
 * This class shows a dialog to choose the mapping's element.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 12/12/2007
 * @version 12/12/2007
 */
public class MappingDialog extends SimpleDialog {
	
	private static final long serialVersionUID = 1L;
	private InsaneInterface frame;
	private JComboBox elementType = new JComboBox();
	private ResourceBundle bundle;
	private int pointsByElement = 4;
	
//  ****************************************************************************
	
	/**
	 * The default constructor.
	 * @param parent The InsaneInterface.
	 */
	public MappingDialog(InsaneInterface parent) {
		this.frame = parent;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		
		JPanel mainPane = new JPanel();
		mainPane.setPreferredSize(new Dimension(200, 35));
		mainPane.setSize(new Dimension(200, 35));
		mainPane.setLayout(new GridLayout(1, 1, 2, 2));
		
		elementType.addItem("Q4 - Lagrange");
		elementType.addItem("Q8 - Serendipity");
		elementType.addItem("Q9 - Lagrange");
		elementType.setPreferredSize(new Dimension(180, 26));
		elementType.setSelectedIndex(0);
		
		JPanel subPane = new JPanel();
		subPane.add(elementType);
		mainPane.add(subPane);
		
		setPane(mainPane);
	}
	
//  ****************************************************************************
	
	
    /**
     * @return the dialog.
     */
    public int showDialog() {
        return super.showDialog(frame, bundle.getString("cmdMakeRegion_msg0"));
    }
	
//  ****************************************************************************
	
	/**
	 * This method is executed on OK button click.
	 */
	public void approvedPerform() {
		switch (elementType.getSelectedIndex()) {	
			case 0:
				pointsByElement = 4;
				break; 
			case 1:
				pointsByElement = 8;
				break; 				
			case 2:
				pointsByElement = 9;
				break; 
			default:
				break;
		}
	}
	
//  ****************************************************************************	
	
	/** Returns the number of points by element.
	 * @return pointsByElement variable.
	 */
	public int getPointsByElement() {
		return this.pointsByElement;
	}
	
//  ****************************************************************************
}
