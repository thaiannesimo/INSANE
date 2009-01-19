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

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;

/**
 * A dialog to list the number of vertices, edges and faces in the planar subdivision. <br>
 * @author Vilela, Carlos Henrique Belém
 * @since 05 nov 2008
 */
public class ShowIDsDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;

	// buttons
	private JButton verticesButton;
	private JButton edgesButton;
	private JButton facesButton;
	private JButton closeButton;

	// panel
	private JPanel panel;

	private InternalInterfaceGeoJOGL intFrame;
//	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLPrepController controller;
	private DrawingAreaJOGL da;
//	private GeoJOGLViewState state;

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public ShowIDsDialog(InternalInterfaceGeoJOGL parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		// this.dataStructure = ((GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.controller = (GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = (DrawingAreaJOGL) ((GeoJOGLView) (IViewJOGL) parent.getView()).getDrawingAreaJOGL();
		// this.state = (GeoJOGLViewState) ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		// ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp", intFrame.getOwner().getLocale());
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

		Dimension dim = new Dimension(133, 165);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Show IDs");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 115, 130);
		getContentPane().add(panel);

		// vertices' IDs button
		verticesButton = new JButton();
		verticesButton.setText("Vertices");
		verticesButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(verticesButton);
		verticesButton.setBounds(5, 5, 100, 25);
		verticesButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				if (!verticesButton.isSelected()) {
					verticesButton.setSelected(true);
					controller.getVertexComposer().getVisualizable().setLabelOn(true);
				} else {
					verticesButton.setSelected(false);
					controller.getVertexComposer().getVisualizable().setLabelOn(false);
				}
				controller.getVertexComposer().compose();
				controller.getEdgesComposer().compose();
				controller.getFacesComposer().compose();
				da.recompose();

			}
		});

		// edges' IDs button
		edgesButton = new JButton();
		edgesButton.setText("Edges");
		edgesButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(edgesButton);
		edgesButton.setBounds(5, 35, 100, 25);
		edgesButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				if (!edgesButton.isSelected()) {
					edgesButton.setSelected(true);
					controller.getEdgesComposer().getVisualizable().setLabelOn(true);
				} else {
					edgesButton.setSelected(false);
					controller.getEdgesComposer().getVisualizable().setLabelOn(false);
				}
				controller.getVertexComposer().compose();
				controller.getEdgesComposer().compose();
				controller.getFacesComposer().compose();
				da.recompose();

			}
		});
		
		// faces' IDs button
		facesButton = new JButton();
		facesButton.setText("Faces");
		facesButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(facesButton);
		facesButton.setBounds(5, 65, 100, 25);
		facesButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				if (!facesButton.isSelected()) {
					facesButton.setSelected(true);
					controller.getFacesComposer().getVisualizable().setLabelOn(true);
				} else {
					facesButton.setSelected(false);
					controller.getFacesComposer().getVisualizable().setLabelOn(false);
				}
				controller.getVertexComposer().compose();
				controller.getEdgesComposer().compose();
				controller.getFacesComposer().compose();
				da.recompose();

			}
		});

		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(closeButton);
		closeButton.setBounds(5, 100, 100, 25);
		closeButton.addActionListener(new ActionListener() {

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
