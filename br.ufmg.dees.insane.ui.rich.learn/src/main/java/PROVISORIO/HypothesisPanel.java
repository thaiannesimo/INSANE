/* Created on 07/05/2005 */
package PROVISORIO;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.Border;

/**
* @author Fernández, Luiz Henrique
* @since August 2007
*/

public class HypothesisPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	
	private JPanel panelTitle;
	private JPanel panel1;
	private JPanel panel2;
	private JPanel panel3;
	private JPanel panel4;
	private JPanel panelCentral1;
	private JPanel panelCentral2;
	private JPanel panelCentral3;
	private JPanel panelOperator1;
	private JPanel panelOperator2;
	private JPanel panelOperator3;
	
	public HypothesisPanel(NewMatrixViewTableDialog dlg1 ,String dlgName1, String operator1,
			   NewMatrixViewTableDialog dlg2, String dlgName2, String operator2,
			   NewMatrixViewTableDialog dlg3, String dlgName3){

		//Creates the title panel
		panelTitle = mountPanelTitle("ELEMENT HYPOTHESIS");
		
		//Creates a panel1 with dlg1
		panel1 = mountPanel(dlg1, dlgName1);
		
		//Creates a panel2 with dlg2
		panel2 = mountPanel(dlg2, dlgName2);
		
		//Creates a panel3 with dlg3
		panel3 = mountPanel(dlg3, dlgName3);
		
		//Creates the first operator panel
		panelOperator1 = mountPanelOperator(operator1);
		
		//Creates the second operator panel
		panelOperator2 = mountPanelOperator(operator2);
		
		//Creates a central panel that get together the 3 first panel
		panelCentral1 = mountPanelCentral(panel1, panelOperator1, panel2);
		
		//Creates a central panel that get together the first central panel and the last two panels
		panelCentral2 = mountPanelCentral(panelCentral1, panelOperator2, panel3);
		
		//Sets the final panel
		setFinalPanel(panelCentral2, panelTitle);
	}
	
	public HypothesisPanel(NewMatrixViewTableDialog dlg1, String dlgName1, String operator1){
		
		//Creates the title panel
		panelTitle = mountPanelTitle("ELEMENT HYPOTHESIS");

		//Creates a panel1 with dlg1
		panel1 = mountPanel(dlg1, dlgName1);

		//Creates the first operator panel
		panelOperator1 = mountPanelOperator(dlgName1);

		//Creates the second operator panel
		panelOperator2 = mountPanelOperator(operator1);

		//Creates a central panel that get together the 3 first panel
		panelCentral1 = mountPanelCentral(panelOperator1, panelOperator2, panel1);
		
		//Sets the final panel
		setFinalPanel(panelCentral1, panelTitle);
	}
	
	public HypothesisPanel(NewMatrixViewTableDialog dlg1, String dlgName1, String operator1,
					       NewMatrixViewTableDialog dlg2, String dlgName2, String operator2,
					       NewMatrixViewTableDialog dlg3, String dlgName3, String operator3,
					       NewMatrixViewTableDialog dlg4, String dlgName4){

		//Creates the title panel
		panelTitle = mountPanelTitle("ELEMENT HYPOTHESIS");
		
		//Creates a panel1 with dlg1
		panel1 = mountPanel(dlg1, dlgName1);
		
		//Creates a panel2 with dlg2
		panel2 = mountPanel(dlg2, dlgName2);
		
		//Creates a panel3 with dlg3
		panel3 = mountPanel(dlg3, dlgName3);
		
		//Creates a panel4 with dlg4
		panel4 = mountPanel(dlg4, dlgName4);
		
		//Creates the first operator panel
		panelOperator1 = mountPanelOperator(operator1);
		
		//Creates the second operator panel
		panelOperator2 = mountPanelOperator(operator2);
		
		//Creates the third operator panel
		panelOperator3 = mountPanelOperator(operator3);

		//Creates a central panel that get together the 3 first panel
		panelCentral1 = mountPanelCentral(panel1, panelOperator1, panel2);

		//Creates a central panel that get together the first central panel and the next two panels
		panelCentral2 = mountPanelCentral(panelCentral1, panelOperator2, panel3);

		//Creates a central panel that get together the second central panel and the last two panels
		panelCentral3 = mountPanelCentral(panelCentral2, panelOperator3, panel4);
		
		//Sets the final panel
		setFinalPanel(panelCentral3, panelTitle);
	}
  
	private JPanel mountPanelTitle(String name){
		JPanel panel = new JPanel();	
		Border titled = BorderFactory.createEtchedBorder();	
		panel.setBorder(titled);
		JLabel title = new JLabel(name);
		title.setFont(new Font("SansSerif",Font.BOLD,14));
		title.setAlignmentX(SwingConstants.CENTER);
		panel.add(title);
		return panel;
  	}
  
  	private JPanel mountPanel(NewMatrixViewTableDialog dlg, String name){
  		JPanel panel = new JPanel();
  		Border titled = BorderFactory.createEtchedBorder();
  		Border etched = BorderFactory.createEtchedBorder();
		titled = BorderFactory.createTitledBorder(etched, name);
		panel.setBorder(titled);
		panel.setLayout(new BorderLayout());	
		JPanel spane = new JPanel();
		spane.setLayout(new BorderLayout());	
		spane.add(dlg.getMatrixPanel(), BorderLayout.CENTER);
		spane.revalidate();
		spane.repaint();
		panel.add(spane, BorderLayout.CENTER);
		return panel;
  	}
  	
  	private JPanel mountPanelOperator(String operator){
  		JPanel panel = new JPanel();
  		panel.setLayout(new BorderLayout());	
  		panel.add(new JLabel (operator, SwingConstants.CENTER), BorderLayout.CENTER);
  		panel.setPreferredSize(new Dimension(50, 250));
  		panel.setMaximumSize(new Dimension(50, 250));
  		return panel;
  	}
  	
  	private JPanel mountPanelCentral(JPanel panelWest, JPanel panelCenter, JPanel panelEast){
  		JPanel panel = new JPanel();
  		panel.setLayout(new BorderLayout());
  		panel.add(panelWest, BorderLayout.WEST);
  		panel.add(panelCenter, BorderLayout.CENTER);
  		panel.add(panelEast, BorderLayout.EAST);
  		return panel;
  	}
  	
  	private void setFinalPanel(JPanel panelCentral, JPanel panelTile){
  		JScrollPane pane = new JScrollPane(panelCentral);
  		//pane.setPreferredSize(new Dimension(900, 350));
  		//pane.setMaximumSize(new Dimension(900, 350));
  	 	pane.createHorizontalScrollBar();
  	 	pane.createVerticalScrollBar();
  	 	pane.revalidate();
  	 	pane.repaint();
  		
  		setLayout(new BorderLayout());
  		add(panelTile, BorderLayout.NORTH);
  		add(pane, BorderLayout.CENTER);
  		//setPreferredSize(new Dimension(900, 350));
  		//setMaximumSize(new Dimension(900, 350));
  	}
}



