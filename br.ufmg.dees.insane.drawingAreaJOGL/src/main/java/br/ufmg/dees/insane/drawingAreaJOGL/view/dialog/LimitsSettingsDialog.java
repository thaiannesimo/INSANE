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
package br.ufmg.dees.insane.drawingAreaJOGL.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.TextField;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;

/**This is the dialog box for the DiscretizeCrossSectionCommand. 
 * @author Debora Cordeiro, Carlos Belem
 * @since 22 abr 2009
 */
public class LimitsSettingsDialog extends JDialog {

	//Variables declaration
	private static final long serialVersionUID = 1L;
	private ResourceBundle bundle;

	//fields
	private TextField fieldForX;
	private TextField fieldForY;
	private TextField fieldForZ;
	//labels
	private JLabel labelX;
	private JLabel labelY;
	private JLabel labelZ;
	//buttons
	private JButton okButton;
	private JButton cancelButton;
	
	// check box
	private JCheckBox fit;

	private JPanel panel;
	private InternalInterface intFrame;
	private ViewStateJOGL state;

	/**
	 * The Constructor method for this class. This Dialog allows the user to change the limits. 
	 * @param parent the parent
	 * @param modal the modal
	 */
	public LimitsSettingsDialog(InternalInterface parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.state = (ViewStateJOGL) ((IViewJOGL) intFrame.getView()).getViewStateJOGL();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", intFrame.getOwner().getLocale());
		initComponents();
	}
	
	/**
	 * The method initializes this dialog.
	 */
	private void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		this.setSize(new Dimension(250, 220));
		this.setPreferredSize(new Dimension(250, 220));
		this.setMaximumSize(new Dimension(250, 220));
		this.setMinimumSize(new Dimension(250, 220));

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgSLTitle"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSLPPanel"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 230, 115);
		getContentPane().add(panel);

		//labels
		// x
		labelX = new JLabel();
		labelX.setText(bundle.getString("dlgSLLLabelX"));
		labelX.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelX);
		labelX.setBounds(10, 20, 100, 25);
		// y
		labelY = new JLabel();
		labelY.setText(bundle.getString("dlgSLLLabelY"));
		labelY.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelY);
		labelY.setBounds(10, 50, 100, 25);
		// z
		labelZ = new JLabel();
		labelZ.setText(bundle.getString("dlgSLLLabelZ"));
		labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelZ);
		labelZ.setBounds(10, 80, 100, 25);

		//fields
		fieldForX = new TextField();
		fieldForX.setText("" + ((IViewJOGL) intFrame.getView()).getViewStateJOGL().getLimits()[3]);
		fieldForX.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForX);
		fieldForX.setBounds(110, 20, 50, 25);

		fieldForY = new TextField();
		fieldForY.setText("" + ((IViewJOGL) intFrame.getView()).getViewStateJOGL().getLimits()[4]);
		fieldForY.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForY);
		fieldForY.setBounds(110, 50, 50, 25);

		fieldForZ = new TextField();
		fieldForZ.setText("" + ((IViewJOGL) intFrame.getView()).getViewStateJOGL().getLimits()[5]);
		fieldForZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForZ);
		fieldForZ.setBounds(110, 80, 50, 25);

		// OK button
		okButton = new JButton();

		okButton.setText(bundle.getString("dlgSLBtnOk"));
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(30, 130, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				double limX = Double.parseDouble(fieldForX.getText());
				double limY = Double.parseDouble(fieldForY.getText());
				double limZ = Double.parseDouble(fieldForZ.getText());
				
				((IViewJOGL) intFrame.getView()).getViewStateJOGL().setLimits(limX, limY, limZ);
				((IViewJOGL) intFrame.getView()).getViewStateJOGL().setLimitsHasChanged(true);
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
			
				if (fit.isSelected()) {
					((IViewJOGL) intFrame.getView()).getViewStateJOGL().setFit(true);
				} else {
					((IViewJOGL) intFrame.getView()).getViewStateJOGL().setFit(false);
				}
				close();
			}
		});

		// Cancel button
		cancelButton = new JButton();
		cancelButton.setText(bundle.getString("dlgSLBtnCancel"));
		cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(cancelButton);
		cancelButton.setBounds(140, 130, 80, 25);
		cancelButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				close();
			}
		});
		
		fit = new JCheckBox();
		ResourceBundle bundle2 = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		fit.setText(bundle2.getString("dlgFit"));
		fit.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(fit);
		fit.setBounds(10, 163, 250, 25);
		if (((IViewJOGL) intFrame.getView()).getViewStateJOGL().getFit()) {
			fit.setSelected(true);
		} else {
			fit.setSelected(false);
		}

	} //end of initComponents

	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/**
	 * @return the state
	 */
	public ViewStateJOGL getState() {
		return state;
	}

	/**
	 * @param state the state to set
	 */
	public void setState(ViewStateJOGL state) {
		this.state = state;
	}

}
