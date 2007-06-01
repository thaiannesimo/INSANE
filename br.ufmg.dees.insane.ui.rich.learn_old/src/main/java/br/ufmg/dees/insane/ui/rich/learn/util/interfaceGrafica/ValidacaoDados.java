/* Created on 08/05/2005 */
package br.ufmg.dees.insane.ui.rich.learn.util.interfaceGrafica;


/** Classe para validar dados entrados graficamente
 * 
 * @author Camara, Luciana
 * @since 08/05/05 
 * @version 1.0 */
/** Classe para 
 * 
 * @author Camara, Luciana
 * @since 30/03/05 
 * @version 1.0 */
public class ValidacaoDados {
  
  /** Metodo eDouble
	 *@param texto string do valor
	 *@return true se for um numero double validos e false caso contrario */
	public static boolean eDouble(String texto) 
	{
	  boolean teste=true;
	  @SuppressWarnings("unused")
	double valor=0;	  
	  try {
	    valor= Double.parseDouble(texto);
	    teste=true;
	  }
	  catch (Exception e)	{
	    teste=false;	    
	  }
	  return teste;
	} // fim eDouble
	
	/** Metodo eDoubleNN (nao nulo)
	 *@param texto string do valor
	 *@return true se for um numero double valido nao nulo e false caso contrario */
	public static boolean eDoubleNN(String texto) 
	{
	  boolean teste=true;
	  double valor=0;	  
	  try {
	    valor= Double.parseDouble(texto);
	    teste=true;
	    //	se for proximo de zero nao eh valido
	    if (Math.abs(valor)<0.00005) teste=false;	    
	  }
	  catch (Exception e)	{
	    teste=false;	    
	  }
	  return teste;
	} // fim eDoubleNN

	/** Metodo eIntPosNN
	 *@param texto string do valor
	 *@return true se for um numero int positivo não nulo valido e false caso contrario */
	public static boolean eIntPosNN(String texto) 
	{
	  boolean teste=true;
	  int valor=0;	  
	  try {
	    valor= Integer.parseInt(texto);
	    teste=true;
	    if ((valor<0)||(valor==0)) teste=false;
	  }
	  catch (Exception e)	{
	    teste=false;	    
	  }
	  return teste;
	} // fim eIntPos

	
	/** analisa se os parametros estao corretos e guarda os valores
	 * textos convertidos em numeros na instancia par da classe 
	 * Parametros. Caso algum esteja errado, ele sera indicado no 
	 * campo msg do objeto par.
	 *  @param sxa string do valor xa
	 * @param sxb string do valor xb
	 * @param stol string do valor tolerancia
	 * @param n string do valor npassos
	 * @param par instancia da classe Parametros
	 * @return true se estiverem todos corretos **/
	public static boolean analisaDados
	(String sxa,String sxb,String stol,String n,Parametros par)
	{
	  boolean dadosCorretos=true;	  
	  // sxa,sxb e tol deve mser double
	  par.setMsg(""); // zera a msg de erro
	  if (eDouble(sxa)) par.setXa(Double.parseDouble(sxa));
	  else {
	    par.addMsg("Campo Xa invalido="+sxa);
	    dadosCorretos=false;
	  }
	  if (eDouble(sxb)) par.setXb(Double.parseDouble(sxb));
	  else {
	    par.addMsg("Campo Xb invalido="+sxb);
	    dadosCorretos=false;
	  }
	  if (eDouble(stol)) par.setTolerancia(Double.parseDouble(stol));
	  else {
	    par.addMsg("Campo Tolerancia invalido="+stol);
	    dadosCorretos=false;
	  }
	  // sn deve ser inteiro e positivo
	  if (eIntPosNN(n)) par.setNpassos(Integer.parseInt(n));
	  else {
	    par.addMsg("Campo Numero de passos invalido="+n);
	    dadosCorretos=false;
	  }	   
	  return dadosCorretos;
	}// fim de analisaDados
	
}// fim de ValidacaoDados
