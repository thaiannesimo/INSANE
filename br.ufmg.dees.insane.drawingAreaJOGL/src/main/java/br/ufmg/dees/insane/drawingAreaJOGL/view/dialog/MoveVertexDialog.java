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
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.command.ZoomExtendsCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A dialog to move objects. <br>
 * @author Vilela, Carlos Henrique Belem
 * @since 16 fev 2009
 */
public class MoveVertexDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	
	// fields
	private DecimalField fieldForX;
	private DecimalField fieldForY;
	private DecimalField fieldForZ;
	
	// labels
	private JLabel labelX;
	private JLabel labelY;
	private JLabel labelZ;
	
	// buttons
	private JButton moveButton;
	private JButton cancelButton;
	
	// panel
	private JPanel panel;

	private InternalInterface intFrame;
	private ControllerJOGL controller;
	private DrawingAreaJOGL da;
	private HalfEdgeDataStructure dataStructure;
	private ResourceBundle bundle;

	private ArrayList<Vertex> vList;
	private ArrayList<Vertex> vCtrlList = new ArrayList<Vertex>();

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public MoveVertexDialog(InternalInterface parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = (DrawingAreaJOGL) ((IViewJOGL) parent.getView()).getDrawingAreaJOGL();
		this.dataStructure = controller.getDataStructure();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		vList = controller.getSelectedVerticesList();
		initComponents();
	}

	/**
	 * Initializes the components of the dialog.
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(150, 220);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgMVTitle"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, "Deltas", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 128, 185);
		getContentPane().add(panel);
		
		// labels
		// X
		labelX = new JLabel();
		labelX.setText("Delta X");
		labelX.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelX);
		labelX.setBounds(15, 18, 70, 25);
		// Y
		labelY = new JLabel();
		labelY.setText("Delta Y");
		labelY.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelY);
		labelY.setBounds(15, 48, 70, 25);
		// Z
		labelZ = new JLabel();
		labelZ.setText("Delta Z");
		labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelZ);
		labelZ.setBounds(15, 78, 70, 25);

		// fields
		// X
		fieldForX = new DecimalField();
		fieldForX.setText("0.0");
		fieldForX.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForX);
		fieldForX.setBounds(65, 18, 50, 25);
		// Y
		fieldForY = new DecimalField();
		fieldForY.setText("0.0");
		fieldForY.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForY);
		fieldForY.setBounds(65, 48, 50, 25);
		// Z
		fieldForZ = new DecimalField();
		fieldForZ.setText("0.0");
		fieldForZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForZ);
		fieldForZ.setBounds(65, 78, 50, 25);

		// move button
		moveButton = new JButton();

		moveButton.setText(bundle.getString("dlgMEMove"));
		moveButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(moveButton);
		moveButton.setBounds(25, 120, 80, 25);
		moveButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
				double deltaX = Double.parseDouble(fieldForX.getText());
				double deltaY = Double.parseDouble(fieldForY.getText());
				double deltaZ = Double.parseDouble(fieldForZ.getText());
				
				for (int i = 0; i < vList.size(); i++) {
					if (vList.get(i).isCtrlVertex()) {
						vCtrlList.add(vList.get(i));
						vList.remove(i);
					}
				}
				
				for (int i = 0; i < vList.size(); i++) {
					vList.get(i).getCoords().setX(vList.get(i).getCoords().getX() + deltaX);
					vList.get(i).getCoords().setY(vList.get(i).getCoords().getY() + deltaY);
					vList.get(i).getCoords().setZ(vList.get(i).getCoords().getZ() + deltaZ);
					
					for (int j = 0; j < dataStructure.getEdges(vList.get(i)).size(); j++) {
						if (dataStructure.getEdges(vList.get(i)).get(j).getShapeCurve() instanceof Circle) {
							Circle circle = (Circle) dataStructure.getEdges(vList.get(i)).get(j).getShapeCurve();
							
							IPoint3d newCenter = new IPoint3d(circle.getCenter().getX() + deltaX,
															  circle.getCenter().getY() + deltaY,
															  circle.getCenter().getZ() + deltaZ);
							
							circle.getCenter().setX(newCenter.getX());
							circle.getCenter().setY(newCenter.getY());
							circle.getCenter().setZ(newCenter.getZ());
							
							circle.makeAuxiliarPoints();
							vCtrlList.remove(dataStructure.getVertex(newCenter));
						} else if (dataStructure.getEdges(vList.get(i)).get(j).getShapeCurve() instanceof Arc) {
							Arc arc = (Arc) dataStructure.getEdges(vList.get(i)).get(j).getShapeCurve();
							
							IPoint3d newCenter = new IPoint3d(arc.getCenter().getX() + deltaX,
									  						  arc.getCenter().getY() + deltaY,
									  						  arc.getCenter().getZ() + deltaZ);
	
							arc.getCenter().setX(newCenter.getX());
							arc.getCenter().setY(newCenter.getY());
							arc.getCenter().setZ(newCenter.getZ());
							
							IPoint3d newAux = new IPoint3d(arc.getAuxiliarPoint().getX() + deltaX,
			  						  					   arc.getAuxiliarPoint().getY() + deltaY,
			  						  					   arc.getAuxiliarPoint().getZ() + deltaZ);

							arc.getAuxiliarPoint().setX(newAux.getX());
							arc.getAuxiliarPoint().setY(newAux.getY());
							arc.getAuxiliarPoint().setZ(newAux.getZ());
							
							vCtrlList.remove(dataStructure.getVertex(newCenter));
							vCtrlList.remove(dataStructure.getVertex(newAux));
							
							if (vList.get(i).getCoords().equals(arc.getStart())) {
								vList.remove(arc.getEnd());
								arc.getEnd().setX(arc.getEnd().getX() + deltaX);
								arc.getEnd().setY(arc.getEnd().getY() + deltaY);
								arc.getEnd().setZ(arc.getEnd().getZ() + deltaZ);
							} else if (vList.get(i).getCoords().equals(arc.getEnd())) {
								vList.remove(arc.getStart());
								arc.getStart().setX(arc.getStart().getX() + deltaX);
								arc.getStart().setY(arc.getStart().getY() + deltaY);
								arc.getStart().setZ(arc.getStart().getZ() + deltaZ);
							}
							
							arc.makeAuxiliarPoints();
						}
					} 
				}
				
				for (int i = 0; i < vCtrlList.size(); i++) {
					if (!vCtrlList.get(i).isNotMovable()) {
						vCtrlList.get(i).getCoords().setX(vCtrlList.get(i).getCoords().getX() + deltaX);
						vCtrlList.get(i).getCoords().setY(vCtrlList.get(i).getCoords().getY() + deltaY);
						vCtrlList.get(i).getCoords().setZ(vCtrlList.get(i).getCoords().getZ() + deltaZ);
					}
				}

				if (((IViewJOGL) controller.getView()).getViewStateJOGL().getFit()) {
					new ZoomExtendsCommandJOGL(intFrame).execute();
				}
				
				da.recompose();
				da.display();
				
				controller.deSelectAll();
				close();
				
			}
		});

		// cancel button
		cancelButton = new JButton();
		cancelButton.setText(bundle.getString("dlgCancel"));
		cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(cancelButton);
		cancelButton.setBounds(25, 150, 80, 25);
		cancelButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});

		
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
