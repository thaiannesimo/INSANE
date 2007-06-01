/* Created on 07/05/2005 */
package br.ufmg.dees.insane.ui.rich.learn.learn_view.element_view.command;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;

import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.NewMatrixViewTableDialog;

/** Uma classe para a interface grafica dos TPs 10 a 12 
 * resolu��o de sistemas lineares pelos m�todos:
 * Gauss, Gauss Escalonado e por invers�o de A.
 *  
 * @author Camara, Luciana
 * @since 07/05/2005
 * @version 1.0 */
public class EquilibriumPanel extends JPanel implements 
ActionListener, DocumentListener,TableModelListener
{ 
  private static final long serialVersionUID = 1L;

//componente para o titulo do trabalho 
  JLabel titulo;
  
  //componentes dos resultados
  private JTextArea quadroRes;
    
  //parametros das matrizes
  // matriz com os coeficientes do sistema
  private int ordem;
     
  // paineis com matrizes
  private  JPanel painelK, painelCentral1,painelCentral2,painelCentral3, painelP,painelI, painelM,painelX,painelF, painelD,paineltitulo;
  
  public EquilibriumPanel(){}
  /** Construtor do painel principal do Frame
   * @param w largura da janela escolhida
   * @param h altura da janela escolhida
   * @param opMetodos lista de metodos a ser exibida   */
  public EquilibriumPanel(int w,int h, int o, NewMatrixViewTableDialog dlgK, String Kname, NewMatrixViewTableDialog dlgD ,
		  String Dname, NewMatrixViewTableDialog dlgF ,String Fname,NewMatrixViewTableDialog dlgP ,String Pname){
	  
  	ordem=o;
        
//	 Cria painel titulo
	paineltitulo =new JPanel();	
	Border titled = BorderFactory.createEtchedBorder();	
	paineltitulo.setBorder(titled);
	titulo=new JLabel("EQUILIBRIUM");
	titulo.setFont(new Font("SansSerif",Font.BOLD,14));
	paineltitulo.add(titulo);
	
	// cria o painel do vetor P
	painelP = new JPanel();
	Border etched = BorderFactory.createEtchedBorder();
	titled = BorderFactory.createTitledBorder(etched, Pname);
	painelP.setBorder(titled);
	painelP.setLayout(new BorderLayout());	
	JPanel spane = new JPanel();
	spane.setLayout(new BorderLayout());	
	spane.add(dlgP.getMatrixPanel(), "Center");
 	//spane.createVerticalScrollBar();
 	spane.revalidate();
 	spane.repaint();
 	painelP.add(spane, "Center");
 	
 	
 	//cria painel igual
 	painelI = new JPanel();
 	painelI.setLayout(new BorderLayout());	
 	painelI.add(new JLabel ("=", SwingConstants.CENTER), "Center");
 	painelI.setPreferredSize(new Dimension(30, 250));
	
 	
// 	cria painel menos
 	painelM = new JPanel();
 	painelM.setLayout(new BorderLayout());	
 	painelM.add(new JLabel ("-", SwingConstants.CENTER), "Center");
 	painelM.setPreferredSize(new Dimension(30, 250));
 	
// 	cria painel VEZES
 	painelX = new JPanel();
 	painelX.setLayout(new BorderLayout());	
 	painelX.add(new JLabel ("*", SwingConstants.CENTER), "Center");
 	painelX.setPreferredSize(new Dimension(30, 250));
 	
//  cria o painel do vetor F
	painelF = new JPanel();
	titled = BorderFactory.createTitledBorder(etched, Fname);
	painelF.setBorder(titled);
	painelF.setLayout(new BorderLayout());	
	//configs.fill=GridBagConstraints.NONE;
	//configs.anchor=GridBagConstraints.CENTER;
	JPanel spaneF = new JPanel();
	spaneF.setLayout(new BorderLayout());	
	spaneF.add(dlgF.getMatrixPanel(), "Center");
	//spaneF.createVerticalScrollBar();
	spaneF.revalidate();
	spaneF.repaint();
 	painelF.add(spaneF, "Center");
 	
 	
//  cria o painel do vetor D
	painelD = new JPanel();
	titled = BorderFactory.createTitledBorder(etched, Dname);
	painelD.setBorder(titled);
	painelD.setLayout(new BorderLayout());	
	//configs.fill=GridBagConstraints.NONE;
	//configs.anchor=GridBagConstraints.CENTER;
	JPanel spaneD = new JPanel();
	spaneD.setLayout(new BorderLayout());	
	spaneD.add(dlgD.getMatrixPanel(), "Center");
	//spaneD.createVerticalScrollBar();
	spaneD.revalidate();
	spaneD.repaint();
 	painelD.add(spaneD, "Center");
 	
	
	// Painel para a matriz K
    painelK=new JPanel();
 	titled = BorderFactory.createTitledBorder(etched, Kname);
 	painelK.setBorder(titled);
 	painelK.setLayout(new BorderLayout());	
 	JPanel spaneK = new JPanel();
 	spaneK.setLayout(new BorderLayout());	
	spaneK.add(dlgK.getMatrixPanel(), "Center");
 	//spaneK.createVerticalScrollBar();
 	spaneK.revalidate();
 	spaneK.repaint();
 	painelK.add(spaneK, "Center");
 	
 	
// 	Painel que engloba os paineis P = K
	painelCentral1 = new JPanel();
	painelCentral1.setLayout(new BorderLayout());
	painelCentral1.add(painelP, "West"); 
	painelCentral1.add(painelI, "Center"); 
	painelCentral1.add(painelK, "East"); 
	
 	
// 	Painel que engloba os paineis D - F
	painelCentral2 = new JPanel();
	painelCentral2.setLayout(new BorderLayout());
	painelCentral2.add(painelD, "West"); 
	painelCentral2.add(painelM, "Center"); 
	painelCentral2.add(painelF, "East"); 
	
	
    //Painel que engloba todos os paineis
	painelCentral3 =new JPanel();		
	painelCentral3.setLayout(new BorderLayout());
	painelCentral3.add(painelCentral1,"West");
	painelCentral3.add(painelX,"Center"); 
	painelCentral3.add(painelCentral2,"East");
	
	JScrollPane pane =new JScrollPane(painelCentral3);
	pane.setPreferredSize(new Dimension(950,350));
	pane.setMaximumSize(new Dimension(950,350));
 	pane.createHorizontalScrollBar();
 	pane.createVerticalScrollBar();
 	pane.revalidate();
 	pane.repaint();
	
	
 	setLayout(new BorderLayout());
	add(paineltitulo,"North");
	add(pane,"Center");
	setPreferredSize(new Dimension(950,350));
	setMaximumSize(new Dimension(950,350));
	
  }// fim de menuPanel-construtor
  
  public void setParametro(int p){
  	ordem = p;  	
  }
  
  public int getParametro(){
  	return ordem;  	
  }
   
    
   /** Metodo para tratamento de valores inseridos em JTextField
   * @param e DocumentEvent capturado   */
  public void insertUpdate (DocumentEvent e) {
    try {
      validaDados(); 
    }
    catch (Exception ex){
    quadroRes.setText(ex.getMessage());
    }
  }
  /** Metodo para tratamento de valores removidos em JTextField
   * @param e DocumentEvent capturado   */
  public void removeUpdate (DocumentEvent e) {validaDados(); }
  /** Metodo para tratamento de valores alterados em JTextField
   * @param e DocumentEvent capturado   */
  public void changedUpdate (DocumentEvent e) {validaDados(); }
  
  /** Metodo para validacao e conversao dos campos tipo texto 
   * dos parametros digitados pelo usuario */
  public void validaDados()
  {    
            
    }
   
  	/** executa o m�todo escolhido
	 * @param evt  objeto com o evento escolhido 	 */
	public void actionPerformed(ActionEvent evt) 
	{
	 	
	}// fim de actionPerformed
	
		/** @param n numero de espa�os 
	* @return  uma string com n espacos */
	public String espacos(int n){
	  if (n<2)n=2;
	  String esp="";
	  for (int i=0;i<n;i++) esp+=" ";
	  return esp;
	}

  	/* (non-Javadoc)
  	 * @see javax.swing.event.TableModelListener#tableChanged(javax.swing.event.TableModelEvent)
  	 */
  	public void tableChanged(TableModelEvent e) {
	    //int row = e.getFirstRow();
	    //int column = e.getColumn();
	    //MyTableModel model = (MyTableModel)e.getSource();	    
	    //Object data = model.getValueAt(row, column);
	    
	  }
	
	
/** metodo para reinicializar uma matriz de objects 
 * @param va valor com o qual a matriz sera inicializado
* @return um matriz de ordemxordem reinicializada */
public Object[][] inicializaMatriz(double va){
  Double valor=new Double(va);
  Object[][] mat=new Object[ordem][ordem];
  for (int i=0;i<ordem;i++){
    for (int j=0;j<ordem;j++)mat[i][j]=(Object)valor;
  }
  return mat;  
}

/** metodo para reinicializar um vetor 
 * @param va valor com o qual o vetor sera inicializado
* @return um matriz de 1 coluna reinicializada */
public Object[][] inicializaVetor(double va){
  Double valor=new Double(va);
  Object[][] mat=new Object[ordem][1];
  for (int i=0;i<ordem;i++){
    mat[i][0]=(Object)valor;
  }
  return mat;  
}

/** Metodo para reinicializar o modelo de tabela 
 * @param mat nova matriz de objetos
* @param nc numero de colunas
* @param nl numero de linhas
* @return um novo modelo de tabela */
//public MyTableModel inicializaTabelaModelo(Object[][]mat,int nc,int nl){
 // MyTableModel tabModel=new MyTableModel(mat,nc,nl);
 // return tabModel;
//}

  
}// fim de MenuPanel



