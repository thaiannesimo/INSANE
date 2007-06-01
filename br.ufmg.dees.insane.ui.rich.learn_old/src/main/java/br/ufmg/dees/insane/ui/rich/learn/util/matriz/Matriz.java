package br.ufmg.dees.insane.ui.rich.learn.util.matriz;

/** Classe para operacoes basicas em matrizes
 * 
 * @author Camara, Luciana
 * @since 05/06/2005 
 * @version 1.0 */
public class Matriz {
  
  /** Classe para devolver a matriz transposta de uma matriz quadrada 
   * @param mat matriz quadrada a ser transposta
   * @return a matriz transposta  */
  public static double[][] transpostaQ(double[][]mat){
    int n=mat.length;
    double[][]transp=new double[n][n];
    for (int i=0;i<n;i++)
      for (int j=0;j<n;j++)
        transp[i][j]=mat[j][i];
    return transp;
  }
  
  /** Calcula a Inversa de uma matriz triangular inferior
   * Algoritmo: material prof. Roque de métodos matemáticos  
   * @param mat matriz quadrada triangular inferior
   * @return a matriz inversa */
  public static double[][] inversaTriangularInferior(double[][] mat){
    int n=mat.length;
    double[][]inversa=new double[n][n];
    for (int i=0;i<n;i++){
      for (int j=0;j<n;j++){
        if (i==j) inversa[i][j]=1/mat[i][i];
        else if (i<j) inversa[i][j]=0;
        else if (i>j) {
          double soma=0;
          for (int k=j;k<i;k++) soma+=mat[i][k]*inversa[k][j];
          inversa[i][j]=-soma/mat[i][i];
        }
      }
    }
    return inversa;
  }// fim de inversaTriangularInferior
  
  /** Calcula a Inversa de uma matriz triangular superior
   * Algoritmo: material prof. Roque de métodos matemáticos  
   * @param mat matriz quadrada triangular superior
   * @return a matriz inversa */
  public static double[][] inversaTriangularSuperior(double[][] mat){
    int n=mat.length;
    double[][]inversa=new double[n][n];
    for (int i=n-1;i>-1;i--){
      for (int j=n-1;j>-1;j--){
        if (i==j) inversa[i][j]=1/mat[i][i];
        else if (i>j) inversa[i][j]=0;
        else if (i<j) {
          double soma=0;
          for (int k=i+1;k<j+1;k++) soma+=inversa[k][j]*mat[i][k];
          inversa[i][j]=-soma/mat[i][i];
        }
      }
    }
    return inversa;
  }// fim de inversaTriangularSuperior
  
  /** Calcula a Inversa de uma matriz quadrada qualquer
   * Algoritmo: material prof. Roque de métodos matemáticos  
   * @param mat matriz quadrada quadrada qualquer
   * @return a matriz inversa */
  public static double[][] inversa(double[][] mat){
    int n=mat.length;
    double[][]inversa=new double[n][n];
    // fatora mat=LU onde L=matriz triangular inferior e U matriz triangular superior
    double[][]matL=new double[n][n];
    double[][]matU=new double[n][n];
    matL=FatorizacaoLU.genericoL(mat,1).getMatL();
    matU=FatorizacaoLU.genericoL(mat,1).getMatU();
    // A^-1=(LU)^-1=(U^-1)*(L^-1)
    // inverte U
    matU=inversaTriangularSuperior(matU);
//  inverte L
    matL=inversaTriangularInferior(matL);
    inversa=multiplica(matU,matL);
    return inversa;
  }// fim de inversaTriangularSuperior

  /** multiplica duas matrizes: mt=A*B 
   * @param matA 
   * @param matB
   * @return mt=A*B */
  public static double[][] multiplica(double[][] matA,double[][] matB)
  { 	
    // para se multiplicar 2 matrizes, as duas devem ser conformes
    // numero de colunas da 1a. deve ser igual ao numero de linhas da 2a.
    // se nao for conforme, eh retornada uma matriz nula
    int ncolunas = matB[0].length;
    int nlinhas = matA.length;
    double [][]mt=new double [nlinhas][ncolunas];
    if (matA[0].length==matB.length)
    {		
      
      for (int i=0;i<nlinhas;i++)
      {
        for (int j=0;j<ncolunas;j++)
        {
          mt[i][j]=0;
          for (int k=0;k<matA[0].length;k++)
          {
            mt[i][j]=mt[i][j]+matA[i][k]*matB[k][j];
          }
        }
      }	
    }
    return mt; 
  }// fim de multiplica
  
}// fim de Matriz
