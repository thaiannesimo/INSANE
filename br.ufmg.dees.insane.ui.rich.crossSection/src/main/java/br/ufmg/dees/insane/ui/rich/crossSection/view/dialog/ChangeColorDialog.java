/**
 * 
 */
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
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**This is the dialog box for the ChangeColorCommand. 
 * @author Débora Cordeiro
 * @since 2008 
 */
public class ChangeColorDialog extends JDialog {
//Variables declaration
	
	//labels
	private JLabel labelColorLine;
	private JLabel labelColorBody;
	
	//buttons
	private JButton btnColorLine;
	private JButton btnColorBody;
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
	public ChangeColorDialog(InternalInterfaceCrossSection parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.state = (CrossSectionViewState)((IViewJOGL)this.intFrame.getView()).getViewStateJOGL();
		//this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp", intFrame.getOwner().getLocale());
		initComponents();
	}
	
	private void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		
		this.setSize(new Dimension(200, 120));
		this.setPreferredSize(new Dimension(200, 120));
		this.setMaximumSize(new Dimension(200, 120));
		this.setMinimumSize(new Dimension(200, 120));

		this.setResizable(false);
		this.setTitle("Color Settings");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
	
		getContentPane().setLayout(null);
		
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null,"Elements",
				TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 180, 80);
		getContentPane().add(panel);
		
		//labels
		// line
		labelColorLine = new JLabel();
		labelColorLine.setText("Line");
		labelColorLine.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelColorLine);
		labelColorLine.setBounds(10, 20, 40, 25);
		// body
		labelColorBody = new JLabel();
		labelColorBody.setText("Body");
		labelColorBody.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelColorBody);
		labelColorBody.setBounds(10, 50, 40, 25);
			
		// buttons
		
		btnColorLine = new JButton();
		btnColorLine.setBackground(state.getPolygonVisualizable().getColorLine());
		btnColorLine.setBounds(50, 20, 100, 25);
		btnColorLine.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorLine.setBackground(JColorChooser.showDialog(intFrame, "", btnColorLine.getBackground()));
				state.getPolygonVisualizable().setColorLine(btnColorLine.getBackground());
				((IViewJOGL)intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		panel.add(btnColorLine);
		
		btnColorBody = new JButton();
		btnColorBody.setBackground(state.getPolygonVisualizable().getColorBody());
		btnColorBody.setBounds(50, 50, 100, 25);
		btnColorBody.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorBody.setBackground(JColorChooser.showDialog(intFrame, "", btnColorLine.getBackground()));
				state.getPolygonVisualizable().setColorBody(btnColorBody.getBackground());
				((IViewJOGL)intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		panel.add(btnColorBody);
		
	}
	
	/**
	 * The method disposes this dialog.
	 */
		
	private void close() {
		this.dispose();
	}

}
