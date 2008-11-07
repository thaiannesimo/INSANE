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
package br.ufmg.dees.insane.ui.rich.crossSection.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**This is the dialog box for the ChangeColorCommand. 
 * @author Débora Cordeiro
 * @since 2008 
 */
public class ChangeColorDialog extends JDialog {
	//Variables declaration

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	//labels
	private JLabel labelColorLine;
	private JLabel labelColorBody;

	//buttons
	private JButton btnColorLine;
	private JButton btnColorBody;
	
	private JPanel panel;
	private InternalInterfaceCrossSection intFrame;
	private CrossSectionViewState state;


	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public ChangeColorDialog(InternalInterfaceCrossSection parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.state = (CrossSectionViewState) ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		//this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp", intFrame.getOwner().getLocale());
		initComponents();
	}
	
	/**
	 * The method initializes this dialog.
	 */
	private void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		this.setSize(new Dimension(200, 120));
		this.setPreferredSize(new Dimension(200, 120));
		this.setMaximumSize(new Dimension(200, 120));
		this.setMinimumSize(new Dimension(200, 120));

		this.setResizable(false);
		this.setTitle("Color Settings");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, "Elements", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 180, 80);
		getContentPane().add(panel);

		//labels
		// line
		labelColorLine = new JLabel();
		labelColorLine.setText("Line");
		labelColorLine.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelColorLine);
		labelColorLine.setBounds(10, 20, 40, 25);
		// body
		labelColorBody = new JLabel();
		labelColorBody.setText("Body");
		labelColorBody.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelColorBody);
		labelColorBody.setBounds(10, 50, 40, 25);

		// buttons

		btnColorLine = new JButton();
		btnColorLine.setBackground(state.getPolygonVisualizable().getColorLine());
		btnColorLine.setBounds(50, 20, 100, 25);
		btnColorLine.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorLine.setBackground(JColorChooser.showDialog(intFrame, "", btnColorLine.getBackground()));
				state.getPolygonVisualizable().setColorLine(btnColorLine.getBackground());
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		panel.add(btnColorLine);

		btnColorBody = new JButton();
		btnColorBody.setBackground(state.getPolygonVisualizable().getColorBody());
		btnColorBody.setBounds(50, 50, 100, 25);
		btnColorBody.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorBody.setBackground(JColorChooser.showDialog(intFrame, "", btnColorBody.getBackground()));
				state.getPolygonVisualizable().setColorBody(btnColorBody.getBackground());
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		panel.add(btnColorBody);

	}

	/**
	 * The method disposes this dialog.
	 */

	private void close() {
		this.dispose();
	}

}
