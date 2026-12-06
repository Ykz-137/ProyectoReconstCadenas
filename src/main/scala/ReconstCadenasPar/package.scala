import common._
import scala.collection.parallel.CollectionConverters._
import Oraculo._
import ArbolSufijos._

package object ReconstCadenasPar {
  // Ahora versiones paralelas

  def reconstruirCadenaIngenuoPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {

    def auxiliar(k: Int): Seq[Seq[Char]] = {
      if (k == 0) Seq(Seq())
      else {
        for {
          s <- auxiliar(k - 1)
          c <- alfabeto
        } yield s :+ c
      }
    }

    def filtrar(secuencias: Seq[Seq[Char]]): Seq[Seq[Char]] = {
      if (secuencias.size <= umbral) secuencias.filter(o)
      else {
        val mitad = secuencias.size / 2
        val izq = secuencias.take(mitad)
        val der = secuencias.drop(mitad)
        val (a, b) = parallel(filtrar(izq), filtrar(der))
        a ++ b
      }
    }
    filtrar(auxiliar(n)).head
  }

  def reconstruirCadenaMejoradoPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {

    def filtrar(secuencias: Seq[Seq[Char]]): Seq[Seq[Char]] = {
      if (secuencias.size <= umbral) secuencias.filter(o)
      else {
        val mitad = secuencias.size / 2
        val izq = secuencias.take(mitad)
        val der = secuencias.drop(mitad)
        val (a, b) = parallel(filtrar(izq), filtrar(der))
        a ++ b
      }
    }

    def auxiliar(k: Int, candidatas: Seq[Seq[Char]]): Seq[Char] = {
      if (k == n) candidatas.head
      else {
        val candidatasNuevas = for {
          s <- candidatas
          c <- alfabeto
        } yield s :+ c

        val sobrevivientes = filtrar(candidatasNuevas)

        auxiliar(k + 1, sobrevivientes)
      }
    }
    auxiliar(0, Seq(Seq()))
  }

  def reconstruirCadenaTurboPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n, potencia de 2), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa la propiedad de que si s=s1++s2 entonces s1 y s2 tambien son subsecuencias de s
    // Usa paralelismo de tareas y/o datos
    ???
  }

  def reconstruirCadenaTurboMejoradaPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n, potencia de 2), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa la propiedad de que si s=s1++s2 entonces s1 y s2 tambien son subsecuencias de s
    // Usa paralelismo de tareas y/o datos
    ???
  }

  def reconstruirCadenaTurboAceleradaPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n, potencia de 2), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa la propiedad de que si s=s1++s2 entonces s1 y s2 tambien son subsecuencias de s
    // Usa arboles de sufijos para guardar Seq[Seq[Char]]
    // Usa paralelismo de tareas y/o datos
    ???
  }


}