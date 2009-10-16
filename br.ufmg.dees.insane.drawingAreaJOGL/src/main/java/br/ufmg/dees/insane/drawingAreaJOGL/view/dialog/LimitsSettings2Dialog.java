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

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A dialog to Grid Command.
 * @author Reginaldo Ferreira, Roque Pitangueira, Samuel Penna, Debora Cordeiro
 * @since 22/06/2007
 * @version 16/10/2009
 */
public class LimitsSettings2Dialog extends JDialog implements ActionListener {

	// -----------------------------------------------------------------------------
	// Fields
	// -----------------------------------------------------------------------------

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
	public static final int CANCEL_OPTION = 1;
	private JButton btnOk, btnCancel, btnBackground, btnGridColor, btnCaptureLimits;
	private int optionButton = CANCEL_OPTION;
	private Container container;
	private final InternalInterface intFrame;
	private final InsaneInterface frame;
	private final ResourceBundle bundle;
	private JTextField txtfX0, txtfY0, txtfZ0, txtfW, txtfH, txtfD, txtfGw, txtfGh, txtfGridColor, txtfBackground;
	private JCheckBox chkBoxAllWindows;
	private JLabel lblX0, lblY0, lblZ0, lblW, lblH, lblD, lblGw, lblGh, lblCapture, lblColor1, lblColor2;
	private double gridw, gridh;
	private final ViewStateJOGL state;
	private double[] limits = new double[6];
	private NumberFormat numberFormat;

	// -----------------------------------------------------------------------------
	// Constructor
	// -----------------------------------------------------------------------------

	/**
	 * Default constructor.
	 * @param parent A JInternalFrame.
	 */
	public LimitsSettings2Dialog(JInternalFrame parent) {
		this.intFrame = (InternalInterface) parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.state = ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		this.limits = (state.getLimits());
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", frame.getLocale());
		this.setTitle(bundle.getString("dlgLimDialog_msg0"));

		setUpFormat();

		initialize();

		this.setDimensionComponent(this, new Dimension(270, 397));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		this.setAlwaysOnTop(true);
		this.setResizable(false);
		this.setVisible(true);
		this.validate();
	}

	/** Initializes the components of the dialog. */
	public void initialize() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		// ----------------------------------------------------------------------
		// TextFields
		Dimension dimTxtFields = new Dimension(45, 25);

		txtfX0 = new JTextField(numberFormat.format(limits[0]));
		this.setDimensionComponent(txtfX0, dimTxtFields);

		txtfY0 = new JTextField(numberFormat.format(limits[1]));
		this.setDimensionComponent(txtfY0, dimTxtFields);

		txtfZ0 = new JTextField(numberFormat.format(limits[2]));
		this.setDimensionComponent(txtfZ0, dimTxtFields);

		txtfW = new JTextField(numberFormat.format(limits[3]));
		this.setDimensionComponent(txtfW, dimTxtFields);

		txtfH = new JTextField(numberFormat.format(limits[4]));
		this.setDimensionComponent(txtfH, dimTxtFields);
		
		txtfD = new JTextField(numberFormat.format(limits[5]));
		this.setDimensionComponent(txtfD, dimTxtFields);

		txtfGw = new JTextField("" + state.getGridXInc());
		this.setDimensionComponent(txtfGw, dimTxtFields);

		txtfGh = new JTextField("" + state.getGridYInc());
		this.setDimensionComponent(txtfGh, dimTxtFields);

		txtfGridColor = new JTextField();
		txtfGridColor.setEditable(false);
		txtfGridColor.setBackground(state.getGridColor());
		this.setDimensionComponent(txtfGridColor, new Dimension(75, 25));

		txtfBackground = new JTextField();
		txtfBackground.setEditable(false);
		txtfBackground.setBackground(state.getBgcolor());
		this.setDimensionComponent(txtfBackground, new Dimension(75, 25));

		// ----------------------------------------------------------------------
		// Labels

		Dimension dimLbl = new Dimension(65, 25);

		lblX0 = new JLabel(bundle.getString("dlgLimDialog_msg2"));
		this.setDimensionComponent(lblX0, dimLbl);

		lblY0 = new JLabel(bundle.getString("dlgLimDialog_msg3"));
		this.setDimensionComponent(lblY0, dimLbl);
		
		lblZ0 = new JLabel("Z-start");
		this.setDimensionComponent(lblZ0, dimLbl);

		lblW = new JLabel(bundle.getString("dlgLimDialog_msg4"));
		this.setDimensionComponent(lblW, dimLbl);

		lblH = new JLabel(bundle.getString("dlgLimDialog_msg5"));
		this.setDimensionComponent(lblH, dimLbl);
		
		lblD = new JLabel("Depth");
		this.setDimensionComponent(lblD, dimLbl);

		lblGw = new JLabel(bundle.getString("dlgGrid_msg4"));
		this.setDimensionComponent(lblGw, new Dimension(50, 25));

		lblGh = new JLabel(bundle.getString("dlgGrid_msg5"));
		this.setDimensionComponent(lblGh, new Dimension(50, 25));

		lblCapture = new JLabel(bundle.getString("dlgLimDialog_msg9"));
		this.setDimensionComponent(lblCapture, new Dimension(105, 25));

		lblColor1 = new JLabel(bundle.getString("dlgLimDialog_msg7"));
		this.setDimensionComponent(lblColor1, new Dimension(70, 25));

		lblColor2 = new JLabel(bundle.getString("dlgLimDialog_msg8"));
		this.setDimensionComponent(lblColor2, new Dimension(70, 25));

		// ----------------------------------------------------------------------
		// Buttons
		Dimension dimButtons = new Dimension(85, 25);

		btnCaptureLimits = new JButton(bundle.getString("btnCaptureLimits"));
		this.setDimensionComponent(btnCaptureLimits, dimButtons);
		btnCaptureLimits.addActionListener(this);

		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.addActionListener(this);

		btnCancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.addActionListener(this);
		getRootPane().setDefaultButton(btnCancel);

		btnBackground = new JButton(bundle.getString("btnBackgroundChoose"));
		this.setDimensionComponent(btnBackground, new Dimension(85, 25));
		btnBackground.addActionListener(this);

		btnGridColor = new JButton(bundle.getString("btnGridColorChoose"));
		this.setDimensionComponent(btnGridColor, new Dimension(85, 25));
		btnGridColor.addActionListener(this);

		// ----------------------------------------------------------------------
		// CheckBox

		chkBoxAllWindows = new JCheckBox(bundle.getString("dlgLimDialog_msg10"));
		this.setDimensionComponent(chkBoxAllWindows, new Dimension(270, 30));
		chkBoxAllWindows.setSelected(false);

		// ----------------------------------------------------------------------
		// panel Limits
		FlowLayout layout = new FlowLayout(FlowLayout.LEFT);
		layout.setHgap(5);

		JPanel panelLimits = new JPanel();
		panelLimits.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLimDialog_msg1")));
		panelLimits.setLayout(new BoxLayout(panelLimits, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelLimits, new Dimension(270, 150));

		JPanel panelln1 = new JPanel();
		panelln1.setLayout(layout);
		this.setDimensionComponent(panelln1, new Dimension(270, 30));
		panelln1.add(lblX0);
		panelln1.add(txtfX0);
		panelln1.add(lblW);
		panelln1.add(txtfW);
		
		JPanel panelln2 = new JPanel();
		panelln2.setLayout(layout);
		this.setDimensionComponent(panelln2, new Dimension(270, 30));
		panelln2.add(lblY0);
		panelln2.add(txtfY0);
		panelln2.add(lblH);
		panelln2.add(txtfH);
		
		JPanel panelln3 = new JPanel();
		panelln3.setLayout(layout);
		this.setDimensionComponent(panelln3, new Dimension(270, 30));
		panelln3.add(lblZ0);
		panelln3.add(txtfZ0);
		panelln3.add(lblD);
		panelln3.add(txtfD);

		JPanel panelln4 = new JPanel();
		panelln4.setLayout(layout);
		this.setDimensionComponent(panelln4, new Dimension(270, 30));
		panelln4.add(lblCapture);
		panelln4.add(btnCaptureLimits);

		panelLimits.add(panelln1);
		panelLimits.add(panelln2);
		panelLimits.add(panelln3);
		panelLimits.add(panelln4);
		// ----------------------------------------------------------------------
		// panel GridSpacing
		FlowLayout layout1 = new FlowLayout(FlowLayout.CENTER);
		layout1.setHgap(15);

		JPanel panelGridSpacing = new JPanel();
		panelGridSpacing.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgGrid_msg2")));
		panelGridSpacing.setLayout(layout1);
		this.setDimensionComponent(panelGridSpacing, new Dimension(270, 60));
		panelGridSpacing.add(lblGw);
		panelGridSpacing.add(txtfGw);
		panelGridSpacing.add(lblGh);
		panelGridSpacing.add(txtfGh);

		// ----------------------------------------------------------------------
		// panel Color
		FlowLayout layout2 = new FlowLayout(FlowLayout.LEFT);
		// layout2.setHgap(15);

		JPanel panelColor = new JPanel();
		panelColor.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLimDialog_msg6")));
		panelColor.setLayout(new BoxLayout(panelColor, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelColor, new Dimension(270, 90));

		JPanel panelGridColor = new JPanel();
		panelGridColor.setLayout(layout2);
		this.setDimensionComponent(panelGridColor, new Dimension(270, 30));
		panelGridColor.add(lblColor1);
		panelGridColor.add(txtfGridColor);
		panelGridColor.add(btnGridColor);

		JPanel pabelBackground = new JPanel();
		pabelBackground.setLayout(layout2);
		this.setDimensionComponent(pabelBackground, new Dimension(270, 30));
		pabelBackground.add(lblColor2);
		pabelBackground.add(txtfBackground);
		pabelBackground.add(btnBackground);

		panelColor.add(pabelBackground);
		panelColor.add(panelGridColor);

		// ----------------------------------------------------------------------
		// panelNorth
		JPanel panelNorth = new JPanel();
		panelNorth.setLayout(new BoxLayout(panelNorth, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelNorth, new Dimension(270, 270));
		panelNorth.add(panelLimits);
		panelNorth.add(panelGridSpacing);
		panelNorth.add(panelColor);

		// ----------------------------------------------------------------------
		// panelButtons
		JPanel panelButtons = new JPanel();
		FlowLayout layout3 = new FlowLayout(FlowLayout.CENTER);
		layout3.setHgap(35);
		panelButtons.setLayout(layout3);
		this.setDimensionComponent(panelButtons, new Dimension(270, 70));
		panelButtons.add(chkBoxAllWindows);
		panelButtons.add(btnOk);
		panelButtons.add(btnCancel);
		panelButtons.add(new JLabel(" "));

		// ----------------------------------------------------------------------
		// The Container
		container = getContentPane();
		container.setLayout(new BorderLayout());
		container.add(BorderLayout.CENTER, panelNorth);
		container.add(BorderLayout.SOUTH, panelButtons);
	}

	/**
	 * Sets the dimensions for the components.
	 * @param comp The Component.
	 * @param dim The Dimension.
	 */
	private void setDimensionComponent(Component comp, Dimension dim) {
		comp.setSize(dim);
		comp.setPreferredSize(dim);
		comp.setMinimumSize(dim);
		comp.setMaximumSize(dim);
	}

	/**
	 * Returns the option_button.
	 * @return optionButton
	 */
	public int getOptionButton() {
		return this.optionButton;
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == btnOk) {
			this.applySettings();
			this.optionButton = OK_OPTION;
			this.setVisible(false);
		} else if (e.getSource() == btnBackground) {
			txtfBackground.setBackground(JColorChooser.showDialog(this, bundle.getString("dlgLimDialog_msg6"), txtfBackground.getBackground()));
			this.applyColors();
		} else if (e.getSource() == btnGridColor) {
			txtfGridColor.setBackground(JColorChooser.showDialog(this, bundle.getString("dlgLimDialog_msg6"), txtfGridColor.getBackground()));
			this.applyColors();
		} else if (e.getSource() == btnCaptureLimits) {
			captureLimits();
		} else {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
		}
	}

	/** Apply the chooses. */
	private void applySettings() {
		if (chkBoxAllWindows.isSelected()) {

			try {
				gridw = Double.valueOf(this.txtfGw.getText());
				gridh = Double.valueOf(this.txtfGh.getText());
//				state.setGridIncrements(gridw, gridh);
//				intFrame.getView().getDrawingArea().setGridIncs(gridw, gridh);
//
				limits[0] = Double.valueOf(this.txtfX0.getText());
				limits[1] = Double.valueOf(this.txtfY0.getText());
				limits[2] = Double.valueOf(this.txtfZ0.getText());
				limits[3] = Double.valueOf(this.txtfW.getText());
				limits[4] = Double.valueOf(this.txtfH.getText());
				limits[5] = Double.valueOf(this.txtfD.getText());

				JInternalFrame[] desktopViews = frame.getDesktop().getAllFrames();
				int nViewsDtk = desktopViews.length;
				InternalInterface intF;

				for (int i = 0; i < nViewsDtk; i++) {
					intF = (InternalInterface) desktopViews[i];
					
					((IViewJOGL) intF.getView()).getViewStateJOGL().setFirstLimits(limits);
					((IViewJOGL) intF.getView()).getViewStateJOGL().setLimits(limits);
					((IViewJOGL) intF.getView()).getViewStateJOGL().setBasePoint(new Vertex("", new IPoint3d(limits[0], limits[1], limits[2])));
					((IViewJOGL) intF.getView()).getViewStateJOGL().setLimitsHasChanged(true);
					((IViewJOGL) intF.getView()).getDrawingAreaJOGL().recompose();
					((IViewJOGL) intF.getView()).getDrawingAreaJOGL().display();
					
				}
			} catch (Exception exc) {
				String msg = bundle.getString("dlgAlertMsg2");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				txtfX0.requestFocus();
			}

		} else {

			try {
				//gridw = Double.valueOf(this.txtfGw.getText());
				//gridh = Double.valueOf(this.txtfGh.getText());
				//state.setGridIncrements(gridw, gridh);
			//	intFrame.getView().getDrawingArea().setGridIncs(gridw, gridh);

				limits[0] = Double.valueOf(this.txtfX0.getText());
				limits[1] = Double.valueOf(this.txtfY0.getText());
				limits[2] = Double.valueOf(this.txtfZ0.getText());
				limits[3] = Double.valueOf(this.txtfW.getText());
				limits[4] = Double.valueOf(this.txtfH.getText());
				limits[5] = Double.valueOf(this.txtfD.getText());
				
				InternalInterface intF = this.intFrame;
					
				((IViewJOGL) intF.getView()).getViewStateJOGL().setFirstLimits(limits);
				((IViewJOGL) intF.getView()).getViewStateJOGL().setLimits(limits);
				((IViewJOGL) intF.getView()).getViewStateJOGL().setBasePoint(new Vertex("", new IPoint3d(limits[0], limits[1], limits[2])));
				((IViewJOGL) intF.getView()).getViewStateJOGL().setLimitsHasChanged(true);
				((IViewJOGL) intF.getView()).getDrawingAreaJOGL().recompose();
				((IViewJOGL) intF.getView()).getDrawingAreaJOGL().display();
				

			} catch (Exception exc) {
				String msg = bundle.getString("dlgAlertMsg2");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				txtfX0.requestFocus();
			}
		}

	}

	/** Apply the colors. */
	private void applyColors() {
		if (chkBoxAllWindows.isSelected()) {
			JInternalFrame[] desktopViews = frame.getDesktop().getAllFrames();
			int nViewsDtk = desktopViews.length;
			InternalInterface intF;

			for (int i = 0; i < nViewsDtk; i++) {
				intF = (InternalInterface) desktopViews[i];

				(intF.getView().getViewState()).setGridColor(txtfGridColor.getBackground());
				intF.getView().getDrawingArea().setGridColor(txtfGridColor.getBackground());

				(intF.getView().getViewState()).setBgcolor(txtfBackground.getBackground());
				//intF.getView().getDrawingArea().setBackground(txtfBackground.getBackground());

				intF.getView().getDrawingArea().repaint();
			}

		} else {
			InternalInterface intF = (InternalInterface) frame.getDesktop().getSelectedFrame();

			(intF.getView().getViewState()).setGridColor(txtfGridColor.getBackground());
			intF.getView().getDrawingArea().setGridColor(txtfGridColor.getBackground());

			(intF.getView().getViewState()).setBgcolor(txtfBackground.getBackground());
			intF.getView().getDrawingArea().setBackground(txtfBackground.getBackground());

			intF.getView().getDrawingArea().repaint();
		}

	}

	/** Apply the limits. */
	private void captureLimits() {
//		if (chkBoxAllWindows.isSelected()) {
//			try {
//				JInternalFrame[] desktopViews = frame.getDesktop().getAllFrames();
//				int nViewsDtk = desktopViews.length;
//				InternalInterface intF;
//
//				for (int i = 0; i < nViewsDtk; i++) {
//					intF = (InternalInterface) desktopViews[i];
//
//					Rectangle2D.Double limits = ((InternalInterface) frame.getDesktop().getSelectedFrame()).getView().getViewState().getLimits();
//					intF.getView().getViewState().setInitialLimits(limits);
//					this.txtfX0.setText(numberFormat.format(limits.x));
//					this.txtfY0.setText(numberFormat.format(limits.y));
//					this.txtfW.setText(numberFormat.format(limits.width));
//					this.txtfH.setText(numberFormat.format(limits.height));
//
//					intF.getView().getDrawingArea().setZoom(limits);
//					intF.getView().getDrawingArea().repaint();
//				}
//			} catch (Exception exc) {
//				String msg = bundle.getString("dlgAlertMsg2");
//				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
//				txtfX0.requestFocus();
//			}
//
//		} else {
			
				double[] newLimits = new double[6];
				newLimits[0] = ((IViewJOGL) intFrame.getView()).getViewStateJOGL().getBasePoint().getCoords().getX();
				newLimits[1] = ((IViewJOGL) intFrame.getView()).getViewStateJOGL().getBasePoint().getCoords().getY();
				newLimits[2] = ((IViewJOGL) intFrame.getView()).getViewStateJOGL().getBasePoint().getCoords().getZ();
				newLimits[3] = ((IViewJOGL) intFrame.getView()).getViewStateJOGL().getLimits()[3];
				newLimits[4] = ((IViewJOGL) intFrame.getView()).getViewStateJOGL().getLimits()[4];
				newLimits[5] = ((IViewJOGL) intFrame.getView()).getViewStateJOGL().getLimits()[5];
				
				this.txtfX0.setText(numberFormat.format(newLimits[0]));
				this.txtfY0.setText(numberFormat.format(newLimits[1]));
				this.txtfZ0.setText(numberFormat.format(newLimits[2]));
				this.txtfW.setText(numberFormat.format(newLimits[3]));
				this.txtfH.setText(numberFormat.format(newLimits[4]));
				this.txtfD.setText(numberFormat.format(newLimits[5]));
				
			
	//		}

	}

	/**
	 * Sets the number format.
	 */
	private void setUpFormat() {
		numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(3);
	}

} // end

