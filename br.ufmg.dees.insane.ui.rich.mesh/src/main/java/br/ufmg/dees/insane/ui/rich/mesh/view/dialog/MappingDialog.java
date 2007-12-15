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
	private String elemShape = "Q4";
	private int mappingType = 3;
	private int tranversePoints = 1;
	
//  ****************************************************************************
	
	/**
	 * The default constructor.
	 * @param parent The InsaneInterface.
	 * @param mt The mapping type (1= Lofting, 2 = Trilinear, 3 = Bilinear).
	 */
	public MappingDialog(InsaneInterface parent, int mt) {
		this.frame = parent;
		this.mappingType = mt;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		
		JPanel mainPane = new JPanel();
		mainPane.setPreferredSize(new Dimension(200, 35));
		mainPane.setSize(new Dimension(200, 35));
		mainPane.setLayout(new GridLayout(1, 1, 2, 2));
		
		elementType.addItem("Q4  - Lagrange 4 nodes");
		elementType.addItem("Q8  - Serendipity 8 nodes");
		elementType.addItem("Q9  - Lagrange 9 nodes");
		elementType.addItem("T3  - Triangle  3 nodes");
		elementType.addItem("T6  - Triangle  6 nodes");
		elementType.addItem("T10 - Triangle 10 nodes");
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
				elemShape = "Q4";
				break; 
			case 1:
				pointsByElement = 8;
				elemShape = "Q8";
				break; 				
			case 2:
				pointsByElement = 9;
				elemShape = "Q9";
				break;
			case 3:
				pointsByElement = 3;
				elemShape = "T3";
				break; 	
			case 4:
				pointsByElement = 6;
				elemShape = "T6";
				break;
			case 5:
				pointsByElement = 10;
				elemShape = "T10";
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

	/**
	 * @return the elemShape
	 */
	public String getElemShape() {
		return elemShape;
	}

	/**
	 * @return the tranversePoints
	 */
	public int getTranversePoints() {
		return tranversePoints;
	}
	
//  ****************************************************************************
}
