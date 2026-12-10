import Oraculo.*
import ReconstCadenas.*
import ReconstCadenasPar.*

import scala.util.Random

// Ejecutar con:  sbt "Test/runMain PruebasFuncionales [completo]"
//   sin argumentos: tamanos hasta 256
//   completo: agrega 512 y 1024, pero tarda varios minutos
//
// Criterio de aceptacion: la unica subcadena de S de longitud n es S, asi que
// toda reconstruccion correcta devuelve exactamente S y la prueba compara por igualdad.
object PruebasFuncionales {

  val umbral = 64

  // El ingenuo materializa las 4^n cadenas: de 12 para arriba no cabe en memoria
  val topeIngenuo = 12
  val topeResto = 1024

  // n debe ser potencia de 2 mayor que 1
  def esPotenciaDe2(n: Int): Boolean = n > 1 && (n & (n - 1)) == 0

  def secAlAzar(n: Int, semilla: Int): Seq[Char] = {
    val r = new Random(semilla)
    Seq.fill(n)(alfabeto(r.nextInt(4)))
  }

  def revisar(nombre: String, s: Seq[Char], tope: Int, soloPot2: Boolean,
              f: (Int, Oraculo) => Seq[Char]): Unit = {
    val n = s.length
    if (n > tope) println(s"$nombre: no se prueba, el tope es $tope")
    else if (soloPot2 && !esPotenciaDe2(n)) println(s"$nombre: no se prueba, n no es potencia de 2")
    else if (f(n, crearOraculo(0)(s)) == s) println(s"$nombre: OK")
    else println(s"$nombre: falla")
  }

  def correr(caso: String, s: Seq[Char]): Unit = {
    println(s"\n$caso (n = ${s.length})")

    revisar("Ingenuo", s, topeIngenuo, false, reconstruirCadenaIngenuo)
    revisar("Mejorado", s, topeResto, false, reconstruirCadenaMejorado)
    revisar("Turbo", s, topeResto, true, reconstruirCadenaTurbo)
    revisar("TurboMejorada", s, topeResto, true, reconstruirCadenaTurboMejorada)
    revisar("TurboAcelerada", s, topeResto, true, reconstruirCadenaTurboAcelerada)

    revisar("IngenuoPar", s, topeIngenuo, false, reconstruirCadenaIngenuoPar(umbral))
    revisar("MejoradoPar", s, topeResto, false, reconstruirCadenaMejoradoPar(umbral))
    revisar("TurboPar", s, topeResto, true, reconstruirCadenaTurboPar(umbral))
    revisar("TurboMejoradaPar", s, topeResto, true, reconstruirCadenaTurboMejoradaPar(umbral))
    revisar("TurboAceleradaPar", s, topeResto, true, reconstruirCadenaTurboAceleradaPar(umbral))
  }

  def main(args: Array[String]): Unit = {
    correr("n = 1", Seq('g'))
    correr("n = 2", Seq('a', 'c'))
    correr("un solo simbolo", ("a" * 16).toSeq)
    correr("periodica", ("ac" * 8).toSeq)
    correr("simbolo distinto al final", ("a" * 7 + "t").toSeq)
    correr("aleatoria con semilla fija", secAlAzar(16, 42))

    val tamanos =
      if (args.contains("completo")) Seq(4, 8, 16, 32, 64, 128, 256, 512, 1024)
      else Seq(4, 8, 16, 32, 64, 128, 256)

    for (n <- tamanos) correr(s"tamano $n", secAlAzar(n, 42 + n))
  }
}
