package br.ufmg.dees.insane.ui.rich.crossSection.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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
import br.ufmg.dees.insane.ui.rich.crossSection.model.CircularCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class DrawCircleDialog extends JDialog {
	
		//Variables declaration
		
		//fields
		private DecimalField fieldForX;
		private DecimalField fieldForY;
		private DecimalField fieldForZ;
		private DecimalField fieldForRay;
		//labels
		private JLabel labelX;
		private JLabel labelY;
		private JLabel labelZ;
		private JLabel labelRay;
		//buttons
		private JButton okButton;
		private JButton cancelButton;
		
		private JPanel panel1;
		private JPanel panel2;
		
		private InternalInterfaceCrossSection intFrame;
		private CrossSectionViewState state;
			
		/**
		 * The Constructor method for this class.
		 * @param parent the parent
		 * @param modal the modal
		 */
		public DrawCircleDialog(InternalInterfaceCrossSection parent, boolean modal) {
			super(parent.getOwner(), modal);
			this.intFrame = parent;
			this.state = (CrossSectionViewState)((IViewJOGL)intFrame.getView()).getViewStateJOGL();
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
			this.setTitle("Draw Circle Dialog");
			this.setLocationRelativeTo(this.intFrame.getOwner());
			setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		
			getContentPane().setLayout(null);
			
			panel1 = new JPanel();
			panel1.setLayout(null);
			panel1.setBorder(BorderFactory.createTitledBorder(null,"Center Point",
					TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
			panel1.setBounds(5, 5, 100, 115);
			getContentPane().add(panel1);
			
			panel2 = new JPanel();
			panel2.setLayout(null);
			panel2.setBorder(BorderFactory.createTitledBorder(null,"",
					TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
			panel2.setBounds(125, 5, 100, 115);
			getContentPane().add(panel2);
			
			//labels
			// x
			labelX = new JLabel();
			labelX.setText("X");
			labelX.setFont(new Font("Arial", Font.PLAIN, 11));
			panel1.add(labelX);
			labelX.setBounds(10, 20, 20, 25);
			// y
			labelY = new JLabel();
			labelY.setText("Y");
			labelY.setFont(new Font("Arial", Font.PLAIN, 11));
			panel1.add(labelY);
			labelY.setBounds(10, 50, 20, 25);
			// z
			labelZ = new JLabel();
			labelZ.setText("Z");
			labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
			panel1.add(labelZ);
			labelZ.setBounds(10, 80, 20, 25);
			
			//ray
			labelRay = new JLabel();
			labelRay .setText("Ray");
			labelRay .setFont(new Font("Arial", Font.PLAIN, 11));
			panel2.add(labelRay );
			labelRay .setBounds(10, 20, 20, 25);
			
			//fields
			fieldForX = new DecimalField();
			fieldForX.setText("0.0");
			fieldForX.setFont(new Font("Arial", Font.PLAIN, 11));
			panel1.add(fieldForX);
			fieldForX.setBounds(30, 20, 50, 25);
			
			fieldForY = new DecimalField();
			fieldForY.setText("0.0");
			fieldForY.setFont(new Font("Arial", Font.PLAIN, 11));
			panel1.add(fieldForY);
			fieldForY.setBounds(30, 50, 50, 25);
			
			fieldForZ = new DecimalField();
			fieldForZ.setText("0.0");
			fieldForZ.setFont(new Font("Arial", Font.PLAIN, 11));
			panel1.add(fieldForZ);
			fieldForZ.setBounds(30, 80, 50, 25);
			
			fieldForRay = new DecimalField();
			fieldForRay.setText("0.0");
			fieldForRay.setFont(new Font("Arial", Font.PLAIN, 11));
			panel2.add(fieldForRay);
			fieldForRay.setBounds(30, 20, 50, 25);
			
			// OK button
			okButton = new JButton();
			
			okButton.setText("OK");
			okButton.setFont(new Font("Arial", Font.PLAIN, 11));
			getContentPane().add(okButton);
			okButton.setBounds(15, 125, 80, 25);
			okButton.addActionListener(new ActionListener() {

				public void actionPerformed(ActionEvent event) {

				//center
				IPoint3d P = new IPoint3d(Double.parseDouble(fieldForX.getText()),Double.parseDouble(fieldForY.getText()),
						Double.parseDouble(fieldForZ.getText()));
				//ray
				double R = Double.parseDouble(fieldForRay.getText());
				
				CircularCrossSectionGeometricModel CS = new CircularCrossSectionGeometricModel(P, R);
				
				((CrossSectionController)((IViewJOGL)intFrame.getView()).getControllerJOGL()).setCrossSection(CS);
			   	((CrossSectionController)((IViewJOGL)intFrame.getView()).getControllerJOGL()).getPolygonComposer().setCrossSection(CS);
			   //	((CrossSectionController)((IViewJOGL)intFrame.getView()).getControllerJOGL()).fit();			
				
//				intFrame.getViewGL().getViewStateJOGL().setLimits(P.getX(), P.getY(), P.getZ(),2*R, 2*R, 60.0 );
//				intFrame.getViewGL().getDrawingAreaJOGL().setLimits(P.getX(), P.getY(), P.getZ(), 2*R, 2*R, 60.0);		
//				intFrame.getViewGL().getViewStateJOGL().setLimitsHasChanged(true);
				
			   	((IViewJOGL)intFrame.getView()).getDrawingAreaJOGL().recompose();
								
	    		System.out.println(" I draw polygons!");
	    		
				
				close();
					
				}
			});
			
			// Cancel button
	        cancelButton = new JButton();
			cancelButton.setText("Cancel");
			cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
			getContentPane().add(cancelButton);
			cancelButton.setBounds(125, 125, 80, 25);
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
