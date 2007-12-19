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

package PROVISORIO;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.view.MatrixPanel;

public class HypothesisPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JPanel panel1;
	private JPanel panel2;
	private JPanel panel3;
	private JPanel panel4;
	private JPanel panelCentral1;
	private JPanel panelCentral2;
	private JPanel panelCentral3;
	private JPanel panelOperator1;
	private JPanel panelOperator2;
	private JPanel panelOperator3;
	
	public HypothesisPanel(MatrixPanel dlg1, String dlgName1, String operator1,
			MatrixPanel dlg2, String dlgName2, String operator2,
			MatrixPanel dlg3, String dlgName3) {

		//Creates a panel1 with dlg1
		panel1 = mountPanel(dlg1, dlgName1);
		
		//Creates a panel2 with dlg2
		panel2 = mountPanel(dlg2, dlgName2);
		
		//Creates a panel3 with dlg3
		panel3 = mountPanel(dlg3, dlgName3);
		
		//Creates the first operator panel
		panelOperator1 = mountPanelOperator(operator1);
		
		//Creates the second operator panel
		panelOperator2 = mountPanelOperator(operator2);
		
		//Creates a central panel that get together the 3 first panel
		panelCentral1 = mountPanelCentral(panel1, panelOperator1, panel2);
		
		//Creates a central panel that get together the first central panel and the last two panels
		panelCentral2 = mountPanelCentral(panelCentral1, panelOperator2, panel3);
		
		//Sets the final panel
		setFinalPanel(panelCentral2);
	}
	
	public HypothesisPanel(MatrixPanel dlg1, String dlgName1, String operator1) {
		
		//Creates a panel1 with dlg1
		panel1 = mountPanel(dlg1, dlgName1);

		//Creates the first operator panel
		panelOperator1 = mountPanelOperator(dlgName1);

		//Creates the second operator panel
		panelOperator2 = mountPanelOperator(operator1);

		//Creates a central panel that get together the 3 first panel
		panelCentral1 = mountPanelCentral(panelOperator1, panelOperator2, panel1);
		
		//Sets the final panel
		setFinalPanel(panelCentral1);
	}
	
	public HypothesisPanel(MatrixPanel dlg1, String dlgName1, String operator1,
					       MatrixPanel dlg2, String dlgName2, String operator2,
					       MatrixPanel dlg3, String dlgName3, String operator3,
					       MatrixPanel dlg4, String dlgName4) {

		//Creates a panel1 with dlg1
		panel1 = mountPanel(dlg1, dlgName1);
		
		//Creates a panel2 with dlg2
		panel2 = mountPanel(dlg2, dlgName2);
		
		//Creates a panel3 with dlg3
		panel3 = mountPanel(dlg3, dlgName3);
		
		//Creates a panel4 with dlg4
		panel4 = mountPanel(dlg4, dlgName4);
		
		//Creates the first operator panel
		panelOperator1 = mountPanelOperator(operator1);
		
		//Creates the second operator panel
		panelOperator2 = mountPanelOperator(operator2);
		
		//Creates the third operator panel
		panelOperator3 = mountPanelOperator(operator3);

		//Creates a central panel that get together the 3 first panel
		panelCentral1 = mountPanelCentral(panel1, panelOperator1, panel2);

		//Creates a central panel that get together the first central panel and the next two panels
		panelCentral2 = mountPanelCentral(panelCentral1, panelOperator2, panel3);

		//Creates a central panel that get together the second central panel and the last two panels
		panelCentral3 = mountPanelCentral(panelCentral2, panelOperator3, panel4);
		
		//Sets the final panel
		setFinalPanel(panelCentral3);
	}
  
  	private JPanel mountPanel(MatrixPanel dlg, String name) {
  		JPanel panel = new JPanel();
		panel.setLayout(new BorderLayout());	
		JPanel spane = new JPanel();
		spane.setLayout(new BorderLayout());	
		spane.add(dlg.getMatrixPanel(), BorderLayout.CENTER);
		spane.revalidate();
		spane.repaint();
		panel.add(spane, BorderLayout.CENTER);
		return panel;
  	}
  	
  	private JPanel mountPanelOperator(String operator) {
  		JPanel panel = new JPanel();
  		panel.setLayout(new BorderLayout());	
  		panel.add(new JLabel(operator, SwingConstants.CENTER), BorderLayout.CENTER);
  		panel.setPreferredSize(new Dimension(50, 50));
  		panel.setMaximumSize(new Dimension(50, 50));
  		return panel;
  	}
  	
  	private JPanel mountPanelCentral(JPanel panelWest, JPanel panelCenter, JPanel panelEast) {
  		JPanel panel = new JPanel();
  		panel.setLayout(new BorderLayout());
  		panel.add(panelWest, BorderLayout.WEST);
  		panel.add(panelCenter, BorderLayout.CENTER);
  		panel.add(panelEast, BorderLayout.EAST);
  		return panel;
  	}
  	
  	private void setFinalPanel(JPanel panelCentral) {
  		JScrollPane pane = new JScrollPane(panelCentral);
  	 	pane.createHorizontalScrollBar();
  	 	pane.createVerticalScrollBar();
  	 	pane.revalidate();
  	 	pane.repaint();
  		
  		setLayout(new BorderLayout());
  		add(pane, BorderLayout.CENTER);
  	}
}
