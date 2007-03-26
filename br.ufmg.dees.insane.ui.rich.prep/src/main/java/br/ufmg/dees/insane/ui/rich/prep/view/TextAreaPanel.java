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
package br.ufmg.dees.insane.ui.rich.prep.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import br.ufmg.dees.insane.ui.rich.prep.view.dialog.TextAreaDialog;

/**
 * A class representing console dialog on desktop.<br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 */
public class TextAreaPanel extends JPanel {
	
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	private JButton editBtn, clearBtn;
	private DesktopPrep parent;
	private JTextArea textArea;
	
//  ****************************************************************************
	
	public TextAreaPanel(DesktopPrep par) {
		
		super(new BorderLayout(5, 1));
		parent = par;

        // Botões
		editBtn = new JButton("History");
		editBtn.setPreferredSize(new Dimension(75,15));
		editBtn.addActionListener(new ActionListener(){
		     public void actionPerformed(ActionEvent event)
			 { 
		    	 new TextAreaDialog(parent, "Commands History", true, textArea);
		     }
			}); 

		clearBtn = new JButton("Clear");
		clearBtn.setPreferredSize(new Dimension(75,15));
		clearBtn.addActionListener(new ActionListener(){
			     public void actionPerformed(ActionEvent event)
				 { 
			    	 clear();
			     }
				}); 
		
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(2,1,1,1));
        buttonPanel.add(editBtn);
        buttonPanel.add(clearBtn);

	
		textArea = new JTextArea(2, 100);
		textArea.setLineWrap(true);
		textArea.setEditable(false);
		
		JScrollPane scroller = new JScrollPane(textArea, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		
		this.add( scroller, BorderLayout.CENTER);
		this.add( buttonPanel, BorderLayout.EAST);
		this.setBorder(BorderFactory.createEmptyBorder(3,5,1,5));
	}
	
//  ****************************************************************************
		
	public void setText(String str) {
		textArea.setText(str);
		textArea.setCaretPosition(textArea.getText().length());
	};
	
//  ****************************************************************************
	
	public void addText(String str) {
		textArea.append("\n");
		textArea.append(str);
		textArea.setCaretPosition(textArea.getText().length());
	};

//  ****************************************************************************
	
	public void clear() {
		textArea.setText("Universidade Federal de Minas Gerais");
		textArea.append("\nEscola de Engenharia");
		textArea.setCaretPosition(textArea.getText().length());
	}
	
//  ****************************************************************************
	
	public JTextArea getTextArea()
	{
		return this.textArea;
	}
	
	
//  ****************************************************************************
}
