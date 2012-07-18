package br.ufmg.dees.insane.ui.rich.postpJOGL.view.dialog;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.JSeparator;
import javax.swing.JTable;
import java.awt.GridLayout;
import javax.swing.JCheckBox;
import javax.swing.JTextPane;
import java.awt.FlowLayout;
import javax.swing.JList;
import javax.swing.JComboBox;
import javax.swing.border.TitledBorder;
import java.awt.Color;
import javax.swing.border.LineBorder;
import java.awt.Font;
import javax.swing.UIManager;

public class InfluenceLineSelectionDialog2 extends JFrame {
	private final JPanel panel = new JPanel();
	private JTable table;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					InfluenceLineSelectionDialog2 frame = new InfluenceLineSelectionDialog2();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public InfluenceLineSelectionDialog2() {
		setResizable(false);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 519, 354);
		getContentPane().add(panel, BorderLayout.CENTER);
		panel.setLayout(null);

		JSeparator separator = new JSeparator();
		separator.setBounds(106, 215, 1, 2);
		panel.add(separator);

		table = new JTable();
		table.setBounds(163, 215, 1, 1);
		panel.add(table);

		JList list = new JList();
		list.setBounds(339, 237, -83, -78);
		panel.add(list);

		JButton btnCopy = new JButton("Copy >>");
		btnCopy.setFont(new Font("Dialog", Font.PLAIN, 12));
		btnCopy.setBounds(198, 23, 117, 25);
		panel.add(btnCopy);

		JButton button = new JButton("<<");
		button.setFont(new Font("Dialog", Font.PLAIN, 12));
		button.setBounds(198, 60, 117, 25);
		panel.add(button);

		JButton btnReplace = new JButton("Replace");
		btnReplace.setFont(new Font("Dialog", Font.PLAIN, 12));
		btnReplace.setBounds(198, 134, 117, 25);
		panel.add(btnReplace);

		JButton btnView = new JButton("View");
		btnView.setFont(new Font("Dialog", Font.PLAIN, 12));
		btnView.setBounds(198, 171, 117, 25);
		panel.add(btnView);

		JPanel panel_1 = new JPanel();
		panel_1.setBorder(new TitledBorder(new LineBorder(new Color(184, 207, 229)), "Values", TitledBorder.LEADING, TitledBorder.TOP, null, null));
		panel_1.setBounds(8, 12, 180, 195);
		panel.add(panel_1);
		panel_1.setLayout(new BorderLayout(0, 0));

		JList list_1 = new JList();
		list_1.setBackground(Color.BLACK);
		panel_1.add(list_1, BorderLayout.CENTER);

		JPanel panel_2 = new JPanel();
		panel_2.setBorder(new TitledBorder(new LineBorder(new Color(184, 207, 229)), "Selected", TitledBorder.LEADING, TitledBorder.TOP, null, null));
		panel_2.setBounds(327, 12, 180, 195);
		panel.add(panel_2);
		panel_2.setLayout(new GridLayout(1, 0, 0, 0));

		JList list_2 = new JList();
		list_2.setBackground(Color.BLACK);
		panel_2.add(list_2);

		JButton btnCancel = new JButton("cancel");
		btnCancel.setFont(new Font("Dialog", Font.PLAIN, 12));
		btnCancel.setBounds(382, 285, 117, 25);
		panel.add(btnCancel);

		JButton btnOk = new JButton("Ok");
		btnOk.setFont(new Font("Dialog", Font.PLAIN, 12));
		btnOk.setBounds(259, 285, 117, 25);
		panel.add(btnOk);

		JCheckBox chckbxOpenInA = new JCheckBox("Open in a New Window");
		chckbxOpenInA.setFont(new Font("Dialog", Font.PLAIN, 12));
		chckbxOpenInA.setBounds(40, 286, 194, 23);
		panel.add(chckbxOpenInA);

		JButton btnReset = new JButton("Reset");
		btnReset.setFont(new Font("Dialog", Font.PLAIN, 12));
		btnReset.setBounds(198, 97, 117, 25);
		panel.add(btnReset);

		JPanel panel_3 = new JPanel();
		panel_3.setBorder(new LineBorder(UIManager.getColor("Button.select"), 1, true));
		panel_3.setBounds(12, 215, 188, 62);
		panel.add(panel_3);
		panel_3.setLayout(null);

		JComboBox comboBox_3 = new JComboBox();
		comboBox_3.setFont(new Font("Dialog", Font.PLAIN, 12));
		comboBox_3.setBounds(101, 34, 73, 24);
		panel_3.add(comboBox_3);

		JComboBox comboBox_4 = new JComboBox();
		comboBox_4.setFont(new Font("Dialog", Font.PLAIN, 12));
		comboBox_4.setBounds(8, 34, 73, 24);
		panel_3.add(comboBox_4);

		JCheckBox checkBox = new JCheckBox("Internal Values");
		checkBox.setFont(new Font("Dialog", Font.PLAIN, 12));
		checkBox.setBounds(8, 8, 129, 23);
		panel_3.add(checkBox);

		JPanel panel_4 = new JPanel();
		panel_4.setBorder(new LineBorder(UIManager.getColor("Button.select"), 1, true));
		panel_4.setLayout(null);
		panel_4.setBounds(206, 215, 123, 62);
		panel.add(panel_4);

		JComboBox comboBox_6 = new JComboBox();
		comboBox_6.setFont(new Font("Dialog", Font.PLAIN, 12));
		comboBox_6.setBounds(8, 34, 73, 24);
		panel_4.add(comboBox_6);

		JCheckBox chckbxNodalValues = new JCheckBox("Nodal Values");
		chckbxNodalValues.setFont(new Font("Dialog", Font.PLAIN, 12));
		chckbxNodalValues.setBounds(8, 8, 109, 23);
		panel_4.add(chckbxNodalValues);

		JPanel panel_5 = new JPanel();
		panel_5.setBorder(new TitledBorder(null, "Scale", TitledBorder.LEADING, TitledBorder.TOP, null, null));
		panel_5.setBounds(335, 215, 173, 62);
		panel.add(panel_5);
		panel_5.setLayout(null);

		JSlider slider = new JSlider();
		slider.setBounds(8, 25, 155, 16);
		panel_5.add(slider);

	}
}
