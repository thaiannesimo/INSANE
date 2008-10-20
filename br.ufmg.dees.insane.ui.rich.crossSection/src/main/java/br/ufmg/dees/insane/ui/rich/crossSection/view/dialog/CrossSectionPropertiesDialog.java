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
import java.awt.TextField;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

/**This is the dialog box for the DiscretizeCrossSectionCommand. 
 * @author Débora Cordeiro
 * @since 2008 
 */
public class CrossSectionPropertiesDialog extends JDialog {

//Variables declaration
	
	private static final long serialVersionUID = 1L;
	//fields
	private TextField fieldForA;
	private TextField fieldForIx;
	private TextField fieldForIy;
	private TextField fieldForIz;
	//labels
	private JLabel labelA;
	private JLabel labelIx;
	private JLabel labelIy;
	private JLabel labelIz;
	//buttons
	private JButton okButton;

	private JPanel panel;
	private InternalInterfaceCrossSection intFrame;
	private CrossSectionViewState state;

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public CrossSectionPropertiesDialog(InternalInterfaceCrossSection parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.state = (CrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL();
		//this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp", intFrame.getOwner().getLocale());
		initComponents();
	}
	
	private void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		this.setSize(new Dimension(250, 190));
		this.setPreferredSize(new Dimension(250, 190));
		this.setMaximumSize(new Dimension(250, 190));
		this.setMinimumSize(new Dimension(250, 190));

		this.setResizable(false);
		this.setTitle("Cross Section Properties");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
	
		getContentPane().setLayout(null);
		
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null,"Information",
				TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 230, 115);
		getContentPane().add(panel);
		
		//labels
		// area
		labelA = new JLabel();
		labelA.setText("Area: ");
		labelA.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelA);
		labelA.setBounds(10, 20, 100, 25);
		// Ix
		labelIx = new JLabel();
		labelIx.setText("Ix: ");
		labelIx.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelIx);
		labelIx.setBounds(10, 50, 100, 25);
		// Iy
		labelIy = new JLabel();
		labelIy.setText("Iy: ");
		labelIy.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelIy);
		labelIy.setBounds(10, 80, 100, 25);
		// Iz
		labelIz = new JLabel();
		labelIz.setText("Iz: ");
		labelIz.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelIy);
		labelIz.setBounds(10, 80, 100, 25);
	
		//fields
		fieldForA = new TextField();
		fieldForA.setText("");
		fieldForA.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForA);
		fieldForA.setBounds(110, 20, 50, 25);
		
		fieldForIx = new TextField();
		fieldForIx.setText("");
		fieldForIx.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForIx);
		fieldForIx.setBounds(110, 50, 50, 25);
		
		fieldForIy = new TextField();
		fieldForIy.setText("");
		fieldForIy.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForIy);
		fieldForIy.setBounds(110, 80, 50, 25);
		
		fieldForIy = new TextField();
		fieldForIy.setText("");
		fieldForIy.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForIy);
		fieldForIy.setBounds(110, 80, 50, 25);
		
		// OK button
		okButton = new JButton();
		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(30, 130, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
			
			close();
				
			}	
		});
			
	} //end of initComponents
	
	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}
	
}
