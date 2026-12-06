import common._
import scala.collection.parallel.CollectionConverters._
import Oraculo._
import ArbolSufijos._

package object ReconstCadenasPar {
  // Ahora versiones paralelas

  def reconstruirCadenaIngenuoPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa paralelismo de tareas
    ???
  }

  def reconstruirCadenaMejoradoPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa la propiedad de que si s=s1++s2 entonces s1 y s2 tambien son subsecuencias de s
    // Usa paralelismo de tareas y/o datos
    ???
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
    // true si todas las subcadenas de longitud k de s estan en el trie t
        def subcadenasEnTrie(s: Seq[Char], t: Trie, k: Int): Boolean =
          (0 to s.length - k).forall(i => pertenece(s.drop(i).take(k), t))

        def filtrarConTriePar(sc: Seq[Seq[Char]], t: Trie, k: Int): Seq[Seq[Char]] = {
          def generar(pref: Seq[Seq[Char]]): Seq[Seq[Char]] =
            if (pref.length <= math.max(umbral, 1))
              for {
                s1 <- pref
                s2 <- sc
                s = s1 ++ s2
                if subcadenasEnTrie(s, t, k)
              } yield s
            else {
              val (izq, der) = pref.splitAt(pref.length / 2)
              val (a, b) = parallel(generar(izq), generar(der))
              a ++ b
            }
          generar(sc)
        }

        def iterar(k: Int, sc: Seq[Seq[Char]]): Seq[Char] =
          if (k >= n) sc.head
          else {
            val t = arbolDeSufijos(sc)
            val candidatas = filtrarConTriePar(sc, t, k)
            val validas =
              if (candidatas.length > umbral) candidatas.par.filter(o).toList
              else candidatas.filter(o)
            iterar(2 * k, validas)
          }

        iterar(1, alfabeto.map(c => Seq(c)).filter(o))
      }
  }
