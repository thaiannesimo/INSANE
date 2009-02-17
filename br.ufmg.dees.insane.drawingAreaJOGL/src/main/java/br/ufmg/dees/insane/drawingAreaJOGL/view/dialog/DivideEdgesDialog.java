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
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;

/**
 * A dialog to break an edge into smaller edges. <br>
 * @author Vilela, Carlos Henrique Belem
 * @since 17 fev 2009
 */
public class DivideEdgesDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	
	// fields
	private DecimalField numberField;
	
	// labels
	private JLabel numberLabel;
	private JLabel segmentsLabel;
	
	// radio buttons
	private JRadioButton noNewEdgesRadioButton;
	private JRadioButton newEdgesRadioButton;
	
	// buttons
	private JButton okButton;
	private JButton cancelButton;
	
	// panel
	private JPanel panel;

	private InternalInterface intFrame;
	private HalfEdgeDataStructure dataStructure;
	private ControllerJOGL controller;
	private DrawingAreaJOGL da;
//	private GeoJOGLViewState state;

	private ArrayList<Edge> eList;

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public DivideEdgesDialog(InternalInterface parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.controller = (ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = (DrawingAreaJOGL) ((IViewJOGL) parent.getView()).getDrawingAreaJOGL();
		// this.state = (GeoJOGLViewState) ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		// this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp", intFrame.getOwner().getLocale());
		initComponents();
	}

	/**
	 * Initializes the components of the dialog.
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(200, 220);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Divide");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, "Characteristics", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 180, 170);
		getContentPane().add(panel);
		
		// number label
		numberLabel = new JLabel();
		numberLabel.setText("Divide in");
		numberLabel.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(numberLabel);
		numberLabel.setBounds(15, 20, 50, 25);

		// number field
		numberField = new DecimalField();
		numberField.setText("4");
		numberField.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(numberField);
		numberField.setBounds(60, 20, 20, 25);

		// segments label
		segmentsLabel = new JLabel();
		segmentsLabel.setText("segments.");
		segmentsLabel.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(segmentsLabel);
		segmentsLabel.setBounds(80, 20, 50, 25);
		
		// no new edges radio button
		noNewEdgesRadioButton = new JRadioButton();
		noNewEdgesRadioButton.setText("Only insert new vertices.");
		noNewEdgesRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		noNewEdgesRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		noNewEdgesRadioButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (noNewEdgesRadioButton.isSelected()) {
					newEdgesRadioButton.setSelected(false);
				} 
			}
		});
		noNewEdgesRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panel.add(noNewEdgesRadioButton);
		noNewEdgesRadioButton.setBounds(15, 55, 150, 20);
		
		// new edges radio button
		newEdgesRadioButton = new JRadioButton();
		newEdgesRadioButton.setText("Break on the intersections.");
		newEdgesRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		newEdgesRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		newEdgesRadioButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (newEdgesRadioButton.isSelected()) {
					noNewEdgesRadioButton.setSelected(false);
				} 
			}
		});
		newEdgesRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panel.add(newEdgesRadioButton);
		newEdgesRadioButton.setBounds(15, 75, 150, 20);
		
		// ok button
		okButton = new JButton();
		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(okButton);
		okButton.setBounds(55, 110, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				eList = controller.getSelectedEdgesList();
				double segments = Double.parseDouble(numberLabel.getText().trim());
				
				double deltaX = (eList.get(0).getVStart().getCoords().getX() - eList.get(0).getVEnd().getCoords().getX()) / segments ;
				double deltaY = (eList.get(0).getVStart().getCoords().getY() - eList.get(0).getVEnd().getCoords().getY()) / segments ;
				double deltaZ = (eList.get(0).getVStart().getCoords().getZ() - eList.get(0).getVEnd().getCoords().getZ()) / segments ;
				
				close();
			}
		});

		// cancel button
		cancelButton = new JButton();
		cancelButton.setText("Cancel");
		cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(cancelButton);
		cancelButton.setBounds(55, 140, 80, 25);
		cancelButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});

		newEdgesRadioButton.setSelected(true);
		
		//panel.updateUI();
		
	} // end of initComponents

	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub

	}

} // end
