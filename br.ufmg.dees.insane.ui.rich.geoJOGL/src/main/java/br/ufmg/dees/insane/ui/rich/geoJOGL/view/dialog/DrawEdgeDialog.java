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

package br.ufmg.dees.insane.ui.rich.geoJOGL.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;

/**
 * A dialog to input a point. <br>
 * @author Vilela, Carlos Henrique Belém
 * @since 21 out 2008
 */
public class DrawEdgeDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// fields
	private DecimalField fieldForV1Id;
	private DecimalField fieldForV2Id;

	// labels
	private JLabel labelV1Id;
	private JLabel labelV2Id;

	// buttons
	private JButton okButton;
	private JButton cancelButton;

	// panel
	private JPanel panel;

	private InternalInterfaceGeoJOGL intFrame;
	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLViewState state;

	private String vertexStartId;
	private String vertexEndId;
	private Vertex vStart;
	private Vertex vEnd;

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public DrawEdgeDialog(InternalInterfaceGeoJOGL parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.dataStructure = ((GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.state = (GeoJOGLViewState) ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		// ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp",
		// intFrame.getOwner().getLocale());
		initComponents();
	}

	// ****************************************************************************

	/**
	 * Initializes the components of the dialog.
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		this.setSize(new Dimension(150, 180));
		this.setPreferredSize(new Dimension(150, 180));
		this.setMaximumSize(new Dimension(150, 180));
		this.setMinimumSize(new Dimension(150, 180));

		this.setResizable(false);
		this.setTitle("Draw Edge");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, "Vertices IDs", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 132, 145);
		getContentPane().add(panel);

		// labels
		// initial vertex
		labelV1Id = new JLabel();
		labelV1Id.setText("Initial Vertex");
		labelV1Id.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelV1Id);
		labelV1Id.setBounds(10, 15, 65, 25);
		// final vertex
		labelV2Id = new JLabel();
		labelV2Id.setText("Final Vertex");
		labelV2Id.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelV2Id);
		labelV2Id.setBounds(10, 45, 65, 25);

		// fields
		// initial vertex
		fieldForV1Id = new DecimalField();
		fieldForV1Id.setText("0");
		fieldForV1Id.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForV1Id);
		fieldForV1Id.setBounds(75, 15, 50, 25);
		// final vertex
		fieldForV2Id = new DecimalField();
		fieldForV2Id.setText("0");
		fieldForV2Id.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForV2Id);
		fieldForV2Id.setBounds(75, 45, 50, 25);

		// OK button
		okButton = new JButton();

		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(okButton);
		okButton.setBounds(28, 80, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				int vStartIdNum = (int) (Double.parseDouble(fieldForV1Id.getText()));
				int vEndIdNum = (int) (Double.parseDouble(fieldForV2Id.getText()));

				vertexStartId = (String) (vStartIdNum + "");
				vertexEndId = (String) (vEndIdNum + "");

				for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getVertexList().get(i).getId().trim()).equals(vertexStartId.trim())) {
						vStart = dataStructure.getPlanarSubdivision().getVertexList().get(i);
					}
					if ((dataStructure.getPlanarSubdivision().getVertexList().get(i).getId().trim()).equals(vertexEndId.trim())) {
						vEnd = dataStructure.getPlanarSubdivision().getVertexList().get(i);
					}
				}

				if ((vStart != vEnd) & (vStart != null) & (vEnd != null)) {
					EulerOperatorME opME = new EulerOperatorME(dataStructure);
					opME.addEdge(vStart, vEnd);
					((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
					((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
					((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
					((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				} else {
					if (vStart == null) {
						System.out.println("O vértice [ID = " + vertexStartId + "] não existe!");
					}
					if (vEnd == null) {
						System.out.println("O vértice [ID = " + vertexEndId + "] não existe!");
					}
					if ((vEnd == null) & (vStart == null)) {
						System.out.println("Os vértices [ID = " + vertexEndId + "] não existem!");
					}
					if (vStart == vEnd) {
						System.out.println("Os vértices [ID = " + vertexStartId + "] são iguais!");
					}
				}
				
				close();

			}
		});

		// Cancel button
		cancelButton = new JButton();
		cancelButton.setText("Cancel");
		cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(cancelButton);
		cancelButton.setBounds(28, 110, 80, 25);
		cancelButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});

		// panel.updateUI();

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
