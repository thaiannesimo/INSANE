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
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.RectangularCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class DrawRectangleDialog extends JDialog {

	//Variables declaration
	
	private static final long serialVersionUID = 1L;
	
	//fields
	private DecimalField fieldForBase;
	private DecimalField fieldForHeight;
	//labels
	private JLabel labelBase;
	private JLabel labelHeight;
	//buttons
	private JButton okButton;
	private JButton cancelButton;
	
	private JPanel panel;
	private InternalInterfaceCrossSection intFrame;
	private CrossSectionViewState state;
	
	private ArrayList<IPoint3d> pointList= new ArrayList<IPoint3d>();

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public DrawRectangleDialog(InternalInterfaceCrossSection parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.state = (CrossSectionViewState) ((IViewJOGL)intFrame.getView()).getViewStateJOGL();
		//this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp", intFrame.getOwner().getLocale());
		initComponents();
	}
	
	private void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		
		this.setSize(new Dimension(250, 150));
		this.setPreferredSize(new Dimension(250, 150));
		this.setMaximumSize(new Dimension(250, 150));
		this.setMinimumSize(new Dimension(250, 150));

		this.setResizable(false);
		this.setTitle("Draw Rectangle Dialog");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
	
		getContentPane().setLayout(null);
		
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null,"",
				TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 230, 40);
		getContentPane().add(panel);
		
		//labels
		// base
		labelBase = new JLabel();
		labelBase.setText("Base:");
		labelBase.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelBase);
		labelBase.setBounds(10, 10, 30, 25);
		// height
		labelHeight = new JLabel();
		labelHeight.setText("Height:");
		labelHeight.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelHeight);
		labelHeight.setBounds(120, 10, 40, 25);
				
		//fields
		fieldForBase = new DecimalField();
		fieldForBase.setText("0.0");
		fieldForBase.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForBase);
		fieldForBase.setBounds(40, 10, 50, 25);
		
		fieldForHeight = new DecimalField();
		fieldForHeight.setText("0.0");
		fieldForHeight.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForHeight);
		fieldForHeight.setBounds(160, 10, 50, 25);
		
		
		// OK button
		okButton = new JButton();
		
		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(15, 50, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {

				double b = Double.parseDouble(fieldForBase.getText());
				double h = Double.parseDouble(fieldForHeight.getText());
				
				RectangularCrossSectionGeometricModel CS = new RectangularCrossSectionGeometricModel(b, h);
				
				((CrossSectionController)((IViewJOGL)intFrame.getView()).getControllerJOGL()).setCrossSection(CS);
			   	((CrossSectionController)((IViewJOGL)intFrame.getView()).getControllerJOGL()).getPolygonComposer().setCrossSection(CS);
				((CrossSectionController)((IViewJOGL)intFrame.getView()).getControllerJOGL()).fit();			
				((IViewJOGL)intFrame.getView()).getDrawingAreaJOGL().recompose();
				
			    //test		
			    System.out.println(" I draw polygons!");
			    
			    close();	   		
			}
		});
		
		// Cancel button
        cancelButton = new JButton();
		cancelButton.setText("Cancel");
		cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(cancelButton);
		cancelButton.setBounds(125, 50, 80, 25);
		cancelButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});
				
	}//end of initComponents
	
	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}
}
