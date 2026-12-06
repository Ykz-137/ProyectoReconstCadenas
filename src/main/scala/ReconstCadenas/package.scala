import ArbolSufijos._
import Oraculo._

package object ReconstCadenas {

  def reconstruirCadenaIngenuo(n: Int, o: Oraculo): Seq[Char] = {

    def auxiliar(k: Int): Seq[Seq[Char]] = {
      if (k == 0) Seq(Seq())
      else {
        for {
          s <- auxiliar(k - 1)
          c <- alfabeto
        } yield s :+ c
      }
    }
    auxiliar(n).filter(o).head
  }
  
  def reconstruirCadenaMejorado(n: Int, o: Oraculo): Seq[Char] = {

    def auxiliar(k: Int, candidatas: Seq[Seq[Char]]): Seq[Char] = {
      if (k == n) candidatas.head
      else {
        val candidatasNuevas = for {
          s <- candidatas
          c <- alfabeto
        } yield s :+ c
        
        val sobrevivientes = candidatasNuevas.filter(o)
        
        auxiliar(k + 1, sobrevivientes)
      }
    }
    auxiliar(0, Seq(Seq()))
  }
  
  def reconstruirCadenaTurbo(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n, potencia de 2), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa la propiedad de que si s=s1++s2 entonces s1 y s2 tambien son subsecuencias de s
    ???
  }

  def reconstruirCadenaTurboMejorada(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n, potencia de 2), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa la propiedad de que si s=s1++s2 entonces s1 y s2 tambien son subsecuencias de s
    // Usa el filtro para ir mas rapido
    ???
  }

  def reconstruirCadenaTurboAcelerada(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n, potencia de 2), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa la propiedad de que si s=s1++s2 entonces s1 y s2 tambien son subsecuencias de s
    // Usa el filtro para ir mas rapido
    // Usa arboles de sufijos para guardar Seq[Seq[Char]]
    ???
  }
}