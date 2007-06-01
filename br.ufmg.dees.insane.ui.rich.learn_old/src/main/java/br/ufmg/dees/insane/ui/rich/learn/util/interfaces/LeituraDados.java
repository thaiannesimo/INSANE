package br.ufmg.dees.insane.ui.rich.learn.util.interfaces;
import br.ufmg.dees.insane.ui.rich.learn.util.input_output_dialogs.InputDialog;
import br.ufmg.dees.insane.ui.rich.learn.util.input_output_dialogs.InputTableDialog;
import br.ufmg.dees.insane.ui.rich.learn.util.input_output_dialogs.OutputDialog;
/*
 * Created on 14/03/2005
* 
/** Uma classe representando um polinomio
* 
* @author Camara, Luciana
* 
* @version 1.0
*/
public class LeituraDados
{
	// Dados Genericos
	
  /** Metodo leTexto
   * @param texto mensagem de instrucao
	 *@return uma string */
	public static String leTexto(String texto)
	{
		InputDialog entrada = new InputDialog();
		String valor;
		valor = entrada.readString(texto); 		
		return valor;
	} // fim leTexto
	
	/** Metodo leTextoBinario
   * @param texto mensagem de instrucao
	 *@return uma string formada de 0 ou 1 */
	public static String leTextoBinario(String texto)
	{
		InputDialog entrada = new InputDialog();
		OutputDialog saida = new OutputDialog();
		String valor=""; String temp; int nptos=0;
		boolean correto=false;
		while (!correto){
		    valor = entrada.readString(texto);
		    try {
		        nptos=0;
		        for (int i=0;i<valor.length();i++) {
		            temp=""+valor.charAt(i);
		            if ((temp.equals("0"))||(temp.equals("1"))||(temp.equals("."))) {}
		            else throw new Exception(" O valor não é binário!!! ");
		            if (temp.equals(".")) nptos++;		            
		        }
		        if (nptos>1) {
		            correto=false;
		            throw new Exception(" Valor inválido (mais de 1 ponto)!!! ");
		        }
		        else correto=true;
		    }
		    catch (Exception e)	{
		        correto=false;
		        String msg="ERRO!!! "+e.getMessage();
		        saida.write(msg);
		    }
		} // fim do while(!correto)
		return valor;
	} // fim leTextoBinario
	
	/** Metodo leValorInt
	 *@param texto mensagem de instrucao
	 *@return um valor inteiro */
	public static int leValorInt(String texto) 
	{
	    InputDialog entrada = new InputDialog();
	    OutputDialog saida = new OutputDialog();
	    int valor=0;
	    boolean para=false;
	    while (!para){
	        try{
	            valor= entrada.readInt(texto); 	
	            para=true;
	        }
	        catch (Exception e)	{
	            para=false;
	            String msg="ERRO!!! "+e.getMessage();
	            saida.write(msg);
	        }
	    }
	    return valor;
	} // fim leValorInt
	
	/** Metodo leValorIntPos
	 *@param texto mensagem de instrucao
	 *@return um valor inteiro positivo (>0)*/
	public static int leValorIntPos(String texto) 
	{
	    InputDialog entrada = new InputDialog();
	    OutputDialog saida = new OutputDialog();
	    int valor=0;
	    boolean para=false;
	    while (!para){
	        try{
	            valor= entrada.readInt(texto);
	            if (valor<=0) {
	            	para=false;
	            	throw new Exception(" Valor Invalido! O valor deve ser positivo!");
	            }
	            else para=true;
	        }
	        catch (Exception e)	{
	            para=false;
	            String msg="ERRO!!! "+e.getMessage();
	            saida.write(msg);
	        }
	    }
	    return valor;
	} // fim leValorInt
	
	/** Metodo leValorDouble
	 *@param texto mensagem de instrucao
	 *@return um valor double */
	public static double leValorDouble(String texto) 
	{
	    InputDialog entrada = new InputDialog();
			OutputDialog saida = new OutputDialog();
	    double valor=0;
	    boolean para=false;
	  while (!para){
				try{
	      valor= entrada.readDouble(texto);
	      para=true;
				}
				catch (Exception e)	{
		        para=false;
		        String msg="ERRO!!! "+e.getMessage();
		        saida.write(msg);
		    }
	  }
		return valor;
	} // fim leValorDouble
			
	/** Metodo leOpcao
	 *@param titjanela titulo descritivo da janela
	 *@param titorelha titulo descritivo da orelha
	 *@param rotulos arranjo de strings com as opcoes
	 *@return o numero da opcao escolhida */
	public static int leOpcao(String titjanela,String titorelha,String[]rotulos){		
		OutputDialog saida = new OutputDialog();
		InputTableDialog tabela; int opcao;
		boolean para;		
		do {
			para=true;
			tabela = new InputTableDialog(titjanela,1,1);
			tabela.addInputTable(titorelha, rotulos);
			for (int i=0;i<rotulos.length;i++)	tabela.initInputTableColumn(0,i,false);
			tabela.showDialog();
			opcao=-1; int marcados=0;
			boolean[][] escolha=tabela.getInputTableAsBoolean(0);
			for (int i=0;i<rotulos.length;i++){
				if (escolha[0][i]) {
					opcao=i; 
					marcados++;
				}
			}
			// se nenhuma opcao ou mais de 1 opcao for escolhida lanca uma excecao
			try {
				if ((opcao==-1)||(marcados>1))
				throw new Exception ("Opcao Invalida!");
			}
			catch (Exception e)	{
				para=false;
				String msg="ERRO!!!"+e.getMessage();
				saida.write(msg);
			}
		}
		while (!para); 
		// repete ate que o usuario escolha uma opcao correta
		return opcao;
	}	// fim da classe leOpcao
		
				
/** Metodo leTabString
 * Monta uma tabela de 2 colunas, para ler nn valores String
	 *@param nn numero de itens a serem lidos
	 *@param titulo1 Titulo da janela
	 *@param titulo2 Titulo da orelha
	 *@param sug Texto de sugestao para ser mostrado na tabela
	 *@return um arranjo de Strings */
	public static String[] leTabString(int nn,String titulo1,String titulo2,String sug)
	{
		String rotNomes[] = {"    Valor    "};
		String[] seq=new String[nn];
		for (int i=0;i<nn;i++) seq[i]=sug+(i+1);
		InputTableDialog tabela=new InputTableDialog(titulo1,1,nn);
		tabela.addInputTable(titulo2, rotNomes);
		tabela.initInputTableColumn(0,0,seq);
		tabela.showDialog();
		String[] nomes=new String[nn];
		for (int i=0;i<nn;i++)
			nomes[i]=(String)tabela.getInputTableColumn(0,0)[i];
		return nomes;
	}	// fim da classe leTabString

	/** Metodo leTabDouble
	 * Monta uma tabela de nn colunas, para ler nn valores Double
	 * nn e´ o tamanho do arranjo titlinha
	 *@param titlinha arranjo com os titulos para a tabela
	 *@param titulo1 Titulo da janela
	 *@param titulo2 Titulo da orelha		 
	 *@return um arranjo de double */
		public static double[] leTabDouble(String[] titlinha,String titulo1,String titulo2)
		{
			InputTableDialog tabela=new InputTableDialog(titulo1,1,1);
			tabela.addInputTable(titulo2, titlinha);
			for (int i=0;i<titlinha.length;i++){ 
				tabela.initInputTableColumn(0,i, 1.0);
			}
			tabela.showDialog();
			double[] valores=new double[titlinha.length];
			for (int i=0;i<titlinha.length;i++)
				valores[i]=tabela.getInputTableColumnAsDouble(0,i)[0];
			return valores;
		}	// fim da classe leTabDouble

		/** Metodo leNomeArquivo
		 *@param msg texto descritivo
		 *@return um nome de arquivo valido */
		public static String leNomeArquivo(String texto) throws Exception
		{
			InputDialog entrada = new InputDialog();			
			String nome;
			nome= entrada.readString(texto+" (apenas letras sem acento e numeros)"); 		
			if (nome==null) throw new Exception("Nome de arquivo invalido");
			return nome;
		} // fim leNomeArquivo
		
	}// fim da classe LeituraDados

