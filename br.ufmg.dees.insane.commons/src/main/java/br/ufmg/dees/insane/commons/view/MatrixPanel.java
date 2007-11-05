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
package br.ufmg.dees.insane.commons.view;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
* @author Fernández, Luiz Henrique
* @since August 2007
*/

public final class MatrixPanel {
	
	private Component[][] cells;

	/**
	 * Constructor method.
	 * @param cells   The cells with data to create a matrix panel.
	 */
	public MatrixPanel(Component[][] cells) {
		this.cells = cells;
		}

	
	/**
	 * @return matrixPanel The matrix panel with data.
	 */
	public JPanel getMatrixPanel( ) {
		
		JPanel matrixPanel = new JPanel();
		matrixPanel.setLayout(new GridBagLayout());
		
		GridBagConstraints cons = new GridBagConstraints();    
		cons.fill = GridBagConstraints.NONE;
		
		for(int i=0; i < cells.length; i++){
			for(int j=0; j < cells[0].length; j++){
				cons.gridy = i+1;   
		        cons.gridx = j+1; 
		        cells[i][j].setFont(new Font(Font.SERIF, Font.PLAIN, 11));
				cells[i][j].setPreferredSize(new Dimension(95,20));
				matrixPanel.add(cells[i][j], cons);
			}
		}
		
		//Verify if it's a Matrix or a Vector and creates it's image
		ImageIcon imgEsquerda;
		ImageIcon imgDireita;
		if(cells[0].length>1){
			ImageIcon tmpImgEsquerdaImage = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ColcheteEsquerda.png"));
			imgEsquerda = new ImageIcon(tmpImgEsquerdaImage.getImage().getScaledInstance(10, 20*cells.length, Image.SCALE_DEFAULT));
			
			ImageIcon tmpImgDireitaImage = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ColcheteDireita.png"));
			imgDireita = new ImageIcon(tmpImgDireitaImage.getImage().getScaledInstance(10, 20*cells.length, Image.SCALE_DEFAULT));
		} else {
			ImageIcon tmpImgEsquerdaImage = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ChaveEsquerda.gif"));
			imgEsquerda = new ImageIcon(tmpImgEsquerdaImage.getImage().getScaledInstance(10, 20*cells.length, Image.SCALE_DEFAULT));
			
			ImageIcon tmpImgDireitaImage = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ChaveDireita.gif"));
			imgDireita = new ImageIcon(tmpImgDireitaImage.getImage().getScaledInstance(10, 20*cells.length, Image.SCALE_DEFAULT));
		}
		
		cons.fill = GridBagConstraints.VERTICAL;
		cons.gridheight = GridBagConstraints.REMAINDER;
		cons.gridx = 0;
		cons.gridy = 0;
		matrixPanel.add(new JLabel(imgEsquerda), cons);
	        
		cons.gridx = cells[0].length+1;
		cons.gridy = 0;
		matrixPanel.add(new JLabel(imgDireita), cons);
		
		return matrixPanel;
	}
    
    /**
     * @return Returns the cells.
     */
    public Component[][] getCells() {
        return cells;
    }
    
    /**
     * @param cells The cells to set.
     */
    public void setCells(Component[][] cells) {
        this.cells = cells;
    }
}// End of class