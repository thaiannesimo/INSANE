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
import java.util.LinkedList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;

/**
 * A dialog to input a point. <br>
 * @author Vilela, Carlos Henrique Belém
 * @since 21 out 2008
 */
public class DrawFaceDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// field
	private DecimalField fieldForEdgeId;

	// label
	private JLabel labelEdgeId;

	// buttons
	private JButton finishFaceButton;
	private JButton closeButton;
	private JButton addEdgeButton;

	// panel
	private JPanel panel;

	private InternalInterfaceGeoJOGL intFrame;
	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLViewState state;

	private String edgeId;
	private Edge edge;
	private LinkedList<String> edgesIdsList = new LinkedList<String>();
	private LinkedList<Edge> edgesList = new LinkedList<Edge>();

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public DrawFaceDialog(InternalInterfaceGeoJOGL parent, boolean modal) {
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
		this.setTitle("Draw Face");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, "Edges IDs", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 132, 145);
		getContentPane().add(panel);

		// label
		labelEdgeId = new JLabel();
		labelEdgeId.setText("Edge ID");
		labelEdgeId.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelEdgeId);
		labelEdgeId.setBounds(10, 15, 65, 25);

		// field
		fieldForEdgeId = new DecimalField();
		fieldForEdgeId.setText("0");
		fieldForEdgeId.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForEdgeId);
		fieldForEdgeId.setBounds(75, 15, 50, 25);

		// add edge button
		addEdgeButton = new JButton();
		
		addEdgeButton.setText("+ Edge");
		addEdgeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(addEdgeButton);
		addEdgeButton.setBounds(28, 50, 80, 25);
		addEdgeButton.addActionListener(new ActionListener() {
			
			public void actionPerformed(ActionEvent event) {

				int eIdNum = (int) (Double.parseDouble(fieldForEdgeId.getText()));
				edgeId = (String) (eIdNum + "");
				edgesIdsList.add(edgeId);
						
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getEdgeList().get(i).getId().trim()).equals(edgeId.trim())) {
						edge = dataStructure.getPlanarSubdivision().getEdgeList().get(i);
						edgesList.add(edge);
						fieldForEdgeId.setText("0");
						fieldForEdgeId.repaint();	

					}
				}
			}
		});
		
		
		// add button
		finishFaceButton = new JButton();

		finishFaceButton.setText("Finish");
		finishFaceButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(finishFaceButton);
		finishFaceButton.setBounds(28, 80, 80, 25);
		finishFaceButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				if (edgesList.size() != 0) {
					EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
					//opMF.addFace(edgesList);
					((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
					((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
					((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
					((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
					((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
					((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
					((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
					((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				}
				
				edgesList.clear();
				
			}
		});

		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(closeButton);
		closeButton.setBounds(28, 110, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				edgesList.clear();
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
